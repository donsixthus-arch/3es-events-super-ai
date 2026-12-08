package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiGenerationState
import com.example.data.local.UserPreferences
import com.example.ui.components.AiOutputPanel
import com.example.ui.components.BrandModuleTopBar
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PrimaryGenerateButton
import com.example.ui.components.StudioOptionChipRow

@Composable
fun SocialMediaScreen(
    aiState: AiGenerationState,
    userPrefs: UserPreferences,
    onBack: () -> Unit,
    onGenerate: (prompt: String, forceRefresh: Boolean) -> Unit,
    onRetry: () -> Unit,
    onSaveProject: (title: String, subtitle: String, content: String, budgetNgn: Double) -> Unit,
    onMessage: (String) -> Unit,
) {
    val formats = listOf(
        "Instagram Caption & Hashtags",
        "Facebook Promotional Post",
        "WhatsApp Status & Broadcast Ad",
        "Full Promotional Campaign",
        "30-Day Marketing Calendar",
        "Luxury Business Bio & Description",
        "Brand Slogans & Taglines"
    )
    val toneOptions = listOf("Luxury & Editorial", "Warm & Welcoming Nigerian", "Urgent Seasonal Promo", "Academy Admissions")

    var selectedFormat by rememberSaveable { mutableStateOf("Instagram Caption & Hashtags") }
    var selectedTone by rememberSaveable { mutableStateOf("Luxury & Editorial") }
    var offerDetails by rememberSaveable { mutableStateOf("Early-bird 2026 wedding decoration, catering & Alaga packages + new Moniya Training Academy intake at 3ES Events Palace & School.") }

    fun buildPrompt(): String = """
        As Digital Growth Strategist for **${userPrefs.businessName}** (${userPrefs.businessLocation}), create ready-to-publish **$selectedFormat**.
        Brand Tone: $selectedTone
        Campaign Offer / Subject: $offerDetails
        Contact CTA: ${userPrefs.businessPhone}

        Deliver:
        - High-converting hooks, clean formatting, emojis used tastefully, clear WhatsApp/DM Call-to-Action, and local Ibadan/Oyo/Nigeria audience hashtags where appropriate.
        - Provide 3 variations or structured day-by-day slots if generating a calendar or slogans.
    """.trimIndent()

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "AI Social Media Manager",
            subtitle = "Module 11 • Instagram, Facebook, WhatsApp & Campaigns",
            onBack = onBack,
            userPrefs = userPrefs
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LuxuryCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Content Format", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(formats, selectedFormat, { selectedFormat = it })

                        Text("Brand Voice", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(toneOptions, selectedTone, { selectedTone = it })

                        OutlinedTextField(
                            value = offerDetails,
                            onValueChange = { offerDetails = it },
                            label = { Text("Service, Event or Promo Highlight") },
                            modifier = Modifier.fillMaxWidth().testTag("social_offer_input"),
                            minLines = 3
                        )

                        PrimaryGenerateButton(
                            label = "Generate Marketing Copy",
                            isLoading = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming,
                            onClick = { onGenerate(buildPrompt(), false) },
                            testTag = "social_generate_button"
                        )
                    }
                }
            }

            item {
                AiOutputPanel(
                    state = aiState,
                    title = selectedFormat,
                    onRetry = onRetry,
                    onRegenerateFresh = { onGenerate(buildPrompt(), true) },
                    onSaveProject = { content ->
                        onSaveProject("Social — $selectedFormat", selectedTone, content, 0.0)
                    },
                    onCopiedMessage = onMessage
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
