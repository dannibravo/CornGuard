package com.cornguard.app.ui.verification

import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import com.cornguard.app.R
import com.cornguard.app.databinding.ViewVerifyStepsBinding

/** Shared bits of the Verified Farmer flow's screens. */

/** Fills the step header: "Step [step] of 3", the bars up to [step] in green, and Back. */
internal fun ViewVerifyStepsBinding.bind(step: Int, @StringRes title: Int, @StringRes next: Int, onBack: () -> Unit) {
    val context = root.context
    stepTitle.setText(title)
    stepLabel.text = context.getString(R.string.verify_step_of, step)
    stepNext.setText(next)
    listOf(stepBar1, stepBar2, stepBar3).forEachIndexed { i, bar ->
        bar.backgroundTintList = ContextCompat.getColorStateList(context, if (i < step) R.color.cg_primary else R.color.cg_divider)
    }
    root.contentDescription = context.getString(R.string.verify_step_of, step)
    stepBack.setOnClickListener { onBack() }
}

/**
 * Turns an AutoCompleteTextView (style Widget.CornGuard.Input.Dropdown) into a pick-from-list field: a tap
 * opens the list, picking calls [onPick] with the index. Typing is off, so only listed values can be chosen.
 */
internal fun AutoCompleteTextView.bindChoices(choices: List<String>, onPick: (Int) -> Unit) {
    setDropDownBackgroundResource(R.drawable.bg_dropdown)
    setAdapter(ArrayAdapter(context, R.layout.item_dropdown_choice, choices))
    setOnItemClickListener { _, _, position, _ ->
        error = null
        onPick(position)
    }
    setOnClickListener { if (isEnabled) showDropDown() }
    isEnabled = choices.isNotEmpty()
}

/** Shows [choice] in the field without opening the list. */
internal fun AutoCompleteTextView.showChoice(choice: String?) = setText(choice.orEmpty(), false)

internal fun View.visibleIf(visible: Boolean) {
    visibility = if (visible) View.VISIBLE else View.GONE
}

/**
 * After a step is done: replace the flow's screens on the back stack with the status screen, so Back from
 * there returns to where the flow was started (Home or Profile).
 */
internal fun NavController.showVerificationStatus() {
    for (id in listOf(R.id.farmerDetailsFragment, R.id.verificationDocumentsFragment, R.id.verificationStatusFragment)) {
        if (popBackStack(id, true)) break
    }
    navigate(R.id.verificationStatusFragment, null, NavOptions.Builder().setLaunchSingleTop(true).build())
}
