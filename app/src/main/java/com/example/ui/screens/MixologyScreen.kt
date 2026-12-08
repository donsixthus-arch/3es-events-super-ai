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
fun MixologyScreen(
    aiState: AiGenerationState,
    userPrefs: UserPreferences,
    onBack: () -> Unit,
    onGenerate: (prompt: String, forceRefresh: Boolean) -> Unit,
    onRetry: () -> Unit,
    onSaveProject: (title: String, subtitle: String, content: String, budgetNgn: Double) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val drinkModes = listOf(
        "Nigerian-Inspired Signatures",
        "Mocktails (Zero Alcohol)",
        "Classic & Luxury Cocktails",
        "Batch Preparation Formula",
        "Printable Bar Drink Menu",
        "Mixology Master Lesson"
    )

    var selectedMode by rememberSaveable { mutableStateOf("Nigerian-Inspired Signatures") }
    var servingsStr by rememberSaveable { mutableStateOf("200") }
    var glassSizeMlStr by rememberSaveable { mutableStateOf("250") }
    var themeNotes by rememberSaveable { mutableStateOf("Hibiscus Zobo Citrus Spritz, Pineapple Ginger Fizz, Chapman Royale, Watermelon Mint Cooler") }

    val servings = (servingsStr.toIntOrNull() ?: 0).coerceAtLeast(0)
    val glassMl = (glassSizeMlStr.toIntOrNull() ?: 250).coerceAtLeast(100)
    val totalLitres = (servings * glassMl) / 1000.0
    val iceKg = ceil(servings * 0.65)
    val estBarBudgetNgn = servings * 1200.0

    fun buildPrompt(): String = """
        As Master Mixologist & Beverage Instructor at 3ES Events Palace & School, create a complete **$selectedMode** guide.
        Batch Size: $servings servings ($glassMl ml per glass = ${"%.1f".format(totalLitres)} Litres total)
        Signature Focus / Flavours: $themeNotes

        Include:
        1. Curated Drink Recipes with exact single-glass AND scaled batch quantities (Litres, ml, kg of fruit/ice, sugar syrups)
        2. Garnish, Ice & Glassware Prep Checklist
        3. Mobile Bar Setup & Chilling Protocol (when to add sparkling mixers)
        4. Estimated Ingredient Cost & Selling Price in Nigerian Naira (₦)
    """.trimIndent()

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "AI Mixology Studio",
            subtitle = "Module 7 • Cocktails, Mocktails & Batch Scaling",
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
                        Text("Mixology Mode", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(drinkModes, selectedMode, { selectedMode = it })

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = servingsStr,
                                onValueChange = { servingsStr = it.filter { c -> c.isDigit() } },
                                label = { Text("Total Servings") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = glassSizeMlStr,
                                onValueChange = { glassSizeMlStr = it.filter { c -> c.isDigit() } },
                                label = { Text("Glass (ml)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = themeNotes,
                            onValueChange = { themeNotes = it },
                            label = { Text("Drink Names / Flavour Notes") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        PrimaryGenerateButton(
                            label = "Generate Mixology Guide",
                            isLoading = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming,
                            onClick = { onGenerate(buildPrompt(), false) },
                            testTag = "mixology_generate_button"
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
                            "BATCH VOLUME & ICE CALCULATOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImperialGold,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Batch Volume", style = MaterialTheme.typography.bodyMedium)
                            Text("${"%.1f".format(totalLitres)} Litres", style = MaterialTheme.typography.titleSmall)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Crystal Ice Required (0.65kg/guest)", style = MaterialTheme.typography.bodyMedium)
                            Text("${iceKg.toInt()} kg", style = MaterialTheme.typography.titleSmall)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Est. Bar Package Benchmark", style = MaterialTheme.typography.bodyMedium)
                            Text(CurrencyUtils.formatNaira(estBarBudgetNgn), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }

            item {
                AiOutputPanel(
                    state = aiState,
                    title = "$selectedMode ($servings Servings)",
                    onRetry = onRetry,
                    onRegenerateFresh = { onGenerate(buildPrompt(), true) },
                    onSaveProject = { content ->
                        onSaveProject(
                            "Mixology — $selectedMode",
                            "$servings servings • ${"%.1f".format(totalLitres)}L",
                            content,
                            estBarBudgetNgn
                        )
                    },
                    onExportPdf = { content ->
                        val file = ExportUtils.createBrandedPdf(
                            context = context,
                            title = "$selectedMode — Drink Menu & Batch",
                            docTypeLabel = "MIXOLOGY MENU",
                            clientName = userPrefs.studentOrPlannerName,
                            bodyText = content,
                            businessName = userPrefs.businessName,
                            businessLocation = userPrefs.businessLocation
                        )
                        ExportUtils.shareFile(context, file, "application/pdf", "Share Mixology PDF")
                    },
                    onCopiedMessage = onMessage
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
