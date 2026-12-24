package com.toufikhasan.bmf.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

@Composable
fun Modifier.statusBarStrip(color: Color): Modifier {
    val statusBars = WindowInsets.statusBars
    return drawWithContent {
        drawContent()
        drawRect(color, size = Size(size.width, statusBars.getTop(this).toFloat()))
    }
}
