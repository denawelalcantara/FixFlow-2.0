package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "app_notifications",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["user_id"], name = "idx_notifications_user")
    ]
)
data class AppNotificationEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "body")
    val body: String,

    @ColumnInfo(name = "type")
    val type: String, // "REQUEST", "PAYMENT", "PROMO"

    @ColumnInfo(name = "related_request_id")
    val relatedRequestId: String? = null,

    @ColumnInfo(name = "related_service_id")
    val relatedServiceId: String? = null,

    @ColumnInfo(name = "is_read")
    val isRead: Int = 0,

    @ColumnInfo(name = "is_pushed")
    val isPushed: Int = 0,

    @ColumnInfo(name = "created_at")
    val createdAt: String
)
