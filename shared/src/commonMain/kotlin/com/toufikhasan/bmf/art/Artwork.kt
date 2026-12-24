package com.toufikhasan.bmf.art

enum class StepKind { MOVE, LINE, QUAD, CLOSE }

data class PathStep(
    val kind: StepKind,
    val x: Double = 0.0,
    val y: Double = 0.0,
    val controlX: Double = 0.0,
    val controlY: Double = 0.0,
)

data class ArtShape(
    val color: Long,
    val steps: List<PathStep>,
    val strokeWidth: Double = 0.0,
)

data class Artwork(
    val width: Double,
    val height: Double,
    val shapes: List<ArtShape>,
)
