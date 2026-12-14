package com.example.data.local.entity

import androidx.room.ColumnInfo

data class ServiceWithProvider(
    @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "provider_id") val providerId: String,
    @ColumnInfo(name = "provider_name") val providerName: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "description") val description: String,
    @ColumnInfo(name = "category") val category: String,
    @ColumnInfo(name = "reference_price") val referencePrice: Double,
    @ColumnInfo(name = "discount_percent") val discountPercent: Int = 0,
    @ColumnInfo(name = "promo_title") val promoTitle: String? = null,
    @ColumnInfo(name = "promo_valid_until") val promoValidUntil: String? = null,
    @ColumnInfo(name = "is_active") val isActive: Int,
    @ColumnInfo(name = "created_at") val createdAt: String,
    @ColumnInfo(name = "updated_at") val updatedAt: String
) {
    val active: Boolean get() = isActive == 1
    val hasDiscount: Boolean get() = discountPercent in 1..90
    val discountedPrice: Double
        get() = if (hasDiscount) referencePrice * (1.0 - discountPercent / 100.0) else referencePrice
}

data class RequestSummaryItem(
    @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "folio") val folio: String,
    @ColumnInfo(name = "service_id") val serviceId: String,
    @ColumnInfo(name = "service_title") val serviceTitle: String,
    @ColumnInfo(name = "service_category") val serviceCategory: String,
    @ColumnInfo(name = "reference_price") val referencePrice: Double,
    @ColumnInfo(name = "requester_id") val requesterId: String,
    @ColumnInfo(name = "requester_name") val requesterName: String,
    @ColumnInfo(name = "provider_id") val providerId: String,
    @ColumnInfo(name = "provider_name") val providerName: String,
    @ColumnInfo(name = "description") val description: String,
    @ColumnInfo(name = "preferred_schedule") val preferredSchedule: String?,
    @ColumnInfo(name = "location") val location: String?,
    @ColumnInfo(name = "status") val status: String,
    @ColumnInfo(name = "final_amount") val finalAmount: Double,
    @ColumnInfo(name = "amount_note") val amountNote: String?,
    @ColumnInfo(name = "payment_method") val paymentMethod: String?,
    @ColumnInfo(name = "payment_status") val paymentStatus: String,
    @ColumnInfo(name = "payment_reference") val paymentReference: String?,
    @ColumnInfo(name = "payment_submitted_at") val paymentSubmittedAt: String?,
    @ColumnInfo(name = "payment_confirmed_at") val paymentConfirmedAt: String?,
    @ColumnInfo(name = "created_at") val createdAt: String,
    @ColumnInfo(name = "updated_at") val updatedAt: String
) {
    val statusEnum: RequestStatus get() = RequestStatus.fromDb(status)
    val paymentMethodEnum: PaymentMethod? get() = PaymentMethod.fromDb(paymentMethod)
    val paymentStatusEnum: PaymentStatus get() = PaymentStatus.fromDb(paymentStatus)
    val effectiveAmount: Double get() = if (finalAmount > 0.0) finalAmount else referencePrice
}

data class RequestHistoryItem(
    @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "request_id") val requestId: String,
    @ColumnInfo(name = "event_number") val eventNumber: Int,
    @ColumnInfo(name = "previous_status") val previousStatus: String?,
    @ColumnInfo(name = "new_status") val newStatus: String,
    @ColumnInfo(name = "changed_by_user_id") val changedByUserId: String,
    @ColumnInfo(name = "changed_by_name") val changedByName: String,
    @ColumnInfo(name = "changed_by_role") val changedByRole: String,
    @ColumnInfo(name = "changed_at") val changedAt: String,
    @ColumnInfo(name = "note") val note: String?
)
