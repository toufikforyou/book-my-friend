package com.toufikhasan.bmf.model

import kotlinx.serialization.Serializable

enum class AppLanguage { ENGLISH, BANGLA }

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class ReaderTheme(val background: Long, val text: Long) {
    PAPER(0xFFFFFF, 0x15202B),
    SEPIA(0xF4ECD8, 0x4A3828),
    NIGHT(0x0D1419, 0xCBD5DC),
}

enum class HighlightColor(val light: Long, val dark: Long) {
    YELLOW(0xFFE48A, 0x6B5510),
    PINK(0xFFC9D9, 0x74304A),
    BLUE(0xBFE3F5, 0x1D5068),
}

@Serializable
data class Settings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val readerTheme: ReaderTheme = ReaderTheme.PAPER,
    val textSize: Int = DEFAULT_TEXT_SIZE,
    val dailyGoalMinutes: Int = DEFAULT_GOAL,
) {
    companion object {
        const val MIN_TEXT_SIZE = 14
        const val MAX_TEXT_SIZE = 30
        const val DEFAULT_TEXT_SIZE = 19
        const val MIN_GOAL = 5
        const val MAX_GOAL = 60
        const val DEFAULT_GOAL = 10
    }
}

@Serializable
data class ReadingPosition(
    val offset: Int,
    val progress: Double,
    val openedAt: Long,
)

@Serializable
data class Highlight(
    val id: String,
    val bookId: String,
    val start: Int,
    val end: Int,
    val quote: String,
    val color: HighlightColor,
    val createdAt: Long,
)

@Serializable
data class AppState(
    val onboarded: Boolean = false,
    val readerName: String = "",
    val savedIds: List<String> = emptyList(),
    val positions: Map<String, ReadingPosition> = emptyMap(),
    val secondsByDay: Map<Long, Int> = emptyMap(),
    val highlights: List<Highlight> = emptyList(),
    val settings: Settings = Settings(),
)
