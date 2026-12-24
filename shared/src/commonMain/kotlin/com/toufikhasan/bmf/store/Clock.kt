package com.toufikhasan.bmf.store

interface Clock {
    fun nowMillis(): Long
    fun utcOffsetMillis(): Long
}

expect class SystemClock() : Clock {
    override fun nowMillis(): Long
    override fun utcOffsetMillis(): Long
}

private const val HOUR_MILLIS = 3_600_000L
private const val DAY_MILLIS = 24 * HOUR_MILLIS

internal fun Clock.localDay(): Long = (nowMillis() + utcOffsetMillis()).floorDiv(DAY_MILLIS)

internal fun Clock.localHour(): Int =
    ((nowMillis() + utcOffsetMillis()).mod(DAY_MILLIS) / HOUR_MILLIS).toInt()
