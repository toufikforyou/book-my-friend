package com.toufikhasan.bmf.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import com.toufikhasan.bmf.art.ArtShape
import com.toufikhasan.bmf.art.Artwork
import com.toufikhasan.bmf.art.StepKind
import com.toufikhasan.bmf.ui.theme.toColor

@Composable
fun ArtworkView(artwork: Artwork, modifier: Modifier = Modifier) {
    val paths = remember(artwork) { artwork.shapes.map { it to it.toPath() } }
    Canvas(modifier.aspectRatio((artwork.width / artwork.height).toFloat())) {
        scale(maxOf(size.width / artwork.width, size.height / artwork.height).toFloat(), pivot = Offset.Zero) {
            paths.forEach { (shape, path) ->
                val style = if (shape.strokeWidth > 0) {
                    Stroke(width = shape.strokeWidth.toFloat(), cap = StrokeCap.Round)
                } else {
                    Fill
                }
                drawPath(path, shape.color.toColor(), style = style)
            }
        }
    }
}

private fun ArtShape.toPath(): Path = Path().apply {
    steps.forEach { step ->
        when (step.kind) {
            StepKind.MOVE -> moveTo(step.x.toFloat(), step.y.toFloat())
            StepKind.LINE -> lineTo(step.x.toFloat(), step.y.toFloat())
            StepKind.QUAD -> quadraticTo(
                step.controlX.toFloat(),
                step.controlY.toFloat(),
                step.x.toFloat(),
                step.y.toFloat(),
            )
            StepKind.CLOSE -> close()
        }
    }
}
