@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.toufikhasan.bmf.text

import platform.Foundation.NSBundle
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.stringWithContentsOfFile

internal actual fun readBookResource(name: String): String {
    val path = checkNotNull(NSBundle.mainBundle.pathForResource(name, "txt", "books")) {
        "Missing book text: $name"
    }
    return checkNotNull(NSString.stringWithContentsOfFile(path, NSUTF8StringEncoding, null)) {
        "Unreadable book text: $name"
    }
}
