package com.cornguard.app.ui.verification

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import coil.load
import com.cornguard.app.R
import com.cornguard.app.data.model.FarmerVerificationLimits
import com.cornguard.app.data.model.FixItem
import com.cornguard.app.data.model.IdType
import com.cornguard.app.databinding.FragmentVerificationDocumentsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * Verified Farmer flow, step 3 of 3: a photo of a valid ID (front, and back if it has one) and of a farming
 * document whose type fits the tenurial status from step 2, plus consent for admins to view them. Submit
 * uploads the photos and sends the application; the account is then "Pending verification".
 */
class VerificationDocumentsFragment : Fragment() {

    private var _binding: FragmentVerificationDocumentsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: VerificationDocumentsViewModel by viewModels()

    private val takePicture = registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val target = viewModel.pendingTarget
        val uri = viewModel.pendingCameraUri
        viewModel.pendingTarget = null
        viewModel.pendingCameraUri = null
        if (ok && target != null && uri != null) viewModel.setPhoto(target, uri)
    }

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        val target = viewModel.pendingTarget
        viewModel.pendingTarget = null
        if (uri != null && target != null) viewModel.importPicked(target, uri)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVerificationDocumentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.steps.bind(3, R.string.docs_title, R.string.docs_next) { findNavController().popBackStack() }

        val idTypes = IdType.entries
        binding.idTypeInput.bindChoices(idTypes.map { getString(it.label) }) { i -> viewModel.setIdType(idTypes[i]) }

        binding.idFrontSlot.setOnClickListener { choosePhoto(PhotoTarget.ID_FRONT, canRemove = false) }
        binding.idBackSlot.setOnClickListener {
            choosePhoto(PhotoTarget.ID_BACK, canRemove = viewModel.state.value.idBack != null)
        }
        binding.addPageSlot.setOnClickListener { choosePhoto(PhotoTarget.PAGE, canRemove = false) }
        binding.consentCheck.setOnCheckedChangeListener { _, checked -> viewModel.setConsent(checked) }
        binding.docsSubmitButton.setOnClickListener { viewModel.submit() }
        binding.docsLaterButton.setOnClickListener {
            Toast.makeText(requireContext(), R.string.docs_finish_later_note, Toast.LENGTH_LONG).show()
            val nav = findNavController()
            // Back to where the flow started (the details screen is under this one, or the status screen).
            if (!nav.popBackStack(R.id.farmerDetailsFragment, true)) nav.popBackStack()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    /** Take a photo or pick one from the gallery (or remove the optional back photo). */
    private fun choosePhoto(target: PhotoTarget, canRemove: Boolean) {
        val options = buildList {
            add(getString(R.string.docs_take_photo))
            add(getString(R.string.docs_from_gallery))
            if (canRemove) add(getString(R.string.docs_remove_photo))
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(
                when (target) {
                    PhotoTarget.ID_FRONT -> R.string.docs_add_id_front
                    PhotoTarget.ID_BACK -> R.string.docs_add_id_back
                    PhotoTarget.PAGE -> R.string.docs_add_page
                }
            )
            .setItems(options.toTypedArray()) { _, which ->
                when (which) {
                    0 -> launchCamera(target)
                    1 -> { viewModel.pendingTarget = target; pickImage.launch("image/*") }
                    2 -> viewModel.removeIdBack()
                }
            }
            .show()
    }

    private fun launchCamera(target: PhotoTarget) {
        val file = viewModel.cameraFile()
        val uri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.fileprovider", file)
        viewModel.pendingTarget = target
        viewModel.pendingCameraUri = uri
        takePicture.launch(uri)
    }

    private var leaving = false

    private fun render(s: DocumentsUiState) {
        if (leaving) return
        if (s.submitted) {
            leaving = true
            findNavController().showVerificationStatus()
            return
        }
        if (s.needsDetails) {
            // Step 2 isn't done yet: do it first (it comes back here with Continue).
            leaving = true
            val nav = findNavController()
            nav.popBackStack()
            nav.navigate(R.id.farmerDetailsFragment)
            return
        }
        binding.idTypeInput.showChoice(s.idType?.let { getString(it.label) })
        binding.idTypeInput.error = if (s.showErrors && s.idType == null) getString(R.string.docs_error_id_type) else null

        showPhoto(binding.idFrontImage, binding.idFrontEmpty, s.idFront)
        showPhoto(binding.idBackImage, binding.idBackEmpty, s.idBack)
        val frontMissing = s.showErrors && s.idFront == null
        binding.idFrontSlot.setBackgroundResource(
            if (frontMissing || (FixItem.ID in s.fixItems && s.idFront == null)) R.drawable.bg_photo_slot_error else R.drawable.bg_photo_slot
        )
        binding.idError.visibleIf(frontMissing || (FixItem.ID in s.fixItems && s.idFront == null))
        binding.idError.setText(if (frontMissing) R.string.docs_error_id_front else R.string.docs_fix_id)

        // Document types that fit the tenurial status chosen in step 2.
        val choices = s.documentChoices
        binding.docTypeInput.bindChoices(choices.map { getString(it.label) }) { i -> viewModel.setDocumentType(choices[i]) }
        binding.docTypeInput.showChoice(s.documentType?.let { getString(it.label) })
        binding.docTypeInput.error = if (s.showErrors && s.documentType == null) getString(R.string.docs_error_doc_type) else null
        binding.docTypeHint.text = s.tenure?.let { getString(R.string.docs_doc_type_hint, getString(it.label)) }.orEmpty()

        renderPages(s)
        val pagesMissing = s.showErrors && s.pages.isEmpty()
        binding.addPageSlot.setBackgroundResource(
            if (pagesMissing || (FixItem.DOCUMENT in s.fixItems && s.pages.isEmpty())) R.drawable.bg_photo_slot_error else R.drawable.bg_photo_slot
        )
        binding.docError.visibleIf(pagesMissing || (FixItem.DOCUMENT in s.fixItems && s.pages.isEmpty()))
        binding.docError.setText(if (pagesMissing) R.string.docs_error_pages else R.string.docs_fix_document)

        if (binding.consentCheck.isChecked != s.consent) binding.consentCheck.isChecked = s.consent
        binding.consentError.visibleIf(s.showErrors && !s.consent)

        val summary = when {
            s.errorMessage == VerificationDocumentsViewModel.OFFLINE -> getString(R.string.verify_error_offline)
            s.errorMessage == VerificationDocumentsViewModel.UNREADABLE -> getString(R.string.docs_error_unreadable)
            s.errorMessage != null -> s.errorMessage
            s.showErrors && s.missingCount > 0 -> resources.getQuantityString(R.plurals.verify_fields_to_fix, s.missingCount, s.missingCount)
            else -> null
        }
        binding.docsError.visibleIf(summary != null)
        binding.docsError.text = summary

        binding.docsProgress.visibleIf(s.submitting)
        binding.docsProgressText.visibleIf(s.submitting)
        binding.docsSubmitButton.isEnabled = !s.submitting && !s.loading
        binding.docsLaterButton.isEnabled = !s.submitting
    }

    private fun showPhoto(image: ImageView, empty: View, uri: Uri?) {
        image.visibleIf(uri != null)
        empty.visibleIf(uri == null)
        if (uri != null) image.load(uri) { crossfade(true) }
    }

    /** One thumbnail per document page (tap to remove), then the "Add page" slot while there's room. */
    private fun renderPages(s: DocumentsUiState) {
        val row = binding.pagesRow
        while (row.childCount > 1) row.removeViewAt(0)
        val density = resources.displayMetrics.density
        s.pages.forEachIndexed { index, uri ->
            val frame = FrameLayout(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams((104 * density).toInt(), (136 * density).toInt()).apply {
                    marginEnd = (10 * density).toInt()
                }
                setBackgroundResource(R.drawable.bg_photo_slot)
                contentDescription = getString(R.string.docs_page_n, index + 1)
                isClickable = true
                setOnClickListener { confirmRemovePage(index) }
            }
            frame.addView(ImageView(requireContext()).apply {
                layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
                scaleType = ImageView.ScaleType.CENTER_CROP
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                load(uri)
            })
            row.addView(frame, index)
        }
        val room = s.pages.size < FarmerVerificationLimits.MAX_DOCUMENT_PAGES
        binding.addPageSlot.visibleIf(room)
        binding.pagesHint.text = getString(
            R.string.docs_pages_hint, s.pages.size, FarmerVerificationLimits.MAX_DOCUMENT_PAGES
        )
    }

    private fun confirmRemovePage(index: Int) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.docs_page_n, index + 1))
            .setMessage(R.string.docs_remove_page_message)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.docs_remove_photo) { _, _ -> viewModel.removePage(index) }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
