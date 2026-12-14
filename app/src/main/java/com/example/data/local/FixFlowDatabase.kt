package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.NotificationDao
import com.example.data.local.dao.RequestStatusHistoryDao
import com.example.data.local.dao.ServiceDao
import com.example.data.local.dao.ServiceRequestDao
import com.example.data.local.dao.UserDao
import com.example.data.local.entity.AppNotificationEntity
import com.example.data.local.entity.PaymentStatus
import com.example.data.local.entity.RequestStatus
import com.example.data.local.entity.RequestStatusHistoryEntity
import com.example.data.local.entity.ServiceCategory
import com.example.data.local.entity.ServiceEntity
import com.example.data.local.entity.ServiceRequestEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.UserRole

@Database(
    entities = [
        UserEntity::class,
        ServiceEntity::class,
        ServiceRequestEntity::class,
        RequestStatusHistoryEntity::class,
        AppNotificationEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class FixFlowDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun serviceDao(): ServiceDao
    abstract fun serviceRequestDao(): ServiceRequestDao
    abstract fun requestStatusHistoryDao(): RequestStatusHistoryDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: FixFlowDatabase? = null

        fun getInstance(context: Context): FixFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FixFlowDatabase::class.java,
                    "fixflow.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .addCallback(object : Callback() {
                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            db.execSQL("PRAGMA foreign_keys = ON;")
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object FixFlowSeeder {
    suspend fun seedIfEmpty(db: FixFlowDatabase) {
        val userDao = db.userDao()
        if (userDao.countUsers() > 0) return

        val serviceDao = db.serviceDao()
        val requestDao = db.serviceRequestDao()
        val historyDao = db.requestStatusHistoryDao()
        val notificationDao = db.notificationDao()

        val sofiaId = "usr-sofia-001"
        val carlosId = "usr-carlos-002"
        val elenaId = "usr-elena-003"
        val robertoId = "usr-roberto-004"

        val defaultPassHash = PasswordHasher.hash("123456")

        userDao.insert(
            UserEntity(
                id = sofiaId,
                fullName = "Sofía Mendoza Ríos",
                email = "sofia.mendoza@correo.com",
                passwordHash = defaultPassHash,
                role = UserRole.REQUESTER.dbValue,
                createdAt = "2026-08-14T14:20:00Z"
            )
        )
        userDao.insert(
            UserEntity(
                id = carlosId,
                fullName = "Carlos Méndez Torres",
                email = "carlos.mendez@correo.com",
                passwordHash = defaultPassHash,
                role = UserRole.SERVICE_PROVIDER.dbValue,
                createdAt = "2026-08-10T09:00:00Z"
            )
        )
        userDao.insert(
            UserEntity(
                id = elenaId,
                fullName = "Elena Vargas",
                email = "elena.vargas@correo.com",
                passwordHash = defaultPassHash,
                role = UserRole.SERVICE_PROVIDER.dbValue,
                createdAt = "2026-08-11T11:30:00Z"
            )
        )
        userDao.insert(
            UserEntity(
                id = robertoId,
                fullName = "Roberto Salinas",
                email = "roberto.salinas@correo.com",
                passwordHash = defaultPassHash,
                role = UserRole.SERVICE_PROVIDER.dbValue,
                createdAt = "2026-08-12T16:45:00Z"
            )
        )

        val svcAcId = "svc-ac-001"
        val svcElectricId = "svc-elec-002"
        val svcPcId = "svc-comp-003"
        val svcCamId = "svc-cam-004"
        val svcPlumbId = "svc-plumb-005"
        val svcWashId = "svc-wash-006"

        serviceDao.insert(
            ServiceEntity(
                id = svcAcId,
                providerId = carlosId,
                title = "Reparación de aire acondicionado",
                description = "Diagnóstico completo para equipos split e inverter. Incluye revisión de presión de gas refrigerante, limpieza profunda de serpentín y filtros, detección de fugas en tubería y verificación de consumo eléctrico.",
                category = ServiceCategory.CLIMATIZACION.label,
                referencePrice = 1500.0,
                discountPercent = 20,
                promoTitle = "Mantenimiento de temporada",
                promoValidUntil = "31 Dic",
                isActive = 1,
                createdAt = "2026-10-02T10:00:00Z",
                updatedAt = "2026-10-02T10:00:00Z"
            )
        )
        serviceDao.insert(
            ServiceEntity(
                id = svcElectricId,
                providerId = carlosId,
                title = "Instalación eléctrica residencial",
                description = "Revisión de tableros eléctricos, reemplazo de breakers, corrección de cortocircuitos, instalación de luminarias, tomacorrientes y cableado estructurado seguro bajo norma.",
                category = ServiceCategory.ELECTRICIDAD.label,
                referencePrice = 1200.0,
                isActive = 1,
                createdAt = "2026-10-03T12:00:00Z",
                updatedAt = "2026-10-03T12:00:00Z"
            )
        )
        serviceDao.insert(
            ServiceEntity(
                id = svcPcId,
                providerId = elenaId,
                title = "Soporte de computadoras",
                description = "Mantenimiento preventivo y correctivo de laptops y PC de escritorio. Cambio de pasta térmica, limpieza interna, optimización de sistema operativo, respaldo de datos y actualización a SSD.",
                category = ServiceCategory.COMPUTO.label,
                referencePrice = 1000.0,
                discountPercent = 15,
                promoTitle = "Optimización Express",
                promoValidUntil = "31 Dic",
                isActive = 1,
                createdAt = "2026-10-04T09:15:00Z",
                updatedAt = "2026-10-04T09:15:00Z"
            )
        )
        serviceDao.insert(
            ServiceEntity(
                id = svcCamId,
                providerId = elenaId,
                title = "Instalación de cámaras y redes",
                description = "Configuración integral de circuitos de videovigilancia CCTV/IP, acceso remoto desde celular, puntos de red Wi-Fi mesh y organización de cableado de red residencial o comercial.",
                category = ServiceCategory.COMPUTO.label,
                referencePrice = 2500.0,
                isActive = 1,
                createdAt = "2026-10-05T15:30:00Z",
                updatedAt = "2026-10-05T15:30:00Z"
            )
        )
        serviceDao.insert(
            ServiceEntity(
                id = svcPlumbId,
                providerId = robertoId,
                title = "Plomería y detección de fugas",
                description = "Detección precisa de filtraciones ocultas, reparación de tuberías, llaves mezcladoras, válvulas, bombas de agua y mantenimiento de drenajes en cocina y baño.",
                category = ServiceCategory.PLOMERIA.label,
                referencePrice = 1100.0,
                isActive = 1,
                createdAt = "2026-10-06T08:40:00Z",
                updatedAt = "2026-10-06T08:40:00Z"
            )
        )
        serviceDao.insert(
            ServiceEntity(
                id = svcWashId,
                providerId = robertoId,
                title = "Mantenimiento de lavadoras",
                description = "Revisión de tarjetas electrónicas, bombas de desagüe, rodamientos y limpieza de tina para lavadoras automáticas y secadoras de carga frontal o superior.",
                category = ServiceCategory.ELECTRODOMESTICOS.label,
                referencePrice = 1350.0,
                discountPercent = 10,
                promoTitle = "Descuento hogar",
                promoValidUntil = "28 Dic",
                isActive = 1,
                createdAt = "2026-10-07T11:20:00Z",
                updatedAt = "2026-10-07T11:20:00Z"
            )
        )

        val req1Id = "req-fx-101"
        val req2Id = "req-fx-102"
        val req3Id = "req-fx-103"

        requestDao.insert(
            ServiceRequestEntity(
                id = req1Id,
                folio = "#FX-101",
                serviceId = svcAcId,
                requesterId = sofiaId,
                description = "El aire acondicionado de la recámara principal enciende, pero no enfría y gotea agua por la parte frontal. Disponible por la tarde.",
                preferredSchedule = "Mañana entre 2:00 PM y 5:00 PM",
                location = "Ensanche Naco, Calle Fantino Falco #24",
                status = RequestStatus.PENDING.dbValue,
                finalAmount = 1200.0,
                amountNote = "Aplica promoción 20% OFF (Mantenimiento de temporada)",
                paymentStatus = PaymentStatus.UNPAID.dbValue,
                createdAt = "2026-12-13T15:10:00Z",
                updatedAt = "2026-12-13T15:10:00Z"
            )
        )
        historyDao.insert(
            RequestStatusHistoryEntity(
                id = "hist-101-1",
                requestId = req1Id,
                eventNumber = 1,
                previousStatus = null,
                newStatus = RequestStatus.PENDING.dbValue,
                changedByUserId = sofiaId,
                changedAt = "2026-12-13T15:10:00Z",
                note = "Solicitud creada por el solicitante y enviada al prestador."
            )
        )

        requestDao.insert(
            ServiceRequestEntity(
                id = req2Id,
                folio = "#FX-102",
                serviceId = svcPcId,
                requesterId = sofiaId,
                description = "Mi laptop se calienta mucho al abrir programas de diseño y hace ruido en el ventilador. Necesito limpieza interna y cambio de pasta térmica.",
                preferredSchedule = "Hoy entre 9:00 AM y 12:00 PM",
                location = "Bella Vista, Av. Sarasota #88",
                status = RequestStatus.IN_PROGRESS.dbValue,
                finalAmount = 850.0,
                amountNote = "Aplica promoción 15% OFF (Optimización Express)",
                paymentStatus = PaymentStatus.UNPAID.dbValue,
                createdAt = "2026-12-11T10:00:00Z",
                updatedAt = "2026-12-12T14:30:00Z"
            )
        )
        historyDao.insert(
            RequestStatusHistoryEntity(
                id = "hist-102-1",
                requestId = req2Id,
                eventNumber = 1,
                previousStatus = null,
                newStatus = RequestStatus.PENDING.dbValue,
                changedByUserId = sofiaId,
                changedAt = "2026-12-11T10:00:00Z",
                note = "Solicitud creada por el solicitante."
            )
        )
        historyDao.insert(
            RequestStatusHistoryEntity(
                id = "hist-102-2",
                requestId = req2Id,
                eventNumber = 2,
                previousStatus = RequestStatus.PENDING.dbValue,
                newStatus = RequestStatus.ACCEPTED.dbValue,
                changedByUserId = elenaId,
                changedAt = "2026-12-11T13:15:00Z",
                note = "Solicitud aceptada. Visita técnica confirmada."
            )
        )
        historyDao.insert(
            RequestStatusHistoryEntity(
                id = "hist-102-3",
                requestId = req2Id,
                eventNumber = 3,
                previousStatus = RequestStatus.ACCEPTED.dbValue,
                newStatus = RequestStatus.IN_PROGRESS.dbValue,
                changedByUserId = elenaId,
                changedAt = "2026-12-12T14:30:00Z",
                note = "Diagnóstico y mantenimiento en ejecución."
            )
        )

        requestDao.insert(
            ServiceRequestEntity(
                id = req3Id,
                folio = "#FX-103",
                serviceId = svcPlumbId,
                requesterId = sofiaId,
                description = "Fuga de agua debajo del fregadero de la cocina y llave de paso con goteo constante.",
                preferredSchedule = "10 Dec, 10:00 AM",
                location = "Piantini, Calle Agustín Lara #19",
                status = RequestStatus.COMPLETED.dbValue,
                finalAmount = 1450.0,
                amountNote = "Incluye reemplazo de válvula angular y empaque extra (+RD$ 350).",
                paymentStatus = PaymentStatus.UNPAID.dbValue,
                createdAt = "2026-12-09T09:00:00Z",
                updatedAt = "2026-12-10T16:40:00Z"
            )
        )
        historyDao.insert(
            RequestStatusHistoryEntity(
                id = "hist-103-1",
                requestId = req3Id,
                eventNumber = 1,
                previousStatus = null,
                newStatus = RequestStatus.PENDING.dbValue,
                changedByUserId = sofiaId,
                changedAt = "2026-12-09T09:00:00Z",
                note = "Solicitud creada por el solicitante."
            )
        )
        historyDao.insert(
            RequestStatusHistoryEntity(
                id = "hist-103-2",
                requestId = req3Id,
                eventNumber = 2,
                previousStatus = RequestStatus.PENDING.dbValue,
                newStatus = RequestStatus.ACCEPTED.dbValue,
                changedByUserId = robertoId,
                changedAt = "2026-12-09T11:20:00Z",
                note = "Solicitud aceptada por el prestador."
            )
        )
        historyDao.insert(
            RequestStatusHistoryEntity(
                id = "hist-103-3",
                requestId = req3Id,
                eventNumber = 3,
                previousStatus = RequestStatus.ACCEPTED.dbValue,
                newStatus = RequestStatus.IN_PROGRESS.dbValue,
                changedByUserId = robertoId,
                changedAt = "2026-12-10T14:00:00Z",
                note = "Reparación en curso."
            )
        )
        historyDao.insert(
            RequestStatusHistoryEntity(
                id = "hist-103-4",
                requestId = req3Id,
                eventNumber = 4,
                previousStatus = RequestStatus.IN_PROGRESS.dbValue,
                newStatus = RequestStatus.COMPLETED.dbValue,
                changedByUserId = robertoId,
                changedAt = "2026-12-10T16:40:00Z",
                note = "Trabajo completado. Monto final ajustado a RD$ 1,450 por válvula angular extra."
            )
        )

        // Initial seed notifications for both profiles so system notifications & bell work immediately
        notificationDao.insertAll(
            listOf(
                AppNotificationEntity(
                    id = "notif-sofia-1",
                    userId = sofiaId,
                    title = "Servicio completado (#FX-103)",
                    body = "Roberto Salinas completó Plomería y detección de fugas. Selecciona tu método de pago.",
                    type = "PAYMENT",
                    relatedRequestId = req3Id,
                    isRead = 0,
                    isPushed = 0,
                    createdAt = "2026-12-10T16:41:00Z"
                ),
                AppNotificationEntity(
                    id = "notif-sofia-2",
                    userId = sofiaId,
                    title = "¡20% OFF en Aire Acondicionado!",
                    body = "Carlos Méndez publicó la oferta Mantenimiento de temporada hasta el 31 Dic.",
                    type = "PROMO",
                    relatedServiceId = svcAcId,
                    isRead = 0,
                    isPushed = 0,
                    createdAt = "2026-12-13T16:00:00Z"
                ),
                AppNotificationEntity(
                    id = "notif-carlos-1",
                    userId = carlosId,
                    title = "Nueva solicitud #FX-101",
                    body = "Sofía Mendoza Ríos solicitó Reparación de aire acondicionado. Toca para responder.",
                    type = "REQUEST",
                    relatedRequestId = req1Id,
                    isRead = 0,
                    isPushed = 0,
                    createdAt = "2026-12-13T15:11:00Z"
                ),
                AppNotificationEntity(
                    id = "notif-elena-1",
                    userId = elenaId,
                    title = "Trabajo en progreso (#FX-102)",
                    body = "Recuerda marcar como completado o ajustar el monto si agregaste repuestos extra.",
                    type = "REQUEST",
                    relatedRequestId = req2Id,
                    isRead = 0,
                    isPushed = 0,
                    createdAt = "2026-12-12T14:31:00Z"
                ),
                AppNotificationEntity(
                    id = "notif-roberto-1",
                    userId = robertoId,
                    title = "Pendiente de pago (#FX-103)",
                    body = "Servicio completado por RD$ 1,450. Esperando que Sofía seleccione el método de pago.",
                    type = "PAYMENT",
                    relatedRequestId = req3Id,
                    isRead = 0,
                    isPushed = 0,
                    createdAt = "2026-12-10T16:41:00Z"
                )
            )
        )
    }
}
