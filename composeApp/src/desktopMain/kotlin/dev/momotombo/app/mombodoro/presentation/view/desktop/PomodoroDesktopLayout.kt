package dev.momotombo.app.mombodoro.presentation.view.desktop

import pomodoro.composeapp.generated.resources.show_tasks
import pomodoro.composeapp.generated.resources.select_task_hint
import pomodoro.composeapp.generated.resources.open_settings
import pomodoro.composeapp.generated.resources.hide_tasks
import pomodoro.composeapp.generated.resources.app_name
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import dev.momotombo.app.mombodoro.data.FocusSummary
import dev.momotombo.app.mombodoro.data.FocusTask
import dev.momotombo.app.mombodoro.data.Pomodoro
import dev.momotombo.app.mombodoro.data.PomodoroSession
import dev.momotombo.app.mombodoro.data.PomodoroConfiguration
import dev.momotombo.app.mombodoro.data.TimerSpeed
import dev.momotombo.app.mombodoro.presentation.NotificationSettingsAction
import dev.momotombo.app.mombodoro.presentation.NotificationSettingsState
import dev.momotombo.app.mombodoro.presentation.label
import dev.momotombo.app.mombodoro.presentation.components.PomodoroContent
import dev.momotombo.app.mombodoro.presentation.components.SelectedTaskControl
import dev.momotombo.app.mombodoro.presentation.components.SettingsPanel
import dev.momotombo.app.mombodoro.presentation.components.TasksPanel
import dev.momotombo.app.mombodoro.presentation.ui.theme.*
import org.jetbrains.compose.resources.painterResource
import pomodoro.composeapp.generated.resources.Res
import pomodoro.composeapp.generated.resources.ic_settings
import pomodoro.composeapp.generated.resources.ic_tasks

@Composable
fun PomodoroDesktopLayout(
    modifier: Modifier = Modifier,
    session: PomodoroSession,
    todaySummary: FocusSummary?,
    isShowSettingsDialog: Boolean,
    tasks: List<FocusTask>,
    selectedTaskId: Long?,
    onPlayPause: () -> Unit,
    onSpeedChange: (TimerSpeed) -> Unit,
    onPhaseChange: (Pomodoro) -> Unit,
    onAddTask: (String) -> Unit,
    onSelectTask: (Long) -> Unit,
    onToggleTask: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onSettingsToggle: (Boolean) -> Unit,
    onSaveSettings: (PomodoroConfiguration) -> Unit,
    notificationSettings: NotificationSettingsState?,
    onNotificationAction: (NotificationSettingsAction) -> Unit,
    onBackToFocusSelector: () -> Unit,
) {
    var showTasksPanel by remember { mutableStateOf(false) }
    val selectedTask = tasks.firstOrNull { it.id == selectedTaskId }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize().background(AppCanvas),
    ) {
        val compactLayout = maxWidth < 900.dp
        Column(Modifier.fillMaxSize()) {
            TopBar(
                configurationName = session.configuration.name,
                onChangeSession = onBackToFocusSelector,
                tasksOpen = showTasksPanel,
                onOpenTasks = {
                    showTasksPanel = !showTasksPanel
                    onSettingsToggle(false)
                },
                onOpenSettings = {
                    showTasksPanel = false
                    onSettingsToggle(true)
                },
            )
            if (compactLayout) {
                CompactWorkspace(
                    session = session,
                    todaySummary = todaySummary,
                    selectedTask = selectedTask,
                    onPlayPause = onPlayPause,
                    onSpeedChange = onSpeedChange,
                    onPhaseChange = onPhaseChange,
                    onCompleteSelectedTask = onToggleTask,
                )
            } else {
                WideWorkspace(
                    session = session,
                    todaySummary = todaySummary,
                    selectedTask = selectedTask,
                    tasksVisible = showTasksPanel,
                    onPlayPause = onPlayPause,
                    onSpeedChange = onSpeedChange,
                    onPhaseChange = onPhaseChange,
                    onCompleteSelectedTask = onToggleTask,
                )
            }
        }

        if (isShowSettingsDialog) {
            SettingsPanel(
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(420.dp),
                configuration = session.configuration,
                onClose = { onSettingsToggle(false) },
                onSave = onSaveSettings,
                notificationSettings = notificationSettings,
                onNotificationAction = onNotificationAction,
            )
        }

        if (showTasksPanel && compactLayout) {
            Dialog(onDismissRequest = { showTasksPanel = false }) {
                Surface(color = AppSurface, shape = RoundedCornerShape(24.dp)) {
                    TasksPanel(
                        tasks = tasks,
                        selectedTaskId = selectedTaskId,
                        onAddTask = onAddTask,
                        onSelectTask = onSelectTask,
                        onToggleTask = onToggleTask,
                        onDeleteTask = onDeleteTask,
                        onClose = { showTasksPanel = false },
                        modifier = Modifier.width(420.dp),
                    )
                }
            }
        }

        if (showTasksPanel && !compactLayout) {
            Surface(
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(420.dp),
                color = AppSurface,
                border = BorderStroke(1.dp, AppOutline),
            ) {
                TasksPanel(
                    tasks = tasks,
                    selectedTaskId = selectedTaskId,
                    onAddTask = onAddTask,
                    onSelectTask = onSelectTask,
                    onToggleTask = onToggleTask,
                    onDeleteTask = onDeleteTask,
                    onClose = { showTasksPanel = false },
                    modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
                )
            }
        }
    }
}

