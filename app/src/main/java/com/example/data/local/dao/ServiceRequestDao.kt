package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.RequestSummaryItem
import com.example.data.local.entity.ServiceRequestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceRequestDao {
    @Query(
        """
        SELECT r.id, r.folio, r.service_id,
               s.title AS service_title, s.category AS service_category, s.reference_price,
               r.requester_id, req.full_name AS requester_name,
               s.provider_id, prov.full_name AS provider_name,
               r.description, r.preferred_schedule, r.location, r.status,
               r.final_amount, r.amount_note, r.payment_method, r.payment_status,
               r.payment_reference, r.payment_submitted_at, r.payment_confirmed_at,
               r.created_at, r.updated_at
        FROM service_requests r
        INNER JOIN services s ON s.id = r.service_id
        INNER JOIN users req ON req.id = r.requester_id
        INNER JOIN users prov ON prov.id = s.provider_id
        WHERE r.requester_id = :requesterId
        ORDER BY r.updated_at DESC
        """
    )
    fun observeRequesterRequests(requesterId: String): Flow<List<RequestSummaryItem>>

    @Query(
        """
        SELECT r.id, r.folio, r.service_id,
               s.title AS service_title, s.category AS service_category, s.reference_price,
               r.requester_id, req.full_name AS requester_name,
               s.provider_id, prov.full_name AS provider_name,
               r.description, r.preferred_schedule, r.location, r.status,
               r.final_amount, r.amount_note, r.payment_method, r.payment_status,
               r.payment_reference, r.payment_submitted_at, r.payment_confirmed_at,
               r.created_at, r.updated_at
        FROM service_requests r
        INNER JOIN services s ON s.id = r.service_id
        INNER JOIN users req ON req.id = r.requester_id
        INNER JOIN users prov ON prov.id = s.provider_id
        WHERE s.provider_id = :providerId
        ORDER BY r.updated_at DESC
        """
    )
    fun observeProviderRequests(providerId: String): Flow<List<RequestSummaryItem>>

    @Query(
        """
        SELECT r.id, r.folio, r.service_id,
               s.title AS service_title, s.category AS service_category, s.reference_price,
               r.requester_id, req.full_name AS requester_name,
               s.provider_id, prov.full_name AS provider_name,
               r.description, r.preferred_schedule, r.location, r.status,
               r.final_amount, r.amount_note, r.payment_method, r.payment_status,
               r.payment_reference, r.payment_submitted_at, r.payment_confirmed_at,
               r.created_at, r.updated_at
        FROM service_requests r
        INNER JOIN services s ON s.id = r.service_id
        INNER JOIN users req ON req.id = r.requester_id
        INNER JOIN users prov ON prov.id = s.provider_id
        WHERE r.id = :requestId
          AND (r.requester_id = :userId OR s.provider_id = :userId)
        LIMIT 1
        """
    )
    fun observeAuthorizedRequestDetail(requestId: String, userId: String): Flow<RequestSummaryItem?>

    @Query("SELECT * FROM service_requests WHERE id = :requestId LIMIT 1")
    suspend fun findById(requestId: String): ServiceRequestEntity?

    @Query("SELECT COUNT(*) FROM service_requests")
    suspend fun countAll(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(request: ServiceRequestEntity)

    @Query("UPDATE service_requests SET status = :newStatus, updated_at = :updatedAt WHERE id = :requestId")
    suspend fun updateStatus(requestId: String, newStatus: String, updatedAt: String): Int

    @Query(
        """
        UPDATE service_requests
        SET final_amount = :finalAmount,
            amount_note = :amountNote,
            updated_at = :updatedAt
        WHERE id = :requestId
        """
    )
    suspend fun updateFinalAmount(
        requestId: String,
        finalAmount: Double,
        amountNote: String?,
        updatedAt: String
    ): Int

    @Query(
        """
        UPDATE service_requests
        SET payment_method = :paymentMethod,
            payment_status = :paymentStatus,
            payment_reference = :paymentReference,
            payment_submitted_at = :submittedAt,
            updated_at = :updatedAt
        WHERE id = :requestId
        """
    )
    suspend fun submitPayment(
        requestId: String,
        paymentMethod: String,
        paymentStatus: String,
        paymentReference: String,
        submittedAt: String,
        updatedAt: String
    ): Int

    @Query(
        """
        UPDATE service_requests
        SET final_amount = :finalAmount,
            amount_note = :amountNote,
            payment_status = :paymentStatus,
            payment_confirmed_at = :confirmedAt,
            updated_at = :updatedAt
        WHERE id = :requestId
        """
    )
    suspend fun confirmPayment(
        requestId: String,
        finalAmount: Double,
        amountNote: String?,
        paymentStatus: String,
        confirmedAt: String,
        updatedAt: String
    ): Int
}
