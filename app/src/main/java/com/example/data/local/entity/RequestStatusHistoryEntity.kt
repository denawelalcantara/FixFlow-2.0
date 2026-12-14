package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "request_status_history",
    foreignKeys = [
        ForeignKey(
            entity = ServiceRequestEntity::class,
            parentColumns = ["id"],
            childColumns = ["request_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["changed_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["request_id", "event_number"], unique = true, name = "idx_history_request_event"),
        Index(value = ["changed_by_user_id"], name = "idx_history_changed_by")
    ]
)
data class RequestStatusHistoryEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "request_id")
    val requestId: String,

    @ColumnInfo(name = "event_number")
    val eventNumber: Int,

    @ColumnInfo(name = "previous_status")
    val previousStatus: String?,

    @ColumnInfo(name = "new_status")
    val newStatus: String,

    @ColumnInfo(name = "changed_by_user_id")
    val changedByUserId: String,

    @ColumnInfo(name = "changed_at")
    val changedAt: String,

    @ColumnInfo(name = "note")
    val note: String?
)
