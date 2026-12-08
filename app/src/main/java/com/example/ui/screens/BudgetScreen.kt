package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.CurrencyUtils
import com.example.data.ai.AiGenerationState
import com.example.data.local.BudgetEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.AiOutputPanel
import com.example.ui.components.BrandModuleTopBar
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySectionHeader
import com.example.ui.components.PrimaryGenerateButton
import com.example.ui.theme.ImperialGold

@Composable
fun BudgetScreen(
    savedBudgets: List<BudgetEntity>,
    aiState: AiGenerationState,
    userPrefs: UserPreferences,
    onBack: () -> Unit,
    onSaveBudget: (BudgetEntity) -> Unit,
    onDeleteBudget: (Long) -> Unit,
    onAnalyzeWithAi: (prompt: String, forceRefresh: Boolean) -> Unit,
    onRetryAi: () -> Unit,
    onSaveProject: (title: String, subtitle: String, content: String, budgetNgn: Double) -> Unit,
    onMessage: (String) -> Unit,
) {
    var eventName by rememberSaveable { mutableStateOf("Ibadan Royal Wedding") }
    var clientName by rememberSaveable { mutableStateOf("Chief & Mrs. Adeyemi") }
    var guestCountStr by rememberSaveable { mutableStateOf("300") }

    var venueStr by rememberSaveable { mutableStateOf("650000") }
    var cateringStr by rememberSaveable { mutableStateOf("1850000") }
    var decorStr by rememberSaveable { mutableStateOf("750000") }
    var equipmentStr by rememberSaveable { mutableStateOf("280000") }
    var transportStr by rememberSaveable { mutableStateOf("140000") }
    var staffingStr by rememberSaveable { mutableStateOf("220000") }
    var entertainmentStr by rememberSaveable { mutableStateOf("350000") }
    var miscStr by rememberSaveable { mutableStateOf("160000") }
    var revenueStr by rememberSaveable { mutableStateOf("5800000") }

    val venue = CurrencyUtils.parseAmount(venueStr)
    val catering = CurrencyUtils.parseAmount(cateringStr)
    val decor = CurrencyUtils.parseAmount(decorStr)
    val equipment = CurrencyUtils.parseAmount(equipmentStr)
    val transport = CurrencyUtils.parseAmount(transportStr)
    val staffing = CurrencyUtils.parseAmount(staffingStr)
    val entertainment = CurrencyUtils.parseAmount(entertainmentStr)
    val misc = CurrencyUtils.parseAmount(miscStr)
    val expectedRevenue = CurrencyUtils.parseAmount(revenueStr)

    val totalExpenses = venue + catering + decor + equipment + transport + staffing + entertainment + misc
    val profit = expectedRevenue - totalExpenses
    val marginPercent = if (expectedRevenue > 0) (profit / expectedRevenue) * 100.0 else 0.0
    val expenseRatio = if (expectedRevenue > 0) (totalExpenses / expectedRevenue).toFloat().coerceIn(0f, 1f) else 0f

    fun buildPrompt(): String = """
        Audit this Nigerian Naira (₦) event budget for **$eventName** ($guestCountStr guests, Client: $clientName):
        - Venue: ${CurrencyUtils.formatNaira(venue)}
        - Catering: ${CurrencyUtils.formatNaira(catering)}
        - Decoration: ${CurrencyUtils.formatNaira(decor)}
        - Equipment Rental: ${CurrencyUtils.formatNaira(equipment)}
        - Transportation & Logistics: ${CurrencyUtils.formatNaira(transport)}
        - Staffing & Ushering: ${CurrencyUtils.formatNaira(staffing)}
        - Entertainment (MC/DJ/Band): ${CurrencyUtils.formatNaira(entertainment)}
        - Miscellaneous: ${CurrencyUtils.formatNaira(misc)}
        Total Estimated Expenses: ${CurrencyUtils.formatNaira(totalExpenses)}
        Expected Revenue: ${CurrencyUtils.formatNaira(expectedRevenue)}
        Projected Profit: ${CurrencyUtils.formatNaira(profit)} (${"%.1f".format(marginPercent)}%)

        Provide:
        1. Financial Health Assessment & Inflation Risk Warnings
        2. Top 3 Cost Optimization Recommendations without lowering hospitality quality
        3. Suggested Client Payment Milestone Schedule (60% / 30% / 10%)
    """.trimIndent()

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "AI Budget Calculator",
            subtitle = "Module 4 • Nigerian Naira (₦) & Profit Margin",
            onBack = onBack,
            userPrefs = userPrefs
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Financial Summary Card
            item {
                LuxuryCard(containerColor = MaterialTheme.colorScheme.primary) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "LIVE FINANCIAL SUMMARY (NGN)",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImperialGold
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Estimated Expenses", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary)
                            Text(CurrencyUtils.formatNaira(totalExpenses), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Expected Revenue", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary)
                            Text(CurrencyUtils.formatNaira(expectedRevenue), style = MaterialTheme.typography.titleMedium, color = ImperialGold)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Net Profit", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
                            Text(
                                text = CurrencyUtils.formatNaira(profit),
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (profit >= 0) ImperialGold else MaterialTheme.colorScheme.errorContainer
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Profit Margin", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                            Text("${"%.1f".format(marginPercent)}%", style = MaterialTheme.typography.titleSmall, color = ImperialGold)
                        }
                        LinearProgressIndicator(
                            progress = { expenseRatio },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = ImperialGold,
                            trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                        )
                        Text(
                            text = "Cost-to-Revenue Ratio: ${(expenseRatio * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                        )
                    }
                }
            }

            // Inputs Form
            item {
                LuxuryCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = eventName,
                            onValueChange = { eventName = it },
                            label = { Text("Event Name") },
                            modifier = Modifier.fillMaxWidth().testTag("budget_event_input"),
                            singleLine = true
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = clientName,
                                onValueChange = { clientName = it },
                                label = { Text("Client Name") },
                                modifier = Modifier.weight(1.4f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = guestCountStr,
                                onValueChange = { guestCountStr = it.filter { c -> c.isDigit() } },
                                label = { Text("Guests") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.8f),
                                singleLine = true
                            )
                        }

                        NumericRow("Venue (₦)", venueStr, { venueStr = it }, "Catering (₦)", cateringStr, { cateringStr = it })
                        NumericRow("Decoration (₦)", decorStr, { decorStr = it }, "Equipment Rental (₦)", equipmentStr, { equipmentStr = it })
                        NumericRow("Transport (₦)", transportStr, { transportStr = it }, "Staffing (₦)", staffingStr, { staffingStr = it })
                        NumericRow("Entertainment (₦)", entertainmentStr, { entertainmentStr = it }, "Miscellaneous (₦)", miscStr, { miscStr = it })

                        OutlinedTextField(
                            value = revenueStr,
                            onValueChange = { revenueStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Expected Client Revenue (₦)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                onSaveBudget(
                                    BudgetEntity(
                                        eventName = eventName.ifBlank { "Untitled Event" },
                                        clientName = clientName,
                                        guestCount = guestCountStr.toIntOrNull() ?: 100,
                                        venueCost = venue,
                                        cateringCost = catering,
                                        decorationCost = decor,
                                        equipmentCost = equipment,
                                        transportCost = transport,
                                        staffingCost = staffing,
                                        entertainmentCost = entertainment,
                                        miscCost = misc,
                                        expectedRevenue = expectedRevenue
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_budget_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null)
                            Spacer(Modifier.padding(4.dp))
                            Text("Save Budget to Local Vault")
                        }

                        PrimaryGenerateButton(
                            label = "AI Profit & Cost Optimization",
                            isLoading = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming,
                            onClick = { onAnalyzeWithAi(buildPrompt(), false) },
                            testTag = "budget_ai_button"
                        )
                    }
                }
            }

            item {
                AiOutputPanel(
                    state = aiState,
                    title = "AI Budget Audit — $eventName",
                    onRetry = onRetryAi,
                    onRegenerateFresh = { onAnalyzeWithAi(buildPrompt(), true) },
                    onSaveProject = { content ->
                        onSaveProject(
                            "Budget Audit — $eventName",
                            "Margin ${"%.1f".format(marginPercent)}%",
                            content,
                            totalExpenses
                        )
                    },
                    onCopiedMessage = onMessage
                )
            }

            item {
                LuxurySectionHeader(
                    eyebrow = "Saved Calculations",
                    title = "Saved Budgets (${savedBudgets.size})"
                )
            }

            items(savedBudgets, key = { it.id }) { item ->
                LuxuryCard(
                    modifier = Modifier.clickable {
                        eventName = item.eventName
                        clientName = item.clientName
                        guestCountStr = item.guestCount.toString()
                        venueStr = item.venueCost.toLong().toString()
                        cateringStr = item.cateringCost.toLong().toString()
                        decorStr = item.decorationCost.toLong().toString()
                        equipmentStr = item.equipmentCost.toLong().toString()
                        transportStr = item.transportCost.toLong().toString()
                        staffingStr = item.staffingCost.toLong().toString()
                        entertainmentStr = item.entertainmentCost.toLong().toString()
                        miscStr = item.miscCost.toLong().toString()
                        revenueStr = item.expectedRevenue.toLong().toString()
                        onMessage("Loaded '${item.eventName}' into calculator")
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.eventName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Expenses: ${CurrencyUtils.formatNaira(item.totalExpenses)} • Profit: ${CurrencyUtils.formatNaira(item.profit)} (${"%.1f".format(item.profitMarginPercent)}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteBudget(item.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete budget")
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun NumericRow(
    label1: String,
    val1: String,
    onChange1: (String) -> Unit,
    label2: String,
    val2: String,
    onChange2: (String) -> Unit,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = val1,
            onValueChange = { onChange1(it.filter { c -> c.isDigit() }) },
            label = { Text(label1) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
            singleLine = true
        )
        OutlinedTextField(
            value = val2,
            onValueChange = { onChange2(it.filter { c -> c.isDigit() }) },
            label = { Text(label2) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
            singleLine = true
        )
    }
}
