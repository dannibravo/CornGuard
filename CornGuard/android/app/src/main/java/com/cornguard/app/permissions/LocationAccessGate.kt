package com.cornguard.app.permissions

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.cornguard.app.R
import com.cornguard.app.di.ServiceLocator
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Gets a screen ready to walk a farm boundary: *precise* location allowed and location (GPS) on.
 * Farmers didn't know the app needed this until the system prompt appeared mid-walk, so every
 * step explains itself first:
 *
 * 1. Not allowed yet → a short dialog says why, then the system prompt.
 * 2. Denied, or only "Approximate" chosen → says Precise is needed and offers to ask again.
 * 3. Denied with "Don't ask again" (the system prompt no longer shows) → offers the app's Settings page.
 * 4. Allowed but location is off → offers the phone's Location settings.
 *
 * Create it as a Fragment property (it registers an Activity Result launcher, which must happen
 * before the Fragment starts). [request] runs `onReady` only once everything is in place.
 */
class LocationAccessGate(private val fragment: Fragment) {

    private var onReady: (() -> Unit)? = null

    /** The gate's dialog on screen now, if any; see [show]. */
    private var dialog: AlertDialog? = null

    private val launcher = fragment.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        val ready = onReady ?: return@registerForActivityResult
        when {
            hasPreciseLocation() -> request(ready)
            // The system no longer shows its prompt: only Settings can change it now.
            !fragment.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> showSettingsDialog()
            else -> showDeniedDialog(ready)
        }
    }

    fun hasPreciseLocation() = ServiceLocator.permissionManager.isGranted(AppPermission.LOCATION)

    fun request(onReady: () -> Unit) {
        this.onReady = onReady
        if (!fragment.isAdded) return
        when {
            !hasPreciseLocation() -> showRationale()
            !ServiceLocator.locationHelper.isLocationEnabled() -> showLocationOffDialog()
            else -> {
                this.onReady = null
                onReady()
            }
        }
    }

    /** The screen still exists. Once it is gone its launcher is unregistered, and launching that crashes the app. */
    private fun screenAlive() = fragment.isAdded && fragment.lifecycle.currentState.isAtLeast(Lifecycle.State.CREATED)

    private fun askSystem() {
        if (!screenAlive()) return
        launcher.launch(AppPermission.LOCATION.manifestPermissions.toTypedArray())
    }

    private fun showRationale() = show(
        MaterialAlertDialogBuilder(fragment.requireContext())
            .setTitle(R.string.location_gate_title)
            .setMessage(R.string.location_gate_message)
            .setPositiveButton(R.string.location_gate_continue) { _, _ -> askSystem() }
            .setNegativeButton(R.string.location_gate_not_now, null)
    )

    private fun showDeniedDialog(ready: () -> Unit) = show(
        MaterialAlertDialogBuilder(fragment.requireContext())
            .setTitle(R.string.location_gate_denied_title)
            .setMessage(R.string.location_gate_denied_message)
            .setPositiveButton(R.string.location_gate_try_again) { _, _ -> onReady = ready; askSystem() }
            .setNegativeButton(R.string.location_gate_not_now, null)
    )

    private fun showSettingsDialog() = show(
        MaterialAlertDialogBuilder(fragment.requireContext())
            .setTitle(R.string.location_gate_denied_title)
            .setMessage(R.string.location_gate_settings_message)
            .setPositiveButton(R.string.location_gate_open_settings) { _, _ ->
                if (!screenAlive()) return@setPositiveButton
                val context = fragment.requireContext()
                fragment.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                )
            }
            .setNegativeButton(R.string.location_gate_not_now, null)
    )

    private fun showLocationOffDialog() = show(
        MaterialAlertDialogBuilder(fragment.requireContext())
            .setTitle(R.string.location_gate_off_title)
            .setMessage(R.string.location_gate_off_message)
            .setPositiveButton(R.string.location_gate_turn_on) { _, _ ->
                if (!screenAlive()) return@setPositiveButton
                fragment.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            }
            .setNegativeButton(R.string.location_gate_not_now, null)
    )

    /**
     * Shows a dialog that lives only as long as the screen's view. A dialog belongs to the activity's window, so
     * without this it stays up after the screen navigates away or closes itself, and its buttons then act for a
     * screen that no longer exists (that crashed the app after "Save farm" on "Enter farm corners").
     */
    private fun show(builder: MaterialAlertDialogBuilder) {
        val viewOwner = fragment.viewLifecycleOwnerLiveData.value ?: return
        if (viewOwner.lifecycle.currentState == Lifecycle.State.DESTROYED) return
        dialog?.dismiss()
        val shown = builder.show()
        dialog = shown
        val closeWithScreen = object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) = shown.dismiss()
        }
        viewOwner.lifecycle.addObserver(closeWithScreen)
        shown.setOnDismissListener {
            viewOwner.lifecycle.removeObserver(closeWithScreen)
            if (dialog === shown) dialog = null
        }
    }
}
