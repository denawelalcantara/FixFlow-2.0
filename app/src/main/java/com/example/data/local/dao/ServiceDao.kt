package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.ServiceEntity
import com.example.data.local.entity.ServiceWithProvider
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceDao {
    @Query(
        """
        SELECT s.id, s.provider_id, u.full_name AS provider_name,
               s.title, s.description, s.category, s.reference_price,
               s.discount_percent, s.promo_title, s.promo_valid_until,
               s.is_active, s.created_at, s.updated_at
        FROM services s
        INNER JOIN users u ON u.id = s.provider_id
        WHERE s.is_active = 1
        ORDER BY s.discount_percent DESC, s.created_at DESC
        """
    )
    fun observeActiveCatalog(): Flow<List<ServiceWithProvider>>

    @Query(
        """
        SELECT s.id, s.provider_id, u.full_name AS provider_name,
               s.title, s.description, s.category, s.reference_price,
               s.discount_percent, s.promo_title, s.promo_valid_until,
               s.is_active, s.created_at, s.updated_at
        FROM services s
        INNER JOIN users u ON u.id = s.provider_id
        WHERE s.id = :serviceId
        LIMIT 1
        """
    )
    fun observeServiceDetail(serviceId: String): Flow<ServiceWithProvider?>

    @Query(
        """
        SELECT s.id, s.provider_id, u.full_name AS provider_name,
               s.title, s.description, s.category, s.reference_price,
               s.discount_percent, s.promo_title, s.promo_valid_until,
               s.is_active, s.created_at, s.updated_at
        FROM services s
        INNER JOIN users u ON u.id = s.provider_id
        WHERE s.provider_id = :providerId
        ORDER BY s.updated_at DESC
        """
    )
    fun observeProviderServices(providerId: String): Flow<List<ServiceWithProvider>>

    @Query("SELECT * FROM services WHERE id = :serviceId LIMIT 1")
    suspend fun findById(serviceId: String): ServiceEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(service: ServiceEntity)

    @Query(
        """
        UPDATE services
        SET title = :title,
            description = :description,
            category = :category,
            reference_price = :referencePrice,
            discount_percent = :discountPercent,
            promo_title = :promoTitle,
            promo_valid_until = :promoValidUntil,
            is_active = :isActive,
            updated_at = :updatedAt
        WHERE id = :serviceId AND provider_id = :providerId
        """
    )
    suspend fun updateOwnedService(
        serviceId: String,
        providerId: String,
        title: String,
        description: String,
        category: String,
        referencePrice: Double,
        discountPercent: Int,
        promoTitle: String?,
        promoValidUntil: String?,
        isActive: Int,
        updatedAt: String
    ): Int

    @Query(
        """
        UPDATE services
        SET discount_percent = :discountPercent,
            promo_title = :promoTitle,
            promo_valid_until = :promoValidUntil,
            updated_at = :updatedAt
        WHERE id = :serviceId AND provider_id = :providerId
        """
    )
    suspend fun updateServiceOffer(
        serviceId: String,
        providerId: String,
        discountPercent: Int,
        promoTitle: String?,
        promoValidUntil: String?,
        updatedAt: String
    ): Int

    @Query(
        """
        UPDATE services
        SET is_active = :isActive,
            updated_at = :updatedAt
        WHERE id = :serviceId AND provider_id = :providerId
        """
    )
    suspend fun updateServiceStatus(
        serviceId: String,
        providerId: String,
        isActive: Int,
        updatedAt: String
    ): Int
}
