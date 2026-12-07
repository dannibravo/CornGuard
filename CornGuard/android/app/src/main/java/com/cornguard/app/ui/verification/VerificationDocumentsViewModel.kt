package com.cornguard.app.ui.verification

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.cornguard.app.data.model.FarmerStatus
import com.cornguard.app.data.model.FarmerVerificationLimits
import com.cornguard.app.data.model.FarmingDocumentType
import com.cornguard.app.data.model.FixItem
import com.cornguard.app.data.model.IdType
import com.cornguard.app.data.model.TenurialStatus
import com.cornguard.app.data.remote.convex.convexRejectionMessage
import com.cornguard.app.di.ServiceLocator
import com.cornguard.app.ui.common.runCatchingCancellable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

/** Which photo the camera or gallery is filling. */
enum class PhotoTarget { ID_FRONT, ID_BACK, PAGE }

data class DocumentsUiState(
    val loading: Boolean = true,
    val tenure: TenurialStatus? = null,
    /** The farmer must do step 2 first (no tenurial status yet). */
    val needsDetails: Boolean = false,
    val idType: IdType? = null,
    val idFront: Uri? = null,
    val idBack: Uri? = null,
    val documentType: FarmingDocumentType? = null,
    val pages: List<Uri> = emptyList(),
    val consent: Boolean = false,
    /** Set after the first Submit, so missing items show their errors only from then on. */
    val showErrors: Boolean = false,
    /** What an admin asked to fix after a rejection (highlighted on this screen). */
    val fixItems: Set<FixItem> = emptySet(),
    val submitting: Boolean = false,
    val errorMessage: String? = null,
    /** The application was sent: the Fragment opens the status screen. */
    val submitted: Boolean = false,
) {
    val documentChoices: List<FarmingDocumentType> get() = tenure?.let { FarmingDocumentType.forTenure(it) }.orEmpty()
    val idMissing get() = idType == null || idFront == null
    val documentMissing get() = documentType == null || pages.isEmpty()
    val missingCount get() = listOf(idType == null, idFront == null, documentType == null, pages.isEmpty(), !consent).count { it }
}

/**
 * Verified Farmer flow, step 3: the valid ID and farming document photos. Holds the chosen photos across
 * rotation and the trip to the camera app (SavedStateHandle), and sends the application.
 */
