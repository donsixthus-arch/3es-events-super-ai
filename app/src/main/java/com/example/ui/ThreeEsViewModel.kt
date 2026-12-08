package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.CurrencyUtils
import com.example.core.ExportUtils
import com.example.data.academy.AcademyCurriculum
import com.example.data.ai.AiGenerationState
import com.example.data.ai.ThreeEsAiService
import com.example.data.local.AcademyProgressEntity
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AppDatabase
import com.example.data.local.BudgetEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.GeneratedDocEntity
import com.example.data.local.PreferencesStore
import com.example.data.local.SavedProjectEntity
import com.example.data.local.ThreeEsRepository
import com.example.data.local.UserPreferences
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String,
    val modelUsed: String = "",
    val isStreaming: Boolean = false,
)

class ThreeEsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val prefsStore = PreferencesStore(application)
    private val repository = ThreeEsRepository(db, prefsStore)
    private val aiService = ThreeEsAiService()

    val savedProjects: StateFlow<List<SavedProjectEntity>> = repository.savedProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<BudgetEntity>> = repository.budgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<CustomerEntity>> = repository.customers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val generatedDocs: StateFlow<List<GeneratedDocEntity>> = repository.generatedDocs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val academyProgress: StateFlow<List<AcademyProgressEntity>> = repository.academyProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentActivities: StateFlow<List<ActivityLogEntity>> = repository.recentActivities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiCacheCount: StateFlow<Int> = repository.aiCacheCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val userPreferences: StateFlow<UserPreferences> = repository.userPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    private val _aiStates = MutableStateFlow<Map<String, AiGenerationState>>(emptyMap())
    val aiStates: StateFlow<Map<String, AiGenerationState>> = _aiStates.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                isUser = false,
                text = "Welcome to 3ES EVENTS SUPER AI — from 3ES Events Palace & School, Moniya, Ibadan! Ask me anything about planning Nigerian or international events, food quantity scaling, decor concepts, Alaga Yoruba wedding protocol, Naira budgets, mixology, or growing your events business."
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    private val chatHistory = mutableListOf<Content>()
    private val lastPrompts = mutableMapOf<String, String>()

    fun clearStatusToast() {
        _statusToast.value = null
    }

    fun showMessage(msg: String) {
        _statusToast.value = msg
    }

    fun resetModuleState(moduleKey: String) {
        _aiStates.update { it - moduleKey }
    }

    fun generateForModule(
        moduleKey: String,
        prompt: String,
        forceRefresh: Boolean = false,
    ) {
        if (prompt.isBlank()) return
        lastPrompts[moduleKey] = prompt

        viewModelScope.launch {
            val prefs = userPreferences.value
            val hash = CurrencyUtils.sha256("$moduleKey::$prompt")

            if (!forceRefresh && prefs.cacheEnabled) {
                val cached = repository.getCachedResponse(hash)
                if (cached != null) {
                    _aiStates.update {
                        it + (moduleKey to AiGenerationState.Success(
                            text = cached.responseText,
                            modelUsed = cached.modelUsed,
                            fromCache = true
                        ))
                    }
                    repository.logActivity(moduleKey, "Loaded cached AI output")
                    return@launch
                }
            }

            _aiStates.update {
                it + (moduleKey to AiGenerationState.Loading("Generating with Gemini 3.8 Flash..."))
            }

            try {
                val result = aiService.streamPrompt(prompt) { accumulated, model ->
                    _aiStates.update {
                        it + (moduleKey to AiGenerationState.Streaming(accumulated, model))
                    }
                }
                if (result.text.isBlank()) {
                    _aiStates.update {
                        it + (moduleKey to AiGenerationState.Error("The AI model returned an empty response. Please retry."))
                    }
                } else {
                    repository.recordAiCall(result.modelUsed)
                    if (prefs.cacheEnabled) {
                        repository.cacheResponse(hash, moduleKey, result.text, result.modelUsed)
                    }
                    repository.logActivity(moduleKey, "Generated AI plan (${result.modelUsed})")
                    _aiStates.update {
                        it + (moduleKey to AiGenerationState.Success(
                            text = result.text,
                            modelUsed = result.modelUsed,
                            fromCache = false
                        ))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("ThreeEsViewModel", "Timeout for $moduleKey", e)
                val (msg, isQuota) = aiService.formatUserError(e)
                _aiStates.update { it + (moduleKey to AiGenerationState.Error(msg, isQuota)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ThreeEsViewModel", "AI error for $moduleKey", e)
                val (msg, isQuota) = aiService.formatUserError(e)
                _aiStates.update { it + (moduleKey to AiGenerationState.Error(msg, isQuota)) }
            }
        }
    }

    fun retryModule(moduleKey: String) {
        val last = lastPrompts[moduleKey] ?: return
        generateForModule(moduleKey, last, forceRefresh = true)
    }

    fun saveProject(
        moduleType: String,
        title: String,
        subtitle: String,
        content: String,
        estimatedBudgetNgn: Double = 0.0,
    ) {
        viewModelScope.launch {
            repository.saveProject(moduleType, title, subtitle, content, estimatedBudgetNgn)
            _statusToast.value = "Saved '$title' to Projects"
        }
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch {
            repository.deleteProject(id)
            _statusToast.value = "Project deleted"
        }
    }

    fun saveBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            repository.saveBudget(budget)
            _statusToast.value = "Budget '${budget.eventName}' saved"
        }
    }

    fun deleteBudget(id: Long) {
        viewModelScope.launch {
            repository.deleteBudget(id)
            _statusToast.value = "Budget removed"
        }
    }

    fun saveCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            if (customer.id == 0L) {
                repository.saveCustomer(customer)
                _statusToast.value = "Added client ${customer.fullName}"
            } else {
                repository.updateCustomer(customer)
                _statusToast.value = "Updated ${customer.fullName}"
            }
        }
    }

    fun deleteCustomer(id: Long) {
        viewModelScope.launch {
            repository.deleteCustomer(id)
            _statusToast.value = "Client removed"
        }
    }

    fun exportCustomersCsv(context: Context) {
        viewModelScope.launch {
            val list = customers.value
            if (list.isEmpty()) {
                _statusToast.value = "No customers to export yet"
                return@launch
            }
            val file = ExportUtils.exportCustomersCsv(context, list)
            repository.logActivity("Customer CRM", "Exported ${list.size} clients to CSV")
            ExportUtils.shareFile(context, file, "text/csv", "Export Customers CSV")
        }
    }

    fun saveGeneratedDocument(
        docType: String,
        title: String,
        clientName: String,
        amountNgn: Double,
        content: String,
    ) {
        viewModelScope.launch {
            repository.saveDocument(docType, title, clientName, amountNgn, content)
            _statusToast.value = "Saved '$title' to Document Vault"
        }
    }

    fun deleteDocument(id: Long) {
        viewModelScope.launch {
            repository.deleteDocument(id)
            _statusToast.value = "Document deleted"
        }
    }

    fun exportDocPdf(context: Context, doc: GeneratedDocEntity) {
        val prefs = userPreferences.value
        val file = ExportUtils.createBrandedPdf(
            context = context,
            title = doc.title,
            docTypeLabel = doc.docType.replace("_", " "),
            clientName = doc.clientName,
            bodyText = doc.content,
            businessName = prefs.businessName,
            businessLocation = prefs.businessLocation
        )
        viewModelScope.launch {
            repository.logActivity("Document Studio", "Exported PDF: ${doc.title}")
        }
        ExportUtils.shareFile(context, file, "application/pdf", "Share / Save PDF")
    }

    fun printDoc(context: Context, doc: GeneratedDocEntity) {
        val prefs = userPreferences.value
        ExportUtils.printDocument(context, doc, prefs.businessName, prefs.businessLocation)
        viewModelScope.launch {
            repository.logActivity("Document Studio", "Sent '${doc.title}' to Print / Save PDF")
        }
    }

    fun toggleAcademyLesson(courseId: String, lessonIndex: Int) {
        val course = AcademyCurriculum.courses.find { it.id == courseId } ?: return
        viewModelScope.launch {
            repository.toggleLessonComplete(courseId, lessonIndex, course.lessons.size)
        }
    }

    fun submitAcademyQuiz(courseId: String, scorePercent: Int) {
        val course = AcademyCurriculum.courses.find { it.id == courseId } ?: return
        viewModelScope.launch {
            repository.saveQuizResult(courseId, scorePercent, course.lessons.size)
            _statusToast.value = "Quiz scored $scorePercent%"
        }
    }

    fun submitAcademyAssignment(courseId: String, text: String) {
        val course = AcademyCurriculum.courses.find { it.id == courseId } ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.submitAssignment(courseId, text, course.lessons.size)
            _statusToast.value = "Assignment submitted!"
        }
    }

    fun issueAcademyCertificateToDocs(courseId: String) {
        val course = AcademyCurriculum.courses.find { it.id == courseId } ?: return
        val prefs = userPreferences.value
        val progress = academyProgress.value.find { it.courseId == courseId }
        val score = progress?.quizScorePercent ?: 0
        val certContent = """
            OFFICIAL CERTIFICATE OF COMPLETION
            
            ${prefs.businessName}
            ${prefs.businessLocation}
            
            This certifies that
            ${prefs.studentOrPlannerName}
            
            has successfully completed all coursework, practical demonstrations, assignment, and assessment (Score: $score%) for:
            
            COURSE ${course.number}: ${course.title.uppercase()}
            Track: ${course.badge}
            
            Awarded via 3ES EVENTS SUPER AI Training Academy
            Tagline: EVERYTHING EVENTS. LEARN. CREATE. MANAGE. EARN.
            Date Issued: ${CurrencyUtils.formatDate(System.currentTimeMillis())}
        """.trimIndent()
        saveGeneratedDocument(
            docType = "CERTIFICATE",
            title = "Certificate — ${course.title}",
            clientName = prefs.studentOrPlannerName,
            amountNgn = 0.0,
            content = certContent
        )
    }

    fun sendChatMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _chatLoading.value) return
        _chatError.value = null
        _chatLoading.value = true

        val userMsg = ChatMessage(isUser = true, text = trimmed)
        val assistantMsgId = System.nanoTime() + 1
        val placeholderAssistant = ChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true
        )
        _chatMessages.update { it + userMsg + placeholderAssistant }

        viewModelScope.launch {
            try {
                // Inject brief snapshot of user's workspace counts so Super AI understands current context
                val workspaceSummary = buildString {
                    append("Workspace Context: ")
                    append("${savedProjects.value.size} saved projects, ")
                    append("${budgets.value.size} budgets, ")
                    append("${customers.value.size} CRM clients, ")
                    append("${generatedDocs.value.size} documents. ")
                    append("User question: ")
                    append(trimmed)
                }

                val result = aiService.streamChat(
                    history = chatHistory.toList(),
                    userMessage = workspaceSummary
                ) { accumulated, model ->
                    _chatMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == assistantMsgId) {
                                msg.copy(text = accumulated, modelUsed = model, isStreaming = true)
                            } else msg
                        }
                    }
                }

                if (result.text.isNotBlank()) {
                    chatHistory.add(content("user") { text(trimmed) })
                    chatHistory.add(content("model") { text(result.text) })
                    repository.recordAiCall(result.modelUsed)
                    repository.logActivity("Super AI Chat", "Answered: ${trimmed.take(40)}")
                    _chatMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == assistantMsgId) {
                                msg.copy(text = result.text, modelUsed = result.modelUsed, isStreaming = false)
                            } else msg
                        }
                    }
                } else {
                    _chatMessages.update { list -> list.filterNot { it.id == assistantMsgId } }
                    _chatError.value = "Super AI returned an empty response. Tap retry or ask again."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("ThreeEsViewModel", "Chat timeout", e)
                _chatMessages.update { list -> list.filterNot { it.id == assistantMsgId } }
                _chatError.value = aiService.formatUserError(e).first
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ThreeEsViewModel", "Chat error", e)
                _chatMessages.update { list -> list.filterNot { it.id == assistantMsgId } }
                _chatError.value = aiService.formatUserError(e).first
            } finally {
                _chatLoading.value = false
            }
        }
    }

    fun clearChat() {
        chatHistory.clear()
        _chatError.value = null
        _chatMessages.value = listOf(
            ChatMessage(
                isUser = false,
                text = "Fresh session started. How can 3ES Events Super AI help with your event, catering, decor, Alaga, budget, or business today?"
            )
        )
    }

    fun updateBrandProfile(name: String, location: String, phone: String, userName: String) {
        viewModelScope.launch {
            repository.updateProfile(name, location, phone, userName)
            _statusToast.value = "Brand profile saved"
        }
    }

    fun toggleCache(enabled: Boolean) {
        viewModelScope.launch {
            repository.setCacheEnabled(enabled)
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            repository.clearAiCache()
            _statusToast.value = "AI response cache cleared"
        }
    }

    fun exportFullBackup(context: Context) {
        viewModelScope.launch {
            val json = repository.exportAllAsJson()
            val file = ExportUtils.exportBackupFile(context, json)
            repository.logActivity("Backup", "Exported full workspace backup JSON")
            ExportUtils.shareFile(context, file, "application/json", "Save / Share 3ES Backup")
        }
    }

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            try {
                val count = repository.importBackupFromJson(json)
                _statusToast.value = "Restored $count items from backup"
            } catch (e: Exception) {
                _statusToast.value = "Invalid backup JSON: ${e.localizedMessage}"
            }
        }
    }
}
