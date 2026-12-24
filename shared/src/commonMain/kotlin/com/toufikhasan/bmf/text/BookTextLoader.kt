package com.toufikhasan.bmf.text

import com.toufikhasan.bmf.model.Book

internal expect fun readBookResource(name: String): String

object BookTextLoader {
    private val cache = mutableMapOf<String, BookText>()

    fun load(book: Book): BookText =
        cache.getOrPut(book.id) { BookText.parse(readBookResource(book.id)) }
}
