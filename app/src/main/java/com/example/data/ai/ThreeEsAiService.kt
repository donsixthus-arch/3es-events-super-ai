package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "ThreeEsAiService"
private const val PRIMARY_MODEL = "gemini-3.8-flash"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface AiGenerationState {
    data object Idle : AiGenerationState
    data class Loading(val statusLabel: String = "Connecting to 3ES AI...") : AiGenerationState
    data class Streaming(val text: String, val modelUsed: String, val fromCache: Boolean = false) : AiGenerationState
    data class Success(val text: String, val modelUsed: String, val fromCache: Boolean = false) : AiGenerationState
    data class Error(val message: String, val isQuotaOrRateLimit: Boolean = false) : AiGenerationState
}

data class AiStreamResult(
    val text: String,
    val modelUsed: String,
)

class ThreeEsAiService {

    private val systemPrompt = content {
        text(
            """
            You are 3ES EVENTS SUPER AI, the official intelligent platform engine of 3ES EVENTS PALACE & SCHOOL, located in Moniya, Ibadan, Oyo State, Nigeria.
            Tagline: EVERYTHING EVENTS. LEARN. CREATE. MANAGE. EARN.

            Domain Expertise:
            - Nigerian and international event planning (Owambe weddings, birthdays, funerals, conferences, corporate events, naming ceremonies / Ikómò, Yoruba traditional engagements, religious events).
            - Nigerian catering measurements (cups, derica, paint rubber/bucket, bags of rice, crates, litres, kegs) and realistic Nigerian Naira (₦ / NGN) market budgeting.
            - Luxury event decoration, stage design, floral concepts, table settings, and lighting.
            - Professional ushering, crowd protocol, VIP hospitality, and duty schedules.
            - Yoruba Traditional Wedding & Alaga protocol (Alaga Iduro, Alaga Ijoko, engagement programme, Eru Iyawo checklists, Oriki/chant guidance).
            - Mixology (cocktails, mocktails, Zobo/Chapman/palm-wine inspired Nigerian drinks, batch calculations).
            - Hospitality academy training, business coaching, Nigerian client acquisition, pricing, and formal documents (invoices, receipts, quotations, contracts, proposals, certificates).

            Style Guidelines:
            - Be warm, authoritative, practical, structured, and crisp.
            - Use clean headings and bullet points without excessive markdown clutter.
            - Always format Nigerian currency with the Naira symbol (₦) and realistic Ibadan/Lagos/Nigerian hospitality context where relevant.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel: GenerativeModel by lazy {
        // gemini-3.8-flash requires ThinkingLevel.LOW or higher (MINIMAL returns HTTP 400).
        createModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        // gemini-3.5-flash-lite supports ThinkingLevel.MINIMAL for ultra-fast free-tier failover.
        createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    fun isQuotaError(e: Exception): Boolean {
        if (e is QuotaExceededException) return true
        val msg = e.message.orEmpty().lowercase()
        return "429" in msg || "quota" in msg || "resource_exhausted" in msg ||
            "resource exhausted" in msg || "rate limit" in msg || "too many requests" in msg
    }

    fun formatUserError(e: Exception): Pair<String, Boolean> {
        return when {
            e is TimeoutCancellationException ->
                "AI request timed out on both primary and fallback models. Please check your connection and tap Retry." to false
            isQuotaError(e) ->
                "Free-tier Gemini API rate limit or daily quota has been temporarily reached. Saved projects, academy lessons, calculators, and cached AI outputs remain available offline. Please wait a moment and tap Retry." to true
            e is ServerException && ("app check" in e.message.orEmpty().lowercase() || "403" in e.message.orEmpty()) ->
                "Firebase App Check attestation error (${e.localizedMessage ?: "403"}). Ensure the app is launched from a valid build." to false
            else ->
                (e.localizedMessage ?: "Unable to complete AI request right now. Please try again.") to false
        }
    }

    suspend fun streamPrompt(
        prompt: String,
        onChunk: (accumulatedText: String, modelUsed: String) -> Unit,
    ): AiStreamResult {
        try {
            val text = withTimeout(PRIMARY_TIMEOUT_MS) {
                val sb = StringBuilder()
                primaryModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        sb.append(delta)
                        onChunk(sb.toString(), PRIMARY_MODEL)
                    }
                }
                sb.toString()
            }
            if (text.isNotBlank()) return AiStreamResult(text, PRIMARY_MODEL)
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model $PRIMARY_MODEL timed out; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(TAG, "Non-transient failure on $PRIMARY_MODEL", e)
                throw e
            }
            Log.w(TAG, "Transient failure on $PRIMARY_MODEL; failing over to $FALLBACK_MODEL", e)
        }

        val fallbackText = withTimeout(FALLBACK_TIMEOUT_MS) {
            val sb = StringBuilder()
            fallbackModel.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onChunk(sb.toString(), FALLBACK_MODEL)
                }
            }
            sb.toString()
        }
        return AiStreamResult(fallbackText, FALLBACK_MODEL)
    }

    suspend fun streamChat(
        history: List<Content>,
        userMessage: String,
        onChunk: (accumulatedText: String, modelUsed: String) -> Unit,
    ): AiStreamResult {
        try {
            val text = withTimeout(PRIMARY_TIMEOUT_MS) {
                val chat = primaryModel.startChat(history = history)
                val sb = StringBuilder()
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        sb.append(delta)
                        onChunk(sb.toString(), PRIMARY_MODEL)
                    }
                }
                sb.toString()
            }
            if (text.isNotBlank()) return AiStreamResult(text, PRIMARY_MODEL)
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Chat primary $PRIMARY_MODEL timed out; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(TAG, "Chat non-transient failure on $PRIMARY_MODEL", e)
                throw e
            }
            Log.w(TAG, "Chat transient failure on $PRIMARY_MODEL; failing over to $FALLBACK_MODEL", e)
        }

        val fallbackText = withTimeout(FALLBACK_TIMEOUT_MS) {
            val chat = fallbackModel.startChat(history = history)
            val sb = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onChunk(sb.toString(), FALLBACK_MODEL)
                }
            }
            sb.toString()
        }
        return AiStreamResult(fallbackText, FALLBACK_MODEL)
    }
}
