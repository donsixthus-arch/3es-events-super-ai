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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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

@Composable
fun AlagaScreen(
    aiState: AiGenerationState,
    userPrefs: UserPreferences,
    onBack: () -> Unit,
    onGenerate: (prompt: String, forceRefresh: Boolean) -> Unit,
    onRetry: () -> Unit,
    onSaveProject: (title: String, subtitle: String, content: String, budgetNgn: Double) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val focusOptions = listOf(
        "Full Yoruba Engagement Programme",
        "Alaga Iduro Protocol & Chants",
        "Alaga Ijoko Protocol & Blessings",
        "Complete Eru Iyawo List",
        "Traditional Wedding Checklist & Vendors"
    )

    val defaultEruItems = remember {
        listOf(
            "Aso-Oke / Lace & Gele Box (Bride's Outfit)",
            "42 Pieces of Yam (Isu) & Palm Oil",
            "Bitter Kola (Orogbo) & Kola Nuts (Obi Abata)",
            "Alligator Pepper (Atare) & Honey (Oyin)",
            "Salt (Iyo), Sugar & Dried Fish (Eja Osan)",
            "Luggage / Box of Clothes, Shoes & Jewelry",
            "Holy Bible / Holy Quran & Engagement Ring",
            "Assorted Soft Drinks, Wine & Snacks",
            "Proposal Letter (Leta Ibeere) & Acceptance Letter",
            "Envelopes (Owo Ori / Bride Price, Owo Baba, Owo Iya, Owo Omo Ile)"
        )
    }
    val checkedMap = remember { mutableStateMapOf<String, Boolean>() }

    var selectedFocus by rememberSaveable { mutableStateOf("Full Yoruba Engagement Programme") }
    var familiesTitle by rememberSaveable { mutableStateOf("Adebayo & Ogunleye Families") }
    var townTradition by rememberSaveable { mutableStateOf("Ibadan / Oyo Yoruba Heritage") }
    var specialNotes by rememberSaveable { mutableStateOf("Christian/Traditional blend, respectful timing, vibrant talking drum & Oriki praise") }

    fun buildPrompt(): String = """
        As Master Yoruba Cultural Coordinator & Alaga Trainer at 3ES Events Palace & School (Moniya, Ibadan), generate a respectful, culturally authentic **$selectedFocus**.
        Families: $familiesTitle
        Heritage / Town Style: $townTradition
        Special Notes: $specialNotes

        Ensure accurate coverage of:
        - Order of Programme (Opening prayer, Introduction of both families, Leta Ibeere & Acceptance, Groom's Prostration / Dobale, Presentation & Verification of Eru Iyawo, Bride's Unveiling / Iboju, Parental Blessings & Prayers, Cutting of Engagement Cake)
        - Distinct Roles & Etiquette of **Alaga Iduro** (Groom's Spokesperson) and **Alaga Ijoko** (Bride's Family Hostess)
        - Traditional Yoruba Proverbs, Oriki & Engagement Songs (with English meanings)
        - Vendor Requirements (Talking Drummers / Gangan, Photographers, Aso-Ebi Coordinators, Beverage Servers)
    """.trimIndent()

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "Alaga & Traditional Weddings",
            subtitle = "Module 6 • Yoruba Engagement & Érù Ìyàwó",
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
                        Text("Traditional Wedding Focus", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(focusOptions, selectedFocus, { selectedFocus = it })

                        OutlinedTextField(
                            value = familiesTitle,
                            onValueChange = { familiesTitle = it },
                            label = { Text("Bride & Groom Families") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = townTradition,
                            onValueChange = { townTradition = it },
                            label = { Text("Town / Heritage Custom (e.g., Ibadan, Egba, Ijebu, Ondo)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = specialNotes,
                            onValueChange = { specialNotes = it },
                            label = { Text("Religious Blend, Music & Timing Preferences") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        PrimaryGenerateButton(
                            label = "Generate Traditional Programme",
                            isLoading = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming,
                            onClick = { onGenerate(buildPrompt(), false) },
                            testTag = "alaga_generate_button"
                        )
                    }
                }
            }

            // Interactive Érù Ìyàwó Checklist
            item {
                val checkedCount = defaultEruItems.count { checkedMap[it] == true }
                LuxuryCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "INTERACTIVE ÉRÙ ÌYÀWÓ CHECKLIST",
                                style = MaterialTheme.typography.labelSmall,
                                color = ImperialGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "$checkedCount/${defaultEruItems.size} Ready",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        defaultEruItems.forEach { item ->
                            val isChecked = checkedMap[item] == true
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { checkedMap[item] = !isChecked }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checkedMap[item] = it },
                                    colors = CheckboxDefaults.colors(checkedColor = ImperialGold)
                                )
                                Text(text = item, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            item {
                AiOutputPanel(
                    state = aiState,
                    title = "$selectedFocus — $familiesTitle",
                    onRetry = onRetry,
                    onRegenerateFresh = { onGenerate(buildPrompt(), true) },
                    onSaveProject = { content ->
                        onSaveProject(
                            "Alaga — $familiesTitle",
                            selectedFocus,
                            content,
                            0.0
                        )
                    },
                    onExportPdf = { content ->
                        val file = ExportUtils.createBrandedPdf(
                            context = context,
                            title = "$selectedFocus — $familiesTitle",
                            docTypeLabel = "TRADITIONAL ENGAGEMENT",
                            clientName = familiesTitle,
                            bodyText = content,
                            businessName = userPrefs.businessName,
                            businessLocation = userPrefs.businessLocation
                        )
                        ExportUtils.shareFile(context, file, "application/pdf", "Share Engagement PDF")
                    },
                    onCopiedMessage = onMessage
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
