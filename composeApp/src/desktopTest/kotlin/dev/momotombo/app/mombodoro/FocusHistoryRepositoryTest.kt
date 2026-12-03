package dev.momotombo.app.mombodoro

import dev.momotombo.app.mombodoro.data.FocusHistoryRepository
import dev.momotombo.app.mombodoro.data.FocusSummary
import dev.momotombo.app.mombodoro.presentation.label
import java.nio.file.Files
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals

class FocusHistoryRepositoryTest {

    @Test
    fun `summary counts only focus sessions completed since the given instant`() {
        val repository = FocusHistoryRepository(Files.createTempDirectory("mombodoro-history").resolve("mombodoro.db"))
        val startOfDay = Instant.parse("2026-12-03T06:00:00Z")
        repository.record(focusSeconds = 25 * 60, completedAt = startOfDay.minusSeconds(60))
        repository.record(focusSeconds = 25 * 60, completedAt = startOfDay.plusSeconds(3_600))
        repository.record(focusSeconds = 50 * 60, completedAt = startOfDay.plusSeconds(7_200))

        assertEquals(FocusSummary(sessions = 2, focusSeconds = 75 * 60), repository.summarySince(startOfDay))
    }

    @Test
    fun `summary label shows sessions and focused time`() {
        assertEquals("Hoy: sin enfoques completados", FocusSummary(0, 0).label())
        assertEquals("Hoy: 1 enfoque · 25 min", FocusSummary(1, 25 * 60).label())
        assertEquals("Hoy: 3 enfoques · 1 h 15 min", FocusSummary(3, 75 * 60).label())
    }
}
