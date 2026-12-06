package com.cornguard.app.ui.profile

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat
import com.cornguard.app.R
import com.cornguard.app.data.model.FarmLimit
import com.cornguard.app.databinding.FragmentFarmCoordinatesBinding
import com.cornguard.app.di.ServiceLocator
import com.cornguard.app.location.Area
import com.cornguard.app.location.FarmGeometry
import com.cornguard.app.location.GeoPoint
import com.cornguard.app.location.ManualBoundary
import com.cornguard.app.location.SelectedCorners
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Option 1 for My Farms: type the farm's corners as latitude and longitude instead of walking them.
 * Corners can be added, edited and removed. Review checks them (at least 3, valid numbers, no repeated
 * corner, no crossing edges, a farm-sized area), shows the area, perimeter and barangay with a map
 * preview, and then saves the farm through the same FarmRepository.recordFarm call as the GPS walk, so
 * it is stored offline and synced the same way.
 */
class FarmCoordinatesFragment : Fragment() {

    private var _binding: FragmentFarmCoordinatesBinding? = null
    private val binding get() = _binding!!

    private val forNewAccount: Boolean get() = arguments?.getBoolean(ARG_FOR_NEW_ACCOUNT) == true

    private class Row(val view: View, val lat: EditText, val lng: EditText, val remove: ImageButton, val label: TextView)

    private val rows = mutableListOf<Row>()
    private var reviewedPoints: List<GeoPoint>? = null
    /** Barangay of the reviewed corners; null with [reviewedResolved] = outside supported coverage. */
    private var reviewedArea: Area? = null
    private var reviewedResolved = false
    private var pageReady = false
    private var pendingTrack: String? = null
    private var saving = false

