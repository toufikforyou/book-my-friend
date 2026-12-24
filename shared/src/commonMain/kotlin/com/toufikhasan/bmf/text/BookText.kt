package com.toufikhasan.bmf.text

data class Paragraph(val start: Int, val text: String) {
    val end: Int get() = start + text.length
}

class BookText private constructor(
    val chapterTitle: String,
    val body: String,
    val paragraphs: List<Paragraph>,
) {
    fun paragraphIndexAt(offset: Int): Int =
        paragraphs.indexOfLast { it.start <= offset }.coerceAtLeast(0)

    fun progressAt(offset: Int): Double =
        if (body.isEmpty()) 0.0 else (offset.toDouble() / body.length).coerceIn(0.0, 1.0)

    companion object {
        private val blankLines = Regex("\\n\\s*\\n")

        fun parse(raw: String): BookText {
            val blocks = raw.replace("\r\n", "\n").trim().split(blankLines)
            val texts = blocks.drop(1).map { it.trim() }.filter { it.isNotEmpty() }
            var start = 0
            val paragraphs = texts.map { text ->
                Paragraph(start, text).also { start += text.length + 1 }
            }
            return BookText(
                chapterTitle = blocks.first().trim().substringAfter(": "),
                body = texts.joinToString("\n"),
                paragraphs = paragraphs,
            )
        }
    }
}
