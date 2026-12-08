package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.CurrencyUtils
import com.example.core.ExportUtils
import com.example.data.local.ActivityLogEntity
import com.example.data.local.SavedProjectEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.FormattedAiText
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySectionHeader
import com.example.ui.navigation.AppRoutes
import com.example.ui.theme.ImperialGold

private data class QuickActionItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val tag: String,
)

@Composable
fun DashboardScreen(
    userPrefs: UserPreferences,
    savedProjects: List<SavedProjectEntity>,
    recentActivities: List<ActivityLogEntity>,
    budgetCount: Int,
    customerCount: Int,
    certCount: Int,
    onNavigate: (String) -> Unit,
    onDeleteProject: (Long) -> Unit,
) {
    val context = LocalContext.current
    var inspectingProject by remember { mutableStateOf<SavedProjectEntity?>(null) }

    val quickActions = remember {
        listOf(
            QuickActionItem("Event Planner", "Weddings, Conferences & Plans", Icons.AutoMirrored.Filled.EventNote, AppRoutes.EVENT_PLANNER, "qa_event_planner"),
            QuickActionItem("AI Catering", "Nigerian Menus & Bulk Scaling", Icons.Filled.RestaurantMenu, AppRoutes.CATERING, "qa_catering"),
            QuickActionItem("Decor Studio", "Stages, Florals & Palettes", Icons.Filled.Palette, AppRoutes.DECORATION, "qa_decoration"),
            QuickActionItem("Budget (₦)", "Expenses, Revenue & Margin", Icons.Filled.AccountBalanceWallet, AppRoutes.BUDGET, "qa_budget"),
            QuickActionItem("Alaga & Trad", "Yoruba Engagement & Eru Iyawo", Icons.Filled.Celebration, AppRoutes.ALAGA, "qa_alaga"),
            QuickActionItem("Ushering Ops", "Staff Ratios & Protocol", Icons.Filled.Badge, AppRoutes.USHERING, "qa_ushering"),
            QuickActionItem("AI Mixology", "Cocktails, Zobo & Batches", Icons.Filled.LocalBar, AppRoutes.MIXOLOGY, "qa_mixology"),
            QuickActionItem("Academy", "8 Certified Courses", Icons.Filled.School, AppRoutes.ACADEMY, "qa_academy"),
            QuickActionItem("Documents", "PDF Invoices, Proposals, Certs", Icons.Filled.Description, AppRoutes.DOCUMENT_GENERATOR, "qa_docs"),
            QuickActionItem("Client CRM", "Bookings, Balances & CSV", Icons.Filled.Groups, AppRoutes.CUSTOMER_CRM, "qa_crm"),
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Brand Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(256.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_palace),
                    contentDescription = "3ES Events Palace Banquet Hall",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xCC111111),
                                    Color(0x88111111),
                                    Color(0xEE111111)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xCC1B1A17),
                            border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "FREE AI: ${userPrefs.remainingDailyCalls}/${userPrefs.dailyFreeLimit} TODAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF6EED5),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(
                            onClick = { onNavigate(AppRoutes.BACKUP_SETTINGS) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x99111111))
                                .testTag("dashboard_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Profile & Backup Settings",
                                tint = Color.White
                            )
                        }
                    }

                    Column {
                        Text(
                            text = userPrefs.businessName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ImperialGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "3ES EVENTS SUPER AI",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "EVERYTHING EVENTS. LEARN. CREATE. MANAGE. EARN.",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE7DFCE)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Welcome, ${userPrefs.studentOrPlannerName} • ${userPrefs.businessLocation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCFC7B6)
                        )
                    }
                }
            }
        }

        // Super AI Assistant Launch Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .clickable { onNavigate(AppRoutes.SUPER_AI) }
                    .testTag("dashboard_super_ai_card"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                border = BorderStroke(1.dp, ImperialGold)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(ImperialGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Super AI",
                            tint = ImperialGold
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ask 3ES Super AI Assistant",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Nigerian events, Naira calculations, Alaga scripts, proposals & coaching",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Super AI",
                        tint = ImperialGold
                    )
                }
            }
        }

        // Snapshot Metrics Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile("Projects", savedProjects.size.toString(), Modifier.weight(1f)) {
                    // scrolls or stays on dashboard
                }
                MetricTile("Budgets", budgetCount.toString(), Modifier.weight(1f)) {
                    onNavigate(AppRoutes.BUDGET)
                }
                MetricTile("Clients", customerCount.toString(), Modifier.weight(1f)) {
                    onNavigate(AppRoutes.CUSTOMER_CRM)
                }
                MetricTile("Certs", certCount.toString(), Modifier.weight(1f)) {
                    onNavigate(AppRoutes.ACADEMY)
                }
            }
        }

        // Quick Actions Horizontal & Grid
        item {
            Spacer(Modifier.height(20.dp))
            LuxurySectionHeader(
                eyebrow = "All-In-One Command",
                title = "Quick Actions",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(quickActions) { item ->
                    Card(
                        modifier = Modifier
                            .width(154.dp)
                            .clickable { onNavigate(item.route) }
                            .testTag(item.tag),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = ImperialGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Core Hospitality Pillars
        item {
            Spacer(Modifier.height(22.dp))
            LuxurySectionHeader(
                eyebrow = "Core Pillars",
                title = "Explore Platforms",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PillarBannerCard(
                    title = "Event Planning & Traditional Studios",
                    description = "Event Planner, Alaga Yoruba Weddings, Ushering Protocol & Decor Studio",
                    icon = Icons.AutoMirrored.Filled.EventNote,
                    onClick = { onNavigate(AppRoutes.STUDIOS_HUB) },
                    testTag = "pillar_studios"
                )
                PillarBannerCard(
                    title = "Catering & Mixology Culinary Lab",
                    description = "Nigerian bulk food scaling (bags/derica/kegs), Naira costing & signature drinks",
                    icon = Icons.Filled.RestaurantMenu,
                    onClick = { onNavigate(AppRoutes.CATERING) },
                    testTag = "pillar_catering"
                )
                PillarBannerCard(
                    title = "3ES Training Academy",
                    description = "8 full certification courses with lessons, demos, quizzes & certificates",
                    icon = Icons.Filled.School,
                    onClick = { onNavigate(AppRoutes.ACADEMY) },
                    testTag = "pillar_academy"
                )
                PillarBannerCard(
                    title = "Business, Documents & CRM",
                    description = "Budget Calculator, Business Coach, PDF Invoices/Contracts, Social & CRM",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    onClick = { onNavigate(AppRoutes.BUSINESS_HUB) },
                    testTag = "pillar_business"
                )
            }
        }

        // Saved Projects
        item {
            Spacer(Modifier.height(24.dp))
            LuxurySectionHeader(
                eyebrow = "Workspace Vault",
                title = "Saved Projects (${savedProjects.size})",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(10.dp))
        }

        if (savedProjects.isEmpty()) {
            item {
                LuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.EventNote,
                            contentDescription = null,
                            tint = ImperialGold,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "No saved projects yet",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Generate an event plan, catering menu, decor concept, or Alaga schedule and tap Save Project.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(savedProjects.take(8), key = { it.id }) { project ->
                LuxuryCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .clickable { inspectingProject = project }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.moduleType.replace("_", " "),
                                style = MaterialTheme.typography.labelSmall,
                                color = ImperialGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = project.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${project.subtitle} • ${CurrencyUtils.formatDateTime(project.createdAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onDeleteProject(project.id) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete project",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Recent Activities
        item {
            Spacer(Modifier.height(22.dp))
            LuxurySectionHeader(
                eyebrow = "Audit Trail",
                title = "Recent Activities",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(10.dp))
        }

        if (recentActivities.isEmpty()) {
            item {
                Text(
                    text = "Your recent planning, academy, and business actions will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            items(recentActivities.take(6), key = { it.id }) { act ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(ImperialGold)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = act.actionDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${act.moduleName} • ${CurrencyUtils.formatDateTime(act.timestamp)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    }

    // Saved Project Detail Modal
    inspectingProject?.let { project ->
        AlertDialog(
            onDismissRequest = { inspectingProject = null },
            title = {
                Column {
                    Text(project.moduleType, style = MaterialTheme.typography.labelSmall, color = ImperialGold)
                    Text(project.title, style = MaterialTheme.typography.titleLarge)
                }
            },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    item { FormattedAiText(text = project.fullContent) }
                }
            },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        val file = ExportUtils.createBrandedPdf(
                            context = context,
                            title = project.title,
                            docTypeLabel = project.moduleType,
                            clientName = userPrefs.studentOrPlannerName,
                            bodyText = project.fullContent,
                            businessName = userPrefs.businessName,
                            businessLocation = userPrefs.businessLocation
                        )
                        ExportUtils.shareFile(context, file, "application/pdf", "Share Project PDF")
                    }
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PDF")
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = { ExportUtils.shareText(context, project.title, project.fullContent) }
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share")
                    }
                    TextButton(onClick = { inspectingProject = null }) {
                        Text("Close")
                    }
                }
            }
        )
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PillarBannerCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
) {
    LuxuryCard(
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = ImperialGold)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open $title",
                tint = ImperialGold
            )
        }
    }
}
