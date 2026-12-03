package dev.momotombo.app.mombodoro.presentation.components

import pomodoro.composeapp.generated.resources.duration_minutes
import pomodoro.composeapp.generated.resources.preset_custom
import pomodoro.composeapp.generated.resources.preset_short
import pomodoro.composeapp.generated.resources.preset_work
import pomodoro.composeapp.generated.resources.preset_study
import pomodoro.composeapp.generated.resources.preset_pomodoro
import org.jetbrains.compose.resources.StringResource
import pomodoro.composeapp.generated.resources.selector_title
import pomodoro.composeapp.generated.resources.phase_short_break
import pomodoro.composeapp.generated.resources.phase_long_break
import pomodoro.composeapp.generated.resources.phase_focus
import pomodoro.composeapp.generated.resources.cycles
import pomodoro.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.momotombo.app.mombodoro.data.PomodoroConfiguration
import dev.momotombo.app.mombodoro.presentation.ui.theme.AppCanvas
import dev.momotombo.app.mombodoro.presentation.ui.theme.AppText
import dev.momotombo.app.mombodoro.presentation.ui.theme.GetFontPoppinsMedium
import dev.momotombo.app.mombodoro.presentation.ui.theme.GetFontPoppinsSemiBold

private class FocusPreset(
    val name: StringResource,
    val focusMinutes: Int,
    val shortBreakMinutes: Int,
    val longBreakMinutes: Int,
    val cycles: Int,
) {
    fun configuration(name: String) =
        PomodoroConfiguration(name, focusMinutes * 60, shortBreakMinutes * 60, longBreakMinutes * 60, cycles)
}

private val FocusPresets = listOf(
    FocusPreset(Res.string.preset_pomodoro, 25, 5, 15, 4),
    FocusPreset(Res.string.preset_study, 50, 10, 30, 3),
    FocusPreset(Res.string.preset_work, 45, 5, 15, 4),
    FocusPreset(Res.string.preset_short, 15, 3, 10, 5),
)

@Composable
fun FocusTypeSelector(
    onSelectPreset: (PomodoroConfiguration) -> Unit,
    onCustomize: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(AppCanvas),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.width(minOf(maxWidth - 64.dp, 900.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            Text(
                text = stringResource(Res.string.selector_title),
                fontFamily = GetFontPoppinsSemiBold(),
                fontSize = 24.sp,
                color = AppText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            FocusPresets.forEach { preset ->
                val configuration = preset.configuration(stringResource(preset.name))
                FocusTypeCard(configuration = configuration, onClick = { onSelectPreset(configuration) })
            }

            Button(
                onClick = onCustomize,
                colors = ButtonDefaults.buttonColors(containerColor = AppText),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            ) {
                Text(
                    text = stringResource(Res.string.preset_custom),
                    fontFamily = GetFontPoppinsMedium(),
                    fontSize = 16.sp,
                    color = AppCanvas,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun FocusTypeCard(configuration: PomodoroConfiguration, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick,
            ),
        shape = RoundedCornerShape(12.dp),
        color = AppCanvas,
        border = BorderStroke(1.dp, AppText.copy(alpha = 0.2f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = configuration.name,
                fontFamily = GetFontPoppinsSemiBold(),
                fontSize = 18.sp,
                color = AppText,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TimeInfoItem(label = stringResource(Res.string.phase_focus), value = stringResource(Res.string.duration_minutes, configuration.focusSeconds / 60), textColor = AppText)
                TimeInfoItem(label = stringResource(Res.string.phase_short_break), value = stringResource(Res.string.duration_minutes, configuration.shortBreakSeconds / 60), textColor = AppText)
                TimeInfoItem(label = stringResource(Res.string.phase_long_break), value = stringResource(Res.string.duration_minutes, configuration.longBreakSeconds / 60), textColor = AppText)
                TimeInfoItem(label = stringResource(Res.string.cycles), value = "${configuration.cyclesBeforeLongBreak}", textColor = AppText)
            }
        }
    }
}
