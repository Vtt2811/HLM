package com.example

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.BackupManager
import com.example.data.DownlineEntity
import com.example.data.DownlineWorkLogEntity
import com.example.data.HerbaRepository
import com.example.data.OrderEntity
import com.example.data.PreferencesManager
import com.example.data.ProductEntity
import com.example.i18n.SupportedLanguages
import com.example.i18n.stringsForLanguage
import com.example.util.Formatters
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HlmRepositoryAndBackupTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var prefs: PreferencesManager
    private lateinit var repository: HerbaRepository
    private lateinit var backupManager: BackupManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        prefs = PreferencesManager(context)
        repository = HerbaRepository(context, db, prefs)
        backupManager = BackupManager(context, db, prefs)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `stock CRUD, profit calculation, low stock flag, and floor at zero`() = runTest {
        val id = repository.saveProduct(
            ProductEntity(
                name = "Formula 1 Shake",
                flavor = "Vanilla",
                category = "Shake",
                quantity = 4,
                lowStockThreshold = 3,
                costPrice = 1500.0,
                sellingPrice = 2200.0,
                volumePoints = 23.95
            )
        )

        var products = repository.productsFlow.first()
        assertEquals(1, products.size)
        val saved = products.first()
        assertEquals(id, saved.id)
        assertEquals(700.0, saved.profitPerUnit, 0.01)
        assertFalse(saved.isLowStock)

        // Decrement by 2 -> quantity 2 <= threshold 3 -> low stock
        repository.adjustProductStock(id, -2)
        products = repository.productsFlow.first()
        assertEquals(2, products.first().quantity)
        assertTrue(products.first().isLowStock)

        // Decrement below zero -> clamped to 0
        repository.adjustProductStock(id, -10)
        products = repository.productsFlow.first()
        assertEquals(0, products.first().quantity)

        // Delete product
        repository.deleteProduct(products.first())
        assertTrue(repository.productsFlow.first().isEmpty())
    }

    @Test
    fun `sales auto deduct stock, track remaining payment, collect payment, and mark delivered`() = runTest {
        val prodId = repository.saveProduct(
            ProductEntity(
                name = "Afresh Energy Drink",
                flavor = "Lemon",
                quantity = 10,
                sellingPrice = 800.0
            )
        )

        val futureReminder = System.currentTimeMillis() + 3_600_000L
        val orderId = repository.saveOrder(
            order = OrderEntity(
                customerName = "Sunita Patel",
                customerPhone = "9876543210",
                productId = prodId,
                productName = "Afresh Energy Drink Lemon",
                quantity = 3,
                unitPrice = 800.0,
                totalAmount = 2400.0,
                paidAmount = 1000.0,
                isDelivered = false,
                reminderAtMillis = futureReminder,
                reminderNote = "Collect remaining balance"
            ),
            deductStock = true,
            reminderTitle = "HLM: Sunita Patel",
            reminderBody = "Remaining ₹1,400"
        )

        // Verify stock auto-deducted from 10 to 7
        val stockAfter = repository.productsFlow.first().first { it.id == prodId }
        assertEquals(7, stockAfter.quantity)

        // Verify order initial payment & delivery status
        var order = repository.ordersFlow.first().first { it.id == orderId }
        assertTrue(order.isPaymentRemaining)
        assertEquals(1400.0, order.remainingAmount, 0.01)
        assertTrue(order.isPendingOrder)

        // Record partial payment of 600 -> 800 remaining
        repository.recordPayment(order, 600.0)
        order = repository.ordersFlow.first().first { it.id == orderId }
        assertEquals(1600.0, order.paidAmount, 0.01)
        assertEquals(800.0, order.remainingAmount, 0.01)
        assertTrue(order.isPaymentRemaining)

        // Record final payment of 800 -> fully paid
        repository.recordPayment(order, 800.0)
        order = repository.ordersFlow.first().first { it.id == orderId }
        assertTrue(order.isFullyPaid)
        assertEquals(0.0, order.remainingAmount, 0.01)

        // Mark delivered
        repository.markOrderDelivered(order)
        order = repository.ordersFlow.first().first { it.id == orderId }
        assertTrue(order.isDelivered)
        assertFalse(order.isPendingOrder)
    }

    @Test
    fun `downlines and work logs save, calculate totals, and cascade delete`() = runTest {
        val memberId = repository.saveDownline(
            DownlineEntity(
                name = "Priya Mehta",
                phone = "9820012345",
                memberCode = "HL-4401",
                rank = "Supervisor",
                city = "Ahmedabad",
                monthlyTargetSales = 50000.0,
                monthlyTargetVp = 500.0,
                isActive = true
            )
        )

        repository.addWorkLog(
            DownlineWorkLogEntity(
                downlineId = memberId,
                activityType = "Order",
                salesAmount = 12000.0,
                volumePoints = 140.0,
                notes = "Weekly stock order"
            )
        )
        repository.addWorkLog(
            DownlineWorkLogEntity(
                downlineId = memberId,
                activityType = "Nutrition Club",
                salesAmount = 8000.0,
                volumePoints = 95.0,
                notes = "5 new club members"
            )
        )

        val logs = repository.observeWorkLogsForDownline(memberId).first()
        assertEquals(2, logs.size)
        assertEquals(20000.0, logs.sumOf { it.salesAmount }, 0.01)
        assertEquals(235.0, logs.sumOf { it.volumePoints }, 0.01)

        // Delete downline -> work logs cascade delete cleanly
        val member = repository.downlinesFlow.first().first { it.id == memberId }
        repository.deleteDownline(member)
        assertTrue(repository.downlinesFlow.first().isEmpty())
        assertTrue(repository.workLogsFlow.first().isEmpty())
    }

    @Test
    fun `offline JSON backup export and restore preserves all records cleanly`() = runTest {
        repository.setOwnerName("Maa")
        repository.setLanguage("hi")
        repository.setCurrency("₹")

        val pId = repository.saveProduct(
            ProductEntity(name = "Formula 1", flavor = "Mango", quantity = 8, sellingPrice = 2100.0)
        )
        repository.saveOrder(
            order = OrderEntity(
                customerName = "Ramesh Bhai",
                productId = pId,
                productName = "Formula 1 Mango",
                quantity = 1,
                unitPrice = 2100.0,
                totalAmount = 2100.0,
                paidAmount = 1500.0,
                isDelivered = false
            ),
            deductStock = true,
            reminderTitle = "HLM",
            reminderBody = "Due"
        )
        val dId = repository.saveDownline(
            DownlineEntity(name = "Neha Joshi", rank = "Senior Consultant", city = "Surat")
        )
        repository.addWorkLog(
            DownlineWorkLogEntity(downlineId = dId, activityType = "Order", salesAmount = 4500.0, volumePoints = 50.0)
        )

        val backupFile = File(context.cacheDir, "test_hlm_backup.json")
        val uri = Uri.fromFile(backupFile)
        val exportResult = backupManager.exportToUri(uri)
        assertTrue(exportResult.isSuccess)
        assertTrue(backupFile.exists())
        assertTrue(backupFile.length() > 50)

        // Wipe DB completely
        db.replaceAllData(emptyList(), emptyList(), emptyList(), emptyList())
        assertTrue(repository.productsFlow.first().isEmpty())
        assertTrue(repository.ordersFlow.first().isEmpty())
        assertTrue(repository.downlinesFlow.first().isEmpty())
        assertTrue(repository.workLogsFlow.first().isEmpty())

        // Parse and restore from JSON file
        val parsed = backupManager.parseBackupFromUri(uri).getOrNull()
        assertNotNull(parsed)
        assertEquals("Maa", parsed!!.ownerName)
        assertEquals("hi", parsed.languageCode)

        val restoreResult = backupManager.restorePayload(parsed)
        assertTrue(restoreResult.isSuccess)

        // Verify all tables restored accurately
        assertEquals(1, repository.productsFlow.first().size)
        assertEquals(7, repository.productsFlow.first().first().quantity)
        assertEquals(1, repository.ordersFlow.first().size)
        assertEquals("Ramesh Bhai", repository.ordersFlow.first().first().customerName)
        assertEquals(1, repository.downlinesFlow.first().size)
        assertEquals("Neha Joshi", repository.downlinesFlow.first().first().name)
        assertEquals(1, repository.workLogsFlow.first().size)
        assertEquals(50.0, repository.workLogsFlow.first().first().volumePoints, 0.01)

        backupFile.delete()
    }

    @Test
    fun `all 5 offline languages and formatters work accurately`() {
        assertEquals(5, SupportedLanguages.size)
        SupportedLanguages.forEach { lang ->
            val strings = stringsForLanguage(lang.code)
            assertEquals("HLM", strings.appName)
            assertTrue(strings.navHome.isNotBlank())
            assertTrue(strings.navStock.isNotBlank())
            assertTrue(strings.navSales.isNotBlank())
            assertTrue(strings.navTeam.isNotBlank())
            assertTrue(strings.navSettings.isNotBlank())
        }
        assertEquals("₹2,200", Formatters.currency(2200.0, "₹"))
        assertEquals("$19.5", Formatters.currency(19.5, "$"))
        assertEquals("23.95 VP", Formatters.vp(23.95))
        assertTrue(Formatters.isToday(System.currentTimeMillis()))
        assertTrue(Formatters.isCurrentMonth(System.currentTimeMillis()))
    }
}
