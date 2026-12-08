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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.ExportUtils
import com.example.data.ai.AiGenerationState
import com.example.data.local.UserPreferences
import com.example.ui.components.AiOutputPanel
import com.example.ui.components.BrandModuleTopBar
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PrimaryGenerateButton
import com.example.ui.components.StudioOptionChipRow

@Composable
fun BusinessCoachScreen(
    aiState: AiGenerationState,
    userPrefs: UserPreferences,
    onBack: () -> Unit,
    onGenerate: (prompt: String, forceRefresh: Boolean) -> Unit,
    onRetry: () -> Unit,
    onSaveProject: (title: String, subtitle: String, content: String, budgetNgn: Double) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val topics = listOf(
        "Start an Event Business",
        "Find High-Paying Customers",
        "How to Price Services (₦)",
        "Market Online Effectively",
        "Manage Clients & Enquiries",
        "Increase Profitability",
        "Develop Winning Business Proposals"
    )
    val niches = listOf("Full Event Planning", "Catering & Small Chops", "Event Decoration", "Ushering Agency", "Mobile Mixology Bar", "Alaga Services")

    var selectedTopic by rememberSaveable { mutableStateOf("Start an Event Business") }
    var selectedNiche by rememberSaveable { mutableStateOf("Full Event Planning") }
    var businessStage by rememberSaveable { mutableStateOf("Growing studio based in Ibadan / Oyo State") }
    var specificGoal by rememberSaveable { mutableStateOf("Close 4 high-ticket wedding or corporate contracts per month with 30%+ profit margin.") }

    fun buildPrompt(): String = """
        Act as Senior Hospitality Business Coach at 3ES Events Palace & School (Moniya, Ibadan).
        Deliver an actionable, practical masterclass on: **$selectedTopic**
        Business Niche: $selectedNiche
        Current Stage & Market: $businessStage
        Target Goal: $specificGoal

        Include:
        1. Strategic Step-by-Step Playbook tailored to the Nigerian hospitality economy
        2. Realistic Naira (₦) Pricing Tiers or Capital Breakdown
        3. Client Scripts / Proposal Outline Ready to Use Today
        4. Profitability Traps to Avoid & 30-Day Execution Milestones
    """.trimIndent()

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "AI Business Coach",
            subtitle = "Module 9 • Strategy, Pricing & Growth",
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
                        Text("Coaching Topic", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(topics, selectedTopic, { selectedTopic = it })

                        Text("Your Specialty", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(niches, selectedNiche, { selectedNiche = it })

                        OutlinedTextField(
                            value = businessStage,
                            onValueChange = { businessStage = it },
                            label = { Text("Business Stage & City") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = specificGoal,
                            onValueChange = { specificGoal = it },
                            label = { Text("Your Challenge or Revenue Goal") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        PrimaryGenerateButton(
                            label = "Get Business Coaching Plan",
                            isLoading = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming,
                            onClick = { onGenerate(buildPrompt(), false) },
                            testTag = "coach_generate_button"
                        )
                    }
                }
            }

            item {
                AiOutputPanel(
                    state = aiState,
                    title = "$selectedTopic — $selectedNiche",
                    onRetry = onRetry,
                    onRegenerateFresh = { onGenerate(buildPrompt(), true) },
                    onSaveProject = { content ->
                        onSaveProject("Business Coach — $selectedTopic", selectedNiche, content, 0.0)
                    },
                    onExportPdf = { content ->
                        val file = ExportUtils.createBrandedPdf(
                            context = context,
                            title = "$selectedTopic ($selectedNiche)",
                            docTypeLabel = "BUSINESS COACHING",
                            clientName = userPrefs.studentOrPlannerName,
                            bodyText = content,
                            businessName = userPrefs.businessName,
                            businessLocation = userPrefs.businessLocation
                        )
                        ExportUtils.shareFile(context, file, "application/pdf", "Share Coaching PDF")
                    },
                    onCopiedMessage = onMessage
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
