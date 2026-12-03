package dev.momotombo.app.mombodoro

import pomodoro.composeapp.generated.resources.notification_test_message
import pomodoro.composeapp.generated.resources.notification_test_title
import pomodoro.composeapp.generated.resources.tray_tooltip_paused
import pomodoro.composeapp.generated.resources.tray_tooltip
import pomodoro.composeapp.generated.resources.menu_quit
import pomodoro.composeapp.generated.resources.tray_resume_timer
import pomodoro.composeapp.generated.resources.tray_stop_timer
import pomodoro.composeapp.generated.resources.tray_hide
import pomodoro.composeapp.generated.resources.tray_show
import pomodoro.composeapp.generated.resources.system_macos_stopped
import pomodoro.composeapp.generated.resources.system_notification_failed
import pomodoro.composeapp.generated.resources.system_notifications_denied
import pomodoro.composeapp.generated.resources.system_macos_start_failed
import pomodoro.composeapp.generated.resources.app_name
import dev.momotombo.app.mombodoro.presentation.resolveText
import dev.momotombo.app.mombodoro.presentation.displayTitle
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.*
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import dev.momotombo.app.mombodoro.data.FocusHistoryRepository
import dev.momotombo.app.mombodoro.data.FocusSummary
import dev.momotombo.app.mombodoro.data.FocusTaskRepository
import dev.momotombo.app.mombodoro.data.PomodoroSession
import dev.momotombo.app.mombodoro.data.TimerSessionRepository
import dev.momotombo.app.mombodoro.data.TimerSessionStore
import dev.momotombo.app.mombodoro.data.defaultDatabasePath
import dev.momotombo.app.mombodoro.presentation.FocusTasksController
import dev.momotombo.app.mombodoro.presentation.NotificationSettingsAction
import dev.momotombo.app.mombodoro.presentation.NotificationSettingsState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import pomodoro.composeapp.generated.resources.Res
import pomodoro.composeapp.generated.resources.mombo_app_icon
import pomodoro.composeapp.generated.resources.mombo_status_icon
import java.awt.Dimension
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.Duration.Companion.milliseconds

fun main() {
    if (System.getProperty("os.name") == "Mac OS X") {
        System.setProperty("apple.awt.application.name", "Mombodoro")
        System.getProperty("compose.application.resources.dir")?.let { System.setProperty("org.sqlite.lib.path", it) }
    }

    launchMombodoro()
}

private const val MinimumWindowWidth = 760
private const val MinimumWindowHeight = 720

private fun launchMombodoro() {
    val sessionStore = runCatching { TimerSessionRepository(defaultDatabasePath()) }.getOrNull()
    val savedSession = sessionStore?.let { store -> runCatching { store.load() }.getOrNull() }
    val historyStore = runCatching { FocusHistoryRepository(defaultDatabasePath()) }.getOrNull()
    application { MombodoroApplication(sessionStore, savedSession, historyStore) }
}

