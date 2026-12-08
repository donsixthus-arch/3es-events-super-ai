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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.ui.components.BrandModuleTopBar
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.ImperialGold

@Composable
fun BackupSettingsScreen(
    userPrefs: UserPreferences,
    aiCacheCount: Int,
    onBack: () -> Unit,
    onSaveProfile: (name: String, location: String, phone: String, userName: String) -> Unit,
    onToggleCache: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackupJson: (String) -> Unit,
) {
    var businessName by rememberSaveable(userPrefs.businessName) { mutableStateOf(userPrefs.businessName) }
    var location by rememberSaveable(userPrefs.businessLocation) { mutableStateOf(userPrefs.businessLocation) }
    var phone by rememberSaveable(userPrefs.businessPhone) { mutableStateOf(userPrefs.businessPhone) }
    var plannerName by rememberSaveable(userPrefs.studentOrPlannerName) { mutableStateOf(userPrefs.studentOrPlannerName) }
    var restoreJsonInput by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "Settings, Quota & Backup",
            subtitle = "Free-Tier AI Protection & Data Portability",
            onBack = onBack,
            userPrefs = userPrefs
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Free-tier AI Status & Cache
            item {
                LuxuryCard(containerColor = MaterialTheme.colorScheme.primary) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "FREE USAGE ARCHITECTURE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImperialGold
                        )
                        Text(
                            text = "${userPrefs.remainingDailyCalls} of ${userPrefs.dailyFreeLimit} daily AI calls remaining",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Primary: gemini-3.8-flash • Auto-Fallback: gemini-3.5-flash-lite (free-tier compatible, zero automatic billing).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Smart Response Cache ($aiCacheCount saved)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Text(
                                    "Reuses identical prompts locally to save free quota",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                                )
                            }
                            Switch(
                                checked = userPrefs.cacheEnabled,
                                onCheckedChange = onToggleCache
                            )
                        }
                        OutlinedButton(
                            onClick = onClearCache,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = null, tint = ImperialGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Clear Cached AI Responses", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }

            // Brand Profile
            item {
                LuxuryCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "BRAND & PDF LETTERHEAD PROFILE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImperialGold,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = businessName,
                            onValueChange = { businessName = it },
                            label = { Text("Company / School Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text("Location") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Business Phone / WhatsApp") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = plannerName,
                            onValueChange = { plannerName = it },
                            label = { Text("Your Name (Used on Certificates & Plans)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = { onSaveProfile(businessName, location, phone, plannerName) },
                            modifier = Modifier.fillMaxWidth().testTag("save_profile_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Brand Profile")
                        }
                    }
                }
            }

            // Backup & Restore
            item {
                LuxuryCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "LOCAL DATA BACKUP & RESTORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImperialGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Export all saved projects, budgets, CRM customers, documents, and academy progress as a portable JSON file.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onExportBackup,
                            modifier = Modifier.fillMaxWidth().testTag("export_backup_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export Full Workspace Backup (JSON)")
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        OutlinedTextField(
                            value = restoreJsonInput,
                            onValueChange = { restoreJsonInput = it },
                            label = { Text("Paste Backup JSON to Restore") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                        OutlinedButton(
                            onClick = {
                                if (restoreJsonInput.isNotBlank()) {
                                    onImportBackupJson(restoreJsonInput)
                                    restoreJsonInput = ""
                                }
                            },
                            enabled = restoreJsonInput.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Restore From Backup JSON")
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
