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
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestaurantMenu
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

private data class StudioDirectoryItem(
    val moduleNumber: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String,
    val tag: String,
)

@Composable
fun StudiosHubScreen(
    userPrefs: UserPreferences,
    onNavigate: (String) -> Unit,
) {
    val studios = listOf(
        StudioDirectoryItem(
            "Module 1",
            "AI Event Planner",
            "Weddings, birthdays, funerals, conferences, naming ceremonies & full event-day schedules",
            Icons.AutoMirrored.Filled.EventNote,
            AppRoutes.EVENT_PLANNER,
            "studio_event_planner"
        ),
        StudioDirectoryItem(
            "Module 2",
            "AI Catering Assistant",
            "Nigerian & international menus, bulk rice/oil/protein calculators, recipes & Naira quotes",
            Icons.Filled.RestaurantMenu,
            AppRoutes.CATERING,
            "studio_catering"
        ),
        StudioDirectoryItem(
            "Module 3",
            "AI Decoration Studio",
            "Stages, entrance tunnels, floral styling, table settings & colour harmonies",
            Icons.Filled.Palette,
            AppRoutes.DECORATION,
            "studio_decoration"
        ),
        StudioDirectoryItem(
            "Module 5",
            "Professional Ushering",
            "Staff ratios, duty rosters, VIP reception SOPs, conduct rules & checklists",
            Icons.Filled.Badge,
            AppRoutes.USHERING,
            "studio_ushering"
        ),
        StudioDirectoryItem(
            "Module 6",
            "Alaga & Traditional Weddings",
            "Yoruba engagement programmes, Alaga Iduro & Ijoko guides, Eru Iyawo lists",
            Icons.Filled.Celebration,
            AppRoutes.ALAGA,
            "studio_alaga"
        ),
        StudioDirectoryItem(
            "Module 7",
            "AI Mixology & Beverage Lab",
            "Cocktails, mocktails, Zobo & Chapman craft, batch litre calculators & lessons",
            Icons.Filled.LocalBar,
            AppRoutes.MIXOLOGY,
            "studio_mixology"
        ),
    )

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "Creative & Event Studios",
            subtitle = "3ES Events Palace • Moniya, Ibadan",
            userPrefs = userPrefs
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LuxurySectionHeader(
                    eyebrow = "AI Production Suite",
                    title = "Select a Studio"
                )
            }
            items(studios) { studio ->
                LuxuryCard(
                    modifier = Modifier
                        .clickable { onNavigate(studio.route) }
                        .testTag(studio.tag)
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
                            Icon(studio.icon, contentDescription = null, tint = ImperialGold)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = studio.moduleNumber.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ImperialGold
                            )
                            Text(text = studio.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = studio.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open ${studio.title}",
                            tint = ImperialGold
                        )
                    }
                }
            }
        }
    }
}
