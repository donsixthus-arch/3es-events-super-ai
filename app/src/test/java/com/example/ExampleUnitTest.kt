package com.example

import com.example.core.CurrencyUtils
import com.example.data.academy.AcademyCurriculum
import com.example.data.local.BudgetEntity
import com.example.data.local.CustomerEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `naira currency formatting and parsing work accurately`() {
        assertEquals("₦4,500,000", CurrencyUtils.formatNaira(4500000.0))
        assertEquals("-₦250,000", CurrencyUtils.formatNaira(-250000.0))
        assertEquals(1850000.0, CurrencyUtils.parseAmount("₦1,850,000"), 0.01)
    }

    @Test
    fun `budget calculations compute total expenses profit and margin`() {
        val budget = BudgetEntity(
            eventName = "Moniya Gala",
            clientName = "Adebayo Family",
            guestCount = 300,
            venueCost = 500_000.0,
            cateringCost = 1_500_000.0,
            decorationCost = 600_000.0,
            equipmentCost = 200_000.0,
            transportCost = 100_000.0,
            staffingCost = 200_000.0,
            entertainmentCost = 300_000.0,
            miscCost = 100_000.0,
            expectedRevenue = 5_000_000.0,
        )
        assertEquals(3_500_000.0, budget.totalExpenses, 0.01)
        assertEquals(1_500_000.0, budget.profit, 0.01)
        assertEquals(30.0, budget.profitMarginPercent, 0.01)
    }

    @Test
    fun `customer balance clamps cleanly at zero`() {
        val partialClient = CustomerEntity(
            fullName = "Mrs. Ogunleye",
            phone = "08030001111",
            eventType = "Traditional Engagement",
            eventDate = "20 Dec 2026",
            totalFeeNgn = 1_200_000.0,
            amountPaidNgn = 700_000.0,
            paymentStatus = "PARTIAL",
        )
        assertEquals(500_000.0, partialClient.balanceNgn, 0.01)

        val overpaidClient = partialClient.copy(amountPaidNgn = 1_300_000.0)
        assertEquals(0.0, overpaidClient.balanceNgn, 0.01)
    }

    @Test
    fun `academy curriculum contains all 8 complete courses with quizzes and explanations`() {
        val courses = AcademyCurriculum.courses
        assertEquals(8, courses.size)
        courses.forEach { course ->
            assertTrue(course.introduction.isNotBlank())
            assertTrue(course.objectives.isNotEmpty())
            assertTrue(course.lessons.isNotEmpty())
            assertTrue(course.assignmentBrief.isNotBlank())
            assertTrue(course.quiz.isNotEmpty())
            course.quiz.forEach { q ->
                assertTrue(q.correctIndex in q.options.indices)
                assertTrue(q.explanation.isNotBlank())
            }
        }
    }
}
