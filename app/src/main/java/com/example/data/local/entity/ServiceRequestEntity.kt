package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "service_requests",
    foreignKeys = [
        ForeignKey(
            entity = ServiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["service_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["requester_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["folio"], unique = true, name = "idx_requests_folio"),
        Index(value = ["requester_id"], name = "idx_requests_requester"),
        Index(value = ["service_id"], name = "idx_requests_service")
    ]
)
data class ServiceRequestEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "folio")
    val folio: String,

    @ColumnInfo(name = "service_id")
    val serviceId: String,

    @ColumnInfo(name = "requester_id")
    val requesterId: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "preferred_schedule")
    val preferredSchedule: String?,

    @ColumnInfo(name = "location")
    val location: String?,

    @ColumnInfo(name = "status")
    val status: String = RequestStatus.PENDING.dbValue,

    @ColumnInfo(name = "final_amount")
    val finalAmount: Double = 0.0,

    @ColumnInfo(name = "amount_note")
    val amountNote: String? = null,

    @ColumnInfo(name = "payment_method")
    val paymentMethod: String? = null,

    @ColumnInfo(name = "payment_status")
    val paymentStatus: String = PaymentStatus.UNPAID.dbValue,

    @ColumnInfo(name = "payment_reference")
    val paymentReference: String? = null,

    @ColumnInfo(name = "payment_submitted_at")
    val paymentSubmittedAt: String? = null,

    @ColumnInfo(name = "payment_confirmed_at")
    val paymentConfirmedAt: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: String,

    @ColumnInfo(name = "updated_at")
    val updatedAt: String
)
