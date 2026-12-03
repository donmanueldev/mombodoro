package dev.momotombo.app.mombodoro.presentation.components

import pomodoro.composeapp.generated.resources.complete_task_named
import pomodoro.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.momotombo.app.mombodoro.presentation.ui.theme.GetFontPoppinsMedium

@Composable
fun SelectedTaskControl(title: String, accent: Color, onComplete: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.complete_task_named, title)
    Row(
        modifier = modifier.semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = false,
            onCheckedChange = { if (it) onComplete() },
            colors = CheckboxDefaults.colors(checkedColor = accent),
        )
        Text(
            text = title,
            modifier = Modifier.padding(start = 4.dp),
            color = accent,
            fontFamily = GetFontPoppinsMedium(),
            fontSize = 14.sp,
        )
    }
}
