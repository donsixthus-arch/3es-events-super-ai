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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.CurrencyUtils
import com.example.data.ai.AiGenerationState
import com.example.data.local.GeneratedDocEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.AiOutputPanel
import com.example.ui.components.BrandModuleTopBar
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySectionHeader
import com.example.ui.components.PrimaryGenerateButton
import com.example.ui.components.StudioOptionChipRow
import com.example.ui.theme.ImperialGold

@Composable
fun DocumentGeneratorScreen(
    savedDocs: List<GeneratedDocEntity>,
    aiState: AiGenerationState,
    userPrefs: UserPreferences,
    onBack: () -> Unit,
    onGenerate: (prompt: String, forceRefresh: Boolean) -> Unit,
    onRetry: () -> Unit,
    onSaveDocument: (docType: String, title: String, clientName: String, amountNgn: Double, content: String) -> Unit,
    onDeleteDocument: (Long) -> Unit,
    onExportPdf: (GeneratedDocEntity) -> Unit,
    onPrintDoc: (GeneratedDocEntity) -> Unit,
    onMessage: (String) -> Unit,
) {
    val docTypes = listOf(
        "Invoice",
        "Receipt",
        "Quotation",
        "Event Proposal",
        "Business Plan",
        "Contract Agreement",
        "Training Certificate",
        "Event Menu",
        "Event Programme"
    )

    var selectedType by rememberSaveable { mutableStateOf("Invoice") }
    var docTitle by rememberSaveable { mutableStateOf("Royal Banquet Package Invoice") }
    var clientName by rememberSaveable { mutableStateOf("Chief & Mrs. Adeyemi") }
    var amountStr by rememberSaveable { mutableStateOf("3500000") }
    var detailsInput by rememberSaveable { mutableStateOf("300-guest reception hall styling, full Nigerian & continental catering, 12 ushers, and lighting setup in Moniya, Ibadan.") }
    var editableBody by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(aiState) {
        if (aiState is AiGenerationState.Success && aiState.text.isNotBlank()) {
            editableBody = aiState.text
        }
    }

    fun buildPrompt(): String = """
        Generate a crisp, formal, ready-to-issue **$selectedType** for **${userPrefs.businessName}** (${userPrefs.businessLocation}, Phone: ${userPrefs.businessPhone}).
        Document Title: $docTitle
        Client / Recipient: $clientName
        Total Amount (if applicable): ${CurrencyUtils.formatNaira(CurrencyUtils.parseAmount(amountStr))}
        Line Items / Scope Details: $detailsInput

        Format cleanly with:
        - Clear Document Reference & Date
        - Itemized breakdown / structured clauses or schedule (in Nigerian Naira ₦ where financial)
        - Payment Terms (60% mobilization, 30% prior to event, 10% balance) or Signature Block where appropriate
        - Plain text structure suitable for official PDF printing.
    """.trimIndent()

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "AI Document Generator",
            subtitle = "Module 10 • Invoices, Contracts, PDF & Print",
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Document Type", style = MaterialTheme.typography.titleSmall)
                        StudioOptionChipRow(docTypes, selectedType, { selectedType = it })

                        OutlinedTextField(
                            value = docTitle,
                            onValueChange = { docTitle = it },
                            label = { Text("Document Title") },
                            modifier = Modifier.fillMaxWidth().testTag("doc_title_input"),
                            singleLine = true
                        )

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = clientName,
                                onValueChange = { clientName = it },
                                label = { Text("Client / Recipient") },
                                modifier = Modifier.weight(1.3f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = amountStr,
                                onValueChange = { amountStr = it.filter { c -> c.isDigit() } },
                                label = { Text("Amount (₦)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = detailsInput,
                            onValueChange = { detailsInput = it },
                            label = { Text("Items, Scope or Event Programme Details") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )

                        PrimaryGenerateButton(
                            label = "Generate $selectedType with AI",
                            isLoading = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming,
                            onClick = { onGenerate(buildPrompt(), false) },
                            testTag = "doc_generate_button"
                        )
                    }
                }
            }

            item {
                AiOutputPanel(
                    state = aiState,
                    title = "$selectedType Preview",
                    onRetry = onRetry,
                    onRegenerateFresh = { onGenerate(buildPrompt(), true) },
                    onSaveProject = { content ->
                        onSaveDocument(
                            selectedType.uppercase().replace(" ", "_"),
                            docTitle.ifBlank { selectedType },
                            clientName,
                            CurrencyUtils.parseAmount(amountStr),
                            content
                        )
                    },
                    onExportPdf = { content ->
                        onExportPdf(
                            GeneratedDocEntity(
                                docType = selectedType.uppercase(),
                                title = docTitle.ifBlank { selectedType },
                                clientName = clientName,
                                amountNgn = CurrencyUtils.parseAmount(amountStr),
                                content = content
                            )
                        )
                    },
                    onCopiedMessage = onMessage
                )
            }

            // Manual / Edited Document Editor & Instant Print/PDF
            item {
                LuxuryCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "CUSTOMIZE, SAVE TO VAULT OR PRINT",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImperialGold
                        )
                        OutlinedTextField(
                            value = editableBody,
                            onValueChange = { editableBody = it },
                            label = { Text("Document Body (Edit AI text or paste custom content)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 4
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val textToSave = editableBody.ifBlank { detailsInput }
                                    onSaveDocument(
                                        selectedType.uppercase().replace(" ", "_"),
                                        docTitle.ifBlank { selectedType },
                                        clientName,
                                        CurrencyUtils.parseAmount(amountStr),
                                        textToSave
                                    )
                                },
                                modifier = Modifier.weight(1f).testTag("save_doc_vault_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Save Doc")
                            }
                            OutlinedButton(
                                onClick = {
                                    val body = editableBody.ifBlank { detailsInput }
                                    onPrintDoc(
                                        GeneratedDocEntity(
                                            docType = selectedType.uppercase(),
                                            title = docTitle.ifBlank { selectedType },
                                            clientName = clientName,
                                            amountNgn = CurrencyUtils.parseAmount(amountStr),
                                            content = body
                                        )
                                    )
                                },
                                modifier = Modifier.weight(1f).testTag("print_doc_button")
                            ) {
                                Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Print / PDF")
                            }
                        }
                    }
                }
            }

            item {
                LuxurySectionHeader(
                    eyebrow = "Saved Documents",
                    title = "Document Vault (${savedDocs.size})"
                )
            }

            items(savedDocs, key = { it.id }) { doc ->
                LuxuryCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    doc.docType.replace("_", " "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ImperialGold
                                )
                                Text(doc.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${doc.clientName.ifBlank { "General" }} • ${CurrencyUtils.formatDate(doc.createdAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onExportPdf(doc) }) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export PDF", tint = ImperialGold)
                            }
                            IconButton(onClick = { onPrintDoc(doc) }) {
                                Icon(Icons.Filled.Print, contentDescription = "Print Document")
                            }
                            IconButton(onClick = { onDeleteDocument(doc.id) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Document")
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
