package com.gndec.timetable.ui.more

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gndec.timetable.ui.motion.itemEntrance
import com.gndec.timetable.ui.theme.GndecMuted
import com.gndec.timetable.ui.theme.GndecOrange
import com.gndec.timetable.ui.theme.GndecTeal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * The even semester 2026-27 academic calendar for B. Tech Semester 2, as issued
 * by the Dept. of Applied Sciences (handwritten ref NPS/05/2494, 10/12/2026).
 * Extracted from the official circular — the PDF is image-only, so the content
 * is transcribed here once, verbatim, and rendered as a timeline.
 */
private data class AcademicEvent(
    val sortDate: LocalDate,
    val dateText: String,
    val title: String,
    val detail: String,
    val category: EventCategory
)

private enum class EventCategory(val label: String, val color: @Composable () -> Color) {
    CLASSES("Classes", { MaterialTheme.colorScheme.primary }),
    EXAM("Examination", { MaterialTheme.colorScheme.error }),
    EVENT("Institute event", { GndecOrange }),
    ADMIN("Academic admin", { GndecTeal }),
    VACATION("Vacation", { GndecMuted })
}

private val events = listOf(
    AcademicEvent(LocalDate.of(2027, 1, 7), "07 Jan 2027", "Classes begin", "Start of even semester 2026-27 — B. Tech Semester 2 classes begin (Thursday).", EventCategory.CLASSES),
    AcademicEvent(LocalDate.of(2027, 2, 18), "18–19 Feb 2027", "Athletic Meet", "Two-day institute athletic meet (Thursday–Friday).", EventCategory.EVENT),
    AcademicEvent(LocalDate.of(2027, 2, 26), "26–27 Feb 2027", "Anand Utsav", "Institute celebration (Friday–Saturday).", EventCategory.EVENT),
    AcademicEvent(LocalDate.of(2027, 3, 8), "08–12 Mar 2027", "First Mid Semester Examination — Practical / Viva", "Held one week before the written exam, in respective classes on the same weekday as per timetable; if that day is a holiday, the teacher takes the exam as per their choice.", EventCategory.EXAM),
    AcademicEvent(LocalDate.of(2027, 3, 12), "12 Mar 2027", "Mid-term attendance compilation", "Mid-term attendance compiled by the Department and intimation to all students (Friday).", EventCategory.ADMIN),
    AcademicEvent(LocalDate.of(2027, 3, 15), "15–19 Mar 2027", "First Mid Semester Examination", "Written examination week (Monday–Friday).", EventCategory.EXAM),
    AcademicEvent(LocalDate.of(2027, 3, 22), "22–26 Mar 2027", "First MSE — Absentee students", "Absentees sit the exam 3:00–4:30 PM in the week after (23 and 26 Mar are holidays).", EventCategory.EXAM),
    AcademicEvent(LocalDate.of(2027, 4, 8), "08 Apr 2027", "College Foundation Day", "Institute foundation day (Thursday).", EventCategory.EVENT),
    AcademicEvent(LocalDate.of(2027, 4, 8), "08–09 Apr 2027", "Tech Fest", "Institute tech fest (Thursday–Friday).", EventCategory.EVENT),
    AcademicEvent(LocalDate.of(2027, 4, 20), "20–30 Apr 2027", "Feedback forms", "Filling of feedback forms by all students.", EventCategory.ADMIN),
    AcademicEvent(LocalDate.of(2027, 5, 7), "07–13 May 2027", "Second MSE — Practical / Viva", "One week before the written exam, in respective classes on the same weekday as per timetable; if that day is a holiday, the teacher takes the exam as per their choice.", EventCategory.EXAM),
    AcademicEvent(LocalDate.of(2027, 5, 13), "13 May 2027", "Last day of classes", "Last day of classes for B. Tech Semester 2 — 71.5 teaching days completed (Thursday).", EventCategory.CLASSES),
    AcademicEvent(LocalDate.of(2027, 5, 14), "14–21 May 2027", "Second Mid Semester Examination", "Written examination week.", EventCategory.EXAM),
    AcademicEvent(LocalDate.of(2027, 5, 22), "22–30 May 2027", "Preparatory Holidays", "Preparatory holidays before end-semester examinations.", EventCategory.VACATION),
    AcademicEvent(LocalDate.of(2027, 5, 24), "24–25 May 2027", "CodeTantra Examination — PFP", "Practical examination held during the preparatory holidays (Monday–Tuesday).", EventCategory.EXAM),
    AcademicEvent(LocalDate.of(2027, 5, 24), "24–28 May 2027", "Second MSE — Absentee students", "Absentees sit the exam 3:00–4:30 PM during the preparatory holidays.", EventCategory.EXAM),
    AcademicEvent(LocalDate.of(2027, 5, 31), "31 May – 11 Jun 2027", "End Semester Examinations", "Final examinations for the even semester (07 Jun first half only; 08 Jun is Martyrdom Day of Sri Guru Arjan Dev Ji).", EventCategory.EXAM),
    AcademicEvent(LocalDate.of(2027, 6, 1), "01–30 Jun 2027", "Evaluation of End Semester Examinations", "Answer-sheet evaluation window.", EventCategory.ADMIN),
    AcademicEvent(LocalDate.of(2027, 6, 13), "13 Jun – 05 Jul 2027 (tentative)", "First Semester Training — TR101", "15 working days, to be announced by Dean Academic (13 Jun is a Sunday, so first working day is Mon 14 Jun).", EventCategory.CLASSES),
    AcademicEvent(LocalDate.of(2027, 7, 6), "To be announced", "Summer Vacations", "To be availed only after completion of all evaluation-related work; announced by the Principal.", EventCategory.VACATION)
)

