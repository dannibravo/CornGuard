package com.cornguard.app.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import java.util.Locale
import com.cornguard.app.R
import com.cornguard.app.data.model.Farm
import com.cornguard.app.databinding.ItemFarmBinding

/**
 * My Farms rows: name, barangay, area, upload status, and a remove button ([onRemove]).
 *
 * Not a RecyclerView: the list sits inside the Profile's own ScrollView and holds at most a handful of
 * farms (FarmBoundaryFragment.MAX_FARMS), and a RecyclerView inside that ScrollView stopped showing
 * rows past the second one. ProfileFragment adds one row per farm with [createRow] and [bind].
 */
class FarmAdapter(
    private val onRemove: (Farm) -> Unit,
    /** The row itself was tapped (not the Remove button): show this farm on the Map. */
    private val onOpen: (Farm) -> Unit,
) {

    fun createRow(parent: ViewGroup): ViewHolder {
        val binding = ItemFarmBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    fun bind(holder: ViewHolder, farm: Farm) {
        holder.binding.farmName.text = farm.farmNameOrLabel
        val context = holder.binding.root.context
        holder.binding.farmLocation.text = listOfNotNull(
            if (farm.hasBarangay) "${farm.barangay}, ${farm.municipality}" else context.getString(R.string.farm_outside_coverage),
            farm.areaSqM?.let { context.getString(R.string.farm_area_hectares, String.format(Locale.US, "%.2f", it / 10_000)) },
            // Stage 4: a farm under overlap review, or one an admin did not accept (with the admin's reason).
            when {
                farm.isPendingReview -> context.getString(R.string.farm_pending_review)
                farm.isRejected -> context.getString(R.string.farm_not_accepted_reason, farm.reviewNote.orEmpty())
                else -> null
            },
            when {
                !farm.hasBoundary -> context.getString(R.string.farm_no_boundary)
                !farm.isUploaded && farm.syncError != null -> context.getString(R.string.farm_upload_failed, farm.syncError)
                !farm.isUploaded -> context.getString(R.string.farm_waiting_upload)
                else -> null
            }
        ).joinToString(" · ")
        holder.binding.farmRemove.setOnClickListener { onRemove(farm) }
        holder.itemView.setOnClickListener { onOpen(farm) }
    }

    class ViewHolder(val binding: ItemFarmBinding) {
        val itemView get() = binding.root
    }
}
