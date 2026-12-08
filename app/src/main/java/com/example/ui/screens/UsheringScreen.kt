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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.theme.ImperialGold
import kotlin.math.ceil

@Composable
fun UsheringScreen(
    aiState: AiGenerationState,
    userPrefs: UserPreferences,
    onBack: () -> Unit,
    onGenerate: (prompt: String, forceRefresh: Boolean) -> Unit,
    onRetry: () -> Unit,
    onSaveProject: (title: String, subtitle: String, content: String, budgetNgn: Double) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val modes = listOf(
        "Complete Ushering Plan",
        "Staff Assignments & Zones",
        "Duty Schedule & Rotations",
        "Guest Reception SOP",
        "Usher Training Manual",
        "Conduct Guidelines & Checklist"
    )

    var selectedMode by rememberSaveable { mutableStateOf("Complete Ushering Plan") }
    var guestCountStr by rememberSaveable { mutableStateOf("350") }
    var eventStyle by rememberSaveable { mutableStateOf("Grand Wedding Reception") }
    var payPerUsherStr by rememberSaveable { mutableStateOf("12000") }

    val guests = (guestCountStr.toIntOrNull() ?: 0).coerceAtLeast(0)
    val recommendedUshers = if (guests > 0) (ceil(guests / 25.0).toInt() + 2) else 0 // +2 VIP/Gate leads
    val payPerUsher = CurrencyUtils.parseAmount(payPerUsherStr)
    val totalPayroll = recommendedUshers * payPerUsher

    fun buildPrompt(): String = """
        As Head of Hospitality Protocol at 3ES Events Palace & School, produce a **$selectedMode** for **$eventStyle**.
        Expected Guests: $guests
        Recommended Squad Size: $recommendedUshers ushers (including 1 Team Lead & 1 VIP Coordinator)
        Standard Shift Allowance: ${CurrencyUtils.formatNaira(payPerUsher)} per usher

        Include:
        - Zone Allocation Matrix (Gate/IV Check, Gift & Aso-Ebi Desk, High Table Escort, Hall Aisles, Souvenir Control)
        - Hour-by-Hour Shift Duty Schedule & Break Rotations
        - Guest Greeting Scripts & VIP Etiquette
        - Dress Code, Grooming & Professional Conduct Rules
        - Pre-Event & Post-Event Ushering Checklists
    """.trimIndent()

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "Professional Ushering",
            subtitle = "Module 5 • Staffing Ratios, SOPs & Protocol",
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
                        Text("Protocol Deliverable", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(modes, selectedMode, { selectedMode = it })

                        OutlinedTextField(
                            value = eventStyle,
                            onValueChange = { eventStyle = it },
                            label = { Text("Event Type / Setting") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = guestCountStr,
                                onValueChange = { guestCountStr = it.filter { c -> c.isDigit() } },
                                label = { Text("Expected Guests") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = payPerUsherStr,
                                onValueChange = { payPerUsherStr = it.filter { c -> c.isDigit() } },
                                label = { Text("Pay/Usher (₦)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        PrimaryGenerateButton(
                            label = "Generate Ushering Protocol",
                            isLoading = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming,
                            onClick = { onGenerate(buildPrompt(), false) },
                            testTag = "ushering_generate_button"
                        )
                    }
                }
            }

            item {
                LuxuryCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "STAFFING RATIO CALCULATOR (1:25 + 2 LEADS)",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImperialGold,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Recommended Squad Size", style = MaterialTheme.typography.bodyMedium)
                            Text("$recommendedUshers Ushers", style = MaterialTheme.typography.titleSmall)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Estimated Staffing Payroll", style = MaterialTheme.typography.bodyMedium)
                            Text(CurrencyUtils.formatNaira(totalPayroll), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }

            item {
                AiOutputPanel(
                    state = aiState,
                    title = "$selectedMode ($recommendedUshers Ushers)",
                    onRetry = onRetry,
                    onRegenerateFresh = { onGenerate(buildPrompt(), true) },
                    onSaveProject = { content ->
                        onSaveProject(
                            "Ushering — $eventStyle",
                            "$recommendedUshers ushers • $guests guests",
                            content,
                            totalPayroll
                        )
                    },
                    onExportPdf = { content ->
                        val file = ExportUtils.createBrandedPdf(
                            context = context,
                            title = "Ushering Protocol — $eventStyle",
                            docTypeLabel = "USHERING SOP",
                            clientName = userPrefs.studentOrPlannerName,
                            bodyText = content,
                            businessName = userPrefs.businessName,
                            businessLocation = userPrefs.businessLocation
                        )
                        ExportUtils.shareFile(context, file, "application/pdf", "Share Ushering PDF")
                    },
                    onCopiedMessage = onMessage
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
