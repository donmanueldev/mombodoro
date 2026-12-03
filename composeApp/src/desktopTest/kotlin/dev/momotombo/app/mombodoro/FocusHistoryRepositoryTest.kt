package dev.momotombo.app.mombodoro

import dev.momotombo.app.mombodoro.data.FocusHistoryRepository
import dev.momotombo.app.mombodoro.data.FocusSummary
import dev.momotombo.app.mombodoro.presentation.label
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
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

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `summary label shows sessions and focused time`() = runComposeUiTest {
        setContent {
            Column {
                Text(FocusSummary(0, 0).label())
                Text(FocusSummary(1, 25 * 60).label())
                Text(FocusSummary(3, 75 * 60).label())
                Text(FocusSummary(2, 120 * 60).label())
            }
        }

        onNodeWithText("Hoy: sin enfoques completados").assertExists()
        onNodeWithText("Hoy: 1 enfoque · 25 min").assertExists()
        onNodeWithText("Hoy: 3 enfoques · 1 h 15 min").assertExists()
        onNodeWithText("Hoy: 2 enfoques · 2 h").assertExists()
    }
}
