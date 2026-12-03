package dev.momotombo.app.mombodoro.presentation

import dev.momotombo.app.mombodoro.data.FocusSummary

fun FocusSummary.label(): String {
    if (sessions == 0) return "Hoy: sin enfoques completados"
    val minutes = focusSeconds / 60
    val time = when {
        minutes < 60 -> "$minutes min"
        minutes % 60 == 0 -> "${minutes / 60} h"
        else -> "${minutes / 60} h ${minutes % 60} min"
    }
    return "Hoy: $sessions ${if (sessions == 1) "enfoque" else "enfoques"} · $time"
}
