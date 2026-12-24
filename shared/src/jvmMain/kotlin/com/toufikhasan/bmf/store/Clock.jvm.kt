package com.toufikhasan.bmf.store

import java.util.TimeZone

actual class SystemClock : Clock {
    actual override fun nowMillis(): Long = System.currentTimeMillis()
    actual override fun utcOffsetMillis(): Long =
        TimeZone.getDefault().getOffset(nowMillis()).toLong()
}
