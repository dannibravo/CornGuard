package com.cornguard.app.ui.profile

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat
import com.cornguard.app.R
import com.cornguard.app.databinding.FragmentFarmSelectMapBinding
import com.cornguard.app.di.ServiceLocator
import com.cornguard.app.location.FarmGeometry
import com.cornguard.app.location.GeoPoint
import com.cornguard.app.location.ManualBoundary
import com.cornguard.app.location.SelectedCorners
import com.cornguard.app.location.StartLocation
import com.cornguard.app.permissions.AppPermission
import com.cornguard.app.ui.common.runCatchingCancellable
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.util.Locale

/**
 * Option 3 for My Farms: the farmer taps the map to mark each corner of the farm (Select on Map).
 * The corners are handed to the Enter Coordinates screen in the exact order they were tapped, where the
 * existing Check Boundary, area, barangay, naming and save run unchanged. The barangay outlines are bundled,
 * so marking works offline; only the street map needs internet.
 */
class FarmSelectMapFragment : Fragment() {

    private var _binding: FragmentFarmSelectMapBinding? = null
    private val binding get() = _binding!!
    private val forNewAccount: Boolean get() = arguments?.getBoolean(ARG_FOR_NEW_ACCOUNT) == true

    private val corners = SelectedCorners()
    private var pageReady = false

