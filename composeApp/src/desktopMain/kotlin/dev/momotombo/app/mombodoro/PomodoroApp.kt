package dev.momotombo.app.mombodoro

import dev.momotombo.app.mombodoro.presentation.resolveText
import dev.momotombo.app.mombodoro.presentation.NotificationText
import org.jetbrains.compose.resources.StringResource
import pomodoro.composeapp.generated.resources.menu_start_timer
import pomodoro.composeapp.generated.resources.menu_settings
import pomodoro.composeapp.generated.resources.menu_session
import pomodoro.composeapp.generated.resources.menu_restart_session
import pomodoro.composeapp.generated.resources.menu_quit
import pomodoro.composeapp.generated.resources.menu_pause_timer
import pomodoro.composeapp.generated.resources.menu_options
import pomodoro.composeapp.generated.resources.menu_new_focus
import pomodoro.composeapp.generated.resources.menu_help
import pomodoro.composeapp.generated.resources.menu_about
import pomodoro.composeapp.generated.resources.alert_tasks_unavailable
import pomodoro.composeapp.generated.resources.alert_notifications_title
import pomodoro.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.MenuBar
import dev.momotombo.app.mombodoro.data.FocusSummary
import dev.momotombo.app.mombodoro.data.Pomodoro
import dev.momotombo.app.mombodoro.data.PomodoroConfiguration
import dev.momotombo.app.mombodoro.presentation.components.CustomFocusDialog
import dev.momotombo.app.mombodoro.presentation.components.FocusTypeSelector
import dev.momotombo.app.mombodoro.presentation.components.NotificationAlert
import dev.momotombo.app.mombodoro.presentation.FocusTasksController
import dev.momotombo.app.mombodoro.presentation.NotificationSettingsAction
import dev.momotombo.app.mombodoro.presentation.NotificationSettingsState
import dev.momotombo.app.mombodoro.presentation.view.desktop.PomodoroDesktopLayout
import dev.momotombo.app.mombodoro.presentation.ui.theme.AppCanvas
import dev.momotombo.app.mombodoro.presentation.ui.theme.AppText
import dev.momotombo.app.mombodoro.presentation.ui.theme.appearance
import dev.momotombo.app.mombodoro.utils.CustomDialog
import kotlinx.coroutines.launch

@Composable
fun FrameWindowScope.PomodoroApp(
    timerState: PomodoroTimerState,
    taskController: FocusTasksController,
    todaySummary: FocusSummary?,
    onExit: () -> Unit,
    showNotificationAlert: Boolean,
    notificationSystemMessage: StringResource?,
    onDismissNotificationSystemMessage: () -> Unit,
    notificationSettings: NotificationSettingsState?,
    onNotificationAction: (NotificationSettingsAction) -> Unit,
) {
    var isShowDialog by remember { mutableStateOf(false) }
    var isShowSettingsDialog by remember { mutableStateOf(false) }
    var showCustomDialog by remember { mutableStateOf(false) }
    val taskScope = rememberCoroutineScope()
    fun selectFocusType(configuration: PomodoroConfiguration) {
        timerState.selectFocusType(configuration)
        isShowDialog = false
        isShowSettingsDialog = false
        showCustomDialog = false
    }

    fun showFocusTypeSelector() {
        timerState.clearSession()
        isShowDialog = false
        isShowSettingsDialog = false
        showCustomDialog = false
    }

    MenuBar {
        Menu(stringResource(Res.string.menu_session)) {
            Item(stringResource(Res.string.menu_new_focus), onClick = ::showFocusTypeSelector)
            Item(
                if (timerState.session?.isRunning == true) stringResource(Res.string.menu_pause_timer) else stringResource(Res.string.menu_start_timer),
                onClick = timerState::toggleRunning,
            )
            Item(stringResource(Res.string.menu_restart_session), onClick = timerState::restart)
            Separator()
            Item(stringResource(Res.string.menu_quit), onClick = onExit)
        }
        Menu(stringResource(Res.string.menu_options)) {
            Item(stringResource(Res.string.menu_settings), onClick = { if (timerState.session != null) isShowSettingsDialog = true })
        }
        Menu(stringResource(Res.string.menu_help)) {
            Item(stringResource(Res.string.menu_about), onClick = { isShowDialog = true })
        }
    }

    val activeSession = timerState.session

    MaterialTheme {
        val taskErrorMessage = taskController.errorMessage
        (taskErrorMessage ?: notificationSystemMessage)?.let { message ->
            NotificationAlert(
                isVisible = true,
                title = if (taskErrorMessage != null) stringResource(Res.string.alert_tasks_unavailable) else stringResource(Res.string.alert_notifications_title),
                message = stringResource(message),
                backgroundColor = AppCanvas,
                textColor = AppText,
                accentColor = Pomodoro.FOCUS.appearance.accent,
                onDismiss = {
                    if (taskErrorMessage != null) taskController.dismissError()
                    else onDismissNotificationSystemMessage()
                },
            )
        }

        val activeNotification = timerState.notification?.takeIf { showNotificationAlert }
        val activeNotificationText by produceState<NotificationText?>(null, activeNotification) {
            value = activeNotification?.resolveText()
        }
        if (activeNotification != null) activeNotificationText?.let { text ->
            NotificationAlert(
                isVisible = true,
                title = text.title,
                message = text.message,
                backgroundColor = AppCanvas,
                textColor = AppText,
                accentColor = activeNotification.phase.appearance.accent,
                onDismiss = timerState::dismissNotification,
            )
        }

        if (isShowDialog) {
            CustomDialog(
                textColor = AppText,
                backgroundColor = AppCanvas,
                onCloseDialog = { isShowDialog = false },
            )
        }

        if (activeSession == null) {
            FocusTypeSelector(
                onSelectPreset = ::selectFocusType,
                onCustomize = { showCustomDialog = true },
            )

            if (showCustomDialog) {
                CustomFocusDialog(
                    onDismiss = { showCustomDialog = false },
                    onConfirm = ::selectFocusType,
                )
            }
        } else {
            PomodoroDesktopLayout(
                session = activeSession,
                todaySummary = todaySummary,
                isShowSettingsDialog = isShowSettingsDialog,
                tasks = taskController.tasks,
                selectedTaskId = taskController.selectedTaskId,
                onPlayPause = timerState::toggleRunning,
                onSpeedChange = timerState::changeSpeed,
                onPhaseChange = timerState::switchPhase,
                onAddTask = { title -> taskScope.launch { taskController.add(title) } },
                onSelectTask = { id -> taskScope.launch { taskController.select(id) } },
                onToggleTask = { id -> taskScope.launch { taskController.toggleCompletion(id) } },
                onDeleteTask = { id -> taskScope.launch { taskController.delete(id) } },
                onSettingsToggle = { isShowSettingsDialog = it },
                onSaveSettings = timerState::saveSettings,
                notificationSettings = notificationSettings,
                onNotificationAction = onNotificationAction,
                onBackToFocusSelector = ::showFocusTypeSelector,
            )
        }
    }
}
