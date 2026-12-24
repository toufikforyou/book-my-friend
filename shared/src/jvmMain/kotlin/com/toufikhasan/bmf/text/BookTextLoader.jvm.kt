package com.toufikhasan.bmf.text

internal actual fun readBookResource(name: String): String {
    val stream = checkNotNull(BookTextLoader::class.java.getResourceAsStream("/books/$name.txt")) {
        "Missing book text: $name"
    }
    return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
}
