package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.ImperialGold

private data class DecorPalettePreset(
    val name: String,
    val primaryHex: Color,
    val secondaryHex: Color,
    val accentHex: Color,
)

@Composable
fun DecorationScreen(
    aiState: AiGenerationState,
    userPrefs: UserPreferences,
    onBack: () -> Unit,
    onGenerate: (prompt: String, forceRefresh: Boolean) -> Unit,
    onRetry: () -> Unit,
    onSaveProject: (title: String, subtitle: String, content: String, budgetNgn: Double) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val decorFocuses = listOf(
        "Wedding Decoration",
        "Birthday Decoration",
        "Stage & Backdrop",
        "Table Settings",
        "Entrance & Walkway",
        "Floral Arrangements",
        "Traditional Engagement Decor"
    )

    val palettes = listOf(
        DecorPalettePreset("Ivory, Obsidian & Brushed Gold", Color(0xFFFAF8F4), Color(0xFF141414), Color(0xFFD4AF37)),
        DecorPalettePreset("Emerald, Champagne & White", Color(0xFFFFFFFF), Color(0xFF1B6B4A), Color(0xFFD9B45A)),
        DecorPalettePreset("Royal Plum, Blush & Gold", Color(0xFFFCEEF2), Color(0xFF531B44), Color(0xFFC59B27)),
        DecorPalettePreset("Terracotta, Ivory & Bronze", Color(0xFFFDF8F2), Color(0xFFA84323), Color(0xFFB68B1B)),
    )

    var selectedFocus by rememberSaveable { mutableStateOf("Wedding Decoration") }
    var selectedPaletteName by rememberSaveable { mutableStateOf(palettes.first().name) }
    var themePrompt by rememberSaveable { mutableStateOf("Timeless luxury garden ballroom with cascading white roses, mirror aisle, and warm amber chandeliers for 300 guests.") }
    var hallDimensions by rememberSaveable { mutableStateOf("300-capacity banquet hall, high ceiling") }

    fun buildPrompt(): String = """
        As Lead Creative Spatial Designer at 3ES Events Palace & School, create a complete professional **$selectedFocus** concept.
        Selected Colour Combination: $selectedPaletteName
        Venue / Space: $hallDimensions
        Client Theme Vision: $themePrompt

        Provide detailed specifications for:
        1. Visual Mood & 60-30-10 Colour Breakdown
        2. Grand Entrance & Guest Photo Moment
        3. Stage / Focal Backdrop Architecture & Lighting
        4. Table Settings, Linens, Chargers & Centerpiece Heights
        5. Floral Arrangement Formula (Flowers, Foliage & Stem Estimates)
        6. Setup Crew & Rigging Checklist + Realistic Naira (₦) Material/Rental Estimate
    """.trimIndent()

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "AI Decoration Studio",
            subtitle = "Module 3 • Spatial Styling, Florals & Palettes",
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
                        Text("Decoration Category", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(decorFocuses, selectedFocus, { selectedFocus = it })

                        Text("Luxury Colour Swatches", style = MaterialTheme.typography.titleSmall)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            palettes.forEach { preset ->
                                val isSelected = preset.name == selectedPaletteName
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedPaletteName = preset.name },
                                    shape = MaterialTheme.shapes.small,
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceContainerLowest
                                    ),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) ImperialGold else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = preset.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf(preset.primaryHex, preset.secondaryHex, preset.accentHex).forEach { color ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(color)
                                                        .border(1.dp, Color.Black.copy(alpha = 0.25f), CircleShape)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = hallDimensions,
                            onValueChange = { hallDimensions = it },
                            label = { Text("Venue Size / Setting") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = themePrompt,
                            onValueChange = { themePrompt = it },
                            label = { Text("Describe Your Desired Theme") },
                            modifier = Modifier.fillMaxWidth().testTag("decor_theme_input"),
                            minLines = 3
                        )

                        PrimaryGenerateButton(
                            label = "Design Decoration Concept",
                            isLoading = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming,
                            onClick = { onGenerate(buildPrompt(), false) },
                            testTag = "decor_generate_button"
                        )
                    }
                }
            }

            item {
                AiOutputPanel(
                    state = aiState,
                    title = "$selectedFocus — $selectedPaletteName",
                    onRetry = onRetry,
                    onRegenerateFresh = { onGenerate(buildPrompt(), true) },
                    onSaveProject = { content ->
                        onSaveProject(
                            "$selectedFocus Concept",
                            selectedPaletteName,
                            content,
                            0.0
                        )
                    },
                    onExportPdf = { content ->
                        val file = ExportUtils.createBrandedPdf(
                            context = context,
                            title = "$selectedFocus Concept",
                            docTypeLabel = "DECORATION CONCEPT",
                            clientName = userPrefs.studentOrPlannerName,
                            bodyText = content,
                            businessName = userPrefs.businessName,
                            businessLocation = userPrefs.businessLocation
                        )
                        ExportUtils.shareFile(context, file, "application/pdf", "Share Decor PDF")
                    },
                    onCopiedMessage = onMessage
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