    private val confirmLeaveOnBack = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = confirmLeave()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFarmCoordinatesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!forNewAccount && ServiceLocator.authRepository.getCurrentUser() == null) {
            findNavController().popBackStack()
            return
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, confirmLeaveOnBack)
        binding.coordsBack.setOnClickListener { if (confirmLeaveOnBack.isEnabled) confirmLeave() else findNavController().popBackStack() }
        binding.coordsAddCorner.setOnClickListener { addRow(null, null) }
        binding.coordsReview.setOnClickListener { review() }
        binding.coordsSave.setOnClickListener { save() }
        binding.coordsName.addTextChangedListener(SimpleWatcher { updateSaveEnabled() })
        // Corners handed over from Select on Map: one row per corner, in tap order, with the exact values.
        // Otherwise the usual three empty rows.
        val handedOver = SelectedCorners.fromFlatArray(arguments?.getDoubleArray(ARG_CORNERS))
        if (handedOver.isNotEmpty()) {
            handedOver.forEach { addRow(it.lat.toString(), it.lng.toString()) }
        } else {
            repeat(ManualBoundary.MIN_POINTS) { addRow(null, null) }
        }
        setUpWebView()
        updateRemoveButtons()
    }

    private fun addRow(lat: String?, lng: String?) {
        if (rows.size >= ManualBoundary.MAX_POINTS) {
            showError(getString(R.string.coords_too_many, ManualBoundary.MAX_POINTS))
            return
        }
        val view = layoutInflater.inflate(R.layout.item_coordinate_point, binding.coordsRows, false)
        val row = Row(
            view,
            view.findViewById(R.id.coordLat),
            view.findViewById(R.id.coordLng),
            view.findViewById(R.id.coordRemove),
            view.findViewById(R.id.coordLabel),
        )
        lat?.let { row.lat.setText(it) }
        lng?.let { row.lng.setText(it) }
        row.remove.setOnClickListener { removeRow(row) }
        binding.coordsRows.addView(view)
        rows += row
        invalidateReview()
        renumber()
        updateRemoveButtons()
    }

    private fun removeRow(row: Row) {
        if (rows.size <= ManualBoundary.MIN_POINTS) return
        binding.coordsRows.removeView(row.view)
        rows.remove(row)
        invalidateReview()
        renumber()
        updateRemoveButtons()
    }

    private fun renumber() {
        rows.forEachIndexed { i, row -> row.label.text = getString(R.string.coords_corner_label, i + 1) }
    }

    private fun updateRemoveButtons() {
        val canRemove = rows.size > ManualBoundary.MIN_POINTS
        rows.forEach { it.remove.isEnabled = canRemove }
    }

    /** Any change to the corners or the name clears the last review, so the farm is only saved after a fresh check. */
    private fun invalidateReview() {
        if (_binding == null) return
        reviewedPoints = null
        reviewedResolved = false
        reviewedArea = null
        binding.coordsSummary.visibility = View.GONE
        binding.coordsSaveGroup.visibility = View.GONE
        binding.coordsWebView.visibility = View.GONE
        updateSaveEnabled()
    }

    private fun parsedCorners(): List<GeoPoint?> = rows.map { row ->
        val lat = ManualBoundary.parseCoordinate(row.lat.text.toString(), isLatitude = true)
        val lng = ManualBoundary.parseCoordinate(row.lng.text.toString(), isLatitude = false)
        if (lat == null || lng == null) null else GeoPoint(lat, lng)
    }

    private fun review() {
        hideError()
        val corners = parsedCorners()
        val problem = ManualBoundary.problem(corners)
        if (problem != null) {
            showError(messageFor(problem, corners))
            invalidateReview()
            return
        }
        val points = corners.map { it!! }
        reviewedPoints = points
        binding.coordsSummary.visibility = View.VISIBLE
        binding.coordsSummary.text = getString(
            R.string.coords_summary_pending,
            FarmGeometry.areaSqM(points) / 10_000,
            FarmGeometry.perimeterM(points).toInt(),
        )
        binding.coordsWebView.visibility = View.VISIBLE
        drawPreview(points)
        // The page was loaded while this view was hidden, so its map was sized then. Re-measure and
        // reload the street tiles now that the preview is on screen (otherwise they stay blank).
        binding.coordsWebView.post {
            if (pageReady) _binding?.coordsWebView?.evaluateJavascript("window.refreshMap && window.refreshMap()", null)
        }
        val middle = FarmGeometry.centroid(points)
        lifecycleScope.launch {
            // The bundled Bukidnon barangays first (offline), then the online place lookup (the farmer can't edit it here).
            val inBukidnon = withContext(Dispatchers.Default) {
                ServiceLocator.barangayResolver.resolve(middle.lat, middle.lng)
            }
            val found = inBukidnon?.let { Area(it.name, it.municipality, it.province) }
                ?: ServiceLocator.placeLookup.reverse(middle.lat, middle.lng)?.let { place ->
                    withContext(Dispatchers.Default) { ServiceLocator.phPlaces.match(place)?.area } ?: place
                }
            if (_binding == null || reviewedPoints !== points) return@launch
            // A farm needs its barangay, municipality and province: without them it cannot be saved.
            val area = found?.takeIf { it.isComplete }
            reviewedArea = area
            reviewedResolved = true
            binding.coordsSummary.text = if (area == null) {
                getString(R.string.farm_boundary_area_not_found)
            } else {
                getString(
                    R.string.coords_summary,
                    FarmGeometry.areaSqM(points) / 10_000,
                    FarmGeometry.perimeterM(points).toInt(),
                    area.barangay,
                    area.municipality,
                )
            }
            binding.coordsSaveGroup.visibility = View.VISIBLE
            updateSaveEnabled()
        }
    }

    private fun messageFor(problem: ManualBoundary.Problem, corners: List<GeoPoint?>): String = when (problem) {
        ManualBoundary.Problem.TOO_FEW_POINTS -> getString(R.string.coords_too_few)
        ManualBoundary.Problem.INVALID_COORDINATE -> {
            val index = corners.indexOfFirst { it == null } + 1
            getString(R.string.coords_invalid, index)
        }
        ManualBoundary.Problem.REPEATED_CORNER -> getString(R.string.coords_repeated)
        ManualBoundary.Problem.SELF_INTERSECTING -> getString(R.string.coords_self_crossing)
        ManualBoundary.Problem.TOO_SMALL -> getString(R.string.farm_boundary_too_small)
        ManualBoundary.Problem.TOO_LARGE -> getString(R.string.farm_boundary_too_large)
    }

    private fun updateSaveEnabled() {
        val b = _binding ?: return
        b.coordsSave.isEnabled = !saving && reviewedPoints != null && reviewedResolved &&
            b.coordsName.text.toString().isNotBlank()
    }

    private fun save() {
        val points = reviewedPoints ?: return
        val area = reviewedArea ?: return
        if (!reviewedResolved) return
        val name = binding.coordsName.text.toString().trim()
        if (name.isEmpty()) return
        val owner = if (forNewAccount) null else ServiceLocator.authRepository.getCurrentUser()?.uid
        if (!forNewAccount && owner == null) return
        saving = true
        updateSaveEnabled()
        lifecycleScope.launch {
            // Same limit as the walk screen and the backend (convex/lib/farmLimit.ts).
            val count = ServiceLocator.farmRepository.getFarms(owner).size
            if (!forNewAccount && FarmLimit.isFull(count)) {
                showError(getString(R.string.profile_farms_limit, FarmLimit.MAX))
                saving = false
                updateSaveEnabled()
                return@launch
            }
            // Stage 4: early warning about overlapping farms (the server decides at save time).
            if (!FarmOverlapCheck.confirm(requireContext(), points)) {
                saving = false
                updateSaveEnabled()
                return@launch
            }
            val result = runCatching { ServiceLocator.farmRepository.recordFarm(owner, name, area, points) }
            if (_binding == null) return@launch
            saving = false
            if (result.isSuccess) {
                // The walk screen opened us; it hands the result back to its own caller.
                findNavController().previousBackStackEntry?.savedStateHandle
                    ?.set(FarmBoundaryFragment.RESULT_FARM_RECORDED, true)
                findNavController().popBackStack()
            } else {
                showError(getString(R.string.farm_boundary_save_failed))
                updateSaveEnabled()
            }
        }
    }

    private fun confirmLeave() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.farm_boundary_leave_title)
            .setMessage(R.string.coords_leave_message)
            .setNegativeButton(R.string.farm_boundary_keep_walking, null)
            .setPositiveButton(R.string.farm_boundary_discard) { _, _ -> findNavController().popBackStack() }
            .show()
    }

    private fun showError(message: String) {
        val b = _binding ?: return
        b.coordsError.text = message
        b.coordsError.visibility = View.VISIBLE
    }

    private fun hideError() {
        _binding?.coordsError?.visibility = View.GONE
    }

    // ---- map preview (same page as the walk screen)

    @SuppressLint("SetJavaScriptEnabled")
    private fun setUpWebView() {
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(requireContext()))
            .build()
        binding.coordsWebView.apply {
            settings.javaScriptEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            webViewClient = object : WebViewClientCompat() {
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                    assetLoader.shouldInterceptRequest(request.url)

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

    private fun drawPreview(points: List<GeoPoint>) {
        val json = points.joinToString(",", "[", "]") { "[${it.lat},${it.lng}]" }
        val script = "window.setTrack($json, true)"
        if (pageReady) _binding?.coordsWebView?.evaluateJavascript(script, null) else pendingTrack = script
    }

    private inner class Bridge {
        @JavascriptInterface
        fun onReady() {
            _binding?.coordsWebView?.post {
                pageReady = true
                pendingTrack?.let { _binding?.coordsWebView?.evaluateJavascript(it, null) }
                pendingTrack = null
            }
        }
    }

    override fun onDestroyView() {
        _binding?.coordsWebView?.apply {
            removeJavascriptInterface(BRIDGE_NAME)
            destroy()
        }
        super.onDestroyView()
        _binding = null
        pageReady = false
        rows.clear()
    }

    private class SimpleWatcher(private val onChange: () -> Unit) : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
        override fun afterTextChanged(s: android.text.Editable?) = onChange()
    }

    companion object {
        private const val ARG_FOR_NEW_ACCOUNT = "forNewAccount"
        private const val ARG_CORNERS = "corners"
        // Must match the name farm-boundary.html calls (window.CornGuardFarmBoundary.onReady). With another name the page
        // never reports ready, so the preview's outline was never drawn.
        private const val BRIDGE_NAME = "CornGuardFarmBoundary"
        private const val PAGE_URL = "https://appassets.androidplatform.net/assets/map/farm-boundary.html"

        /** [corners]: optional flat [lat, lng, …] from Select on Map, in tap order. */
        fun argsFor(forNewAccount: Boolean, corners: DoubleArray? = null): Bundle = Bundle().apply {
            putBoolean(ARG_FOR_NEW_ACCOUNT, forNewAccount)
            if (corners != null) putDoubleArray(ARG_CORNERS, corners)
        }
    }
}
