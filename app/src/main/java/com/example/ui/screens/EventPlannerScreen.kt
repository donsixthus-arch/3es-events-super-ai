package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.CurrencyUtils
import com.example.core.ExportUtils
import com.example.data.ai.AiGenerationState
import com.example.data.local.UserPreferences
import com.example.ui.components.AiOutputPanel
import com.example.ui.components.BrandModuleTopBar
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PrimaryGenerateButton
import com.example.ui.components.StudioOptionChipRow

@Composable
fun EventPlannerScreen(
    aiState: AiGenerationState,
    userPrefs: UserPreferences,
    onBack: () -> Unit,
    onGenerate: (prompt: String, forceRefresh: Boolean) -> Unit,
    onRetry: () -> Unit,
    onSaveProject: (title: String, subtitle: String, content: String, budgetNgn: Double) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val eventTypes = listOf(
        "Wedding",
        "Birthday",
        "Funeral",
        "Conference",
        "Corporate Event",
        "Naming Ceremony",
        "Traditional Engagement",
        "Religious Event"
    )
    val deliverables = listOf(
        "Complete Event Plan",
        "12-Week Timeline",
        "Master Checklist",
        "Guest Management Plan",
        "Vendor Requirements",
        "Naira Budget Estimate",
        "Event-Day Schedule"
    )

    var selectedType by rememberSaveable { mutableStateOf("Wedding") }
    var selectedDeliverable by rememberSaveable { mutableStateOf("Complete Event Plan") }
    var eventTitle by rememberSaveable { mutableStateOf("Royal Moniya Celebration") }
    var guestCount by rememberSaveable { mutableStateOf("300") }
    var cityVenue by rememberSaveable { mutableStateOf("3ES Events Palace, Moniya, Ibadan") }
    var budgetNgn by rememberSaveable { mutableStateOf("4500000") }
    var notes by rememberSaveable { mutableStateOf("") }

    fun buildPrompt(): String = """
        Generate a detailed, production-ready **$selectedDeliverable** for a **$selectedType**.
        Event Title: $eventTitle
        Guest Count: $guestCount guests (include realistic 10% Nigerian party contingency note if applicable)
        Location / Venue: $cityVenue
        Target Budget: ₦$budgetNgn (NGN)
        Extra Client Preferences: ${notes.ifBlank { "Luxury hospitality standard, seamless guest flow, power & security backup." }}

        Include structured sections for:
        1. Executive Event Blueprint & Concept
        2. Timeline & Milestones
        3. Actionable Planning Checklist
        4. Guest Seating, Access & VIP Protocol
        5. Vendor Requirements & Staffing Matrix
        6. Detailed Nigerian Naira (₦) Budget Allocation
        7. Hour-by-Hour Event-Day Run of Show
    """.trimIndent()

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "AI Event Planner",
            subtitle = "Module 1 • Comprehensive Event Architecture",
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
                        Text("Event Category", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(
                            options = eventTypes,
                            selectedOption = selectedType,
                            onSelect = { selectedType = it }
                        )

                        Text("Primary Focus", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(
                            options = deliverables,
                            selectedOption = selectedDeliverable,
                            onSelect = { selectedDeliverable = it }
                        )

                        OutlinedTextField(
                            value = eventTitle,
                            onValueChange = { eventTitle = it },
                            label = { Text("Event Title / Couple or Host Name") },
                            modifier = Modifier.fillMaxWidth().testTag("planner_title_input"),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = guestCount,
                                onValueChange = { guestCount = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Guests") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = budgetNgn,
                                onValueChange = { budgetNgn = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Budget (₦)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1.4f),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = cityVenue,
                            onValueChange = { cityVenue = it },
                            label = { Text("City / Venue") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Special Requirements (Cultural rites, live band, indoor/outdoor)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        PrimaryGenerateButton(
                            label = "Generate $selectedType Plan",
                            isLoading = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming,
                            onClick = { onGenerate(buildPrompt(), false) },
                            testTag = "planner_generate_button"
                        )
                    }
                }
            }

            item {
                AiOutputPanel(
                    state = aiState,
                    title = "$selectedType — $eventTitle",
                    onRetry = onRetry,
                    onRegenerateFresh = { onGenerate(buildPrompt(), true) },
                    onSaveProject = { content ->
                        onSaveProject(
                            eventTitle.ifBlank { "$selectedType Plan" },
                            "$selectedType • $guestCount guests",
                            content,
                            CurrencyUtils.parseAmount(budgetNgn)
                        )
                    },
                    onExportPdf = { content ->
                        val file = ExportUtils.createBrandedPdf(
                            context = context,
                            title = eventTitle.ifBlank { "$selectedType Plan" },
                            docTypeLabel = "EVENT PLAN",
                            clientName = userPrefs.studentOrPlannerName,
                            bodyText = content,
                            businessName = userPrefs.businessName,
                            businessLocation = userPrefs.businessLocation
                        )
                        ExportUtils.shareFile(context, file, "application/pdf", "Share Event Plan PDF")
                    },
                    onCopiedMessage = onMessage
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
