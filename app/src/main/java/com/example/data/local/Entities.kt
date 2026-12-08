package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_projects")
data class SavedProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleType: String,
    val title: String,
    val subtitle: String,
    val fullContent: String,
    val estimatedBudgetNgn: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventName: String,
    val clientName: String,
    val guestCount: Int,
    val venueCost: Double,
    val cateringCost: Double,
    val decorationCost: Double,
    val equipmentCost: Double,
    val transportCost: Double,
    val staffingCost: Double,
    val entertainmentCost: Double,
    val miscCost: Double,
    val expectedRevenue: Double,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val totalExpenses: Double
        get() = venueCost + cateringCost + decorationCost + equipmentCost +
            transportCost + staffingCost + entertainmentCost + miscCost

    val profit: Double
        get() = expectedRevenue - totalExpenses

    val profitMarginPercent: Double
        get() = if (expectedRevenue > 0) (profit / expectedRevenue) * 100.0 else 0.0
}

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val phone: String,
    val email: String = "",
    val eventType: String,
    val eventDate: String,
    val venueLocation: String = "",
    val totalFeeNgn: Double = 0.0,
    val amountPaidNgn: Double = 0.0,
    val paymentStatus: String = "PENDING", // PAID, PARTIAL, PENDING, ENQUIRY
    val requestsNotes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
) {
    val balanceNgn: Double
        get() = (totalFeeNgn - amountPaidNgn).coerceAtLeast(0.0)
}

@Entity(tableName = "generated_documents")
data class GeneratedDocEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val docType: String,
    val title: String,
    val clientName: String,
    val amountNgn: Double = 0.0,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "academy_progress")
data class AcademyProgressEntity(
    @PrimaryKey val courseId: String,
    val completedLessonsCsv: String = "",
    val quizScorePercent: Int = 0,
    val quizAttempted: Boolean = false,
    val assignmentSubmitted: Boolean = false,
    val assignmentText: String = "",
    val certificateIssued: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "ai_cache")
data class AiCacheEntity(
    @PrimaryKey val promptHash: String,
    val moduleKey: String,
    val responseText: String,
    val modelUsed: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleName: String,
    val actionDescription: String,
    val timestamp: Long = System.currentTimeMillis(),
)