@Composable
private fun ApplicationScope.MombodoroApplication(
    sessionStore: TimerSessionStore?,
    savedSession: PomodoroSession?,
    historyStore: FocusHistoryRepository?,
) {
    val isMacOS = System.getProperty("os.name") == "Mac OS X"
    val windowState = rememberWindowState(size = DpSize(1280.dp, 820.dp))
    val trayState = rememberTrayState()
    val historyScope = rememberCoroutineScope()
    var todaySummary by remember { mutableStateOf<FocusSummary?>(null) }
    fun refreshTodaySummary() {
        if (historyStore == null) return
        historyScope.launch {
            val startOfToday = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
            todaySummary = withContext(Dispatchers.IO) {
                runCatching { historyStore.summarySince(startOfToday) }.getOrNull()
            }
        }
    }
    val timerState = remember {
        PomodoroTimerState(onFocusCompleted = { focusSeconds ->
            if (historyStore != null) historyScope.launch {
                withContext(Dispatchers.IO) { runCatching { historyStore.record(focusSeconds, Instant.now()) } }
                refreshTodaySummary()
            }
        }).apply { savedSession?.let(::restore) }
    }
    LaunchedEffect(historyStore) { refreshTodaySummary() }
    val taskController = remember { FocusTasksController() }
    var isWindowActive by remember { mutableStateOf(false) }
    var shouldActivateWindow by remember { mutableStateOf(false) }
    val macMenuBarHostStart = remember {
        if (isMacOS) MacMenuBarHost.start() else null
    }
    val macMenuBarHost = macMenuBarHostStart?.getOrNull()
    var isMacMenuBarAvailable by remember { mutableStateOf(macMenuBarHost != null) }
    var notificationSystemMessage by remember {
        mutableStateOf(if (macMenuBarHostStart?.isFailure == true) Res.string.system_macos_start_failed else null)
    }
    val testNotificationTitle = stringResource(Res.string.notification_test_title)
    val testNotificationMessage = stringResource(Res.string.notification_test_message)
    var notificationSettings by remember {
        mutableStateOf(
            if (!isMacOS) null
            else NotificationSettingsState(
                permission = if (isMacMenuBarAvailable) MacNotificationStatus.Checking else null,
                test = if (macMenuBarHostStart?.isFailure == true) {
                    MacNotificationTestStatus.Failed
                } else {
                    MacNotificationTestStatus.Idle
                },
            )
        )
    }

    DisposableEffect(macMenuBarHost) {
        onDispose { macMenuBarHost?.close() }
    }

    if (sessionStore != null) {
        LaunchedEffect(timerState) {
            snapshotFlow { timerState.session?.let { if (it.isRunning) it.copy(remainingSeconds = 0) else it } }
                .distinctUntilChanged()
                .collect {
                    val session = timerState.session
                    withContext(Dispatchers.IO) { runCatching { sessionStore.save(session) } }
                }
        }
        DisposableEffect(timerState) {
            onDispose { runCatching { sessionStore.save(timerState.session) } }
        }
    }

    LaunchedEffect(taskController) {
        taskController.load(withContext(Dispatchers.IO) { FocusTaskRepository.openDefault() })
    }

    SideEffect {
        if (isMacMenuBarAvailable) macMenuBarHost?.update(timerState.session)
    }

    LaunchedEffect(macMenuBarHost) {
        macMenuBarHost?.actions?.collect { action ->
            when (action) {
                MacMenuBarAction.Show -> {
                    windowState.isMinimized = false
                    shouldActivateWindow = true
                }
                MacMenuBarAction.Hide -> windowState.isMinimized = true
                MacMenuBarAction.Exit -> exitApplication()
                MacMenuBarAction.NotificationOpened -> {
                    timerState.dismissNotification()
                    windowState.isMinimized = false
                    shouldActivateWindow = true
                }

                MacMenuBarAction.NotificationPermissionGranted -> {
                    notificationSettings = notificationSettings?.copy(permission = MacNotificationStatus.Enabled)
                }

                MacMenuBarAction.NotificationPermissionDenied -> {
                    notificationSettings = notificationSettings?.copy(permission = MacNotificationStatus.Disabled)
                    notificationSystemMessage = Res.string.system_notifications_denied
                }

                MacMenuBarAction.NotificationDeliveryFailed -> {
                    notificationSystemMessage = Res.string.system_notification_failed
                }

                MacMenuBarAction.NotificationTestDelivered -> {
                    notificationSettings = notificationSettings?.copy(
                        permission = MacNotificationStatus.Enabled,
                        test = MacNotificationTestStatus.Delivered,
                    )
                }

                MacMenuBarAction.NotificationTestDenied -> {
                    notificationSettings = notificationSettings?.copy(
                        permission = MacNotificationStatus.Disabled,
                        test = MacNotificationTestStatus.Denied,
                    )
                }

                MacMenuBarAction.NotificationTestFailed -> {
                    notificationSettings = notificationSettings?.copy(test = MacNotificationTestStatus.Failed)
                }

                MacMenuBarAction.HostFailed -> {
                    isMacMenuBarAvailable = false
                    macMenuBarHost.close()
                    notificationSettings = notificationSettings?.copy(
                        permission = null,
                        test = MacNotificationTestStatus.Failed,
                    )
                    notificationSystemMessage = Res.string.system_macos_stopped
                }
            }
        }
    }

    LaunchedEffect(timerState.notification?.requiresAttention) {
        MacDockBadge.update(timerState.notification?.requiresAttention == true)
    }

    LaunchedEffect(isWindowActive) {
        if (isWindowActive && timerState.notification?.requiresAttention == true) {
            timerState.dismissNotification()
        }
    }

    LaunchedEffect(timerState.session?.isRunning, timerState.session?.speed) {
        while (timerState.session?.isRunning == true) {
            val runningSession = timerState.session ?: break
            delay(runningSession.speed.delayMillis.milliseconds)
            if (timerState.session?.isRunning != true) break
            timerState.tick()
        }
    }

    LaunchedEffect(timerState.notification) {
        val notification = timerState.notification?.resolveText() ?: return@LaunchedEffect
        if (macMenuBarHost != null && isMacMenuBarAvailable) {
            macMenuBarHost.notify(notification.title, notification.message)
        } else {
            trayState.sendNotification(
                Notification(
                    title = notification.title,
                    message = notification.message,
                    type = Notification.Type.Info,
                )
            )
        }
    }

    if (!isMacMenuBarAvailable) {
        Tray(
            state = trayState,
            icon = painterResource(Res.drawable.mombo_status_icon),
            tooltip = timerState.session?.let { trayTooltip(it) } ?: stringResource(Res.string.app_name),
        ) {
            Item(stringResource(Res.string.tray_show), onClick = { windowState.isMinimized = false })
            Item(stringResource(Res.string.tray_hide), onClick = { windowState.isMinimized = true })
            Item(
                stringResource(
                    if (timerState.session?.isRunning == true) Res.string.tray_stop_timer else Res.string.tray_resume_timer
                ),
                enabled = timerState.session != null,
                onClick = timerState::toggleRunning,
            )
            Separator()
            Item(stringResource(Res.string.menu_quit), onClick = ::exitApplication)
        }
    }

    Window(
        state = windowState,
        onCloseRequest = { windowState.isMinimized = true },
        title = stringResource(Res.string.app_name),
        icon = painterResource(Res.drawable.mombo_app_icon),
    ) {
        DisposableEffect(window) {
            val listener = object : WindowAdapter() {
                override fun windowGainedFocus(event: WindowEvent) {
                    isWindowActive = true
                }

                override fun windowLostFocus(event: WindowEvent) {
                    isWindowActive = false
                }
            }
            window.addWindowFocusListener(listener)
            isWindowActive = window.isFocused
            onDispose { window.removeWindowFocusListener(listener) }
        }

        SideEffect {
            // AWT expects logical screen points; converting Compose dp to pixels here doubles
            // the minimum on Retina displays and pushes the layout outside the visible screen.
            window.minimumSize = Dimension(
                MinimumWindowWidth,
                MinimumWindowHeight,
            )
            if (shouldActivateWindow) {
                window.toFront()
                window.requestFocus()
                shouldActivateWindow = false
            }
        }

        PomodoroApp(
            timerState = timerState,
            taskController = taskController,
            todaySummary = todaySummary,
            onExit = ::exitApplication,
            showNotificationAlert = isWindowActive && !windowState.isMinimized,
            notificationSystemMessage = notificationSystemMessage,
            onDismissNotificationSystemMessage = { notificationSystemMessage = null },
            notificationSettings = notificationSettings,
            onNotificationAction = { action ->
                when (action) {
                    NotificationSettingsAction.Test -> {
                        if (macMenuBarHost != null && isMacMenuBarAvailable) {
                            notificationSettings = notificationSettings?.copy(
                                test = MacNotificationTestStatus.Testing
                            )
                            macMenuBarHost.testNotification(testNotificationTitle, testNotificationMessage)
                        } else {
                            notificationSettings = notificationSettings?.copy(
                                test = MacNotificationTestStatus.Failed
                            )
                        }
                    }

                    NotificationSettingsAction.OpenSystemSettings -> {
                        macMenuBarHost?.openNotificationSettings()
                    }
                }
            },
        )
    }
}

@Composable
private fun trayTooltip(session: PomodoroSession): String = stringResource(
    if (session.isRunning) Res.string.tray_tooltip else Res.string.tray_tooltip_paused,
    "%02d:%02d".format(session.remainingSeconds / 60, session.remainingSeconds % 60),
    session.phase.displayTitle(session.configuration.name),
)
