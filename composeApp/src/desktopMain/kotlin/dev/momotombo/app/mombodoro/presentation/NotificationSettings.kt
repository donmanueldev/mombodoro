package dev.momotombo.app.mombodoro.presentation

import pomodoro.composeapp.generated.resources.test_failed
import pomodoro.composeapp.generated.resources.test_denied
import pomodoro.composeapp.generated.resources.test_delivered
import pomodoro.composeapp.generated.resources.test_sending
import pomodoro.composeapp.generated.resources.permission_unavailable
import pomodoro.composeapp.generated.resources.permission_checking
import pomodoro.composeapp.generated.resources.permission_disabled
import pomodoro.composeapp.generated.resources.permission_enabled
import pomodoro.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.StringResource
import dev.momotombo.app.mombodoro.MacNotificationStatus
import dev.momotombo.app.mombodoro.MacNotificationTestStatus

data class NotificationSettingsState(
    val permission: MacNotificationStatus?,
    val test: MacNotificationTestStatus,
) {
    val permissionLabel: StringResource
        get() = when (permission) {
            MacNotificationStatus.Enabled -> Res.string.permission_enabled
            MacNotificationStatus.Disabled -> Res.string.permission_disabled
            MacNotificationStatus.Checking -> Res.string.permission_checking
            null -> Res.string.permission_unavailable
        }

    val testResultLabel: StringResource?
        get() = when (test) {
            MacNotificationTestStatus.Idle -> null
            MacNotificationTestStatus.Testing -> Res.string.test_sending
            MacNotificationTestStatus.Delivered -> Res.string.test_delivered
            MacNotificationTestStatus.Denied -> Res.string.test_denied
            MacNotificationTestStatus.Failed -> Res.string.test_failed
        }

    val canTest: Boolean
        get() = permission != null &&
            permission != MacNotificationStatus.Checking &&
            test != MacNotificationTestStatus.Testing

    val shouldOfferSystemSettings: Boolean
        get() = permission == MacNotificationStatus.Disabled
}

enum class NotificationSettingsAction {
    Test,
    OpenSystemSettings,
}
