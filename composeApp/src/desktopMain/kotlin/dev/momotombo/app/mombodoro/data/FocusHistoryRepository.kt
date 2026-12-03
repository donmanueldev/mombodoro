package dev.momotombo.app.mombodoro.data

import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant

data class FocusSummary(val sessions: Int, val focusSeconds: Int)

class FocusHistoryRepository(private val databasePath: Path) {

    init {
        Files.createDirectories(databasePath.parent)
        connection().use { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS focus_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        completed_at INTEGER NOT NULL,
                        focus_seconds INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }
    }

    fun record(focusSeconds: Int, completedAt: Instant) {
        connection().use { connection ->
            connection.prepareStatement(
                "INSERT INTO focus_history (completed_at, focus_seconds) VALUES (?, ?)"
            ).use { statement ->
                statement.setLong(1, completedAt.toEpochMilli())
                statement.setInt(2, focusSeconds)
                statement.executeUpdate()
            }
        }
    }

    fun summarySince(start: Instant): FocusSummary = connection().use { connection ->
        connection.prepareStatement(
            "SELECT COUNT(*), COALESCE(SUM(focus_seconds), 0) FROM focus_history WHERE completed_at >= ?"
        ).use { statement ->
            statement.setLong(1, start.toEpochMilli())
            statement.executeQuery().use { row ->
                row.next()
                FocusSummary(sessions = row.getInt(1), focusSeconds = row.getInt(2))
            }
        }
    }

    private fun connection() = DriverManager.getConnection("jdbc:sqlite:${databasePath.toAbsolutePath()}")
}
