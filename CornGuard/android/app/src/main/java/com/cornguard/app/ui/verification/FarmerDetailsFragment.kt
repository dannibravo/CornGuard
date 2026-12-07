package com.cornguard.app.ui.verification

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.cornguard.app.R
import com.cornguard.app.data.model.FarmerDetails
import com.cornguard.app.data.model.FarmerStatus
import com.cornguard.app.data.model.FarmerVerificationLimits
import com.cornguard.app.data.model.TenurialStatus
import com.cornguard.app.data.remote.convex.convexRejectionMessage
import com.cornguard.app.databinding.FragmentFarmerDetailsBinding
import com.cornguard.app.di.ServiceLocator
import com.cornguard.app.location.BarangayResolver
import com.cornguard.app.permissions.LocationAccessGate
import com.cornguard.app.ui.common.runCatchingCancellable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Verified Farmer flow, step 2 of 3: personal information (name exactly as on the valid ID), home address
 * (Province → Municipality/City → Barangay, each list filtered by the one above it) and farm information
 * (tenurial status, which decides the farming documents step 3 asks for; the farm boundary, optional here).
 *
 * Opened right after Create Account, and from Account verification / Profile to change the details.
 */
class FarmerDetailsFragment : Fragment() {

    private var _binding: FragmentFarmerDetailsBinding? = null
    private val binding get() = _binding!!
    private val locationGate = LocationAccessGate(this)

    /** Municipality → its barangays, from the bundled Bukidnon boundaries. */
    private var barangaysByTown: Map<String, List<String>> = emptyMap()
    private var province: String? = null
    private var municipality: String? = null
    private var barangay: String? = null
    private var extension: String? = null
    private var saving = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFarmerDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        savedInstanceState?.let {
            province = it.getString(KEY_PROVINCE)
            municipality = it.getString(KEY_MUNICIPALITY)
            barangay = it.getString(KEY_BARANGAY)
            extension = it.getString(KEY_EXTENSION)
        }
        binding.steps.bind(2, R.string.details_title, R.string.details_next) { leave() }

        val none = getString(R.string.details_extension_none)
        val extensions = listOf(none) + FarmerVerificationLimits.NAME_EXTENSIONS
        binding.extensionInput.bindChoices(extensions) { i -> extension = if (i == 0) null else extensions[i] }
        binding.extensionInput.showChoice(extension ?: none)

        binding.recordBoundaryButton.setOnClickListener {
            locationGate.request { if (_binding != null) findNavController().navigate(R.id.farmBoundaryFragment) }
        }
        binding.detailsContinueButton.setOnClickListener { save(thenContinue = true) }
        binding.detailsLaterButton.setOnClickListener { save(thenContinue = false) }

