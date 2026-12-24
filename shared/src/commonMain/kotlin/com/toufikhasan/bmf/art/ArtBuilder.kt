package com.toufikhasan.bmf.art

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal class ArtBuilder {
    private val shapes = mutableListOf<ArtShape>()

    fun path(color: Long, data: String, stroke: Double = 0.0) {
        shapes += ArtShape(color, parse(data), stroke)
    }

    fun circle(color: Long, x: Double, y: Double, radius: Double, stroke: Double = 0.0) =
        ellipse(color, x, y, radius, radius, stroke)

    fun ellipse(color: Long, x: Double, y: Double, radiusX: Double, radiusY: Double, stroke: Double = 0.0) {
        shapes += ArtShape(color, ellipseSteps(x, y, radiusX, radiusY), stroke)
    }

    fun place(scale: Double, dx: Double, dy: Double, content: ArtBuilder.() -> Unit) {
        shapes += ArtBuilder().apply(content).shapes.map { shape ->
            shape.copy(
                strokeWidth = shape.strokeWidth * scale,
                steps = shape.steps.map {
                    it.copy(
                        x = it.x * scale + dx,
                        y = it.y * scale + dy,
                        controlX = it.controlX * scale + dx,
                        controlY = it.controlY * scale + dy,
                    )
                },
            )
        }
    }

    fun build(): List<ArtShape> = shapes.toList()

    private fun parse(data: String): List<PathStep> {
        val tokens = token.findAll(data).map { it.value }.toList()
        val steps = mutableListOf<PathStep>()
        var index = 0
        fun number() = tokens[index++].toDouble()
        while (index < tokens.size) {
            when (val command = tokens[index++]) {
                "M" -> steps += PathStep(StepKind.MOVE, number(), number())
                "L" -> steps += PathStep(StepKind.LINE, number(), number())
                "Q" -> {
                    val controlX = number()
                    val controlY = number()
                    steps += PathStep(StepKind.QUAD, number(), number(), controlX, controlY)
                }
                "Z" -> steps += PathStep(StepKind.CLOSE)
                else -> error("Unsupported path command: $command")
            }
        }
        return steps
    }

    private fun ellipseSteps(x: Double, y: Double, radiusX: Double, radiusY: Double): List<PathStep> {
        val slice = 2 * PI / ELLIPSE_SEGMENTS
        val reach = 1 / cos(slice / 2)
        val arcs = (1..ELLIPSE_SEGMENTS).map { segment ->
            val end = segment * slice
            val middle = end - slice / 2
            PathStep(
                kind = StepKind.QUAD,
                x = x + radiusX * cos(end),
                y = y + radiusY * sin(end),
                controlX = x + radiusX * reach * cos(middle),
                controlY = y + radiusY * reach * sin(middle),
            )
        }
        return listOf(PathStep(StepKind.MOVE, x + radiusX, y)) + arcs + PathStep(StepKind.CLOSE)
    }

    private companion object {
        const val ELLIPSE_SEGMENTS = 12
        val token = Regex("[MLQZ]|-?\\d+(?:\\.\\d+)?")
    }
}

internal fun artwork(width: Double, height: Double, content: ArtBuilder.() -> Unit): Artwork =
    Artwork(width, height, ArtBuilder().apply(content).build())