    private val confirmLeaveOnBack = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = confirmLeave()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFarmSelectMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, confirmLeaveOnBack)
        binding.selectMapBack.setOnClickListener { if (corners.size > 0) confirmLeave() else findNavController().popBackStack() }
        binding.selectMapUndo.setOnClickListener {
            corners.undo()
            pushCorners()
        }
        binding.selectMapRemove.setOnClickListener {
            corners.removeSelected()
            pushCorners()
        }
        binding.selectMapDone.setOnClickListener { finishMarking() }
        setUpWebView()
        updateControls()
        // Ask for precise location once when the picker opens; the start is looked up after the answer.
        if (ServiceLocator.permissionManager.isGranted(AppPermission.LOCATION)) {
            resolveStart()
        } else {
            locationPermissionLauncher.launch(AppPermission.LOCATION.manifestPermissions.toTypedArray())
        }
    }

    /** Asked once when the picker opens. Either answer continues the start lookup (granted: at the location). */
    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resolveStart() }

    /** Where the map starts: the farmer's location, else their barangay, else one of their farms. */
    private data class StartInput(
        val location: GeoPoint?,
        val barangay: String?,
        val municipality: String?,
        val farmLat: Double?,
        val farmLng: Double?,
    )

    private var startInput: StartInput? = null
    private var startApplied = false

    /**
     * Looks up the start in the background. The location is used when permission is granted and a usable fix
     * arrives. The location helper itself waits up to 8 s for a live fix when nothing recent is cached, so the
     * lookup waits longer than that (the old 3 s cut-off gave up before any fix, and the province view stayed).
     * The location and the profile are looked up at the same time.
     */
    private fun resolveStart() {
        viewLifecycleOwner.lifecycleScope.launch {
            val uid = ServiceLocator.authRepository.getCurrentUser()?.uid
            val locationJob = async {
                if (ServiceLocator.permissionManager.isGranted(AppPermission.LOCATION)) {
                    withTimeoutOrNull(START_LOCATION_TIMEOUT_MS) {
                        runCatchingCancellable { ServiceLocator.locationHelper.getLastKnownLocation() }.getOrNull()
                    }?.let { StartLocation.usable(it.latitude, it.longitude, if (it.hasAccuracy()) it.accuracy else null) }
                } else {
                    null
                }
            }
            // The profile comes from the server: capped, so a slow or offline answer can't stop the map from starting.
            val profileJob = async {
                uid?.let {
                    withTimeoutOrNull(START_PROFILE_TIMEOUT_MS) {
                        runCatchingCancellable { ServiceLocator.userFarmRepository.getUserProfile(it) }.getOrNull()
                    }
                }
            }
            val location = locationJob.await()
            val profile = profileJob.await()
            val farm = uid?.let { runCatchingCancellable { ServiceLocator.farmRepository.getFarms(it) }.getOrNull() }
                ?.firstOrNull { it.latitude != null && it.longitude != null }
            startInput = StartInput(
                location = location,
                barangay = profile?.barangay?.takeIf { it.isNotBlank() },
                municipality = profile?.municipality?.takeIf { it.isNotBlank() },
                farmLat = farm?.latitude,
                farmLng = farm?.longitude,
            )
            applyStart()
        }
    }

    /** Sets the picker's starting view once, when both the page and the start are ready. Only the view moves. */
    private fun applyStart() {
        val input = startInput ?: return
        if (!pageReady || startApplied || _binding == null) return
        startApplied = true
        val loc = input.location
        val args = listOf(
            loc?.lat?.toString() ?: "null",
            loc?.lng?.toString() ?: "null",
            input.barangay?.let { JSONObject.quote(it) } ?: "null",
            input.municipality?.let { JSONObject.quote(it) } ?: "null",
            input.farmLat?.toString() ?: "null",
            input.farmLng?.toString() ?: "null",
        ).joinToString(", ")
        // Without a usable location the picker starts at the barangay (or farm, or province): say why, and how to fix it.
        binding.selectMapLocationNote.visibility = if (loc == null) View.VISIBLE else View.GONE
        // Show the picker first, so it is laid out at its real size before the starting view is set.
        binding.selectMapWebView.visibility = View.VISIBLE
        val script = "window.setStart($args)"
        binding.selectMapWebView.evaluateJavascript(script, null)
        // The picker's view is reset to the province shortly after it is first shown; apply the start once more.
        binding.selectMapWebView.postDelayed({ _binding?.selectMapWebView?.evaluateJavascript(script, null) }, START_REAPPLY_DELAY_MS)
    }

    /** A tap on the map adds a corner. A repeat of the last tap (double tap) is ignored by [SelectedCorners]. */
    private fun handleTap(lat: Double, lng: Double) {
        if (corners.size >= ManualBoundary.MAX_POINTS) {
            showMessage(getString(R.string.coords_too_many, ManualBoundary.MAX_POINTS))
            return
        }
        corners.add(GeoPoint(lat, lng))
        pushCorners()
    }

    /** Hands the corners to Enter Coordinates (exact values, tap order) and removes this picker from the back stack. */
    private fun finishMarking() {
        if (!corners.canFinish()) return
        val args = FarmCoordinatesFragment.argsFor(forNewAccount, corners.toFlatArray())
        findNavController().navigate(
            R.id.farmCoordinatesFragment,
            args,
            navOptions { popUpTo(R.id.farmSelectMapFragment) { inclusive = true } },
        )
    }

    private fun confirmLeave() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.select_map_discard_title)
            .setMessage(R.string.select_map_discard_message)
            .setNegativeButton(R.string.select_map_keep_marking, null)
            .setPositiveButton(R.string.farm_boundary_discard) { _, _ -> findNavController().popBackStack() }
            .show()
    }

    /** Sends the corners and the picked corner to the page, then refreshes the controls. */
    private fun pushCorners() {
        if (_binding == null) return
        if (pageReady) {
            val points = corners.all().joinToString(",", "[", "]") { "[${it.lat},${it.lng}]" }
            val selected = corners.selected?.toString() ?: "null"
            binding.selectMapWebView.evaluateJavascript("window.setCorners($points, $selected)", null)
        }
        updateControls()
    }

    private fun updateControls() {
        val b = _binding ?: return
        val count = corners.size
        b.selectMapCount.text = getString(R.string.select_map_count, count, ManualBoundary.MAX_POINTS)
        b.selectMapArea.text = areaText(count)
        b.selectMapUndo.isEnabled = count > 0
        b.selectMapRemove.isEnabled = corners.selected != null
        b.selectMapDone.isEnabled = corners.canFinish()
        confirmLeaveOnBack.isEnabled = count > 0
        val picked = corners.selected
        val problem = if (count >= ManualBoundary.MIN_POINTS) corners.problem() else null
        when {
            picked != null -> showMessage(getString(R.string.select_map_selected, picked + 1))
            problem != null -> showMessage(messageFor(problem))
            else -> hideMessage()
        }
    }

    /**
     * The farm size of the corners as they stand: the same calculation the save uses (FarmGeometry.areaSqM).
     * Hidden for a shape that is not a valid farm (crossing or repeated corners), so no misleading size shows.
     * A shape that is only too small or too large still shows its size, with the message below the map.
     */
    private fun areaText(count: Int): String {
        if (count < ManualBoundary.MIN_POINTS) return getString(R.string.select_map_area_min)
        val problem = corners.problem()
        val showable = problem == null || problem == ManualBoundary.Problem.TOO_SMALL || problem == ManualBoundary.Problem.TOO_LARGE
        if (!showable) return getString(R.string.select_map_area_unavailable)
        val sqm = FarmGeometry.areaSqM(corners.all())
        return getString(
            R.string.select_map_area,
            String.format(Locale.US, "%,.0f", sqm),
            String.format(Locale.US, "%.2f", sqm / 10_000),
        )
    }

    private fun messageFor(problem: ManualBoundary.Problem): String = when (problem) {
        ManualBoundary.Problem.TOO_FEW_POINTS -> getString(R.string.coords_too_few)
        ManualBoundary.Problem.INVALID_COORDINATE -> getString(R.string.coords_invalid, 1)
        ManualBoundary.Problem.REPEATED_CORNER -> getString(R.string.coords_repeated)
        ManualBoundary.Problem.SELF_INTERSECTING -> getString(R.string.coords_self_crossing)
        ManualBoundary.Problem.TOO_SMALL -> getString(R.string.farm_boundary_too_small)
        ManualBoundary.Problem.TOO_LARGE -> getString(R.string.farm_boundary_too_large)
    }

    private fun showMessage(text: String) {
        val b = _binding ?: return
        b.selectMapMessage.text = text
        b.selectMapMessage.visibility = View.VISIBLE
    }

    private fun hideMessage() {
        _binding?.selectMapMessage?.visibility = View.GONE
    }

    // ---- the map page (assets/map/select-farm.html) ----

    @SuppressLint("SetJavaScriptEnabled")
    private fun setUpWebView() {
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(requireContext()))
            .build()
        binding.selectMapWebView.apply {
            // Hidden until the starting view is set (no flash of the whole province); revealed at once after a
            // short wait if the page never reports ready, so the picker can't stay blank.
            visibility = View.INVISIBLE
            postDelayed({ _binding?.selectMapWebView?.visibility = View.VISIBLE }, START_REVEAL_FALLBACK_MS)
            settings.javaScriptEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            webViewClient = object : WebViewClientCompat() {
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                    assetLoader.shouldInterceptRequest(request.url)

                // A tap on a web link (the OpenStreetMap attribution) must not replace the picker's page, or the
                // marked corners are lost. The picker's own page stays here; other web links open in the browser.
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    if (uri.host == APP_ASSETS_HOST) return false
                    if (uri.scheme == "http" || uri.scheme == "https") {
                        runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    }
                    return true
                }

                override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                    pageReady = false
                    view.visibility = View.GONE
                    return true
                }
            }
            addJavascriptInterface(Bridge(), BRIDGE_NAME)
            loadUrl(PAGE_URL)
        }
    }

    /** Calls from the page arrive on a background thread; each is handed to the WebView's thread. */
    private inner class Bridge {
        @JavascriptInterface
        fun onReady() {
            _binding?.selectMapWebView?.post {
                pageReady = true
                pushCorners()
                applyStart()
            }
        }

        @JavascriptInterface
        fun onTap(lat: Double, lng: Double) {
            _binding?.selectMapWebView?.post { handleTap(lat, lng) }
        }

        @JavascriptInterface
        fun onSelect(index: Int) {
            _binding?.selectMapWebView?.post {
                corners.select(index)
                pushCorners()
            }
        }

        @JavascriptInterface
        fun onTilesUnavailable() {
            _binding?.selectMapWebView?.post {
                _binding?.selectMapOffline?.visibility = View.VISIBLE
            }
        }
    }

    override fun onDestroyView() {
        _binding?.selectMapWebView?.apply {
            removeJavascriptInterface(BRIDGE_NAME)
            destroy()
        }
        pageReady = false
        startApplied = false
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_FOR_NEW_ACCOUNT = "forNewAccount"
        /** Above the location helper's own 8 s wait for a live fix, so a fix that is still coming is used. */
        private const val START_LOCATION_TIMEOUT_MS = 10_000L
        private const val START_PROFILE_TIMEOUT_MS = 4_000L
        private const val START_REAPPLY_DELAY_MS = 1_500L
        /** Reveals the map even if the start never got set; after both lookups above have had their time. */
        private const val START_REVEAL_FALLBACK_MS = 12_000L
        private const val BRIDGE_NAME = "CornGuardSelect"
        private const val APP_ASSETS_HOST = "appassets.androidplatform.net"
        private const val PAGE_URL = "https://appassets.androidplatform.net/assets/map/select-farm.html"

        fun argsFor(forNewAccount: Boolean) = bundleOf(ARG_FOR_NEW_ACCOUNT to forNewAccount)
    }
}
