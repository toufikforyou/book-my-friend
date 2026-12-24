package com.toufikhasan.bmf.catalog

import com.toufikhasan.bmf.model.Book
import com.toufikhasan.bmf.model.BookPalette
import com.toufikhasan.bmf.model.Category

object Catalog {
    val books: List<Book> = listOf(
        Book(
            id = "pride_and_prejudice",
            title = "Pride and Prejudice",
            spineTitle = "Pride and Prejudice",
            author = "Jane Austen",
            category = Category.CLASSICS,
            summary = "Elizabeth Bennet is clever, quick to judge and in no hurry to marry. When the proud Mr Darcy arrives in the neighbourhood, first impressions turn out to be very wrong. A witty, warm story about love, family and changing your mind.",
            readingMinutes = 3,
            isBangla = false,
            palette = BookPalette(base = 0x7A3E9D, accent = 0xF4C9D6, deep = 0x371749),
        ),
        Book(
            id = "alice_in_wonderland",
            title = "Alice’s Adventures in Wonderland",
            spineTitle = "Alice in Wonderland",
            author = "Lewis Carroll",
            category = Category.CHILDREN,
            summary = "A bored afternoon by the river turns strange when a White Rabbit with a pocket watch hurries past. Alice follows him down the rabbit hole into a world of riddles, tea parties and talking cats.",
            readingMinutes = 3,
            isBangla = false,
            palette = BookPalette(base = 0x2B8371, accent = 0xF7D6E0, deep = 0x14463C),
        ),
        Book(
            id = "kabuliwala",
            title = "কাবুলিওয়ালা",
            spineTitle = "কাবুলিওয়ালা",
            author = "রবীন্দ্রনাথ ঠাকুর",
            category = Category.BANGLA,
            summary = "ছোট্ট মিনি আর কাবুল থেকে আসা ফেরিওয়ালা রহমতের অদ্ভুত বন্ধুত্বের গল্প। বাবা ও মেয়ের ভালোবাসা নিয়ে রবীন্দ্রনাথের অন্যতম প্রিয় ছোটগল্প।",
            readingMinutes = 2,
            isBangla = true,
            palette = BookPalette(base = 0xC4531F, accent = 0xFFE3B8, deep = 0x6B2A0E),
        ),
        Book(
            id = "sherlock_holmes",
            title = "The Adventures of Sherlock Holmes",
            spineTitle = "Sherlock Holmes",
            author = "Arthur Conan Doyle",
            category = Category.MYSTERY,
            summary = "Dr Watson returns to Baker Street and finds his old friend restless for a puzzle. A masked visitor, a royal secret and the one woman who outwitted the world’s greatest detective.",
            readingMinutes = 3,
            isBangla = false,
            palette = BookPalette(base = 0x2C3E63, accent = 0xF0B64A, deep = 0x131C30),
        ),
        Book(
            id = "jungle_book",
            title = "The Jungle Book",
            spineTitle = "The Jungle Book",
            author = "Rudyard Kipling",
            category = Category.ADVENTURE,
            summary = "A wolf family in the Seeonee hills takes in a fearless human cub they name Mowgli, while the tiger Shere Khan waits in the dark for his chance.",
            readingMinutes = 2,
            isBangla = false,
            palette = BookPalette(base = 0x457A32, accent = 0xF6A13A, deep = 0x1F3B15),
        ),
        Book(
            id = "little_women",
            title = "Little Women",
            spineTitle = "Little Women",
            author = "Louisa May Alcott",
            category = Category.CLASSICS,
            summary = "Meg, Jo, Beth and Amy March face a lean Christmas while their father is away at war. Four sisters, four dreams, and one home full of laughter and quarrels.",
            readingMinutes = 2,
            isBangla = false,
            palette = BookPalette(base = 0xA8446B, accent = 0xFFD0C2, deep = 0x4F1A31),
        ),
        Book(
            id = "treasure_island",
            title = "Treasure Island",
            spineTitle = "Treasure Island",
            author = "Robert Louis Stevenson",
            category = Category.ADVENTURE,
            summary = "Young Jim Hawkins remembers the day an old sea captain with a sabre cut across his cheek came to the Admiral Benbow inn, carrying a sea chest and a secret map.",
            readingMinutes = 2,
            isBangla = false,
            palette = BookPalette(base = 0x1F6F8F, accent = 0xF2C14E, deep = 0x0E3B4E),
        ),
        Book(
            id = "secret_garden",
            title = "The Secret Garden",
            spineTitle = "The Secret Garden",
            author = "Frances Hodgson Burnett",
            category = Category.CHILDREN,
            summary = "Lonely, sour-tempered Mary Lennox is sent to live in a gloomy manor on the Yorkshire moors, where a locked garden has been waiting ten years for someone to find its key.",
            readingMinutes = 2,
            isBangla = false,
            palette = BookPalette(base = 0x667F1E, accent = 0xFCE9A9, deep = 0x38460F),
        ),
    )

    fun find(id: String): Book? = books.firstOrNull { it.id == id }

    fun search(query: String, category: Category?): List<Book> {
        val needle = query.trim()
        return books.filter { book ->
            (category == null || book.category == category) &&
                (needle.isEmpty() || book.matches(needle))
        }
    }

    private fun Book.matches(needle: String): Boolean =
        title.normalized().contains(needle.normalized(), ignoreCase = true) ||
            author.contains(needle, ignoreCase = true)

    private fun String.normalized(): String = replace('’', '\'')
}