class VerificationDocumentsViewModel(app: Application, private val saved: SavedStateHandle) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(
        DocumentsUiState(
            idType = IdType.fromCode(saved[KEY_ID_TYPE]),
            idFront = saved.get<Uri>(KEY_FRONT),
            idBack = saved.get<Uri>(KEY_BACK),
            documentType = FarmingDocumentType.fromCode(saved[KEY_DOC_TYPE]),
            pages = saved.get<ArrayList<Uri>>(KEY_PAGES).orEmpty(),
            consent = saved[KEY_CONSENT] ?: false,
        )
    )
    val state: StateFlow<DocumentsUiState> = _state.asStateFlow()

    /** The photo being taken or picked, and the camera's output file (kept across process death). */
    var pendingTarget: PhotoTarget?
        get() = saved.get<String>(KEY_TARGET)?.let { PhotoTarget.valueOf(it) }
        set(value) { saved[KEY_TARGET] = value?.name }
    var pendingCameraUri: Uri?
        get() = saved[KEY_CAMERA_URI]
        set(value) { saved[KEY_CAMERA_URI] = value }

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val mine = runCatchingCancellable { ServiceLocator.verificationRepository.getMine() }.getOrNull()
            val tenure = mine?.details?.tenurialStatus
            val rejected = mine?.status == FarmerStatus.REJECTED
            _state.update { s ->
                val previous = mine?.application
                // After a rejection, start from what was sent before (types only: photos must be taken again).
                val idType = s.idType ?: previous?.idType?.takeIf { rejected }
                val docType = (s.documentType ?: previous?.documentType?.takeIf { rejected })
                    ?.takeIf { tenure != null && it in FarmingDocumentType.forTenure(tenure) }
                s.copy(
                    loading = false,
                    tenure = tenure,
                    needsDetails = mine != null && (tenure == null || !mine.detailsComplete),
                    idType = idType,
                    documentType = docType,
                    fixItems = if (rejected) previous?.fixItems.orEmpty() else emptySet(),
                    errorMessage = if (mine == null) OFFLINE else null,
                )
            }
            persist()
        }
    }

    fun setIdType(type: IdType) = edit { it.copy(idType = type) }
    fun setDocumentType(type: FarmingDocumentType) = edit { it.copy(documentType = type) }
    fun setConsent(value: Boolean) = edit { it.copy(consent = value) }

    fun setPhoto(target: PhotoTarget, uri: Uri) = edit {
        when (target) {
            PhotoTarget.ID_FRONT -> it.copy(idFront = uri)
            PhotoTarget.ID_BACK -> it.copy(idBack = uri)
            PhotoTarget.PAGE -> if (it.pages.size >= FarmerVerificationLimits.MAX_DOCUMENT_PAGES) it else it.copy(pages = it.pages + uri)
        }
    }

    /**
     * A gallery photo: copied into the app's cache first, because the gallery's permission to read it ends
     * with this screen (and the photo must still be readable when Submit is pressed).
     */
    fun importPicked(target: PhotoTarget, picked: Uri) {
        viewModelScope.launch {
            val copy = runCatchingCancellable {
                withContext(Dispatchers.IO) {
                    val file = cameraFile()
                    getApplication<Application>().contentResolver.openInputStream(picked)?.use { input ->
                        file.outputStream().use { input.copyTo(it) }
                    } ?: error("unreadable")
                    Uri.fromFile(file)
                }
            }.getOrNull()
            if (copy != null) setPhoto(target, copy)
            else _state.update { it.copy(errorMessage = UNREADABLE) }
        }
    }

    fun removeIdBack() = edit { it.copy(idBack = null) }
    fun removePage(index: Int) = edit { it.copy(pages = it.pages.filterIndexed { i, _ -> i != index }) }

    fun submit() {
        val s = _state.value
        if (s.submitting) return
        if (s.missingCount > 0) {
            _state.update { it.copy(showErrors = true, errorMessage = null) }
            return
        }
        _state.update { it.copy(submitting = true, showErrors = true, errorMessage = null) }
        viewModelScope.launch {
            val result = runCatchingCancellable {
                ServiceLocator.verificationRepository.submit(
                    idType = s.idType!!,
                    idFront = s.idFront!!,
                    idBack = s.idBack,
                    documentType = s.documentType!!,
                    documentPages = s.pages,
                    consent = s.consent,
                )
            }
            _state.update {
                if (result.isSuccess) it.copy(submitting = false, submitted = true)
                else it.copy(submitting = false, errorMessage = result.exceptionOrNull()?.convexRejectionMessage() ?: OFFLINE)
            }
            if (result.isSuccess) clearCaptures()
        }
    }

    fun cameraFile(): File {
        val dir = File(getApplication<Application>().cacheDir, CAPTURE_DIR).apply { mkdirs() }
        return File(dir, "photo_${System.currentTimeMillis()}.jpg")
    }

    private fun edit(change: (DocumentsUiState) -> DocumentsUiState) {
        _state.update(change)
        persist()
    }

    private fun persist() {
        val s = _state.value
        saved[KEY_ID_TYPE] = s.idType?.code
        saved[KEY_FRONT] = s.idFront
        saved[KEY_BACK] = s.idBack
        saved[KEY_DOC_TYPE] = s.documentType?.code
        saved[KEY_PAGES] = ArrayList(s.pages)
        saved[KEY_CONSENT] = s.consent
    }

    /** Camera photos live in the cache only until they are sent (or the farmer leaves the flow). */
    private fun clearCaptures() {
        File(getApplication<Application>().cacheDir, CAPTURE_DIR).listFiles()?.forEach { it.delete() }
    }

    override fun onCleared() {
        if (!_state.value.submitting) clearCaptures()
    }

    companion object {
        /** KEEP IN SYNC with res/xml/file_paths.xml "verification_capture". */
        const val CAPTURE_DIR = "verification_capture"
        /** Mapped to a localized message by the Fragment. */
        const val OFFLINE = "__offline__"
        const val UNREADABLE = "__unreadable__"
        private const val KEY_ID_TYPE = "idType"
        private const val KEY_FRONT = "idFront"
        private const val KEY_BACK = "idBack"
        private const val KEY_DOC_TYPE = "docType"
        private const val KEY_PAGES = "pages"
        private const val KEY_CONSENT = "consent"
        private const val KEY_TARGET = "target"
        private const val KEY_CAMERA_URI = "cameraUri"
    }
}
