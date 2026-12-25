package com.github.gszp1.carassistant.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.github.gszp1.carassistant.notifications.NotificationChannels
import com.github.gszp1.carassistant.notifications.PendingNotification
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

@Entity(tableName = "notifications")
data class PendingNotificationEntity(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0,

    @ColumnInfo(name = "channel")
    val channel: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "message")
    val message: String,


    @ColumnInfo(name = "due_at")
    val dueAt: Long? = null,

    @ColumnInfo(name = "due_kilometers")
    val dueKilometers: Int? = null,
) {
    fun toPendingNotification(): PendingNotification? {
        val known = NotificationChannels.entries.firstOrNull { it.name == channel } ?: return null
        return PendingNotification(
            id = id,
            channel = known,
            title = title,
            message = message,
            dueAt = dueAt?.let(::toLocalDateTime),
            dueKilometers = dueKilometers,
        )
    }

    companion object {
        fun from(pending: PendingNotification): PendingNotificationEntity =
            PendingNotificationEntity(
                id = pending.id,
                channel = pending.channel.name,
                title = pending.title,
                message = pending.message,
                dueAt = pending.dueAt?.let(::toEpochMillis),
                dueKilometers = pending.dueKilometers,
            )

        private fun toEpochMillis(at: LocalDateTime): Long =
            at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        private fun toLocalDateTime(millis: Long): LocalDateTime =
            LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault())
    }
}
