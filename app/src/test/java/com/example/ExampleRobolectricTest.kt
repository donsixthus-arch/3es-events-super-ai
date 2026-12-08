package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.ExportUtils
import com.example.data.local.AppDatabase
import com.example.data.local.BudgetEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.PreferencesStore
import com.example.data.local.SavedProjectEntity
import com.example.data.local.ThreeEsRepository
import kotlinx.coroutines.runBlocking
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
    private lateinit var db: AppDatabase
    private lateinit var repository: ThreeEsRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ThreeEsRepository(db, PreferencesStore(context))
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `brand string resources match 3ES Events AI`() {
        assertEquals("3ES Events AI", context.getString(R.string.app_name))
        assertEquals("3ES EVENTS SUPER AI", context.getString(R.string.brand_full_name))
    }

    @Test
    fun `repository exports and restores full JSON backup across tables`() = runBlocking {
        repository.saveProject("EVENT_PLAN", "Ibadan Wedding", "300 guests", "Complete blueprint", 2_500_000.0)
        repository.saveBudget(
            BudgetEntity(
                eventName = "Gala Night",
                clientName = "Tech Hub",
                guestCount = 200,
                venueCost = 400_000.0,
                cateringCost = 900_000.0,
                decorationCost = 300_000.0,
                equipmentCost = 100_000.0,
                transportCost = 50_000.0,
                staffingCost = 100_000.0,
                entertainmentCost = 150_000.0,
                miscCost = 50_000.0,
                expectedRevenue = 3_000_000.0,
            )
        )
        repository.saveCustomer(
            CustomerEntity(
                fullName = "Chief Olatunji",
                phone = "+2348031234567",
                eventType = "Birthday",
                eventDate = "10 Jan 2027",
                totalFeeNgn = 1_500_000.0,
                amountPaidNgn = 1_000_000.0,
                paymentStatus = "PARTIAL",
            )
        )

        val backupJson = repository.exportAllAsJson()
        assertTrue(backupJson.contains("Ibadan Wedding"))
        assertTrue(backupJson.contains("Gala Night"))
        assertTrue(backupJson.contains("Chief Olatunji"))

        db.savedProjectDao().deleteAll()
        db.budgetDao().deleteAll()
        db.customerDao().deleteAll()

        val restored = repository.importBackupFromJson(backupJson)
        assertEquals(3, restored)
        assertEquals(1, db.savedProjectDao().getAllSnapshot().size)
        assertEquals(1, db.budgetDao().getAllSnapshot().size)
        assertEquals(1, db.customerDao().getAllSnapshot().size)
    }

    @Test
    fun `csv and json backup exporters produce valid non-empty files`() {
        val backupFile = ExportUtils.exportBackupFile(context, "{\"app\":\"3ES EVENTS SUPER AI\"}")
        assertTrue(backupFile.exists())
        assertTrue(backupFile.readText().contains("3ES EVENTS SUPER AI"))

        val csvFile = ExportUtils.exportCustomersCsv(
            context,
            listOf(
                CustomerEntity(
                    id = 1,
                    fullName = "Adebayo, Tunde",
                    phone = "08020001111",
                    eventType = "Wedding",
                    eventDate = "18 Dec 2026",
                    venueLocation = "Moniya, Ibadan",
                    totalFeeNgn = 2_000_000.0,
                    amountPaidNgn = 1_200_000.0,
                    paymentStatus = "PARTIAL",
                    requestsNotes = "Needs 250 guests \"VIP\" seating"
                )
            )
        )
        assertTrue(csvFile.exists())
        val csvText = csvFile.readText()
        assertTrue(csvText.contains("\"Adebayo, Tunde\""))
        assertTrue(csvText.contains("800000"))
    }
}