private val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")

/** Pre-computed flat timeline entries: month header or one calendar event. */
private sealed interface TimelineItem {
    data class Header(val month: String) : TimelineItem
    data class EventEntry(val event: AcademicEvent) : TimelineItem
}

/** Month-wise teaching days for B. Tech Semester 2, from the calendar's teaching-day table. */
private val teachingDaysByMonth = listOf(
    "January" to 15.0,
    "February" to 17.0,
    "March" to 13.5,
    "April" to 17.0,
    "May" to 9.0
)

@Composable
fun EventTimelineScreen(
    onBack: () -> Unit
) {
    val today = LocalDate.now()
    val upcoming = remember(today) { events.firstOrNull { it.sortDate >= today } }
    // Grouped once outside the list builder: month headers interleaved with events.
    val orderedEvents = remember { events.sortedWith(compareBy({ it.sortDate }, { it.title })) }
    var renderedMonth: String? = null
    val timelineItems = remember(orderedEvents) {
        buildList {
            for (event in orderedEvents) {
                val month = event.sortDate.format(monthFormatter)
                if (month != renderedMonth) {
                    renderedMonth = month
                    add(TimelineItem.Header(month))
                }
                add(TimelineItem.EventEntry(event))
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text("Event Timeline", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "Even semester 2026-27 · B. Tech Semester 2 · Dept. of Applied Sciences",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "note") {
                    Card(
                        Modifier.fillMaxWidth().itemEntrance(0),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Academic Calendar — January to June 2027", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "This academic calendar is subject to change in view of the Punjab Legislative Assembly Elections 2027.",
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                item(key = "teaching-days") {
                    Card(
                        Modifier.fillMaxWidth().itemEntrance(1),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Teaching days", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "A half day (second-half holiday) counts as 0.5 day; shortfalls are covered through extra classes.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                            Spacer(Modifier.height(10.dp))
                            teachingDaysByMonth.forEach { (month, days) ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(month, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                    Box(
                                        Modifier
                                            .weight(0.9f)
                                            .height(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                                    ) {
                                        Box(
                                            Modifier
                                                .fillMaxWidth(0.0f + (days / 17.0f))
                                                .height(8.dp)
                                                .clip(CircleShape)
                                                .background(GndecTeal)
                                        )
                                    }
                                    Text(
                                        if (days % 1.0 == 0.0) "${days.toInt()}" else "$days",
                                        Modifier.width(36.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(Modifier.weight(1f))
                                Text(
                                    "Total: 71.5 teaching days",
                                    color = GndecTeal,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                item(key = "timeline-header") {
                    Text(
                        "Semester timeline",
                        Modifier.padding(top = 8.dp, start = 4.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Keep the headers and event cards in one layout so the rail can be
                // drawn once behind the entire timeline. This prevents broken segments
                // when cards have different heights or a month header sits between them.
                item(key = "continuous-timeline") {
                    val railColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.9f)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                val railX = 5.dp.toPx()
                                drawLine(
                                    color = railColor,
                                    start = androidx.compose.ui.geometry.Offset(railX, 8.dp.toPx()),
                                    end = androidx.compose.ui.geometry.Offset(railX, size.height - 8.dp.toPx()),
                                    strokeWidth = 3.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            timelineItems.forEachIndexed { index, timelineItem ->
                                when (timelineItem) {
                                    is TimelineItem.Header -> {
                                        Text(
                                            timelineItem.month,
                                            Modifier.padding(top = if (index == 0) 0.dp else 14.dp, start = 18.dp),
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    is TimelineItem.EventEntry -> {
                                        val event = timelineItem.event
                                        TimelineEventRow(
                                            event = event,
                                            isNext = upcoming?.let { it.title == event.title && it.sortDate == event.sortDate } == true,
                                            daysAway = ChronoUnit.DAYS.between(today, event.sortDate).coerceAtLeast(0),
                                            past = event.sortDate < today,
                                            entranceIndex = index
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "footer") {
                    Card(
                        Modifier.fillMaxWidth().padding(top = 10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            "Source: Academic Calendar for Even Semester 2026-27 issued by the Dept. of Applied Sciences, GNDEC Ludhiana. Admission desk duty runs from 01 Jan 2027 until the last date of admission.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineEventRow(
    event: AcademicEvent,
    isNext: Boolean,
    daysAway: Long,
    past: Boolean,
    entranceIndex: Int
) {
    val categoryColor = event.category.color()
    Row(Modifier.fillMaxWidth().alpha(if (past) 0.55f else 1f).itemEntrance(entranceIndex.coerceAtMost(10))) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(if (isNext) 14.dp else 10.dp)
                    .clip(CircleShape)
                    .background(if (isNext) GndecOrange else categoryColor.copy(alpha = 0.85f))
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isNext) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            event.dateText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = categoryColor
                        )
                        Spacer(Modifier.weight(1f))
                        Surface(
                            color = categoryColor.copy(alpha = 0.12f),
                            contentColor = categoryColor,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                event.category.label,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(event.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        event.detail,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (isNext) {
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GndecOrange, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                when (daysAway) {
                                    0L -> "Today"
                                    1L -> "Tomorrow"
                                    else -> "In $daysAway days"
                                },
                                color = GndecOrange,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
