package desu.inugram.ui

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.ui.ActionBar.Theme

internal class ChipsRow(context: Context) : HorizontalScrollView(context) {
    private val row = LinearLayout(context)

    init {
        isHorizontalScrollBarEnabled = false
        overScrollMode = OVER_SCROLL_NEVER
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(dp(12f), dp(8f), dp(12f), dp(8f))
        addView(row, FrameLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT))
        setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite))
    }

    private var onSelect: ((Int) -> Unit)? = null

    // entiny: the list swallows touches on non-selectable rows, so taps arrive through the item click with row coordinates
    fun tap(x: Float): Boolean {
        val px = x + scrollX
        for (i in 0 until row.childCount) {
            val chip = row.getChildAt(i)
            if (px >= chip.left && px <= chip.right) {
                onSelect?.invoke(i)
                return true
            }
        }
        return false
    }

    fun bind(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
        this.onSelect = onSelect
        row.removeAllViews()
        labels.forEachIndexed { index, text ->
            val chip = TextView(context)
            chip.text = text
            chip.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            chip.gravity = Gravity.CENTER
            chip.setPadding(dp(14f), 0, dp(14f), 0)
            val on = index == selected
            chip.setTextColor(Theme.getColor(if (on) Theme.key_windowBackgroundWhiteBlueText else Theme.key_windowBackgroundWhiteGrayText))
            chip.background = GradientDrawable().apply {
                cornerRadius = dp(18f).toFloat()
                setColor(if (on) Theme.multAlpha(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText), 0.15f) else 0)
            }
            chip.setOnClickListener { onSelect(index) }
            row.addView(chip, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36f)).apply { rightMargin = dp(4f) })
        }
    }
}
