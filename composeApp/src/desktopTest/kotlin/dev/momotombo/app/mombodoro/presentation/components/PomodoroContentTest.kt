package dev.momotombo.app.mombodoro.presentation.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import dev.momotombo.app.mombodoro.data.PomodoroConfiguration
import dev.momotombo.app.mombodoro.data.PomodoroSession
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PomodoroContentTest {
    private val session = PomodoroSession.start(
        PomodoroConfiguration("Pomodoro", 25 * 60, 5 * 60, 15 * 60, 4)
    )

    @Test
    fun `fast forward is hidden in release builds`() = runComposeUiTest {
        setContent {
            PomodoroContent(session = session, ringSize = 300.dp, onPlayPause = {}, onSpeedChange = {}, onPhaseChange = {})
        }

        onAllNodesWithText("Avance rápido").assertCountEquals(0)
    }

    @Test
    fun `play button toggles the timer`() = runComposeUiTest {
        var toggles = 0
        setContent {
            PomodoroContent(session = session, ringSize = 300.dp, onPlayPause = { toggles++ }, onSpeedChange = {}, onPhaseChange = {})
        }

        onNodeWithContentDescription("Iniciar temporizador").performClick()

        assertEquals(1, toggles)
    }
}
