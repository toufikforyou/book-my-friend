package com.toufikhasan.bmf

import com.toufikhasan.bmf.catalog.Catalog
import com.toufikhasan.bmf.text.BookTextLoader
import kotlin.test.Test
import kotlin.test.assertTrue

class BookFilesTest {
    @Test
    fun everyBookHasReadableText() {
        Catalog.books.forEach { book ->
            val text = BookTextLoader.load(book)
            assertTrue(text.chapterTitle.isNotBlank(), book.id)
            assertTrue(text.paragraphs.size > 1, book.id)
        }
    }
}
