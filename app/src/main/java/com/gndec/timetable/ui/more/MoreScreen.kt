package com.gndec.timetable.ui.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gndec.timetable.ui.motion.hapticTick
import com.gndec.timetable.ui.motion.itemEntrance
import com.gndec.timetable.ui.motion.pressFeedback
import com.gndec.timetable.ui.premiumAquaBrush

/**
 * "More" tab: the app's overflow home for features that don't belong on the
 * main bar. Every entry uses one identical [MoreCard] so the whole tab reads as
 * a uniform grid — no card towers over its neighbours — while previously
 * featured features (Downloads, Faculty Birthday) are now visually equal to the
 * rest.
 */
@Composable
fun MoreScreen(
    onOpenDownloads: () -> Unit,
    onOpenFacultyBirthdays: () -> Unit,
    onOpenPreviousYearPapers: () -> Unit,
    onOpenEventTimeline: () -> Unit,
    onOpenClassList: () -> Unit,
    onOpenVacantRooms: () -> Unit,
    onOpenFacultyMembers: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val view = LocalView.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text("More", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Everything else, one tap away",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        item(key = "downloads") {
            MoreCard(
                title = "Downloads",
                subtitle = "Bus pass, vehicle pass, ID card, bonafide — every official form",
                icon = Icons.Default.FileDownload,
                onClick = { view.hapticTick(); onOpenDownloads() },
                modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(1)
            )
        }
        item(key = "previous-year-papers") {
            MoreCard(
                title = "Previous year papers",
                subtitle = "Question papers from previous GNDEC examinations",
                icon = Icons.Default.Description,
                onClick = { view.hapticTick(); onOpenPreviousYearPapers() },
                modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(2)
            )
        }
        item(key = "faculty-birthdays") {
            MoreCard(
                title = "Faculty Birthday",
                subtitle = "Every teacher's birthday, sorted by date — go wish them well",
                icon = Icons.Default.Cake,
                onClick = { view.hapticTick(); onOpenFacultyBirthdays() },
                modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(3)
            )
        }
        item(key = "event-timeline") {
            MoreCard(
                title = "Event Timeline",
                subtitle = "Academic calendar — exams, events and holidays, Jan to Jun 2027",
                icon = Icons.Default.Timeline,
                onClick = { view.hapticTick(); onOpenEventTimeline() },
                modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(4)
            )
        }
        item(key = "class-list") {
            MoreCard(
                title = "Class list",
                subtitle = "Every student by branch and section, CRN-sorted — tap one for the full record",
                icon = Icons.Default.School,
                onClick = { view.hapticTick(); onOpenClassList() },
                modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(5)
            )
        }
        item(key = "label-also") {
            MoreSectionLabel("ALSO IN THE APP")
        }
        item(key = "vacant") {
            MoreCard(
                title = "Find vacant rooms",
                subtitle = "Free rooms right now, live from department timetables",
                icon = Icons.Default.MeetingRoom,
                onClick = { view.hapticTick(); onOpenVacantRooms() },
                modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(6)
            )
        }
        item(key = "faculty") {
            MoreCard(
                title = "Faculty members",
                subtitle = "Every teacher, department and timetable",
                icon = Icons.Default.Groups,
                onClick = { view.hapticTick(); onOpenFacultyMembers() },
                modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(7)
            )
        }
        item(key = "settings") {
            MoreCard(
                title = "Settings",
                subtitle = "Profile, theme, reminders and more",
                icon = Icons.Default.Settings,
                onClick = { view.hapticTick(); onOpenSettings() },
                modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(8)
            )
        }
    }
}

/**
 * The single card style for the More tab. Title and subtitle are clamped the same
 * way on every card, so a short subtitle and a long one produce identical card
 * heights — that is what keeps the tab's cards of equal size.
 */
@Composable
private fun MoreCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pressInteraction = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().pressFeedback(pressInteraction, pressedScale = 0.97f),
        interactionSource = pressInteraction,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.11f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun MoreSectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}
