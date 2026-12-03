package dev.momotombo.app.mombodoro.presentation.components

import pomodoro.composeapp.generated.resources.cycle_progress
import dev.momotombo.app.mombodoro.presentation.displayTitle
import pomodoro.composeapp.generated.resources.start
import pomodoro.composeapp.generated.resources.speed_normal
import pomodoro.composeapp.generated.resources.speed_fast
import pomodoro.composeapp.generated.resources.pause
import pomodoro.composeapp.generated.resources.menu_start_timer
import pomodoro.composeapp.generated.resources.menu_pause_timer
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.momotombo.app.mombodoro.data.Pomodoro
import dev.momotombo.app.mombodoro.data.PomodoroSession
import dev.momotombo.app.mombodoro.data.TimerSpeed
import dev.momotombo.app.mombodoro.presentation.ui.theme.*
import org.jetbrains.compose.resources.painterResource
import pomodoro.composeapp.generated.resources.Res
import pomodoro.composeapp.generated.resources.ic_pause
import pomodoro.composeapp.generated.resources.ic_play

private val isFastForwardAvailable = System.getProperty("mombodoro.fastForward").toBoolean()

@Composable
fun PomodoroContent(
    session: PomodoroSession,
    ringSize: Dp,
    onPlayPause: () -> Unit,
    onSpeedChange: (TimerSpeed) -> Unit,
    onPhaseChange: (Pomodoro) -> Unit,
) {
    val appearance = session.phase.appearance
    val timerLeft = session.remainingSeconds
    val progress = timerLeft.toFloat() / session.configuration.durationFor(session.phase)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PhaseSelector(selectedPhase = session.phase, onPhaseChange = onPhaseChange)
        Spacer(Modifier.height(28.dp))
        Box(
            modifier = Modifier.size(ringSize),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.matchParentSize()) {
                val strokeWidth = 12.dp.toPx()
                val inset = strokeWidth / 2
                val arcSize = size.copy(width = size.width - strokeWidth, height = size.height - strokeWidth)
                drawArc(AppOutline, -90f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(strokeWidth))
                drawArc(
                    appearance.accent,
                    -90f,
                    360f * progress,
                    false,
                    Offset(inset, inset),
                    arcSize,
                    style = Stroke(strokeWidth, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%02d:%02d", timerLeft / 60, timerLeft % 60),
                    color = AppText,
                    fontFamily = GetFontPoppinsBold(),
                    fontSize = 82.sp,
                    lineHeight = 88.sp,
                )
                Surface(color = appearance.accent.copy(alpha = 0.12f), shape = RoundedCornerShape(100.dp)) {
                    Text(
                        text = session.phase.displayTitle(session.configuration.name),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        color = appearance.accent,
                        fontFamily = GetFontPoppinsSemiBold(),
                        fontSize = 13.sp,
                    )
                }
            }
        }
        CycleProgress(session.completedFocusSessions, session.configuration.cyclesBeforeLongBreak, appearance.accent)
        Spacer(Modifier.height(24.dp))
        TimerControls(session.isRunning, appearance.accent, session.speed, onPlayPause, onSpeedChange)
    }
}

@Composable
private fun PhaseSelector(selectedPhase: Pomodoro, onPhaseChange: (Pomodoro) -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(100.dp), border = BorderStroke(1.dp, AppOutline)) {
        Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Pomodoro.entries.forEach { phase ->
                val appearance = phase.appearance
                val selected = phase == selectedPhase
                Surface(
                    modifier = Modifier.clip(RoundedCornerShape(100.dp)).clickable { onPhaseChange(phase) },
                    color = if (selected) appearance.accent else Color.Transparent,
                    shape = RoundedCornerShape(100.dp),
                ) {
                    Text(
                        text = stringResource(appearance.title),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        color = if (selected) Color.White else AppMutedText,
                        fontFamily = GetFontPoppinsSemiBold(),
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun CycleProgress(completedPomodoros: Int, totalPomodoros: Int, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(Res.string.cycle_progress, completedPomodoros + 1, totalPomodoros),
            color = AppMutedText,
            fontFamily = GetFontPoppinsMedium(),
            fontSize = 13.sp
        )
        Spacer(Modifier.width(12.dp))
        repeat(totalPomodoros) { index ->
            Surface(
                modifier = Modifier.size(10.dp),
                color = if (index < completedPomodoros) accent else Color.Transparent,
                shape = CircleShape,
                border = BorderStroke(1.dp, if (index < completedPomodoros) accent else AppOutline),
            ) {}
            if (index < totalPomodoros - 1) Spacer(Modifier.width(8.dp))
        }
    }
}

@Composable
private fun TimerControls(
    isRunning: Boolean,
    accent: Color,
    speed: TimerSpeed,
    onPlayPause: () -> Unit,
    onSpeedChange: (TimerSpeed) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            modifier = Modifier.width(190.dp).height(58.dp),
            onClick = onPlayPause,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent),
        ) {
            Image(
                painter = painterResource(if (isRunning) Res.drawable.ic_pause else Res.drawable.ic_play),
                contentDescription = if (isRunning) stringResource(Res.string.menu_pause_timer) else stringResource(Res.string.menu_start_timer),
                colorFilter = ColorFilter.tint(Color.White),
            )
            Spacer(Modifier.width(10.dp))
            Text(if (isRunning) stringResource(Res.string.pause) else stringResource(Res.string.start), fontFamily = GetFontPoppinsSemiBold(), color = Color.White)
        }
        if (isFastForwardAvailable) Button(
            modifier = Modifier.height(58.dp),
            onClick = {
                onSpeedChange(if (speed == TimerSpeed.NORMAL) TimerSpeed.FAST else TimerSpeed.NORMAL)
            },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppOutline, contentColor = AppText),
        ) {
            Text(
                if (speed == TimerSpeed.FAST) stringResource(Res.string.speed_normal) else stringResource(Res.string.speed_fast),
                fontFamily = GetFontPoppinsSemiBold(),
            )
        }
    }
}
