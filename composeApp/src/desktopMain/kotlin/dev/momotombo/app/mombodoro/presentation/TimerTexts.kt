package dev.momotombo.app.mombodoro.presentation

import androidx.compose.runtime.Composable
import dev.momotombo.app.mombodoro.TimerNotification
import dev.momotombo.app.mombodoro.data.FocusSummary
import dev.momotombo.app.mombodoro.data.Pomodoro
import dev.momotombo.app.mombodoro.data.TimerEvent
import dev.momotombo.app.mombodoro.presentation.ui.theme.appearance
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import pomodoro.composeapp.generated.resources.Res
import pomodoro.composeapp.generated.resources.duration_hours
import pomodoro.composeapp.generated.resources.duration_hours_minutes
import pomodoro.composeapp.generated.resources.duration_minutes
import pomodoro.composeapp.generated.resources.focus_sessions
import pomodoro.composeapp.generated.resources.notification_break_completed
import pomodoro.composeapp.generated.resources.notification_completed_title
import pomodoro.composeapp.generated.resources.notification_five_minutes_left
import pomodoro.composeapp.generated.resources.notification_focus_completed
import pomodoro.composeapp.generated.resources.notification_three_minutes_left
import pomodoro.composeapp.generated.resources.notification_warning_title
import pomodoro.composeapp.generated.resources.phase_focus_named
import pomodoro.composeapp.generated.resources.today_none
import pomodoro.composeapp.generated.resources.today_summary

data class NotificationText(val title: String, val message: String)

@Composable
fun Pomodoro.displayTitle(configurationName: String): String =
    if (this == Pomodoro.FOCUS) stringResource(Res.string.phase_focus_named, configurationName)
    else stringResource(appearance.title)

private suspend fun Pomodoro.resolveDisplayTitle(configurationName: String): String =
    if (this == Pomodoro.FOCUS) getString(Res.string.phase_focus_named, configurationName)
    else getString(appearance.title)

suspend fun TimerNotification.resolveText(): NotificationText {
    val phaseTitle = phase.resolveDisplayTitle(configurationName)
    return when (val event = event) {
        is TimerEvent.TimeWarning -> NotificationText(
            title = getString(Res.string.notification_warning_title, phaseTitle),
            message = getString(
                if (event.secondsRemaining == 5 * 60) Res.string.notification_five_minutes_left
                else Res.string.notification_three_minutes_left
            ),
        )

        is TimerEvent.PhaseCompleted -> NotificationText(
            title = getString(Res.string.notification_completed_title, phaseTitle),
            message = getString(
                if (event.phase == Pomodoro.FOCUS) Res.string.notification_focus_completed
                else Res.string.notification_break_completed
            ),
        )
    }
}

@Composable
fun FocusSummary.label(): String {
    if (sessions == 0) return stringResource(Res.string.today_none)
    val minutes = focusSeconds / 60
    val time = when {
        minutes < 60 -> stringResource(Res.string.duration_minutes, minutes)
        minutes % 60 == 0 -> stringResource(Res.string.duration_hours, minutes / 60)
        else -> stringResource(Res.string.duration_hours_minutes, minutes / 60, minutes % 60)
    }
    return stringResource(Res.string.today_summary, pluralStringResource(Res.plurals.focus_sessions, sessions, sessions), time)
}
