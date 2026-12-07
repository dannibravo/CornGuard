package com.cornguard.app.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.cornguard.app.BuildConfig
import com.cornguard.app.MainActivity
import com.cornguard.app.R
import com.cornguard.app.data.model.AuthUser
import com.cornguard.app.data.model.Farm
import com.cornguard.app.data.model.FarmLimit
import com.cornguard.app.data.model.FarmerStatus
import com.cornguard.app.data.model.VerificationState
import com.cornguard.app.databinding.FragmentProfileBinding
import com.cornguard.app.di.ServiceLocator
import com.cornguard.app.ui.common.runCatchingCancellable
import com.cornguard.app.ui.map.FarmFocus
import com.cornguard.app.ui.map.FarmFocusKind
import com.cornguard.app.ui.map.focusKindOf
import com.cornguard.app.ui.onboarding.OnboardingDialogFragment
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Job
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * Profile & Settings (caps 3 design): profile card with an Edit Profile sheet, My Farms (private
 * farms recorded by walking their boundary with GPS in [FarmBoundaryFragment], kept on the phone and
 * uploaded when online), About, and Log Out. Online-only for the profile parts, with a sign-in card
 * when signed out.
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val farmAdapter = FarmAdapter(onRemove = ::confirmRemoveFarm, onOpen = ::openFarmOnMap)
    private var farmsJob: Job? = null
    private var verificationJob: Job? = null
    private var verification: VerificationState? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.profileHeader.headerTitle.setText(R.string.profile_title)
        // Settings is always opened on top of another screen (Home, Scan, a result): back returns there.
        binding.profileHeader.headerBackButton.setOnClickListener { findNavController().navigateUp() }

        // Profile & Settings is one screen. Its back arrow goes straight to Home.
        binding.profileHeader.headerTitle.apply {
            setText(R.string.profile_title)
            // "Profile & Settings" fits on one line next to the back arrow, also on narrow screens.
            textSize = 24f
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        }
        binding.profileHeader.headerBackButton.setOnClickListener {
            val nav = findNavController()
            if (!nav.popBackStack(R.id.homeFragment, false)) nav.navigate(R.id.homeFragment)
        }
        binding.profileSignInButton.setOnClickListener { findNavController().navigate(R.id.authFragment) }
        binding.profileEditButton.setOnClickListener {
            // Accounts that went through the Verified Farmer flow change their name and address there (step 2),
            // so a name change sends the account back for verification. Older accounts keep the quick sheet.
            if (verification?.detailsComplete == true) {
                findNavController().navigate(R.id.farmerDetailsFragment)
            } else {
                EditProfileBottomSheet().show(childFragmentManager, EditProfileBottomSheet.TAG)
            }
        }
        binding.profileVerificationCard.setOnClickListener { findNavController().navigate(R.id.verificationStatusFragment) }
        binding.profileAddFarmButton.setOnClickListener { findNavController().navigate(R.id.farmBoundaryFragment) }
        binding.profileAboutRow.setOnClickListener { showAbout() }
        // Replays the onboarding guide; finishing it here changes nothing on the account.
        binding.profileTutorialRow.setOnClickListener {
            val uid = ServiceLocator.authRepository.getCurrentUser()?.uid ?: return@setOnClickListener
            if (childFragmentManager.findFragmentByTag(OnboardingDialogFragment.TAG) == null) {
                OnboardingDialogFragment.newInstance(uid, replay = true)
                    .show(childFragmentManager, OnboardingDialogFragment.TAG)
            }
        }
        binding.profileLogOutRow.setOnClickListener { signOut() }

        childFragmentManager.setFragmentResultListener(RESULT_PROFILE_CHANGED, viewLifecycleOwner) { _, _ ->
            ServiceLocator.authRepository.getCurrentUser()?.let { loadProfile(it) }
        }
        observeAuthState()
    }

    private fun observeAuthState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ServiceLocator.authRepository.observeAuthState().collect { user ->
                    val signedIn = user != null
                    binding.profileSignedOutCard.visibility = if (signedIn) View.GONE else View.VISIBLE
                    binding.profileContent.visibility = if (signedIn) View.VISIBLE else View.GONE
                    if (user != null) {
                        loadProfile(user)
                        observeFarms(user.uid)
                        observeVerification()
                    } else {
                        farmsJob?.cancel()
                        verificationJob?.cancel()
                    }
                }
            }
        }
    }

    private fun loadProfile(user: AuthUser) {
        binding.profileEmail.text = user.email.orEmpty()
        viewLifecycleOwner.lifecycleScope.launch {
            val profile = runCatchingCancellable { ServiceLocator.userFarmRepository.getUserProfile(user.uid) }.getOrNull()
            val name = profile?.displayName?.takeIf { it.isNotBlank() } ?: getString(R.string.default_farmer_name)
            binding.profileName.text = name
            binding.profileAvatar.text = name.first().uppercase()
            val location = listOfNotNull(profile?.barangay, profile?.municipality).filter { it.isNotBlank() }
            binding.profileLocation.text =
                if (location.isEmpty()) getString(R.string.profile_location_not_set) else location.joinToString(", ")
        }
    }

    /** Live list of the farmer's own farms from the phone (works offline; the sync keeps it current). */
    private fun observeFarms(uid: String) {
        farmsJob?.cancel()
        farmsJob = viewLifecycleOwner.lifecycleScope.launch {
            ServiceLocator.farmRepository.observeFarms(uid).collect { farms ->
                if (_binding == null) return@collect
                // One row per farm, in a plain column (see FarmAdapter for why this is not a RecyclerView).
                binding.profileFarmsList.removeAllViews()
                farms.forEach { farm ->
                    val row = farmAdapter.createRow(binding.profileFarmsList)
                    farmAdapter.bind(row, farm)
                    binding.profileFarmsList.addView(row.itemView)
                }
                binding.profileFarmsEmpty.visibility = if (farms.isEmpty()) View.VISIBLE else View.GONE
                // Same limit as the backend (convex/lib/farmLimit.ts).
                val full = FarmLimit.isFull(farms.size)
                binding.profileFarmsCount.text = if (full) {
                    getString(R.string.profile_farms_limit, FarmLimit.MAX)
                } else {
                    getString(R.string.profile_farms_count, farms.size, FarmLimit.MAX)
                }
                binding.profileAddFarmButton.isEnabled = !full
                binding.profileAddFarmButton.text = getString(R.string.profile_add_farm_action)
            }
        }
    }

    /** Verified Farmer badge and the Account verification row, live. */
    private fun observeVerification() {
        verificationJob?.cancel()
        verificationJob = viewLifecycleOwner.lifecycleScope.launch {
            ServiceLocator.verificationRepository.observeMine().collect { state ->
                val b = _binding ?: return@collect
                verification = state
                val status = state?.status
                b.profileVerifiedBadge.visibility = if (status == FarmerStatus.VERIFIED) View.VISIBLE else View.GONE
                b.profileVerificationStatus.setText(
                    when (status) {
                        FarmerStatus.VERIFIED -> R.string.status_verified
                        FarmerStatus.PENDING -> R.string.status_pending
                        FarmerStatus.REJECTED -> R.string.profile_verification_rejected
                        FarmerStatus.UNVERIFIED -> R.string.profile_verification_start
                        null -> R.string.profile_verification_unknown
                    }
                )
                b.profileVerificationIcon.setColorFilter(
                    androidx.core.content.ContextCompat.getColor(
                        requireContext(),
                        when (status) {
                            FarmerStatus.VERIFIED -> R.color.cg_primary
                            FarmerStatus.PENDING -> R.color.cg_review
                            FarmerStatus.REJECTED -> R.color.cg_danger
                            else -> R.color.cg_text_secondary
                        }
                    )
                )
                // The name and area may have changed in step 2.
                if (state?.details != null) ServiceLocator.authRepository.getCurrentUser()?.let { loadProfile(it) }
            }
        }
    }

    /** A farm row was tapped: show it on the Map tab. The Map takes the farm from [FarmFocus]. */
    private fun openFarmOnMap(farm: Farm) {
        if (focusKindOf(farm) == FarmFocusKind.UNAVAILABLE) {
            android.widget.Toast.makeText(requireContext(), R.string.farm_focus_unavailable, android.widget.Toast.LENGTH_LONG).show()
            return
        }
        FarmFocus.request(farm)
        (activity as? MainActivity)?.selectTab(R.id.mapFragment)
    }

    private fun confirmRemoveFarm(farm: Farm) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.farm_remove_title, farm.farmNameOrLabel))
            .setMessage(R.string.farm_remove_message)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.farm_remove_action) { _, _ ->
                // Gone from the phone at once; removed on the server at the next sync.
                viewLifecycleOwner.lifecycleScope.launch {
                    val result = runCatchingCancellable { ServiceLocator.farmRepository.removeFarm(farm.farmId) }
                    if (result.isFailure && _binding != null) {
                        Snackbar.make(binding.root, R.string.farm_remove_failed, Snackbar.LENGTH_LONG).show()
                    }
                }
            }
            .show()
    }

    private fun showAbout() {
        val modelVersion = runCatching { ServiceLocator.cornLeafClassifier.modelVersion }.getOrDefault("—")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.profile_about)
            .setMessage(getString(R.string.profile_about_message, BuildConfig.VERSION_NAME, modelVersion))
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun signOut() {
        val uid = ServiceLocator.authRepository.getCurrentUser()?.uid
        viewLifecycleOwner.lifecycleScope.launch {
            if (uid != null) {
                // Best-effort — a failure here must never block sign-out itself.
                runCatchingCancellable { ServiceLocator.gisRepository.deactivateDeviceToken(uid, ServiceLocator.deviceId) }
            }
            ServiceLocator.authRepository.signOut()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val RESULT_PROFILE_CHANGED = "profile_changed"
    }
}
