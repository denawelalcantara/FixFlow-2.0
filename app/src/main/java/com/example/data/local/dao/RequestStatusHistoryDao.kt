package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.RequestHistoryItem
import com.example.data.local.entity.RequestStatusHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RequestStatusHistoryDao {
    @Query(
        """
        SELECT h.id, h.request_id, h.event_number, h.previous_status, h.new_status,
               h.changed_by_user_id, u.full_name AS changed_by_name, u.role AS changed_by_role,
               h.changed_at, h.note
        FROM request_status_history h
        INNER JOIN users u ON u.id = h.changed_by_user_id
        INNER JOIN service_requests r ON r.id = h.request_id
        INNER JOIN services s ON s.id = r.service_id
        WHERE h.request_id = :requestId
          AND (r.requester_id = :userId OR s.provider_id = :userId)
        ORDER BY h.event_number ASC
        """
    )
    fun observeAuthorizedHistory(requestId: String, userId: String): Flow<List<RequestHistoryItem>>

    @Query("SELECT COALESCE(MAX(event_number), 0) FROM request_status_history WHERE request_id = :requestId")
    suspend fun maxEventNumber(requestId: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(event: RequestStatusHistoryEntity)
}
