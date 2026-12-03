package dev.momotombo.app.mombodoro.presentation.components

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

private val FocusPresets = listOf(
    PomodoroConfiguration("Pomodoro", 25 * 60, 5 * 60, 15 * 60, 4),
    PomodoroConfiguration("Estudio", 50 * 60, 10 * 60, 30 * 60, 3),
    PomodoroConfiguration("Trabajo", 45 * 60, 5 * 60, 15 * 60, 4),
    PomodoroConfiguration("Sesión Corta", 15 * 60, 3 * 60, 10 * 60, 5),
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
                text = "Selecciona un tipo de enfoque",
                fontFamily = GetFontPoppinsSemiBold(),
                fontSize = 24.sp,
                color = AppText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            FocusPresets.forEach { preset ->
                FocusTypeCard(configuration = preset, onClick = { onSelectPreset(preset) })
            }

            Button(
                onClick = onCustomize,
                colors = ButtonDefaults.buttonColors(containerColor = AppText),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            ) {
                Text(
                    text = "Personalizado",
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
                TimeInfoItem(label = "Enfoque", value = "${configuration.focusSeconds / 60} min", textColor = AppText)
                TimeInfoItem(label = "Descanso corto", value = "${configuration.shortBreakSeconds / 60} min", textColor = AppText)
                TimeInfoItem(label = "Descanso largo", value = "${configuration.longBreakSeconds / 60} min", textColor = AppText)
                TimeInfoItem(label = "Ciclos", value = "${configuration.cyclesBeforeLongBreak}", textColor = AppText)
            }
        }
    }
}
