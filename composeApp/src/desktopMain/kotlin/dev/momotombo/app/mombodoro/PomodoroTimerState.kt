package dev.momotombo.app.mombodoro

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.momotombo.app.mombodoro.data.Pomodoro
import dev.momotombo.app.mombodoro.data.PomodoroConfiguration
import dev.momotombo.app.mombodoro.data.PomodoroSession
import dev.momotombo.app.mombodoro.data.TimerEvent
import dev.momotombo.app.mombodoro.data.TimerSpeed

internal fun interface MonotonicClock {
    fun nowNanos(): Long
}

private val SystemMonotonicClock = MonotonicClock(System::nanoTime)

data class TimerNotification(val event: TimerEvent, val configurationName: String) {
    val phase: Pomodoro get() = event.phase
    val requiresAttention: Boolean get() = event is TimerEvent.PhaseCompleted
}

/** Single source of truth shared by the window, tray and macOS menu bar. */
class PomodoroTimerState internal constructor(
    private val clock: MonotonicClock = SystemMonotonicClock,
    private val onFocusCompleted: (focusSeconds: Int) -> Unit = {},
) {
    private var lastUpdateNanos: Long? = null
    private var elapsedRemainderNanos = 0L

    var session by mutableStateOf<PomodoroSession?>(null)
        private set

    var notification by mutableStateOf<TimerNotification?>(null)
        private set

    fun selectFocusType(configuration: PomodoroConfiguration) {
        session = PomodoroSession.start(configuration)
        notification = null
        resetClock()
    }

    fun restore(savedSession: PomodoroSession) {
        session = savedSession.copy(isRunning = false, speed = TimerSpeed.NORMAL)
        notification = null
        resetClock()
    }

    fun clearSession() {
        session = null
        notification = null
        resetClock()
    }

    fun toggleRunning() {
        val currentSession = session ?: return
        if (currentSession.isRunning) {
            advanceToNow()
            session = session?.takeIf { it.isRunning }?.toggleRunning() ?: session
            lastUpdateNanos = null
        } else {
            session = currentSession.toggleRunning()
            lastUpdateNanos = clock.nowNanos()
        }
    }

    fun restart() {
        session = session?.let { PomodoroSession.start(it.configuration) }
        notification = null
        resetClock()
    }

    fun saveSettings(configuration: PomodoroConfiguration) {
        advanceToNow()
        session = session?.applySettings(configuration)
        if (session?.isRunning != true) resetClock()
    }

    fun changeSpeed(speed: TimerSpeed) {
        advanceToNow()
        session = session?.changeSpeed(speed)
        if (session?.isRunning == true) lastUpdateNanos = clock.nowNanos()
    }

    fun switchPhase(phase: Pomodoro) {
        session = session?.switchTo(phase)
        notification = null
        resetClock()
    }

    fun dismissNotification() {
        notification = null
    }

    fun tick(): TimerEvent? {
        return advanceToNow()
    }

    private fun advanceToNow(): TimerEvent? {
        val currentSession = session?.takeIf { it.isRunning } ?: return null
        val nowNanos = clock.nowNanos()
        val previousUpdateNanos = lastUpdateNanos ?: nowNanos.also { lastUpdateNanos = it }
        val elapsedNanos = (nowNanos - previousUpdateNanos).coerceAtLeast(0L)
        lastUpdateNanos = nowNanos
        elapsedRemainderNanos += elapsedNanos

        val nanosPerSessionSecond = currentSession.speed.delayMillis * 1_000_000L
        val elapsedSeconds = (elapsedRemainderNanos / nanosPerSessionSecond)
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()
        if (elapsedSeconds == 0) return null

        elapsedRemainderNanos %= nanosPerSessionSecond
        val result = currentSession.advanceBy(elapsedSeconds)
        session = result.session
        notification = result.event?.let { TimerNotification(it, currentSession.configuration.name) }
        if (result.event == TimerEvent.PhaseCompleted(Pomodoro.FOCUS)) {
            onFocusCompleted(currentSession.configuration.focusSeconds)
        }
        if (!result.session.isRunning) resetClock()
        return result.event
    }

    private fun resetClock() {
        lastUpdateNanos = null
        elapsedRemainderNanos = 0L
    }
}
