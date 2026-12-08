package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.CurrencyUtils
import com.example.data.local.CustomerEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.BrandModuleTopBar
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StudioOptionChipRow
import com.example.ui.theme.ImperialGold

@Composable
fun CustomerCrmScreen(
    customers: List<CustomerEntity>,
    userPrefs: UserPreferences,
    onBack: () -> Unit,
    onSaveCustomer: (CustomerEntity) -> Unit,
    onDeleteCustomer: (Long) -> Unit,
    onExportCsv: () -> Unit,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableStateOf("ALL") }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingCustomer by remember { mutableStateOf<CustomerEntity?>(null) }

    val filtered = remember(customers, searchQuery, statusFilter) {
        customers.filter { c ->
            val matchesFilter = statusFilter == "ALL" || c.paymentStatus == statusFilter
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                c.fullName.lowercase().contains(q) ||
                c.eventType.lowercase().contains(q) ||
                c.phone.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    val totalContracted = customers.sumOf { it.totalFeeNgn }
    val totalCollected = customers.sumOf { it.amountPaidNgn }
    val totalBalance = customers.sumOf { it.balanceNgn }

    Scaffold(
        topBar = {
            BrandModuleTopBar(
                title = "Customer Management CRM",
                subtitle = "Module 12 • Bookings, Balances & CSV Export",
                onBack = onBack,
                userPrefs = userPrefs
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingCustomer = null
                    showFormDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = ImperialGold,
                modifier = Modifier.testTag("crm_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Client or Enquiry")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LuxuryCard(containerColor = MaterialTheme.colorScheme.primary) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "RECEIVABLES & BOOKINGS SUMMARY",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImperialGold
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Booked Value", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary)
                            Text(CurrencyUtils.formatNaira(totalContracted), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimary)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Collected Payments", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary)
                            Text(CurrencyUtils.formatNaira(totalCollected), style = MaterialTheme.typography.titleSmall, color = ImperialGold)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Outstanding Balances", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary)
                            Text(CurrencyUtils.formatNaira(totalBalance), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.errorContainer)
                        }
                        Spacer(Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = onExportCsv,
                            modifier = Modifier.fillMaxWidth().testTag("crm_export_csv_button"),
                            border = BorderStroke(1.dp, ImperialGold)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, tint = ImperialGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export Clients & Balances (CSV)", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search client name, phone or event...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                StudioOptionChipRow(
                    options = listOf("ALL", "PAID", "PARTIAL", "PENDING", "ENQUIRY"),
                    selectedOption = statusFilter,
                    onSelect = { statusFilter = it }
                )
            }

            if (filtered.isEmpty()) {
                item {
                    LuxuryCard {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No client records match", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Tap the + button to save a customer booking, payment, or event enquiry.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { client ->
                    LuxuryCard {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(client.fullName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${client.eventType} • ${client.eventDate.ifBlank { "TBD" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = when (client.paymentStatus) {
                                        "PAID" -> MaterialTheme.colorScheme.tertiaryContainer
                                        "PARTIAL" -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.errorContainer
                                    }
                                ) {
                                    Text(
                                        text = client.paymentStatus,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (client.phone.isNotBlank() || client.venueLocation.isNotBlank()) {
                                Text(
                                    "${client.phone}${if (client.venueLocation.isNotBlank()) " • ${client.venueLocation}" else ""}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (client.requestsNotes.isNotBlank()) {
                                Text(
                                    "Request: ${client.requestsNotes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "Fee: ${CurrencyUtils.formatNaira(client.totalFeeNgn)} | Paid: ${CurrencyUtils.formatNaira(client.amountPaidNgn)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        "Balance: ${CurrencyUtils.formatNaira(client.balanceNgn)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (client.balanceNgn > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingCustomer = client
                                            showFormDialog = true
                                        }
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit client")
                                    }
                                    IconButton(onClick = { onDeleteCustomer(client.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete client")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showFormDialog) {
        CustomerFormDialog(
            initial = editingCustomer,
            onDismiss = { showFormDialog = false },
            onSave = { entity ->
                onSaveCustomer(entity)
                showFormDialog = false
            }
        )
    }
}

@Composable
private fun CustomerFormDialog(
    initial: CustomerEntity?,
    onDismiss: () -> Unit,
    onSave: (CustomerEntity) -> Unit,
) {
    var fullName by remember { mutableStateOf(initial?.fullName.orEmpty()) }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var email by remember { mutableStateOf(initial?.email.orEmpty()) }
    var eventType by remember { mutableStateOf(initial?.eventType ?: "Wedding") }
    var eventDate by remember { mutableStateOf(initial?.eventDate ?: "14 Dec 2026") }
    var venue by remember { mutableStateOf(initial?.venueLocation ?: "Moniya, Ibadan") }
    var totalFeeStr by remember { mutableStateOf(initial?.totalFeeNgn?.toLong()?.toString() ?: "1500000") }
    var paidStr by remember { mutableStateOf(initial?.amountPaidNgn?.toLong()?.toString() ?: "900000") }
    var status by remember { mutableStateOf(initial?.paymentStatus ?: "PARTIAL") }
    var notes by remember { mutableStateOf(initial?.requestsNotes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New Client / Booking" else "Update Client") },
        text = {
            LazyColumn(
                modifier = Modifier.height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Client Full Name*") },
                        modifier = Modifier.fillMaxWidth().testTag("crm_name_input"),
                        singleLine = true
                    )
                }
                item {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone / WhatsApp") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = eventType,
                            onValueChange = { eventType = it },
                            label = { Text("Event Type") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = eventDate,
                            onValueChange = { eventDate = it },
                            label = { Text("Event Date") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = venue,
                        onValueChange = { venue = it },
                        label = { Text("Venue / Location") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = totalFeeStr,
                            onValueChange = { totalFeeStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Total Fee (₦)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = paidStr,
                            onValueChange = { paidStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Paid (₦)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }
                item {
                    Text("Status", style = MaterialTheme.typography.labelMedium)
                    StudioOptionChipRow(
                        options = listOf("PAID", "PARTIAL", "PENDING", "ENQUIRY"),
                        selectedOption = status,
                        onSelect = { status = it }
                    )
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Requests & Special Notes") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val total = CurrencyUtils.parseAmount(totalFeeStr)
                    val paid = CurrencyUtils.parseAmount(paidStr)
                    val resolvedStatus = when {
                        total > 0 && paid >= total -> "PAID"
                        paid > 0 && paid < total -> "PARTIAL"
                        else -> status
                    }
                    onSave(
                        CustomerEntity(
                            id = initial?.id ?: 0L,
                            fullName = fullName.trim().ifBlank { "Unnamed Client" },
                            phone = phone.trim(),
                            email = email.trim(),
                            eventType = eventType.trim(),
                            eventDate = eventDate.trim(),
                            venueLocation = venue.trim(),
                            totalFeeNgn = total,
                            amountPaidNgn = paid,
                            paymentStatus = resolvedStatus,
                            requestsNotes = notes.trim(),
                            createdAt = initial?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                enabled = fullName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Save Client")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
