package com.toufikhasan.bmf

import com.toufikhasan.bmf.art.BookArt
import com.toufikhasan.bmf.catalog.Catalog
import com.toufikhasan.bmf.model.AppLanguage
import com.toufikhasan.bmf.model.Category
import com.toufikhasan.bmf.text.BookText
import com.toufikhasan.bmf.text.Strings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ContentTest {
    @Test
    fun everyBookHasArtwork() {
        Catalog.books.forEach { book ->
            assertTrue(BookArt.cover(book).shapes.isNotEmpty(), book.id)
            assertTrue(BookArt.hero(book).shapes.isNotEmpty(), book.id)
        }
    }

    @Test
    fun searchesTitleAuthorAndCategory() {
        assertEquals(listOf("alice_in_wonderland"), Catalog.search("alice's", null).map { it.id })
        assertEquals(listOf("kabuliwala"), Catalog.search("রবীন্দ্রনাথ", null).map { it.id })
        assertEquals(listOf("treasure_island"), Catalog.search("treasure", Category.ADVENTURE).map { it.id })
        assertTrue(Catalog.search("treasure", Category.BANGLA).isEmpty())
        assertEquals(Catalog.books.size, Catalog.search("  ", null).size)
    }

    @Test
    fun parsesParagraphOffsets() {
        val text = BookText.parse("Chapter I: Title\n\nFirst one.\n\nSecond.\n")
        assertEquals("Title", text.chapterTitle)
        assertEquals("First one.\nSecond.", text.body)
        text.paragraphs.forEach { assertEquals(it.text, text.body.substring(it.start, it.end)) }
        assertEquals(1, text.paragraphIndexAt(12))
        assertEquals(1.0, text.progressAt(text.body.length))
    }

    @Test
    fun writesBanglaDigits() {
        assertEquals("৪২%", Strings.of(AppLanguage.BANGLA).percent(0.42))
        assertEquals("1 day", Strings.of(AppLanguage.ENGLISH).days(1))
    }
}
