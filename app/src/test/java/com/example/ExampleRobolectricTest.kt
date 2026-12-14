package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.FixFlowDatabase
import com.example.data.local.SessionPreferences
import com.example.data.local.entity.PaymentMethod
import com.example.data.local.entity.PaymentStatus
import com.example.data.local.entity.RequestAction
import com.example.data.local.entity.RequestStatus
import com.example.data.local.entity.UserRole
import com.example.data.repository.FixFlowRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: FixFlowDatabase
    private lateinit var repository: FixFlowRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, FixFlowDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(object : androidx.room.RoomDatabase.Callback() {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    db.execSQL("PRAGMA foreign_keys = ON;")
                }
            })
            .build()
        repository = FixFlowRepository(db, SessionPreferences(context))
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `app_name matches FixFlow`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("FixFlow", appName)
    }

    @Test
    fun `seed data and full request state machine enforce role and history integrity`() = runTest {
        repository.ensureSeeded()

        val catalog = repository.observeActiveCatalog().first()
        assertEquals(6, catalog.size)

        val sofiaLogin = repository.login("SOFIA.MENDOZA@CORREO.COM", "123456")
        assertTrue(sofiaLogin.isSuccess)
        val sofia = sofiaLogin.getOrThrow()
        assertEquals(UserRole.REQUESTER.dbValue, sofia.role)

        val carlosLogin = repository.login("carlos.mendez@correo.com", "123456")
        assertTrue(carlosLogin.isSuccess)
        val carlos = carlosLogin.getOrThrow()
        assertEquals(UserRole.SERVICE_PROVIDER.dbValue, carlos.role)

        // Carlos pauses his AC service -> Sofia cannot create request on paused service
        val acService = catalog.first { it.providerId == carlos.id }
        assertTrue(repository.setServiceActive(carlos.id, acService.id, false).isSuccess)
        val pausedAttempt = repository.createServiceRequest(
            requesterId = sofia.id,
            serviceId = acService.id,
            descriptionInput = "Necesito revisión urgente del aire acondicionado split.",
            preferredScheduleInput = "Mañana 10 AM",
            locationInput = "Naco"
        )
        assertTrue(pausedAttempt.isFailure)

        // Reactivate and create request -> PENDING with event #1
        assertTrue(repository.setServiceActive(carlos.id, acService.id, true).isSuccess)
        val created = repository.createServiceRequest(
            requesterId = sofia.id,
            serviceId = acService.id,
            descriptionInput = "El aire acondicionado hace ruido y no enfría bien.",
            preferredScheduleInput = "Tarde",
            locationInput = "Piantini"
        )
        assertTrue(created.isSuccess)
        val reqId = created.getOrThrow()

        // Sofia cannot ACCEPT her own request
        assertTrue(repository.transitionRequest(sofia.id, reqId, RequestAction.ACCEPT).isFailure)

        // Carlos ACCEPT -> START -> modify extra amount -> COMPLETE -> adjust again -> Sofia pays -> Carlos confirms
        assertTrue(repository.transitionRequest(carlos.id, reqId, RequestAction.ACCEPT).isSuccess)
        // Once ACCEPTED, Sofia can no longer CANCEL
        assertTrue(repository.transitionRequest(sofia.id, reqId, RequestAction.CANCEL).isFailure)
        assertTrue(repository.transitionRequest(carlos.id, reqId, RequestAction.START).isSuccess)

        // Provider modifies amount while IN_PROGRESS for extra work
        val inProgressEdit = repository.updateRequestAmount(
            providerId = carlos.id,
            requestId = reqId,
            newAmount = 1950.0,
            amountNoteInput = "Cambio de capacitor y recarga parcial de gas"
        )
        assertTrue(inProgressEdit.isSuccess)

        // Requester cannot submit payment before COMPLETED
        val earlyPay = repository.submitPayment(sofia.id, reqId, PaymentMethod.CASH, null)
        assertTrue(earlyPay.isFailure)

        assertTrue(repository.transitionRequest(carlos.id, reqId, RequestAction.COMPLETE).isSuccess)

        // Provider can still adjust amount when COMPLETED before confirmation
        assertTrue(
            repository.updateRequestAmount(
                providerId = carlos.id,
                requestId = reqId,
                newAmount = 2100.0,
                amountNoteInput = "Capacitor + recarga + cinta térmica"
            ).isSuccess
        )

        // Bank transfer requires reference; valid reference succeeds
        assertTrue(repository.submitPayment(sofia.id, reqId, PaymentMethod.BANK_TRANSFER, "").isFailure)
        val payResult = repository.submitPayment(sofia.id, reqId, PaymentMethod.BANK_TRANSFER, "TRF-99881")
        assertTrue(payResult.isSuccess)

        // Provider confirms payment
        assertTrue(repository.confirmPayment(carlos.id, reqId).isSuccess)

        // Once CONFIRMED, amount cannot be modified anymore
        assertTrue(
            repository.updateRequestAmount(carlos.id, reqId, 2500.0, "Extra tardío").isFailure
        )

        val detail = repository.observeAuthorizedRequestDetail(reqId, sofia.id).first()!!
        assertEquals(RequestStatus.COMPLETED.dbValue, detail.status)
        assertEquals(PaymentStatus.CONFIRMED.dbValue, detail.paymentStatus)
        assertEquals(PaymentMethod.BANK_TRANSFER, detail.paymentMethodEnum)
        assertEquals(2100.0, detail.finalAmount, 0.01)

        val history = repository.observeAuthorizedHistory(reqId, sofia.id).first()
        assertEquals(8, history.size)
        assertEquals((1..8).toList(), history.map { it.eventNumber })
    }

    @Test
    fun `provider service offers apply discounted pricing and queue notifications for both profiles`() = runTest {
        repository.ensureSeeded()

        val sofia = repository.login("sofia.mendoza@correo.com", "123456").getOrThrow()
        val roberto = repository.login("roberto.salinas@correo.com", "123456").getOrThrow()

        val plumbingService = repository.observeProviderServices(roberto.id).first().first()
        val offerResult = repository.setServiceOffer(
            providerId = roberto.id,
            serviceId = plumbingService.id,
            discountPercent = 25,
            promoTitleInput = "Promo Plomería Express",
            promoValidUntilInput = "Domingo"
        )
        assertTrue(offerResult.isSuccess)

        val updatedPlumbing = repository.observeServiceDetail(plumbingService.id).first()!!
        assertTrue(updatedPlumbing.hasDiscount)
        assertEquals(25, updatedPlumbing.discountPercent)
        assertEquals(plumbingService.referencePrice * 0.75, updatedPlumbing.discountedPrice, 0.01)

        // Requester receives PROMO notification
        val sofiaNotifs = repository.observeUserNotifications(sofia.id).first()
        assertTrue(sofiaNotifs.any { it.type == "PROMO" && it.relatedServiceId == plumbingService.id })

        // Requesting discounted service sets discounted initial finalAmount and notifies provider
        val reqId = repository.createServiceRequest(
            requesterId = sofia.id,
            serviceId = plumbingService.id,
            descriptionInput = "Fuga de agua debajo del fregadero de la cocina.",
            preferredScheduleInput = "Hoy en la tarde",
            locationInput = "Gazcue"
        ).getOrThrow()

        val detail = repository.observeAuthorizedRequestDetail(reqId, sofia.id).first()!!
        assertEquals(plumbingService.referencePrice * 0.75, detail.finalAmount, 0.01)

        val robertoNotifs = repository.observeUserNotifications(roberto.id).first()
        assertTrue(robertoNotifs.any { it.type == "REQUEST" && it.relatedRequestId == reqId })
    }
}