@Composable
private fun TopBar(
    configurationName: String,
    onChangeSession: () -> Unit,
    tasksOpen: Boolean,
    onOpenTasks: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth().height(76.dp).padding(horizontal = 32.dp),
    ) {
        Text(
            stringResource(Res.string.app_name),
            modifier = Modifier.align(Alignment.CenterStart),
            color = AppText,
            fontFamily = GetFontPoppinsSemiBold(),
            fontSize = 20.sp,
        )
        Button(
            modifier = Modifier.align(Alignment.Center),
            onClick = onChangeSession,
            colors = ButtonDefaults.buttonColors(containerColor = AppSurface, contentColor = AppText),
            border = BorderStroke(1.dp, AppOutline),
            shape = RoundedCornerShape(12.dp),
        ) { Text(configurationName, fontFamily = GetFontPoppinsMedium()) }
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskButton(isOpen = tasksOpen, onClick = onOpenTasks)
            Spacer(Modifier.width(12.dp))
            SettingsButton(onClick = onOpenSettings)
        }
    }
}

@Composable
private fun WideWorkspace(
    session: PomodoroSession,
    todaySummary: FocusSummary?,
    selectedTask: FocusTask?,
    tasksVisible: Boolean,
    onPlayPause: () -> Unit,
    onSpeedChange: (TimerSpeed) -> Unit,
    onPhaseChange: (Pomodoro) -> Unit,
    onCompleteSelectedTask: (Long) -> Unit,
) {
    BoxWithConstraints(
        Modifier.fillMaxSize(),
    ) {
        val sidePanelWidth = if (tasksVisible) 420.dp else 0.dp
        val workspaceWidth = minOf(maxWidth - sidePanelWidth - 68.dp, 980.dp)
        Box(
            modifier = Modifier.fillMaxSize().padding(end = sidePanelWidth),
            contentAlignment = Alignment.TopCenter,
        ) {
            TimerWorkspace(
                modifier = Modifier.width(workspaceWidth).fillMaxHeight().padding(bottom = 32.dp),
                session = session,
                todaySummary = todaySummary,
                selectedTask = selectedTask,
                onPlayPause = onPlayPause,
                onSpeedChange = onSpeedChange,
                onPhaseChange = onPhaseChange,
                onCompleteSelectedTask = onCompleteSelectedTask,
            )
        }
    }
}

@Composable
private fun CompactWorkspace(
    session: PomodoroSession,
    todaySummary: FocusSummary?,
    selectedTask: FocusTask?,
    onPlayPause: () -> Unit,
    onSpeedChange: (TimerSpeed) -> Unit,
    onPhaseChange: (Pomodoro) -> Unit,
    onCompleteSelectedTask: (Long) -> Unit,
) {
    TimerWorkspace(
        modifier = Modifier.fillMaxSize().padding(horizontal = 36.dp, vertical = 20.dp),
        session = session,
        todaySummary = todaySummary,
        selectedTask = selectedTask,
        onPlayPause = onPlayPause,
        onSpeedChange = onSpeedChange,
        onPhaseChange = onPhaseChange,
        onCompleteSelectedTask = onCompleteSelectedTask,
    )
}

@Composable
private fun TimerWorkspace(
    modifier: Modifier,
    session: PomodoroSession,
    todaySummary: FocusSummary?,
    selectedTask: FocusTask?,
    onPlayPause: () -> Unit,
    onSpeedChange: (TimerSpeed) -> Unit,
    onPhaseChange: (Pomodoro) -> Unit,
    onCompleteSelectedTask: (Long) -> Unit,
) {
    BoxWithConstraints(modifier) {
        val ringSize = minOf(maxWidth - 72.dp, maxHeight - 260.dp, 430.dp).coerceAtLeast(220.dp)
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            PomodoroContent(
                session = session,
                ringSize = ringSize,
                onPlayPause = onPlayPause,
                onSpeedChange = onSpeedChange,
                onPhaseChange = onPhaseChange,
            )
            todaySummary?.let { summary ->
                Text(
                    text = summary.label(),
                    modifier = Modifier.padding(top = 10.dp),
                    color = AppMutedText,
                    fontFamily = GetFontPoppinsMedium(),
                    fontSize = 13.sp,
                )
            }
            Spacer(Modifier.height(22.dp))
            if (selectedTask == null) {
                Text(
                    text = stringResource(Res.string.select_task_hint),
                    color = AppMutedText,
                    fontFamily = GetFontPoppinsMedium(),
                    fontSize = 14.sp,
                )
            } else {
                SelectedTaskControl(
                    title = selectedTask.title,
                    accent = session.phase.appearance.accent,
                    onComplete = { onCompleteSelectedTask(selectedTask.id) },
                )
            }
        }
    }
}

@Composable
private fun SettingsButton(onClick: () -> Unit) {
    Button(
        modifier = Modifier.width(44.dp).height(44.dp),
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = AppSurface, contentColor = AppText),
        border = BorderStroke(1.dp, AppOutline),
        shape = RoundedCornerShape(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp),
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_settings),
            contentDescription = stringResource(Res.string.open_settings),
            colorFilter = ColorFilter.tint(AppText),
        )
    }
}

@Composable
private fun TaskButton(isOpen: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.width(44.dp).height(44.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isOpen) AppText else AppSurface,
            contentColor = if (isOpen) Color.White else AppText,
        ),
        border = BorderStroke(1.dp, AppOutline),
        shape = RoundedCornerShape(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp),
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_tasks),
            contentDescription = if (isOpen) stringResource(Res.string.hide_tasks) else stringResource(Res.string.show_tasks),
            colorFilter = ColorFilter.tint(if (isOpen) Color.White else AppText),
        )
    }
}
