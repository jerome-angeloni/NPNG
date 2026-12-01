package com.npng.app.ui.components

import android.os.Build
import android.view.ViewGroup
import android.widget.NumberPicker
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Vertical wheel picker over the integers of [range], built on the native [NumberPicker].
 *
 * [label] formats each entry (for example `"45 s"`). The labels are passed as
 * `displayedValues` because `NumberPicker.setFormatter` does not format the first
 * visible entries until the wheel is scrolled.
 */
@Composable
fun WheelPicker(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    label: (Int) -> String = { it.toString() },
) {
    val textColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val labels = remember(range) { range.map(label).toTypedArray() }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            NumberPicker(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
                minValue = 0
                maxValue = labels.lastIndex
                displayedValues = labels
                wrapSelectorWheel = false
                // Stops the soft keyboard from opening when the wheel is tapped.
                descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
            }
        },
        update = { picker ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                picker.textColor = textColor
            }
            picker.setOnValueChangedListener { _, _, newIndex ->
                onValueChange(range.first + newIndex)
            }
            val index = value - range.first
            if (picker.value != index) picker.value = index
        },
    )
}
