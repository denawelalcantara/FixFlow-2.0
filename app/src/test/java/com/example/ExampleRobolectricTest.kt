package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.FixFlowDatabase
import com.example.data.local.SessionPreferences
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

        // Carlos ACCEPT -> START -> COMPLETE
        assertTrue(repository.transitionRequest(carlos.id, reqId, RequestAction.ACCEPT).isSuccess)
        // Once ACCEPTED, Sofia can no longer CANCEL
        assertTrue(repository.transitionRequest(sofia.id, reqId, RequestAction.CANCEL).isFailure)
        assertTrue(repository.transitionRequest(carlos.id, reqId, RequestAction.START).isSuccess)
        assertTrue(repository.transitionRequest(carlos.id, reqId, RequestAction.COMPLETE).isSuccess)

        val detail = repository.observeAuthorizedRequestDetail(reqId, sofia.id).first()!!
        assertEquals(RequestStatus.COMPLETED.dbValue, detail.status)

        val history = repository.observeAuthorizedHistory(reqId, sofia.id).first()
        assertEquals(4, history.size)
        assertEquals(listOf(1, 2, 3, 4), history.map { it.eventNumber })
        assertEquals(
            listOf(
                RequestStatus.PENDING.dbValue,
                RequestStatus.ACCEPTED.dbValue,
                RequestStatus.IN_PROGRESS.dbValue,
                RequestStatus.COMPLETED.dbValue
            ),
            history.map { it.newStatus }
        )
    }
}
