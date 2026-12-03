package dev.momotombo.app.mombodoro.presentation.ui.theme

import androidx.compose.ui.graphics.Color
import dev.momotombo.app.mombodoro.data.Pomodoro
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import pomodoro.composeapp.generated.resources.Res
import pomodoro.composeapp.generated.resources.ic_break
import pomodoro.composeapp.generated.resources.ic_focus
import pomodoro.composeapp.generated.resources.phase_focus
import pomodoro.composeapp.generated.resources.phase_long_break
import pomodoro.composeapp.generated.resources.phase_short_break

data class PhaseAppearance(
    val title: StringResource,
    val icon: DrawableResource,
    val accent: Color,
)

val AppCanvas = Color(0xFFFFFBF8)
val AppSurface = Color(0xFFFFFFFF)
val AppText = Color(0xFF331E1C)
val AppMutedText = Color(0xFF765F5C)
val AppOutline = Color(0xFFE9DCD8)
val AppFocusAccent = Color(0xFFB24B3F)

val Pomodoro.appearance: PhaseAppearance
    get() = when (this) {
        Pomodoro.FOCUS -> PhaseAppearance(Res.string.phase_focus, Res.drawable.ic_focus, AppFocusAccent)
        Pomodoro.BREAK -> PhaseAppearance(Res.string.phase_short_break, Res.drawable.ic_break, Color(0xFF397D78))
        Pomodoro.LONG_BREAK -> PhaseAppearance(Res.string.phase_long_break, Res.drawable.ic_break, Color(0xFF8E6D3E))
    }
