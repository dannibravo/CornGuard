package com.cornguard.app.ui.verification

import android.os.Bundle
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.cornguard.app.MainActivity
import com.cornguard.app.R
import com.cornguard.app.data.model.FarmerStatus
import com.cornguard.app.data.model.FixItem
import com.cornguard.app.data.model.VerificationState
import com.cornguard.app.databinding.FragmentVerificationStatusBinding
import com.cornguard.app.databinding.ItemVerifyRowBinding
import com.cornguard.app.di.ServiceLocator
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * Account verification: where the farmer sees their Verified Farmer status (live from verification:mine).
 *  - Not verified yet: what verification is for, and Start.
 *  - Pending verification (step 4): progress, and what works while they wait.
 *  - Not approved yet (step 6): the admin's message, what to fix, Fix and send again.
 *  - Verified Farmer (step 7): what it unlocks.
 * Opened from Profile & Settings, after sending the application, and from the decision's notification.
 */
class VerificationStatusFragment : Fragment() {

    private var _binding: FragmentVerificationStatusBinding? = null
    private val binding get() = _binding!!
    private var current: VerificationState? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVerificationStatusBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.statusHeader.headerTitle.setText(R.string.status_title)
        binding.statusHeader.headerBackButton.setOnClickListener { goBack() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ServiceLocator.verificationRepository.observeMine().collect { state ->
                    if (_binding == null) return@collect
                    binding.statusLoading.visibleIf(false)
                    binding.statusOffline.visibleIf(state == null)
                    binding.statusContent.visibleIf(state != null)
                    if (state != null) render(state)
                }
            }
        }
    }

    private fun render(s: VerificationState) {
        current = s
        binding.firstList.removeAllViews()
        binding.secondList.removeAllViews()
        binding.rejectBox.visibleIf(false)
        binding.statusNote.visibleIf(false)
        binding.statusSecondaryButton.visibleIf(false)
        when (s.status) {
            FarmerStatus.UNVERIFIED -> renderUnverified(s)
            FarmerStatus.PENDING -> renderPending(s)
            FarmerStatus.REJECTED -> renderRejected(s)
            FarmerStatus.VERIFIED -> renderVerified(s)
        }
    }

    private fun chip(text: Int, @ColorRes background: Int, @ColorRes foreground: Int, @DrawableRes icon: Int) {
        val ctx = requireContext()
        binding.statusChip.setText(text)
        binding.statusChip.backgroundTintList = ContextCompat.getColorStateList(ctx, background)
        binding.statusChip.setTextColor(ContextCompat.getColor(ctx, foreground))
        val drawable = ContextCompat.getDrawable(ctx, icon)?.mutate()?.apply {
            setTint(ContextCompat.getColor(ctx, foreground))
            val size = (18 * resources.displayMetrics.density).toInt()
            setBounds(0, 0, size, size)
        }
        binding.statusChip.setCompoundDrawablesRelative(drawable, null, null, null)
    }

    private fun renderUnverified(s: VerificationState) {
        chip(R.string.status_unverified, R.color.cg_surface_raised, R.color.cg_text_secondary, R.drawable.ic_info)
        binding.statusIntro.setText(if (s.legacy) R.string.status_unverified_intro_legacy else R.string.status_unverified_intro)
        title(binding.firstListTitle, R.string.verify_how_title)
        addRow(binding.firstList, getString(R.string.status_how_details), icon = R.drawable.ic_person)
        addRow(binding.firstList, getString(R.string.status_how_documents), icon = R.drawable.ic_document)
        addRow(binding.firstList, getString(R.string.status_how_admin), icon = R.drawable.ic_check_circle)
        title(binding.secondListTitle, null)
        binding.statusPrimaryButton.setText(R.string.status_start)
        binding.statusPrimaryButton.setOnClickListener {
            findNavController().navigate(if (s.detailsComplete) R.id.verificationDocumentsFragment else R.id.farmerDetailsFragment)
        }
        if (s.detailsComplete) {
            binding.statusSecondaryButton.visibleIf(true)
            binding.statusSecondaryButton.setText(R.string.status_edit_details)
            binding.statusSecondaryButton.setOnClickListener { findNavController().navigate(R.id.farmerDetailsFragment) }
        }
    }

    private fun renderPending(s: VerificationState) {
        chip(R.string.status_pending, R.color.cg_review, R.color.cg_on_primary, R.drawable.ic_history)
        val name = s.details?.firstName?.takeIf { it.isNotBlank() }
        binding.statusIntro.text = if (name != null) getString(R.string.status_pending_intro_named, name) else getString(R.string.status_pending_intro)
        val app = s.application
        title(binding.firstListTitle, R.string.status_progress_title)
        addRow(binding.firstList, getString(R.string.status_progress_created), sub = date(s.accountCreatedAt), icon = R.drawable.ic_check_circle, tint = R.color.cg_success)
        addRow(binding.firstList, getString(R.string.status_progress_sent), sub = app?.let { dateTime(it.submittedAt) }, icon = R.drawable.ic_check_circle, tint = R.color.cg_success)
        addRow(binding.firstList, getString(R.string.status_progress_checking), sub = getString(R.string.status_progress_now), icon = R.drawable.ic_history, tint = R.color.cg_review, bold = true)
        addRow(binding.firstList, getString(R.string.status_verified), sub = getString(R.string.status_progress_after), icon = R.drawable.ic_verified, tint = R.color.cg_border_strong)

        title(binding.secondListTitle, R.string.status_wait_title)
        addRow(binding.secondList, getString(R.string.status_wait_scan), pill = R.string.status_pill_available, pillTone = Tone.GOOD)
        addRow(binding.secondList, getString(R.string.status_wait_map), pill = R.string.status_pill_available, pillTone = Tone.GOOD)
        addRow(binding.secondList, getString(R.string.status_wait_share), sub = getString(R.string.status_wait_share_sub), pill = R.string.status_pill_held, pillTone = Tone.WARN)
        addRow(binding.secondList, getString(R.string.status_wait_community), pill = R.string.status_pill_after, pillTone = Tone.NEUTRAL)

        binding.statusPrimaryButton.setText(R.string.status_scan_action)
        binding.statusPrimaryButton.setOnClickListener { (activity as? MainActivity)?.selectTab(R.id.scanFragment) }
        binding.statusSecondaryButton.visibleIf(app != null)
        binding.statusSecondaryButton.setText(R.string.status_view_sent)
        binding.statusSecondaryButton.setOnClickListener { showWhatWasSent() }
    }

    private fun renderRejected(s: VerificationState) {
        chip(R.string.status_rejected, R.color.cg_danger_soft, R.color.cg_danger, R.drawable.ic_warning)
        binding.statusIntro.setText(R.string.status_rejected_intro)
        val app = s.application
        binding.rejectBox.visibleIf(true)
        binding.rejectFrom.text = getString(R.string.status_reject_from, app?.decidedAt?.let { date(it) } ?: "")
        binding.rejectMessage.text = listOfNotNull(app?.rejectReasonLabel?.let { "$it." }, app?.rejectMessage).joinToString(" ")

        val fix = app?.fixItems.orEmpty()
        title(binding.firstListTitle, R.string.status_fix_title)
        fixRow(getString(R.string.status_fix_details), FixItem.DETAILS in fix)
        fixRow(getString(R.string.status_fix_id), FixItem.ID in fix)
        fixRow(getString(R.string.status_fix_document), FixItem.DOCUMENT in fix)
        title(binding.secondListTitle, null)
        binding.statusNote.visibleIf(true)
        binding.statusNote.setText(R.string.status_rejected_note)

        binding.statusPrimaryButton.setText(R.string.status_fix_action)
        binding.statusPrimaryButton.setOnClickListener {
            // Details first when the admin flagged them; otherwise straight to the photos.
            findNavController().navigate(
                if (FixItem.DETAILS in fix || !s.detailsComplete) R.id.farmerDetailsFragment else R.id.verificationDocumentsFragment
            )
        }
        binding.statusSecondaryButton.visibleIf(true)
        binding.statusSecondaryButton.setText(R.string.status_home_action)
        binding.statusSecondaryButton.setOnClickListener { goHome() }
    }

    private fun fixRow(label: String, needsFix: Boolean) = addRow(
        binding.firstList, label,
        sub = getString(if (needsFix) R.string.status_fix_needed else R.string.status_fix_ok),
        icon = if (needsFix) R.drawable.ic_warning else R.drawable.ic_check_circle,
        tint = if (needsFix) R.color.cg_danger else R.color.cg_success,
        bold = needsFix,
    )

    private fun renderVerified(s: VerificationState) {
        chip(R.string.status_verified, R.color.cg_primary, R.color.cg_on_primary, R.drawable.ic_verified)
        binding.statusIntro.text = s.verifiedAt?.let { getString(R.string.status_verified_intro_dated, date(it)) }
            ?: getString(R.string.status_verified_intro)
        title(binding.firstListTitle, R.string.status_unlocked_title)
        addRow(binding.firstList, getString(R.string.status_unlocked_counts), icon = R.drawable.ic_check_circle, tint = R.color.cg_success)
        addRow(binding.firstList, getString(R.string.status_unlocked_community), icon = R.drawable.ic_check_circle, tint = R.color.cg_success)
        addRow(binding.firstList, getString(R.string.status_unlocked_badge), icon = R.drawable.ic_check_circle, tint = R.color.cg_success)
        title(binding.secondListTitle, null)
        binding.statusNote.visibleIf(true)
        binding.statusNote.setText(R.string.status_verified_note)
        binding.statusPrimaryButton.setText(R.string.status_home_action)
        binding.statusPrimaryButton.setOnClickListener { goHome() }
    }

    private enum class Tone { GOOD, WARN, NEUTRAL }

    private fun title(view: android.widget.TextView, text: Int?) {
        view.visibleIf(text != null)
        if (text != null) view.setText(text)
    }

    private fun addRow(
        container: LinearLayout,
        title: String,
        sub: String? = null,
        @DrawableRes icon: Int? = null,
        @ColorRes tint: Int = R.color.cg_text_secondary,
        pill: Int? = null,
        pillTone: Tone = Tone.NEUTRAL,
        bold: Boolean = false,
    ) {
        val ctx = requireContext()
        val row = ItemVerifyRowBinding.inflate(layoutInflater, container, false)
        row.rowTitle.text = title
        if (bold) row.rowTitle.setTypeface(row.rowTitle.typeface, android.graphics.Typeface.BOLD)
        row.rowSub.visibleIf(sub != null)
        row.rowSub.text = sub
        row.rowIcon.visibleIf(icon != null)
        if (icon != null) {
            row.rowIcon.setImageResource(icon)
            row.rowIcon.setColorFilter(ContextCompat.getColor(ctx, tint))
        }
        row.rowPill.visibleIf(pill != null)
        if (pill != null) {
            val (bg, fg) = when (pillTone) {
                Tone.GOOD -> R.color.cg_success_soft to R.color.cg_success
                Tone.WARN -> R.color.offline_banner_bg to R.color.cg_warning
                Tone.NEUTRAL -> R.color.cg_surface_raised to R.color.cg_text_secondary
            }
            row.rowPill.setText(pill)
            row.rowPill.backgroundTintList = ContextCompat.getColorStateList(ctx, bg)
            row.rowPill.setTextColor(ContextCompat.getColor(ctx, fg))
        }
        container.addView(row.root)
    }

    /** "View what I sent": the ID and document types, page count and when it was sent. */
    private fun showWhatWasSent() {
        val app = current?.application ?: return
        val details = current?.details
        val lines = buildList {
            details?.let {
                add(getString(R.string.status_sent_name, listOfNotNull(it.firstName, it.middleName, it.lastName, it.nameExtension).filter { s -> s.isNotBlank() }.joinToString(" ")))
                add(getString(R.string.status_sent_address, "${it.barangay}, ${it.municipality}, ${it.province}"))
                it.tenurialStatus?.let { t -> add(getString(R.string.status_sent_tenure, getString(t.label))) }
            }
            add(getString(R.string.status_sent_id, app.idType?.let { getString(it.label) } ?: app.idTypeLabel,
                getString(if (app.hasIdBack) R.string.status_sent_id_both else R.string.status_sent_id_front)))
            add(getString(R.string.status_sent_document, app.documentType?.let { getString(it.label) } ?: app.documentTypeLabel,
                resources.getQuantityString(R.plurals.status_sent_pages, app.documentPages, app.documentPages)))
            add(getString(R.string.status_sent_when, dateTime(app.submittedAt)))
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.status_view_sent)
            .setMessage(lines.joinToString("\n\n"))
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun date(ms: Long) = DateUtils.formatDateTime(requireContext(), ms, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_YEAR)
    private fun dateTime(ms: Long) = DateUtils.formatDateTime(
        requireContext(), ms, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_YEAR or DateUtils.FORMAT_SHOW_TIME
    )

    private fun goBack() {
        val nav = findNavController()
        if (!nav.popBackStack()) nav.navigate(R.id.homeFragment)
    }

    private fun goHome() {
        val nav = findNavController()
        if (!nav.popBackStack(R.id.homeFragment, false)) nav.navigate(R.id.homeFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
