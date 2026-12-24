package com.toufikhasan.bmf.store

import com.toufikhasan.bmf.catalog.Catalog
import com.toufikhasan.bmf.model.AppState
import com.toufikhasan.bmf.model.Book
import com.toufikhasan.bmf.model.Highlight
import com.toufikhasan.bmf.model.HighlightColor
import com.toufikhasan.bmf.model.ReadingPosition
import com.toufikhasan.bmf.model.Settings
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

enum class DayPart { MORNING, AFTERNOON, EVENING, NIGHT }

data class DayMinutes(val epochDay: Long, val weekday: Int, val minutes: Int)

class AppStore(
    private val storage: KeyValueStore,
    private val clock: Clock,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private var listener: ((AppState) -> Unit)? = null

    var state: AppState = restore()
        private set

    fun observe(onChange: (AppState) -> Unit) {
        listener = onChange
        onChange(state)
    }

    fun completeOnboarding(name: String) =
        update { it.copy(onboarded = true, readerName = name.trim()) }

    fun rename(name: String) = update { it.copy(readerName = name.trim()) }

    fun updateSettings(settings: Settings) = update {
        it.copy(
            settings = settings.copy(
                textSize = settings.textSize.coerceIn(Settings.MIN_TEXT_SIZE, Settings.MAX_TEXT_SIZE),
                dailyGoalMinutes = settings.dailyGoalMinutes.coerceIn(Settings.MIN_GOAL, Settings.MAX_GOAL),
            ),
        )
    }

    fun toggleSaved(bookId: String) = update {
        it.copy(savedIds = if (bookId in it.savedIds) it.savedIds - bookId else listOf(bookId) + it.savedIds)
    }

    fun savePosition(bookId: String, offset: Int, progress: Double) = update {
        val position = ReadingPosition(offset, progress.coerceIn(0.0, 1.0), clock.nowMillis())
        it.copy(positions = it.positions + (bookId to position))
    }

    fun recordReading(seconds: Int) {
        if (seconds < MIN_SESSION_SECONDS) return
        val today = clock.localDay()
        update {
            val total = (it.secondsByDay[today] ?: 0) + seconds
            it.copy(secondsByDay = it.secondsByDay + (today to total))
        }
    }

    fun addHighlight(bookId: String, start: Int, end: Int, quote: String, color: HighlightColor) {
        if (end <= start) return
        val now = clock.nowMillis()
        update {
            val kept = it.highlights.filterNot { other ->
                other.bookId == bookId && other.start < end && start < other.end
            }
            it.copy(highlights = listOf(Highlight("$bookId-$start-$end-$now", bookId, start, end, quote, color, now)) + kept)
        }
    }

    fun removeHighlight(id: String) =
        update { it.copy(highlights = it.highlights.filterNot { highlight -> highlight.id == id }) }

    fun clearEverything() = update { AppState(settings = Settings(language = it.settings.language)) }

    fun isSaved(bookId: String): Boolean = bookId in state.savedIds

    fun progress(bookId: String): Double = state.positions[bookId]?.progress ?: 0.0

    fun offset(bookId: String): Int = state.positions[bookId]?.offset ?: 0

    fun highlights(bookId: String): List<Highlight> = state.highlights.filter { it.bookId == bookId }

    fun savedBooks(): List<Book> = state.savedIds.mapNotNull(Catalog::find)

    fun readingBooks(): List<Book> = state.positions.entries
        .filter { it.value.progress < FINISHED }
        .sortedByDescending { it.value.openedAt }
        .mapNotNull { Catalog.find(it.key) }

    fun finishedBooks(): List<Book> = state.positions.entries
        .filter { it.value.progress >= FINISHED }
        .sortedByDescending { it.value.openedAt }
        .mapNotNull { Catalog.find(it.key) }

    fun heroBook(): Book = readingBooks().firstOrNull()
        ?: Catalog.books.firstOrNull { it.id !in state.positions }
        ?: Catalog.books.first()

    fun shelfBooks(): List<Book> {
        val hero = heroBook()
        return Catalog.books.filter { it.id != hero.id }
    }

    fun minutesLeft(book: Book): Int {
        val left = book.readingMinutes * (1 - progress(book.id))
        return left.toInt().coerceAtLeast(1)
    }

    fun todayMinutes(): Int = minutesOn(clock.localDay())

    fun week(): List<DayMinutes> {
        val today = clock.localDay()
        return (today - 6..today).map { DayMinutes(it, weekdayOf(it), minutesOn(it)) }
    }

    fun streak(): Int {
        val today = clock.localDay()
        val days = state.secondsByDay.keys
        var day = if (today in days) today else today - 1
        var count = 0
        while (day in days) {
            count++
            day--
        }
        return count
    }

    fun dayPart(): DayPart = when (clock.localHour()) {
        in 5..11 -> DayPart.MORNING
        in 12..16 -> DayPart.AFTERNOON
        in 17..21 -> DayPart.EVENING
        else -> DayPart.NIGHT
    }

    private fun minutesOn(day: Long): Int = ((state.secondsByDay[day] ?: 0) + 59) / 60

    private fun weekdayOf(epochDay: Long): Int = (epochDay + 4).mod(7L).toInt()

    private fun update(change: (AppState) -> AppState) {
        state = change(state)
        storage.write(STATE_KEY, json.encodeToString(AppState.serializer(), state))
        listener?.invoke(state)
    }

    private fun restore(): AppState {
        val saved = storage.read(STATE_KEY) ?: return AppState()
        return try {
            json.decodeFromString(AppState.serializer(), saved)
        } catch (_: SerializationException) {
            AppState()
        }
    }

    companion object {
        const val FINISHED = 0.98
        private const val MIN_SESSION_SECONDS = 5
        private const val STATE_KEY = "bmf.state"
    }
}