        loadPlaces(prefill = savedInstanceState == null)
        observeFarms()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_PROVINCE, province)
        outState.putString(KEY_MUNICIPALITY, municipality)
        outState.putString(KEY_BARANGAY, barangay)
        outState.putString(KEY_EXTENSION, extension)
    }

    /** Loads the Bukidnon lists, then (first open only) fills the form from the saved details. */
    private fun loadPlaces(prefill: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            barangaysByTown = withContext(Dispatchers.Default) {
                ServiceLocator.barangayResolver.sorted()
                    .groupBy({ it.municipality }, { it.name })
                    .toSortedMap()
                    .mapValues { (_, names) -> names.distinct().sorted() }
            }
            if (_binding == null) return@launch
            binding.provinceInput.bindChoices(listOf(BarangayResolver.PROVINCE)) { pickProvince(BarangayResolver.PROVINCE) }
            if (prefill) {
                val state = runCatchingCancellable { ServiceLocator.verificationRepository.getMine() }.getOrNull()
                if (_binding == null) return@launch
                state?.let { fill(it.details, locked = it.status == FarmerStatus.PENDING) }
            }
            refreshAddress()
        }
    }

    private fun fill(details: FarmerDetails?, locked: Boolean) {
        binding.detailsLockedNote.visibleIf(locked)
        binding.detailsContinueButton.isEnabled = !locked
        binding.detailsLaterButton.isEnabled = !locked
        if (details == null) return
        binding.firstNameInput.setText(details.firstName)
        binding.middleNameInput.setText(details.middleName.orEmpty())
        binding.lastNameInput.setText(details.lastName)
        extension = details.nameExtension
        binding.extensionInput.showChoice(extension ?: getString(R.string.details_extension_none))
        // Only a place from the lists is kept (older accounts may have typed one).
        if (details.province == BarangayResolver.PROVINCE && barangaysByTown[details.municipality]?.contains(details.barangay) == true) {
            province = details.province
            municipality = details.municipality
            barangay = details.barangay
        }
        when (details.tenurialStatus) {
            TenurialStatus.OWNER -> binding.tenureOwner.isChecked = true
            TenurialStatus.TENANT -> binding.tenureTenant.isChecked = true
            TenurialStatus.LESSEE -> binding.tenureLessee.isChecked = true
            null -> binding.tenureGroup.clearCheck()
        }
    }

    private fun pickProvince(value: String) {
        if (province != value) { municipality = null; barangay = null }
        province = value
        refreshAddress()
    }

    /** Shows the chosen place and rebuilds the lower lists so each only offers places inside the one above. */
    private fun refreshAddress() {
        binding.provinceInput.showChoice(province)
        val towns = if (province != null) barangaysByTown.keys.toList() else emptyList()
        binding.municipalityInput.bindChoices(towns) { i ->
            if (municipality != towns[i]) barangay = null
            municipality = towns[i]
            refreshAddress()
        }
        binding.municipalityInput.showChoice(municipality)
        binding.municipalityHint.text =
            if (province == null) getString(R.string.details_pick_province_first) else getString(R.string.details_towns_in, province)

        val names = municipality?.let { barangaysByTown[it] }.orEmpty()
        binding.barangayInput.bindChoices(names) { i ->
            barangay = names[i]
            refreshAddress()
        }
        binding.barangayInput.showChoice(barangay)
        binding.barangayHint.text =
            if (municipality == null) getString(R.string.details_pick_town_first) else getString(R.string.details_barangays_in, municipality)
    }

    private fun selectedTenure(): TenurialStatus? = when (binding.tenureGroup.checkedRadioButtonId) {
        R.id.tenureOwner -> TenurialStatus.OWNER
        R.id.tenureTenant -> TenurialStatus.TENANT
        R.id.tenureLessee -> TenurialStatus.LESSEE
        else -> null
    }

    /** Checks the form; marks every missing field and returns null when anything is missing. */
    private fun readForm(): FarmerDetails? {
        val first = binding.firstNameInput.text.toString().trim()
        val last = binding.lastNameInput.text.toString().trim()
        val tenure = selectedTenure()
        binding.firstNameInput.error = if (first.isEmpty()) getString(R.string.details_error_first_name) else null
        binding.lastNameInput.error = if (last.isEmpty()) getString(R.string.details_error_last_name) else null
        binding.provinceInput.error = if (province == null) getString(R.string.details_error_province) else null
        binding.municipalityInput.error = if (municipality == null) getString(R.string.details_error_municipality) else null
        binding.barangayInput.error = if (barangay == null) getString(R.string.details_error_barangay) else null
        binding.tenureLabel.error = if (tenure == null) getString(R.string.details_error_tenure) else null
        val problems = listOf(first.isEmpty(), last.isEmpty(), province == null, municipality == null, barangay == null, tenure == null).count { it }
        if (problems > 0) {
            showError(resources.getQuantityString(R.plurals.verify_fields_to_fix, problems, problems))
            return null
        }
        return FarmerDetails(
            firstName = first,
            middleName = binding.middleNameInput.text.toString().trim().ifEmpty { null },
            lastName = last,
            nameExtension = extension,
            barangay = barangay!!,
            municipality = municipality!!,
            province = province!!,
            tenurialStatus = tenure,
        )
    }

    private fun save(thenContinue: Boolean) {
        if (saving) return
        val details = readForm() ?: return
        showError(null)
        setSaving(true)
        viewLifecycleOwner.lifecycleScope.launch {
            val result = runCatchingCancellable { ServiceLocator.verificationRepository.saveDetails(details) }
            if (_binding == null) return@launch
            setSaving(false)
            result.onSuccess {
                if (thenContinue) findNavController().navigate(R.id.verificationDocumentsFragment) else leave()
            }.onFailure { e ->
                showError(e.convexRejectionMessage() ?: getString(R.string.verify_error_offline))
            }
        }
    }

    private fun setSaving(value: Boolean) {
        saving = value
        binding.detailsProgress.visibleIf(value)
        binding.detailsContinueButton.isEnabled = !value
        binding.detailsLaterButton.isEnabled = !value
    }

    private fun showError(message: String?) {
        binding.detailsError.visibleIf(message != null)
        binding.detailsError.text = message
    }

    /** Back / Finish later: return to the screen the flow was opened from, or Home after Create Account. */
    private fun leave() {
        val nav = findNavController()
        if (!nav.popBackStack()) nav.navigate(R.id.homeFragment)
    }

    /** "Farm boundary recorded" once the farmer has a farm. */
    private fun observeFarms() {
        val uid = ServiceLocator.authRepository.getCurrentUser()?.uid ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ServiceLocator.farmRepository.observeFarms(uid).collect { farms ->
                    val b = _binding ?: return@collect
                    b.boundaryStatus.text = if (farms.isNotEmpty()) {
                        resources.getQuantityString(R.plurals.auth_farm_recorded, farms.size, farms.size)
                    } else {
                        getString(R.string.details_boundary_body)
                    }
                    b.recordBoundaryButton.setText(if (farms.isNotEmpty()) R.string.auth_record_another_farm_action else R.string.auth_record_farm_action)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val KEY_PROVINCE = "province"
        const val KEY_MUNICIPALITY = "municipality"
        const val KEY_BARANGAY = "barangay"
        const val KEY_EXTENSION = "extension"
    }
}
