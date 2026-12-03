package dev.momotombo.app.mombodoro.presentation.components

import pomodoro.composeapp.generated.resources.settings_title
import pomodoro.composeapp.generated.resources.settings_subtitle
import pomodoro.composeapp.generated.resources.settings_short_break_minutes
import pomodoro.composeapp.generated.resources.settings_send_test
import pomodoro.composeapp.generated.resources.settings_save_note
import pomodoro.composeapp.generated.resources.settings_notifications_hint
import pomodoro.composeapp.generated.resources.settings_notifications
import pomodoro.composeapp.generated.resources.settings_long_break_minutes
import pomodoro.composeapp.generated.resources.settings_focus_minutes
import pomodoro.composeapp.generated.resources.settings_durations
import pomodoro.composeapp.generated.resources.settings_before_long_break
import pomodoro.composeapp.generated.resources.settings_auto_start
import pomodoro.composeapp.generated.resources.save
import pomodoro.composeapp.generated.resources.open_settings
import pomodoro.composeapp.generated.resources.cycles
import pomodoro.composeapp.generated.resources.close
import pomodoro.composeapp.generated.resources.cancel
import pomodoro.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.momotombo.app.mombodoro.data.PomodoroConfiguration
import dev.momotombo.app.mombodoro.presentation.NotificationSettingsAction
import dev.momotombo.app.mombodoro.presentation.NotificationSettingsState
import dev.momotombo.app.mombodoro.presentation.ui.theme.AppCanvas
import dev.momotombo.app.mombodoro.presentation.ui.theme.AppMutedText
import dev.momotombo.app.mombodoro.presentation.ui.theme.AppOutline
import dev.momotombo.app.mombodoro.presentation.ui.theme.AppText
import dev.momotombo.app.mombodoro.presentation.ui.theme.GetFontPoppinsMedium
import dev.momotombo.app.mombodoro.presentation.ui.theme.GetFontPoppinsSemiBold

@Composable
fun SettingsPanel(
    configuration: PomodoroConfiguration,
    onClose: () -> Unit,
    onSave: (PomodoroConfiguration) -> Unit,
    notificationSettings: NotificationSettingsState?,
    onNotificationAction: (NotificationSettingsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by remember(configuration) { mutableStateOf(configuration) }

    Surface(modifier = modifier, color = Color.White, shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp)) {
        Column(Modifier.padding(28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Res.string.settings_title), color = AppText, fontFamily = GetFontPoppinsSemiBold(), fontSize = 21.sp)
                    Text(stringResource(Res.string.settings_subtitle), color = AppMutedText, fontFamily = GetFontPoppinsMedium(), fontSize = 13.sp)
                }
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = AppCanvas, contentColor = AppText),
                    shape = RoundedCornerShape(10.dp),
                ) { Text(stringResource(Res.string.close)) }
            }
            HorizontalDivider(Modifier.padding(vertical = 24.dp), color = AppOutline)
            Text(stringResource(Res.string.settings_durations), color = AppText, fontFamily = GetFontPoppinsSemiBold(), fontSize = 14.sp)
            Spacer(Modifier.height(14.dp))
            TimeSettingItem(stringResource(Res.string.settings_focus_minutes), draft.focusSeconds / 60, AppText, onValueChange = { value ->
                draft = draft.copy(focusSeconds = value * 60)
            })
            Spacer(Modifier.height(16.dp))
            TimeSettingItem(stringResource(Res.string.settings_short_break_minutes), draft.shortBreakSeconds / 60, AppText, onValueChange = { value ->
                draft = draft.copy(shortBreakSeconds = value * 60)
            })
            Spacer(Modifier.height(16.dp))
            TimeSettingItem(stringResource(Res.string.settings_long_break_minutes), draft.longBreakSeconds / 60, AppText, onValueChange = { value ->
                draft = draft.copy(longBreakSeconds = value * 60)
            })
            HorizontalDivider(Modifier.padding(vertical = 24.dp), color = AppOutline)
            Text(stringResource(Res.string.cycles), color = AppText, fontFamily = GetFontPoppinsSemiBold(), fontSize = 14.sp)
            Spacer(Modifier.height(14.dp))
            TimeSettingItem(stringResource(Res.string.settings_before_long_break), draft.cyclesBeforeLongBreak, AppText, onValueChange = { value ->
                draft = draft.copy(cyclesBeforeLongBreak = value)
            }, minValue = 1, maxValue = 10)
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().toggleable(
                    value = draft.autoStartNextPhase,
                    role = Role.Switch,
                    onValueChange = { draft = draft.copy(autoStartNextPhase = it) },
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(Res.string.settings_auto_start),
                    modifier = Modifier.weight(1f),
                    color = AppText,
                    fontFamily = GetFontPoppinsMedium(),
                    fontSize = 14.sp,
                )
                Switch(
                    checked = draft.autoStartNextPhase,
                    onCheckedChange = null,
                    colors = SwitchDefaults.colors(checkedTrackColor = AppText),
                )
            }
            if (notificationSettings != null) {
                HorizontalDivider(Modifier.padding(vertical = 24.dp), color = AppOutline)
                Text(stringResource(Res.string.settings_notifications), color = AppText, fontFamily = GetFontPoppinsSemiBold(), fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(Res.string.settings_notifications_hint),
                    color = AppMutedText,
                    fontFamily = GetFontPoppinsMedium(),
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(notificationSettings.permissionLabel),
                        modifier = Modifier.weight(1f),
                        color = AppText,
                        fontFamily = GetFontPoppinsSemiBold(),
                        fontSize = 13.sp,
                    )
                    TextButton(
                        enabled = notificationSettings.canTest,
                        onClick = { onNotificationAction(NotificationSettingsAction.Test) },
                        colors = ButtonDefaults.textButtonColors(contentColor = AppText),
                    ) { Text(stringResource(Res.string.settings_send_test), fontFamily = GetFontPoppinsSemiBold()) }
                }
                notificationSettings.testResultLabel?.let { result ->
                    Text(
                        stringResource(result),
                        color = AppText,
                        fontFamily = GetFontPoppinsSemiBold(),
                        fontSize = 12.sp,
                    )
                }
                if (notificationSettings.shouldOfferSystemSettings) {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onNotificationAction(NotificationSettingsAction.OpenSystemSettings) },
                        colors = ButtonDefaults.buttonColors(containerColor = AppCanvas, contentColor = AppText),
                    ) { Text(stringResource(Res.string.open_settings), fontFamily = GetFontPoppinsSemiBold()) }
                }
            }
            Surface(modifier = Modifier.fillMaxWidth().padding(top = 24.dp), color = AppCanvas, shape = RoundedCornerShape(12.dp)) {
                Text(
                    stringResource(Res.string.settings_save_note),
                    modifier = Modifier.padding(14.dp),
                    color = AppMutedText,
                    fontFamily = GetFontPoppinsMedium(),
                    fontSize = 12.sp,
                )
            }
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = AppCanvas, contentColor = AppText),
                ) { Text(stringResource(Res.string.cancel), fontFamily = GetFontPoppinsSemiBold()) }
                Button(
                    modifier = Modifier.weight(1.4f),
                    onClick = {
                        onSave(draft)
                        onClose()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppText, contentColor = Color.White),
                ) { Text(stringResource(Res.string.save), fontFamily = GetFontPoppinsSemiBold()) }
            }
        }
    }
}
