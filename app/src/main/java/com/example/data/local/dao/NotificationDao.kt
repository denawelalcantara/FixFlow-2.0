package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.AppNotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Query(
        """
        SELECT * FROM app_notifications
        WHERE user_id = :userId
        ORDER BY created_at DESC
        """
    )
    fun observeUserNotifications(userId: String): Flow<List<AppNotificationEntity>>

    @Query(
        """
        SELECT * FROM app_notifications
        WHERE user_id = :userId AND is_pushed = 0
        ORDER BY created_at ASC
        """
    )
    suspend fun getUnpushedNotifications(userId: String): List<AppNotificationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: AppNotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notifications: List<AppNotificationEntity>)

    @Query("UPDATE app_notifications SET is_pushed = 1 WHERE id IN (:ids)")
    suspend fun markPushed(ids: List<String>)

    @Query("UPDATE app_notifications SET is_read = 1 WHERE id = :notificationId AND user_id = :userId")
    suspend fun markRead(notificationId: String, userId: String)

    @Query("UPDATE app_notifications SET is_read = 1 WHERE user_id = :userId")
    suspend fun markAllRead(userId: String)
}
