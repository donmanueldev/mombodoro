package dev.momotombo.app.mombodoro

import dev.momotombo.app.mombodoro.data.Pomodoro
import dev.momotombo.app.mombodoro.data.PomodoroConfiguration
import dev.momotombo.app.mombodoro.data.PomodoroSession
import dev.momotombo.app.mombodoro.data.TimerSessionRepository
import dev.momotombo.app.mombodoro.data.TimerSpeed
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TimerSessionRepositoryTest {
    private val configuration = PomodoroConfiguration("Estudio", 50 * 60, 10 * 60, 30 * 60, 3, autoStartNextPhase = true)

    private fun repository() =
        TimerSessionRepository(Files.createTempDirectory("mombodoro-session").resolve("mombodoro.db"))

    @Test
    fun `a saved session is restored paused at normal speed`() {
        val repository = repository()
        val session = PomodoroSession(
            configuration = configuration,
            phase = Pomodoro.BREAK,
            remainingSeconds = 245,
            completedFocusSessions = 2,
            isRunning = true,
            speed = TimerSpeed.FAST,
        )

        repository.save(session)

        assertEquals(session.copy(isRunning = false, speed = TimerSpeed.NORMAL), repository.load())
    }

    @Test
    fun `saving no session clears the stored one`() {
        val repository = repository()
        repository.save(PomodoroSession.start(configuration))

        repository.save(null)

        assertNull(repository.load())
    }

    @Test
    fun `a stored session outside its phase limits is discarded`() {
        val repository = repository()
        repository.save(PomodoroSession.start(configuration).copy(remainingSeconds = 99 * 60))

        assertNull(repository.load())
    }
}
