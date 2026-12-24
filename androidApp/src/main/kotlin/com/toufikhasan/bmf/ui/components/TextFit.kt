package com.toufikhasan.bmf.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import kotlin.math.roundToInt

private const val Separator = "  /  "

fun Modifier.trimToLines(style: TextStyle): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val line = style.lineHeight.toPx()
    val lines = ((placeable[LastBaseline] - placeable[FirstBaseline]) / line).roundToInt() + 1
    val height = (lines * line).roundToInt().coerceAtMost(placeable.height)
    layout(placeable.width, height) {
        placeable.placeRelative(0, (height - placeable.height) / 2)
    }
}

@Composable
fun FactLine(facts: List<String>, color: Color, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.bodyMedium
    val measurer = rememberTextMeasurer()
    val single = facts.joinToString(Separator)
    BoxWithConstraints(modifier) {
        val fits = measurer.measure(single, style, softWrap = false).size.width <= constraints.maxWidth
        val text = if (fits) single else facts.first() + "\n" + facts.drop(1).joinToString(Separator)
        Text(text, style = style, color = color)
    }
}
