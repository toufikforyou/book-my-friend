package com.toufikhasan.bmf.store

import platform.Foundation.NSDate
import platform.Foundation.NSTimeZone
import platform.Foundation.localTimeZone
import platform.Foundation.secondsFromGMT
import platform.Foundation.timeIntervalSince1970

actual class SystemClock : Clock {
    actual override fun nowMillis(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()
    actual override fun utcOffsetMillis(): Long =
        NSTimeZone.localTimeZone.secondsFromGMT.toLong() * 1000
}
