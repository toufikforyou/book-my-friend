package com.toufikhasan.bmf

import com.toufikhasan.bmf.model.HighlightColor
import com.toufikhasan.bmf.model.Settings
import com.toufikhasan.bmf.store.AppStore
import com.toufikhasan.bmf.store.Clock
import com.toufikhasan.bmf.store.DayPart
import com.toufikhasan.bmf.store.KeyValueStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val DAY = 86_400_000L
private const val HOUR = 3_600_000L

private class MemoryStore : KeyValueStore {
    val values = mutableMapOf<String, String>()
    override fun read(key: String): String? = values[key]
    override fun write(key: String, value: String) {
        values[key] = value
    }
}

private class FakeClock(var now: Long = 100 * DAY + 9 * HOUR, var offset: Long = 0) : Clock {
    override fun nowMillis(): Long = now
    override fun utcOffsetMillis(): Long = offset
}

class AppStoreTest {
    private val storage = MemoryStore()
    private val clock = FakeClock()
    private val store = AppStore(storage, clock)

    @Test
    fun startsEmptyWithoutInventedHistory() {
        assertFalse(store.state.onboarded)
        assertEquals(0, store.streak())
        assertTrue(store.readingBooks().isEmpty())
        assertTrue(store.week().all { it.minutes == 0 })
    }

    @Test
    fun survivesRestart() {
        store.completeOnboarding("  Mina ")
        store.toggleSaved("kabuliwala")
        store.savePosition("treasure_island", 40, 0.4)
        store.addHighlight("treasure_island", 0, 6, "Squire", HighlightColor.PINK)

        val restored = AppStore(storage, clock)

        assertEquals("Mina", restored.state.readerName)
        assertEquals(store.state, restored.state)
    }

    @Test
    fun ignoresUnreadableState() {
        storage.values["bmf.state"] = "not json"
        assertFalse(AppStore(storage, clock).state.onboarded)
    }

    @Test
    fun notifiesObserver() {
        val names = mutableListOf<String>()
        store.observe { names += it.readerName }
        store.rename("Rafi")
        assertEquals(listOf("", "Rafi"), names)
    }

    @Test
    fun ordersReadingByMostRecentAndSeparatesFinished() {
        store.savePosition("treasure_island", 10, 0.2)
        clock.now += HOUR
        store.savePosition("kabuliwala", 10, 0.3)
        clock.now += HOUR
        store.savePosition("jungle_book", 100, 1.0)

        assertEquals(listOf("kabuliwala", "treasure_island"), store.readingBooks().map { it.id })
        assertEquals(listOf("jungle_book"), store.finishedBooks().map { it.id })
        assertEquals("kabuliwala", store.heroBook().id)
        assertFalse(store.shelfBooks().any { it.id == "kabuliwala" })
    }

    @Test
    fun countsStreakAcrossDaysAndKeepsYesterday() {
        store.recordReading(120)
        clock.now += DAY
        store.recordReading(60)
        clock.now += DAY
        assertEquals(2, store.streak())
        clock.now += DAY
        assertEquals(0, store.streak())
    }

    @Test
    fun ignoresAccidentalOpens() {
        store.recordReading(4)
        assertEquals(0, store.todayMinutes())
    }

    @Test
    fun usesLocalMidnight() {
        clock.now = 100 * DAY + 20 * HOUR
        store.recordReading(60)
        clock.offset = 6 * HOUR
        assertEquals(0, store.todayMinutes())
        assertEquals(DayPart.NIGHT, store.dayPart())
    }

    @Test
    fun replacesOverlappingHighlights() {
        store.addHighlight("kabuliwala", 0, 10, "a", HighlightColor.YELLOW)
        store.addHighlight("kabuliwala", 5, 12, "b", HighlightColor.BLUE)
        store.addHighlight("jungle_book", 5, 12, "c", HighlightColor.BLUE)

        assertEquals(listOf("b"), store.highlights("kabuliwala").map { it.quote })
        store.removeHighlight(store.highlights("kabuliwala").single().id)
        assertTrue(store.highlights("kabuliwala").isEmpty())
        assertEquals(1, store.state.highlights.size)
    }

    @Test
    fun clampsSettings() {
        store.updateSettings(Settings(textSize = 99, dailyGoalMinutes = 0))
        assertEquals(Settings.MAX_TEXT_SIZE, store.state.settings.textSize)
        assertEquals(Settings.MIN_GOAL, store.state.settings.dailyGoalMinutes)
    }

    @Test
    fun weekEndsTodayWithRealWeekday() {
        clock.now = 0
        assertEquals(4, store.week().last().weekday)
        assertEquals(7, store.week().size)
    }
}
