package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlin.math.max

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val flavor: String = "",
    val category: String = "Shake",
    val sku: String = "",
    val quantity: Int = 0,
    val lowStockThreshold: Int = 3,
    val costPrice: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val volumePoints: Double = 0.0,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isLowStock: Boolean
        get() = quantity <= lowStockThreshold

    val profitPerUnit: Double
        get() = max(0.0, sellingPrice - costPrice)
}

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val customerPhone: String = "",
    val productId: Long? = null,
    val productName: String,
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val isDelivered: Boolean = true,
    val orderDateMillis: Long = System.currentTimeMillis(),
    val reminderAtMillis: Long? = null,
    val reminderNote: String = "",
    val notes: String = ""
) {
    val remainingAmount: Double
        get() = max(0.0, totalAmount - paidAmount)

    val isPaymentRemaining: Boolean
        get() = remainingAmount > 0.01

    val isFullyPaid: Boolean
        get() = !isPaymentRemaining

    val isPendingOrder: Boolean
        get() = !isDelivered
}

@Entity(tableName = "downlines")
data class DownlineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val memberCode: String = "",
    val rank: String = "Distributor",
    val city: String = "",
    val joinDateMillis: Long = System.currentTimeMillis(),
    val monthlyTargetSales: Double = 0.0,
    val monthlyTargetVp: Double = 0.0,
    val isActive: Boolean = true,
    val notes: String = ""
)

@Entity(
    tableName = "downline_work_logs",
    foreignKeys = [
        ForeignKey(
            entity = DownlineEntity::class,
            parentColumns = ["id"],
            childColumns = ["downlineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["downlineId"])]
)
data class DownlineWorkLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val downlineId: Long,
    val activityType: String = "Order",
    val salesAmount: Double = 0.0,
    val volumePoints: Double = 0.0,
    val dateMillis: Long = System.currentTimeMillis(),
    val notes: String = ""
)

object ProductCategories {
    val ALL = listOf(
        "Shake",
        "Energy & Tea",
        "Protein",
        "Aloe & Hydration",
        "Supplements",
        "Nutrition Bar",
        "Accessories"
    )

    val QUICK_SUGGESTIONS = listOf(
        Triple("Formula 1 Shake", "Vanilla", "Shake"),
        Triple("Formula 1 Shake", "Mango", "Shake"),
        Triple("Formula 1 Shake", "Chocolate", "Shake"),
        Triple("Afresh Energy Drink", "Lemon", "Energy & Tea"),
        Triple("Afresh Energy Drink", "Ginger", "Energy & Tea"),
        Triple("Personalized Protein Powder", "Unflavored", "Protein"),
        Triple("Herbal Aloe Concentrate", "Mandarin", "Aloe & Hydration"),
        Triple("Cell-U-Loss", "Tablets", "Supplements"),
        Triple("Herbalifeline", "Softgels", "Supplements"),
        Triple("ShakeMate", "Creamy", "Protein")
    )
}

object DownlineRanks {
    val ALL = listOf(
        "Preferred Member",
        "Distributor",
        "Senior Consultant",
        "Success Builder",
        "Qualified Producer",
        "Supervisor",
        "World Team"
    )
}

object WorkActivityTypes {
    val ALL = listOf(
        "Order",
        "New Customer",
        "Nutrition Club",
        "Volume Points",
        "Follow-Up"
    )
}
