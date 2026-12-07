package com.cornguard.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cornguard.app.data.remote.convex.EmailVerificationRequiredException
import com.cornguard.app.di.ServiceLocator
import com.cornguard.app.ui.common.runCatchingCancellable
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/** [RESET] is "Forgot password?": email → emailed code + new password → signed in. */
enum class AuthMode { SIGN_IN, REGISTER, RESET }

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    /** Set once a sign-in/registration completes successfully; the Fragment navigates back on this. */
    val completed: Boolean = false,
    /** Non-null while waiting for the 6-digit code emailed to this address. */
    val codeSentTo: String? = null,
    /** Seconds until "Send a new code" is allowed again (0 = allowed). */
    val resendSeconds: Int = 0,
    /** True right after a new code was sent, for a confirmation line. */
    val codeResent: Boolean = false,
    /**
     * Set with [completed] when a brand-new account was just confirmed: the Fragment continues to step 2 of the
     * Verified Farmer flow (personal and farm information) instead of closing.
     */
    val newAccount: Boolean = false
)

/**
 * No DI framework, same manual pattern as [ServiceLocator] itself — reads it directly rather than
 * taking it as a constructor parameter, consistent with the rest of this module (Sprint 0).
 *
 * Email verification: a new account (and any account whose email isn't confirmed yet) gets a
 * 6-digit code by email instead of a session. The screen then asks for the code ([verifyCode]).
 *
 * Create Account is step 1 of the Verified Farmer flow: only email and password. The profile (name,
 * address, tenurial status) is step 2, FarmerDetailsFragment, opened once the code is confirmed.
 */
