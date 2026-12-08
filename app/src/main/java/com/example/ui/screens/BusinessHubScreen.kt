package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.ui.components.BrandModuleTopBar
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySectionHeader
import com.example.ui.navigation.AppRoutes
import com.example.ui.theme.ImperialGold

private data class BusinessDirectoryItem(
    val moduleNumber: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val tag: String,
)

@Composable
fun BusinessHubScreen(
    userPrefs: UserPreferences,
    budgetCount: Int,
    docCount: Int,
    customerCount: Int,
    onNavigate: (String) -> Unit,
) {
    val modules = listOf(
        BusinessDirectoryItem(
            "Module 4",
            "AI Budget Calculator (₦)",
            "$budgetCount saved budgets • Expenses, revenue, profit & margin analysis",
            Icons.Filled.AccountBalanceWallet,
            AppRoutes.BUDGET,
            "biz_budget"
        ),
        BusinessDirectoryItem(
            "Module 9",
            "Business Coach",
            "Pricing, customer acquisition, profitability, proposals & Nigerian scaling",
            Icons.Filled.BusinessCenter,
            AppRoutes.BUSINESS_COACH,
            "biz_coach"
        ),
        BusinessDirectoryItem(
            "Module 10",
            "AI Document Generator",
            "$docCount saved documents • Invoices, receipts, contracts, proposals, PDFs & Print",
            Icons.Filled.Description,
            AppRoutes.DOCUMENT_GENERATOR,
            "biz_docs"
        ),
        BusinessDirectoryItem(
            "Module 11",
            "AI Social Media Manager",
            "Instagram, Facebook, WhatsApp ads, 30-day calendars & slogans",
            Icons.Filled.Campaign,
            AppRoutes.SOCIAL_MEDIA,
            "biz_social"
        ),
        BusinessDirectoryItem(
            "Module 12",
            "Customer Management CRM",
            "$customerCount clients • Bookings, payment balances, enquiries & CSV export",
            Icons.Filled.Groups,
            AppRoutes.CUSTOMER_CRM,
            "biz_crm"
        ),
        BusinessDirectoryItem(
            "System",
            "Backup, Quota & Brand Profile",
            "Export/Restore JSON backup, free-tier AI cache & Moniya/Ibadan brand settings",
            Icons.Filled.Backup,
            AppRoutes.BACKUP_SETTINGS,
            "biz_settings"
        ),
    )

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "Business & Operations",
            subtitle = "Manage, Price, Market & Earn",
            userPrefs = userPrefs
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LuxurySectionHeader(
                    eyebrow = "Commercial Suite",
                    title = "Business Management Tools"
                )
            }
            items(modules) { item ->
                LuxuryCard(
                    modifier = Modifier
                        .clickable { onNavigate(item.route) }
                        .testTag(item.tag)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(item.icon, contentDescription = null, tint = ImperialGold)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.moduleNumber.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ImperialGold
                            )
                            Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open ${item.title}",
                            tint = ImperialGold
                        )
                    }
                }
            }
        }
    }
}
