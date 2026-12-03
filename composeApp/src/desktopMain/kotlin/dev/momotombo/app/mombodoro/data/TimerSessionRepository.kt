package dev.momotombo.app.mombodoro.data

import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager

interface TimerSessionStore {
    fun load(): PomodoroSession?
    fun save(session: PomodoroSession?)
}

class TimerSessionRepository(private val databasePath: Path) : TimerSessionStore {

    init {
        Files.createDirectories(databasePath.parent)
        connection().use { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS timer_session (
                        id INTEGER PRIMARY KEY CHECK (id = 1),
                        name TEXT NOT NULL,
                        focus_seconds INTEGER NOT NULL,
                        short_break_seconds INTEGER NOT NULL,
                        long_break_seconds INTEGER NOT NULL,
                        cycles_before_long_break INTEGER NOT NULL,
                        auto_start_next_phase INTEGER NOT NULL DEFAULT 0,
                        phase TEXT NOT NULL,
                        remaining_seconds INTEGER NOT NULL,
                        completed_focus_sessions INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }
    }

    override fun load(): PomodoroSession? = connection().use { connection ->
        connection.prepareStatement("SELECT * FROM timer_session WHERE id = 1").use { statement ->
            statement.executeQuery().use { row ->
                if (!row.next()) return@use null
                runCatching {
                    PomodoroSession(
                        configuration = PomodoroConfiguration(
                            name = row.getString("name"),
                            focusSeconds = row.getInt("focus_seconds"),
                            shortBreakSeconds = row.getInt("short_break_seconds"),
                            longBreakSeconds = row.getInt("long_break_seconds"),
                            cyclesBeforeLongBreak = row.getInt("cycles_before_long_break"),
                            autoStartNextPhase = row.getBoolean("auto_start_next_phase"),
                        ),
                        phase = Pomodoro.valueOf(row.getString("phase")),
                        remainingSeconds = row.getInt("remaining_seconds"),
                        completedFocusSessions = row.getInt("completed_focus_sessions"),
                        isRunning = false,
                    )
                }.getOrNull()?.takeIf { session ->
                    session.remainingSeconds in 1..session.configuration.durationFor(session.phase) &&
                        session.completedFocusSessions in 0 until session.configuration.cyclesBeforeLongBreak
                }
            }
        }
    }

    override fun save(session: PomodoroSession?) {
        connection().use { connection ->
            if (session == null) {
                connection.createStatement().use { it.executeUpdate("DELETE FROM timer_session") }
                return
            }
            connection.prepareStatement(
                """
                INSERT OR REPLACE INTO timer_session (
                    id, name, focus_seconds, short_break_seconds, long_break_seconds,
                    cycles_before_long_break, auto_start_next_phase, phase, remaining_seconds,
                    completed_focus_sessions
                ) VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent()
            ).use { statement ->
                val configuration = session.configuration
                statement.setString(1, configuration.name)
                statement.setInt(2, configuration.focusSeconds)
                statement.setInt(3, configuration.shortBreakSeconds)
                statement.setInt(4, configuration.longBreakSeconds)
                statement.setInt(5, configuration.cyclesBeforeLongBreak)
                statement.setBoolean(6, configuration.autoStartNextPhase)
                statement.setString(7, session.phase.name)
                statement.setInt(8, session.remainingSeconds)
                statement.setInt(9, session.completedFocusSessions)
                statement.executeUpdate()
            }
        }
    }

    private fun connection() = DriverManager.getConnection("jdbc:sqlite:${databasePath.toAbsolutePath()}")
}