class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var pendingEmail = ""
    private var pendingPassword = ""
    /** True while the code being waited for belongs to an account created on this screen. */
    private var pendingNewAccount = false
    private var cooldownJob: Job? = null

    fun setMode(mode: AuthMode) {
        _uiState.value = _uiState.value.copy(mode = mode, errorMessage = null)
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = MISSING_FIELDS)
            return
        }
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val result = ServiceLocator.authRepository.signInWithEmail(email, password)
                registerFcmTokenBestEffort(result.user.uid)
                _uiState.value = _uiState.value.copy(isLoading = false, completed = true)
            } catch (e: EmailVerificationRequiredException) {
                // The account exists but its email was never confirmed: a code was sent.
                awaitCode(e.email, password, newAccount = false)
            } catch (t: Throwable) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = t.message ?: GENERIC_ERROR)
            }
        }
    }

    /** Step 1 of the Verified Farmer flow: email + password (typed twice). */
    fun register(email: String, password: String, confirmPassword: String) {
        if (email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = MISSING_FIELDS)
            return
        }
        if (password != confirmPassword) {
            _uiState.value = _uiState.value.copy(errorMessage = PASSWORD_MISMATCH)
            return
        }
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                ServiceLocator.authRepository.registerWithEmail(email, password)
                // Only reached if the backend ever stops asking for a code.
                finishRegistration()
            } catch (e: EmailVerificationRequiredException) {
                // Normal path: the account was created and a code emailed.
                awaitCode(e.email, password, newAccount = true)
            } catch (t: Throwable) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = t.message ?: GENERIC_ERROR)
            }
        }
    }

    /** Forgot password, step 1: emails a reset code to [email], then waits for it. */
    fun requestPasswordReset(email: String) {
        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = MISSING_FIELDS)
            return
        }
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                ServiceLocator.authRepository.sendPasswordReset(email)
                awaitCode(email.trim().lowercase(), password = "", newAccount = false)
            } catch (t: Throwable) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = t.message ?: GENERIC_ERROR)
            }
        }
    }

    /** Forgot password, step 2: the emailed code + a new password. Signs in on success. */
    fun resetPassword(code: String, newPassword: String) {
        val email = _uiState.value.codeSentTo ?: return
        val trimmed = code.trim()
        if (!CODE_PATTERN.matches(trimmed)) {
            _uiState.value = _uiState.value.copy(errorMessage = BAD_CODE)
            return
        }
        if (newPassword.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = MISSING_FIELDS)
            return
        }
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, codeResent = false)
        viewModelScope.launch {
            try {
                val result = ServiceLocator.authRepository.resetPassword(email, trimmed, newPassword)
                registerFcmTokenBestEffort(result.user.uid)
                _uiState.value = _uiState.value.copy(isLoading = false, completed = true)
            } catch (t: Throwable) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = t.message ?: GENERIC_ERROR)
            }
        }
    }

    /** Confirms the emailed code; a new account then continues to step 2 (personal and farm information). */
    fun verifyCode(code: String) {
        val email = _uiState.value.codeSentTo ?: return
        val trimmed = code.trim()
        if (!CODE_PATTERN.matches(trimmed)) {
            _uiState.value = _uiState.value.copy(errorMessage = BAD_CODE)
            return
        }
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, codeResent = false)
        viewModelScope.launch {
            try {
                val isNew = pendingNewAccount
                val result = ServiceLocator.authRepository.verifyEmailCode(email, trimmed, isNewUser = isNew)
                if (isNew) {
                    finishRegistration()
                } else {
                    registerFcmTokenBestEffort(result.user.uid)
                    _uiState.value = _uiState.value.copy(isLoading = false, completed = true)
                }
                pendingPassword = ""
            } catch (t: Throwable) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = t.message ?: GENERIC_ERROR)
            }
        }
    }

    /**
     * Sends a new code: signing in again with the same password re-sends one for an unconfirmed
     * email; in [AuthMode.RESET] it asks for a new reset code.
     */
    fun resendCode() {
        if (_uiState.value.codeSentTo == null || _uiState.value.resendSeconds > 0) return
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, codeResent = false)
        if (_uiState.value.mode == AuthMode.RESET) {
            viewModelScope.launch {
                try {
                    ServiceLocator.authRepository.sendPasswordReset(pendingEmail)
                    awaitCode(pendingEmail, password = "", newAccount = false, resent = true)
                } catch (t: Throwable) {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = t.message ?: GENERIC_ERROR)
                }
            }
            return
        }
        viewModelScope.launch {
            try {
                ServiceLocator.authRepository.signInWithEmail(pendingEmail, pendingPassword)
                // Confirmed in the meantime (e.g. on another phone): now signed in.
                if (pendingNewAccount) finishRegistration()
                else _uiState.value = _uiState.value.copy(isLoading = false, completed = true)
            } catch (e: EmailVerificationRequiredException) {
                awaitCode(e.email, pendingPassword, pendingNewAccount, resent = true)
            } catch (t: Throwable) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = t.message ?: GENERIC_ERROR)
            }
        }
    }

    /** Back to the form ("Use a different email"). An unconfirmed account can't sign in until confirmed. */
    fun cancelCode() {
        cooldownJob?.cancel()
        pendingPassword = ""
        pendingNewAccount = false
        _uiState.value = _uiState.value.copy(
            codeSentTo = null, resendSeconds = 0, codeResent = false, errorMessage = null, isLoading = false
        )
    }

    private fun awaitCode(email: String, password: String, newAccount: Boolean, resent: Boolean = false) {
        pendingEmail = email
        pendingPassword = password
        pendingNewAccount = newAccount
        _uiState.value = _uiState.value.copy(
            isLoading = false, errorMessage = null, codeSentTo = email, codeResent = resent,
            resendSeconds = RESEND_SECONDS
        )
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            for (left in RESEND_SECONDS - 1 downTo 0) {
                delay(1_000)
                _uiState.value = _uiState.value.copy(resendSeconds = left)
            }
        }
    }

    /**
     * Auth only establishes identity. The profile (with role fixed to "farmer" server-side) is written by
     * step 2 of the Verified Farmer flow (verification:saveDetails), which the Fragment opens next.
     */
    private suspend fun finishRegistration() {
        val uid = ServiceLocator.authRepository.getCurrentUser()?.uid ?: error(GENERIC_ERROR)
        pendingNewAccount = false
        registerFcmTokenBestEffort(uid)
        _uiState.value = _uiState.value.copy(isLoading = false, completed = true, newAccount = true)
    }

    /**
     * Best-effort — a failure here must never fail the sign-in/registration itself. Covers the
     * "already has a stable token, just signed in" case; [com.cornguard.app.notifications.CornGuardMessagingService.onNewToken]
     * covers the "token rotated while already signed in" case.
     */
    private suspend fun registerFcmTokenBestEffort(uid: String) {
        runCatchingCancellable {
            val token = FirebaseMessaging.getInstance().token.await()
            ServiceLocator.gisRepository.registerDeviceToken(uid, ServiceLocator.deviceId, token)
        }
    }

    companion object {
        const val MISSING_FIELDS = "__missing_fields__" // Fragment maps this to the localized string
        const val BAD_CODE = "__bad_code__" // Fragment maps this to the localized string
        const val PASSWORD_MISMATCH = "__password_mismatch__" // Fragment maps this to the localized string
        private const val GENERIC_ERROR = "Something went wrong. Please try again."
        private const val RESEND_SECONDS = 60
        private val CODE_PATTERN = Regex("^\\d{6}$")
    }
}
