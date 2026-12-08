package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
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
fun CateringScreen(
    aiState: AiGenerationState,
    userPrefs: UserPreferences,
    onBack: () -> Unit,
    onGenerate: (prompt: String, forceRefresh: Boolean) -> Unit,
    onRetry: () -> Unit,
    onSaveProject: (title: String, subtitle: String, content: String, budgetNgn: Double) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val cuisines = listOf("Nigerian Party Menu", "Continental & Nigerian Fusion", "International Banquet", "Small Chops & Grill", "Executive Corporate Buffet")
    val outputs = listOf(
        "Full Menu & Bulk Quantities",
        "Market Shopping List (₦)",
        "Recipes & Prep Schedule",
        "Client Catering Quotation",
        "Cost & Profit Breakdown"
    )

    var selectedCuisine by rememberSaveable { mutableStateOf("Nigerian Party Menu") }
    var selectedOutput by rememberSaveable { mutableStateOf("Full Menu & Bulk Quantities") }
    var guestCountStr by rememberSaveable { mutableStateOf("250") }
    var pricePerPlateStr by rememberSaveable { mutableStateOf("8500") }
    var dishesInput by rememberSaveable { mutableStateOf("Smoky Party Jollof, Fried Rice, Amala & Ewedu/Gbegiri, Peppered Chicken, Small Chops") }

    val guests = (guestCountStr.toIntOrNull() ?: 0).coerceAtLeast(0)
    val pricePerPlate = CurrencyUtils.parseAmount(pricePerPlateStr)

    // Instant deterministic Nigerian measurement & profit estimator
    val riceBags50Kg = if (guests > 0) ceil((guests * 0.7) / 230.0 * 10.0) / 10.0 else 0.0
    val oilKegs25L = if (guests > 0) ceil((guests / 150.0) * 10.0) / 10.0 else 0.0
    val chickenCartons10Kg = if (guests > 0) ceil((guests * 0.65) / 40.0 * 10.0) / 10.0 else 0.0
    val pepperBaskets = if (guests > 0) ceil((guests / 120.0) * 10.0) / 10.0 else 0.0
    val grossRevenue = guests * pricePerPlate
    val estFoodCost = grossRevenue * 0.45
    val estOpsFuelStaff = grossRevenue * 0.22
    val estNetProfit = grossRevenue - estFoodCost - estOpsFuelStaff

    fun buildPrompt(): String = """
        Act as the Executive Culinary Director at 3ES Events Palace & School (Moniya, Ibadan).
        Generate a complete **$selectedOutput** for a **$selectedCuisine**.
        Guest Count: $guests guests
        Selling Price Per Plate: ${CurrencyUtils.formatNaira(pricePerPlate)}
        Requested Dishes: $dishesInput

        Requirements:
        - Use authentic Nigerian market measurements where applicable (50kg bags of rice, derica, paint rubber/bucket, 25L vegetable oil kegs, tomato/pepper baskets, cartons of chicken/fish, crates of eggs, kg of beef/goat meat).
        - Provide exact ingredient quantities, market shopping list with realistic Nigerian Naira (₦) estimates, step-by-step commercial kitchen preparation schedule, food safety hot-holding notes, and a clear Cost vs Revenue vs Net Profit calculation.
    """.trimIndent()

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "AI Catering Assistant",
            subtitle = "Module 2 • Nigerian Measurements & Naira Costing",
            onBack = onBack,
            userPrefs = userPrefs
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Image(
                    painter = painterResource(id = R.drawable.img_catering_showcase),
                    contentDescription = "Nigerian and international banquet spread",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                        .clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop
                )
            }

            item {
                LuxuryCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Menu Style", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(cuisines, selectedCuisine, { selectedCuisine = it })

                        Text("Deliverable Type", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(outputs, selectedOutput, { selectedOutput = it })

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = guestCountStr,
                                onValueChange = { guestCountStr = it.filter { c -> c.isDigit() } },
                                label = { Text("Guest Count") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("catering_guests_input"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = pricePerPlateStr,
                                onValueChange = { pricePerPlateStr = it.filter { c -> c.isDigit() } },
                                label = { Text("Price/Plate (₦)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1.2f),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = dishesInput,
                            onValueChange = { dishesInput = it },
                            label = { Text("Selected Dishes / Courses") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        PrimaryGenerateButton(
                            label = "Generate Catering Blueprint",
                            isLoading = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming,
                            onClick = { onGenerate(buildPrompt(), false) },
                            testTag = "catering_generate_button"
                        )
                    }
                }
            }

            // Instant Nigerian Bulk Scale & Profit Summary
            item {
                LuxuryCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "INSTANT BULK SCALE & MARGIN PREVIEW ($guests GUESTS)",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImperialGold,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Rice (50kg Bags)", style = MaterialTheme.typography.bodyMedium)
                            Text("$riceBags50Kg bags", style = MaterialTheme.typography.titleSmall)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Vegetable Oil (25L Kegs)", style = MaterialTheme.typography.bodyMedium)
                            Text("$oilKegs25L kegs", style = MaterialTheme.typography.titleSmall)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Chicken (10kg Cartons)", style = MaterialTheme.typography.bodyMedium)
                            Text("$chickenCartons10Kg cartons", style = MaterialTheme.typography.titleSmall)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tomato/Pepper Baskets", style = MaterialTheme.typography.bodyMedium)
                            Text("$pepperBaskets baskets", style = MaterialTheme.typography.titleSmall)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Gross Quotation", style = MaterialTheme.typography.bodyMedium)
                            Text(CurrencyUtils.formatNaira(grossRevenue), style = MaterialTheme.typography.titleSmall)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Est. Ingredients (45%) + Ops (22%)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(CurrencyUtils.formatNaira(estFoodCost + estOpsFuelStaff), style = MaterialTheme.typography.bodySmall)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Target Net Profit (~33%)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
                            Text(CurrencyUtils.formatNaira(estNetProfit), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            }

            item {
                AiOutputPanel(
                    state = aiState,
                    title = "$selectedCuisine ($guests Guests)",
                    onRetry = onRetry,
                    onRegenerateFresh = { onGenerate(buildPrompt(), true) },
                    onSaveProject = { content ->
                        onSaveProject(
                            "$selectedCuisine ($guests Guests)",
                            selectedOutput,
                            content,
                            estFoodCost + estOpsFuelStaff
                        )
                    },
                    onExportPdf = { content ->
                        val file = ExportUtils.createBrandedPdf(
                            context = context,
                            title = "$selectedCuisine — $guests Guests",
                            docTypeLabel = "CATERING BLUEPRINT",
                            clientName = userPrefs.studentOrPlannerName,
                            bodyText = content,
                            businessName = userPrefs.businessName,
                            businessLocation = userPrefs.businessLocation
                        )
                        ExportUtils.shareFile(context, file, "application/pdf", "Share Catering PDF")
                    },
                    onCopiedMessage = onMessage
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
