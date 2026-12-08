package com.example.data.local

import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class ThreeEsRepository(
    private val db: AppDatabase,
    private val prefs: PreferencesStore,
) {
    val savedProjects: Flow<List<SavedProjectEntity>> = db.savedProjectDao().observeAll()
    val budgets: Flow<List<BudgetEntity>> = db.budgetDao().observeAll()
    val customers: Flow<List<CustomerEntity>> = db.customerDao().observeAll()
    val generatedDocs: Flow<List<GeneratedDocEntity>> = db.generatedDocDao().observeAll()
    val academyProgress: Flow<List<AcademyProgressEntity>> = db.academyProgressDao().observeAll()
    val recentActivities: Flow<List<ActivityLogEntity>> = db.activityLogDao().observeRecent()
    val aiCacheCount: Flow<Int> = db.aiCacheDao().observeCount()
    val userPreferences: Flow<UserPreferences> = prefs.preferences

    suspend fun logActivity(moduleName: String, description: String) {
        db.activityLogDao().insert(
            ActivityLogEntity(moduleName = moduleName, actionDescription = description)
        )
    }

    suspend fun saveProject(
        moduleType: String,
        title: String,
        subtitle: String,
        fullContent: String,
        estimatedBudgetNgn: Double = 0.0,
    ): Long {
        val id = db.savedProjectDao().insert(
            SavedProjectEntity(
                moduleType = moduleType,
                title = title,
                subtitle = subtitle,
                fullContent = fullContent,
                estimatedBudgetNgn = estimatedBudgetNgn
            )
        )
        logActivity(moduleType, "Saved project: $title")
        return id
    }

    suspend fun deleteProject(id: Long) = db.savedProjectDao().deleteById(id)

    suspend fun saveBudget(budget: BudgetEntity): Long {
        val id = db.budgetDao().insert(budget.copy(updatedAt = System.currentTimeMillis()))
        logActivity("Budget Calculator", "Saved budget for ${budget.eventName}")
        return id
    }

    suspend fun deleteBudget(id: Long) = db.budgetDao().deleteById(id)

    suspend fun saveCustomer(customer: CustomerEntity): Long {
        val id = db.customerDao().insert(customer)
        logActivity("Customer CRM", "Saved client: ${customer.fullName} (${customer.eventType})")
        return id
    }

    suspend fun updateCustomer(customer: CustomerEntity) {
        db.customerDao().update(customer)
        logActivity("Customer CRM", "Updated booking for ${customer.fullName}")
    }

    suspend fun deleteCustomer(id: Long) = db.customerDao().deleteById(id)

    suspend fun saveDocument(
        docType: String,
        title: String,
        clientName: String,
        amountNgn: Double,
        content: String,
    ): Long {
        val id = db.generatedDocDao().insert(
            GeneratedDocEntity(
                docType = docType,
                title = title,
                clientName = clientName,
                amountNgn = amountNgn,
                content = content
            )
        )
        logActivity("Document Studio", "Generated $docType: $title")
        return id
    }

    suspend fun deleteDocument(id: Long) = db.generatedDocDao().deleteById(id)

    suspend fun getCourseProgress(courseId: String): AcademyProgressEntity =
        db.academyProgressDao().getByCourseId(courseId) ?: AcademyProgressEntity(courseId = courseId)

    suspend fun toggleLessonComplete(courseId: String, lessonIndex: Int, totalLessons: Int) {
        val current = getCourseProgress(courseId)
        val set = current.completedLessonsCsv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toMutableSet()
        if (set.contains(lessonIndex)) set.remove(lessonIndex) else set.add(lessonIndex)
        val allLessonsDone = set.size >= totalLessons
        val certEligible = allLessonsDone && current.quizAttempted &&
            current.quizScorePercent >= 70 && current.assignmentSubmitted
        db.academyProgressDao().upsert(
            current.copy(
                completedLessonsCsv = set.sorted().joinToString(","),
                certificateIssued = current.certificateIssued || certEligible,
                updatedAt = System.currentTimeMillis()
            )
        )
        logActivity("Training Academy", "Updated lesson progress in $courseId")
    }

    suspend fun saveQuizResult(courseId: String, scorePercent: Int, totalLessons: Int) {
        val current = getCourseProgress(courseId)
        val completedCount = current.completedLessonsCsv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }.size
        val certEligible = completedCount >= totalLessons && scorePercent >= 70 && current.assignmentSubmitted
        db.academyProgressDao().upsert(
            current.copy(
                quizScorePercent = maxOf(current.quizScorePercent, scorePercent),
                quizAttempted = true,
                certificateIssued = current.certificateIssued || certEligible,
                updatedAt = System.currentTimeMillis()
            )
        )
        logActivity("Training Academy", "Completed quiz ($scorePercent%) for $courseId")
    }

    suspend fun submitAssignment(courseId: String, submissionText: String, totalLessons: Int) {
        val current = getCourseProgress(courseId)
        val completedCount = current.completedLessonsCsv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }.size
        val certEligible = completedCount >= totalLessons && current.quizAttempted &&
            current.quizScorePercent >= 70 && submissionText.isNotBlank()
        db.academyProgressDao().upsert(
            current.copy(
                assignmentSubmitted = true,
                assignmentText = submissionText,
                certificateIssued = current.certificateIssued || certEligible,
                updatedAt = System.currentTimeMillis()
            )
        )
        logActivity("Training Academy", "Submitted practical assignment for $courseId")
    }

    suspend fun getCachedResponse(hash: String): AiCacheEntity? = db.aiCacheDao().getByHash(hash)

    suspend fun cacheResponse(hash: String, moduleKey: String, responseText: String, modelUsed: String) {
        db.aiCacheDao().insert(
            AiCacheEntity(
                promptHash = hash,
                moduleKey = moduleKey,
                responseText = responseText,
                modelUsed = modelUsed
            )
        )
    }

    suspend fun clearAiCache() {
        db.aiCacheDao().clearAll()
        logActivity("System", "Cleared cached AI responses")
    }

    suspend fun updateProfile(
        businessName: String,
        businessLocation: String,
        businessPhone: String,
        userName: String,
    ) {
        prefs.updateProfile(businessName, businessLocation, businessPhone, userName)
        logActivity("Settings", "Updated brand profile")
    }

    suspend fun setCacheEnabled(enabled: Boolean) = prefs.setCacheEnabled(enabled)

    suspend fun recordAiCall(modelUsed: String) = prefs.recordAiCall(modelUsed)

    suspend fun exportAllAsJson(): String {
        val root = JSONObject()
        root.put("app", "3ES EVENTS SUPER AI")
        root.put("exportedAt", System.currentTimeMillis())

        val projectsArr = JSONArray()
        db.savedProjectDao().getAllSnapshot().forEach { p ->
            projectsArr.put(JSONObject().apply {
                put("moduleType", p.moduleType)
                put("title", p.title)
                put("subtitle", p.subtitle)
                put("fullContent", p.fullContent)
                put("estimatedBudgetNgn", p.estimatedBudgetNgn)
                put("createdAt", p.createdAt)
            })
        }
        root.put("projects", projectsArr)

        val budgetsArr = JSONArray()
        db.budgetDao().getAllSnapshot().forEach { b ->
            budgetsArr.put(JSONObject().apply {
                put("eventName", b.eventName)
                put("clientName", b.clientName)
                put("guestCount", b.guestCount)
                put("venueCost", b.venueCost)
                put("cateringCost", b.cateringCost)
                put("decorationCost", b.decorationCost)
                put("equipmentCost", b.equipmentCost)
                put("transportCost", b.transportCost)
                put("staffingCost", b.staffingCost)
                put("entertainmentCost", b.entertainmentCost)
                put("miscCost", b.miscCost)
                put("expectedRevenue", b.expectedRevenue)
                put("notes", b.notes)
            })
        }
        root.put("budgets", budgetsArr)

        val customersArr = JSONArray()
        db.customerDao().getAllSnapshot().forEach { c ->
            customersArr.put(JSONObject().apply {
                put("fullName", c.fullName)
                put("phone", c.phone)
                put("email", c.email)
                put("eventType", c.eventType)
                put("eventDate", c.eventDate)
                put("venueLocation", c.venueLocation)
                put("totalFeeNgn", c.totalFeeNgn)
                put("amountPaidNgn", c.amountPaidNgn)
                put("paymentStatus", c.paymentStatus)
                put("requestsNotes", c.requestsNotes)
            })
        }
        root.put("customers", customersArr)

        val docsArr = JSONArray()
        db.generatedDocDao().getAllSnapshot().forEach { d ->
            docsArr.put(JSONObject().apply {
                put("docType", d.docType)
                put("title", d.title)
                put("clientName", d.clientName)
                put("amountNgn", d.amountNgn)
                put("content", d.content)
                put("createdAt", d.createdAt)
            })
        }
        root.put("documents", docsArr)

        val academyArr = JSONArray()
        db.academyProgressDao().getAllSnapshot().forEach { a ->
            academyArr.put(JSONObject().apply {
                put("courseId", a.courseId)
                put("completedLessonsCsv", a.completedLessonsCsv)
                put("quizScorePercent", a.quizScorePercent)
                put("quizAttempted", a.quizAttempted)
                put("assignmentSubmitted", a.assignmentSubmitted)
                put("assignmentText", a.assignmentText)
                put("certificateIssued", a.certificateIssued)
            })
        }
        root.put("academyProgress", academyArr)

        return root.toString(2)
    }

    suspend fun importBackupFromJson(jsonStr: String): Int {
        val root = JSONObject(jsonStr)
        var restoredCount = 0

        root.optJSONArray("projects")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                db.savedProjectDao().insert(
                    SavedProjectEntity(
                        moduleType = obj.optString("moduleType", "EVENT_PLAN"),
                        title = obj.optString("title", "Restored Project"),
                        subtitle = obj.optString("subtitle", ""),
                        fullContent = obj.optString("fullContent", ""),
                        estimatedBudgetNgn = obj.optDouble("estimatedBudgetNgn", 0.0),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
                restoredCount++
            }
        }
        root.optJSONArray("budgets")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                db.budgetDao().insert(
                    BudgetEntity(
                        eventName = obj.optString("eventName", "Restored Budget"),
                        clientName = obj.optString("clientName", ""),
                        guestCount = obj.optInt("guestCount", 100),
                        venueCost = obj.optDouble("venueCost", 0.0),
                        cateringCost = obj.optDouble("cateringCost", 0.0),
                        decorationCost = obj.optDouble("decorationCost", 0.0),
                        equipmentCost = obj.optDouble("equipmentCost", 0.0),
                        transportCost = obj.optDouble("transportCost", 0.0),
                        staffingCost = obj.optDouble("staffingCost", 0.0),
                        entertainmentCost = obj.optDouble("entertainmentCost", 0.0),
                        miscCost = obj.optDouble("miscCost", 0.0),
                        expectedRevenue = obj.optDouble("expectedRevenue", 0.0),
                        notes = obj.optString("notes", "")
                    )
                )
                restoredCount++
            }
        }
        root.optJSONArray("customers")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                db.customerDao().insert(
                    CustomerEntity(
                        fullName = obj.optString("fullName", "Client"),
                        phone = obj.optString("phone", ""),
                        email = obj.optString("email", ""),
                        eventType = obj.optString("eventType", "Wedding"),
                        eventDate = obj.optString("eventDate", ""),
                        venueLocation = obj.optString("venueLocation", ""),
                        totalFeeNgn = obj.optDouble("totalFeeNgn", 0.0),
                        amountPaidNgn = obj.optDouble("amountPaidNgn", 0.0),
                        paymentStatus = obj.optString("paymentStatus", "PENDING"),
                        requestsNotes = obj.optString("requestsNotes", "")
                    )
                )
                restoredCount++
            }
        }
        root.optJSONArray("documents")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                db.generatedDocDao().insert(
                    GeneratedDocEntity(
                        docType = obj.optString("docType", "INVOICE"),
                        title = obj.optString("title", "Document"),
                        clientName = obj.optString("clientName", ""),
                        amountNgn = obj.optDouble("amountNgn", 0.0),
                        content = obj.optString("content", "")
                    )
                )
                restoredCount++
            }
        }
        root.optJSONArray("academyProgress")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val courseId = obj.optString("courseId", "")
                if (courseId.isNotBlank()) {
                    db.academyProgressDao().upsert(
                        AcademyProgressEntity(
                            courseId = courseId,
                            completedLessonsCsv = obj.optString("completedLessonsCsv", ""),
                            quizScorePercent = obj.optInt("quizScorePercent", 0),
                            quizAttempted = obj.optBoolean("quizAttempted", false),
                            assignmentSubmitted = obj.optBoolean("assignmentSubmitted", false),
                            assignmentText = obj.optString("assignmentText", ""),
                            certificateIssued = obj.optBoolean("certificateIssued", false)
                        )
                    )
                    restoredCount++
                }
            }
        }
        logActivity("Backup", "Restored $restoredCount items from backup")
        return restoredCount
    }
}
