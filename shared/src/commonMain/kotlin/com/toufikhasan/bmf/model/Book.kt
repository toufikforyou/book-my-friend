package com.toufikhasan.bmf.model

enum class Category { CLASSICS, ADVENTURE, MYSTERY, CHILDREN, BANGLA }

data class BookPalette(
    val base: Long,
    val accent: Long,
    val deep: Long,
)

data class Book(
    val id: String,
    val title: String,
    val spineTitle: String,
    val author: String,
    val category: Category,
    val summary: String,
    val readingMinutes: Int,
    val isBangla: Boolean,
    val palette: BookPalette,
)
