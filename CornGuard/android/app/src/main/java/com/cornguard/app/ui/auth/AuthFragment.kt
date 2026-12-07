package com.cornguard.app.ui.auth

import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.cornguard.app.R
import com.cornguard.app.databinding.FragmentAuthBinding
import kotlinx.coroutines.launch

/**
 * Sign-in/registration, reached only from an online-only screen's "sign in required" prompt
 * (e.g. Community) — never from app launch. See [AuthViewModel].
 *
 * Create Account is step 1 of the Verified Farmer flow (email + password). Once the emailed code is
 * confirmed, a new account continues to step 2, [com.cornguard.app.ui.verification.FarmerDetailsFragment].
 */
class AuthFragment : Fragment() {

    private var _binding: FragmentAuthBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAuthBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Opened as the first screen of a signed-out launch: the phone's Back closes the app instead of
        // showing Home underneath ("Not now" is the way to Home). On the code step it returns to the form.
        if (arguments?.getBoolean(ARG_AT_LAUNCH) == true) {
            requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
                if (viewModel.uiState.value.codeSentTo != null) {
                    binding.codeInput.text = null
                    viewModel.cancelCode()
                } else {
                    requireActivity().finish()
                }
            }
        }

        binding.authToggleModeButton.setOnClickListener {
            if (viewModel.uiState.value.codeSentTo != null) {
                viewModel.resendCode()
                return@setOnClickListener
            }
            val newMode = if (viewModel.uiState.value.mode == AuthMode.SIGN_IN) AuthMode.REGISTER else AuthMode.SIGN_IN
            viewModel.setMode(newMode)
        }

        // Forgot password: same email field; the password field comes back for the new password.
        binding.authForgotPasswordButton.setOnClickListener {
            binding.passwordInput.text = null
            viewModel.setMode(AuthMode.RESET)
        }

        binding.passwordToggle.setOnClickListener { setPasswordVisible(!passwordVisible) }

        binding.authSkipButton.setOnClickListener {
            if (viewModel.uiState.value.codeSentTo != null) {
                binding.codeInput.text = null
                viewModel.cancelCode()
            } else {
                findNavController().popBackStack()
            }
        }

        binding.authSubmitButton.setOnClickListener {
            if (viewModel.uiState.value.codeSentTo != null) {
                if (viewModel.uiState.value.mode == AuthMode.RESET) {
                    viewModel.resetPassword(binding.codeInput.text.toString(), binding.passwordInput.text.toString())
                } else {
                    viewModel.verifyCode(binding.codeInput.text.toString())
                }
                return@setOnClickListener
            }
            when (viewModel.uiState.value.mode) {
                AuthMode.RESET -> viewModel.requestPasswordReset(binding.emailInput.text.toString().trim())
                AuthMode.SIGN_IN -> viewModel.signIn(
                    binding.emailInput.text.toString().trim(),
                    binding.passwordInput.text.toString()
                )
                AuthMode.REGISTER -> viewModel.register(
                    email = binding.emailInput.text.toString().trim(),
                    password = binding.passwordInput.text.toString(),
                    confirmPassword = binding.confirmPasswordInput.text.toString()
                )
            }
        }

        observeUiState()
    }

    private var passwordVisible = false

    /** Shows or hides the typed password (eye button), keeping the cursor where it was. */
    private fun setPasswordVisible(visible: Boolean) {
        passwordVisible = visible
        // Toggle only the dot masking (not the input type) so the font stays the same.
        for (input in listOf(binding.passwordInput, binding.confirmPasswordInput)) {
            val cursor = input.selectionEnd
            input.transformationMethod = if (visible) null else PasswordTransformationMethod.getInstance()
            input.setSelection(cursor.coerceIn(0, input.length()))
        }
        binding.passwordToggle.setImageResource(if (visible) R.drawable.ic_visibility_off else R.drawable.ic_visibility)
        binding.passwordToggle.contentDescription =
            getString(if (visible) R.string.auth_hide_password else R.string.auth_show_password)
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state -> render(state) }
            }
        }
    }

    private fun render(state: AuthUiState) {
        val awaitingCode = state.codeSentTo != null
        binding.codeInput.visibility = if (awaitingCode) View.VISIBLE else View.GONE
        binding.codeNote.visibility = if (awaitingCode) View.VISIBLE else View.GONE
        binding.emailInput.visibility = if (awaitingCode) View.GONE else View.VISIBLE
        val resetting = state.mode == AuthMode.RESET
        // Reset: email first, then code + new password. Otherwise: email + password, then code only.
        binding.passwordFrame.visibility = when {
            resetting -> if (awaitingCode) View.VISIBLE else View.GONE
            else -> if (awaitingCode) View.GONE else View.VISIBLE
        }
        binding.passwordInput.setHint(if (resetting) R.string.auth_new_password_hint else R.string.auth_password_hint)
        binding.authForgotPasswordButton.visibility =
            if (state.mode == AuthMode.SIGN_IN && !awaitingCode) View.VISIBLE else View.GONE
        if (awaitingCode) renderCodeStep(state) else renderForm(state)

        binding.authProgress.visibility = if (state.isLoading) View.VISIBLE else View.GONE
        binding.authSubmitButton.isEnabled = !state.isLoading

        if (state.errorMessage != null) {
            binding.authError.visibility = View.VISIBLE
            binding.authError.text = when (state.errorMessage) {
                AuthViewModel.MISSING_FIELDS -> getString(R.string.auth_error_missing_fields)
                AuthViewModel.BAD_CODE -> getString(R.string.auth_error_bad_code)
                AuthViewModel.PASSWORD_MISMATCH -> getString(R.string.auth_error_password_mismatch)
                else -> state.errorMessage
            }
        } else {
            binding.authError.visibility = View.GONE
        }

        if (state.completed) {
            val nav = findNavController()
            if (state.newAccount) {
                // Step 1 done: continue to step 2 (personal and farm information). Back from there goes Home.
                nav.navigate(
                    R.id.farmerDetailsFragment,
                    null,
                    NavOptions.Builder().setPopUpTo(R.id.authFragment, true).build()
                )
            } else {
                nav.popBackStack()
            }
        }
    }

    /** "Check your email": code field, Verify, Send a new code (after 60 s), Use a different email. */
    private fun renderCodeStep(state: AuthUiState) {
        val resetting = state.mode == AuthMode.RESET
        binding.authTitle.setText(if (resetting) R.string.auth_title_reset else R.string.auth_title_code)
        binding.authSubtitle.text =
            getString(if (resetting) R.string.auth_reset_code_sent else R.string.auth_code_sent, state.codeSentTo)
        binding.codeNote.setText(if (state.codeResent) R.string.auth_code_resent else R.string.auth_code_note)
        binding.authSubmitButton.setText(if (resetting) R.string.auth_reset_action else R.string.auth_verify_action)
        binding.authToggleModeButton.text = if (state.resendSeconds > 0) {
            getString(R.string.auth_resend_wait, state.resendSeconds)
        } else {
            getString(R.string.auth_resend_action)
        }
        binding.authToggleModeButton.isEnabled = state.resendSeconds == 0 && !state.isLoading
        binding.authSkipButton.setText(R.string.auth_use_other_email)
        binding.confirmPasswordInput.visibility = View.GONE
        binding.authStepsCard.visibility = View.GONE
    }

    private fun renderForm(state: AuthUiState) {
        binding.authSkipButton.setText(R.string.auth_skip_action)
        binding.authToggleModeButton.isEnabled = true
        if (state.mode == AuthMode.RESET) {
            binding.authTitle.setText(R.string.auth_title_reset)
            binding.authSubtitle.setText(R.string.auth_reset_subtitle)
            binding.authSubmitButton.setText(R.string.auth_reset_send_action)
            binding.authToggleModeButton.setText(R.string.auth_back_to_signin)
            binding.confirmPasswordInput.visibility = View.GONE
            binding.authStepsCard.visibility = View.GONE
            return
        }
        binding.authSubtitle.setText(R.string.auth_subtitle)
        val isRegister = state.mode == AuthMode.REGISTER
        binding.authTitle.setText(if (isRegister) R.string.auth_title_register else R.string.auth_title_signin)
        binding.authSubmitButton.setText(if (isRegister) R.string.auth_register_continue_action else R.string.auth_signin_action)
        binding.authToggleModeButton.setText(
            if (isRegister) R.string.auth_toggle_to_signin else R.string.auth_toggle_to_register
        )
        val registerOnly = if (isRegister) View.VISIBLE else View.GONE
        binding.confirmPasswordInput.visibility = registerOnly
        binding.authStepsCard.visibility = registerOnly
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        /** Set by MainActivity when this is the first screen of a signed-out launch (Back closes the app). */
        const val ARG_AT_LAUNCH = "atLaunch"
    }
}
