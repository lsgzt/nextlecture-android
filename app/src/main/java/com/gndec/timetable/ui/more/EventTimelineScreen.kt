package com.gndec.timetable.ui.more

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gndec.timetable.ui.PremiumPageHeader
import com.gndec.timetable.ui.PremiumScreenBackground
import com.gndec.timetable.ui.motion.Motion
import com.gndec.timetable.ui.motion.hapticTick
import com.gndec.timetable.ui.motion.itemEntrance
import com.gndec.timetable.ui.motion.motionTween
import com.gndec.timetable.ui.motion.pressFeedback
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * The even semester 2026-27 academic calendar for B. Tech Semester 2, as issued
 * by the Dept. of Applied Sciences (circular ref NPS/05/2494, 10/12/2026). The
 * PDF is image-only, so the content is transcribed here once and rendered in the
 * app's own visual language — the same hero card, filter chips, month headers
 * and date-column rows as the Notice > Holidays tab.
 */
private data class AcademicEvent(
    /** First day of the event; drives ordering, the date column and countdowns. */
    val start: LocalDate,
    /** Last day when the event spans a range; null for single-day events. */
    val end: LocalDate?,
    /** Human date line, e.g. "15–19 March · Mon–Fri". */
    val whenText: String,
    val title: String,
    /** One-line context, shown in the hero card while the event is upcoming. */
    val detail: String,
    val category: EventCategory
)

private enum class EventCategory(val label: String) {
    CLASSES("Classes"),
    EXAM("Examination"),
    EVENT("Institute event"),
    ADMIN("Academic admin"),
    VACATION("Vacation")
}

private val events = listOf(
    AcademicEvent(
        LocalDate.of(2027, 1, 7), null, "Thursday, 07 January",
        "Classes begin",
        "Start of even semester 2026-27 for B. Tech Semester 2.",
        EventCategory.CLASSES
    ),
    AcademicEvent(
        LocalDate.of(2027, 2, 18), LocalDate.of(2027, 2, 19), "18–19 February · Thu–Fri",
        "Athletic Meet",
        "Two-day institute athletic meet.",
        EventCategory.EVENT
    ),
    AcademicEvent(
        LocalDate.of(2027, 2, 26), LocalDate.of(2027, 2, 27), "26–27 February · Fri–Sat",
        "Anand Utsav",
        "Two-day institute celebration.",
        EventCategory.EVENT
    ),
    AcademicEvent(
        LocalDate.of(2027, 3, 8), LocalDate.of(2027, 3, 12), "08–12 March · one week before the exam",
        "First Mid Semester Examination — Practical / Viva",
        "In respective classes on the same weekday as per timetable; on a holiday the teacher holds it as per their choice.",
        EventCategory.EXAM
    ),
    AcademicEvent(
        LocalDate.of(2027, 3, 12), null, "Friday, 12 March",
        "Mid-term attendance compilation",
        "Compiled by the Department and intimated to all students.",
        EventCategory.ADMIN
    ),
    AcademicEvent(
        LocalDate.of(2027, 3, 15), LocalDate.of(2027, 3, 19), "15–19 March · Mon–Fri",
        "First Mid Semester Examination",
        "The written mid-semester examination week.",
        EventCategory.EXAM
    ),
    AcademicEvent(
        LocalDate.of(2027, 3, 22), LocalDate.of(2027, 3, 26), "22–26 March · 3:00–4:30 PM",
        "First MSE — Absentee students",
        "Absentees sit the paper the week after the exam; 23 and 26 March are holidays.",
        EventCategory.EXAM
    ),
    AcademicEvent(
        LocalDate.of(2027, 4, 8), null, "Thursday, 08 April",
        "College Foundation Day",
        "Institute foundation day celebration.",
        EventCategory.EVENT
    ),
    AcademicEvent(
        LocalDate.of(2027, 4, 8), LocalDate.of(2027, 4, 9), "08–09 April · Thu–Fri",
        "Tech Fest",
        "Two-day institute tech fest.",
        EventCategory.EVENT
    ),
    AcademicEvent(
        LocalDate.of(2027, 4, 20), LocalDate.of(2027, 4, 30), "20–30 April",
        "Feedback forms",
        "Filling of feedback forms by all students.",
        EventCategory.ADMIN
    ),
    AcademicEvent(
        LocalDate.of(2027, 5, 7), LocalDate.of(2027, 5, 13), "07–13 May · one week before the exam",
        "Second MSE — Practical / Viva",
        "In respective classes on the same weekday as per timetable; on a holiday the teacher holds it as per their choice.",
        EventCategory.EXAM
    ),
    AcademicEvent(
        LocalDate.of(2027, 5, 13), null, "Thursday, 13 May",
        "Last day of classes",
        "71.5 teaching days completed for B. Tech Semester 2.",
        EventCategory.CLASSES
    ),
    AcademicEvent(
        LocalDate.of(2027, 5, 14), LocalDate.of(2027, 5, 21), "14–21 May",
        "Second Mid Semester Examination",
        "The written mid-semester examination week.",
        EventCategory.EXAM
    ),
    AcademicEvent(
        LocalDate.of(2027, 5, 22), LocalDate.of(2027, 5, 30), "22–30 May",
        "Preparatory Holidays",
        "Preparation days before the end-semester examinations.",
        EventCategory.VACATION
    ),
    AcademicEvent(
        LocalDate.of(2027, 5, 24), LocalDate.of(2027, 5, 25), "24–25 May · practical",
        "CodeTantra Examination — PFP",
        "Held during the preparatory holidays.",
        EventCategory.EXAM
    ),
    AcademicEvent(
        LocalDate.of(2027, 5, 24), LocalDate.of(2027, 5, 28), "24–28 May · 3:00–4:30 PM",
        "Second MSE — Absentee students",
        "Absentees sit the paper during the preparatory holidays.",
        EventCategory.EXAM
    ),
    AcademicEvent(
        LocalDate.of(2027, 5, 31), LocalDate.of(2027, 6, 11), "31 May – 11 June",
        "End Semester Examinations",
        "Final examinations for the even semester; 07 June runs first half only.",
        EventCategory.EXAM
    ),
    AcademicEvent(
        LocalDate.of(2027, 6, 1), LocalDate.of(2027, 6, 30), "01–30 June",
        "Evaluation of End Semester Examinations",
        "Answer-sheet evaluation window; vacations follow only after it completes.",
        EventCategory.ADMIN
    ),
    AcademicEvent(
        LocalDate.of(2027, 6, 14), LocalDate.of(2027, 7, 5), "14 June – 05 July · tentative",
        "First Semester Training — TR101",
        "15 working days; announced by Dean Academic.",
        EventCategory.CLASSES
    ),
    AcademicEvent(
        LocalDate.of(2027, 7, 6), null, "To be announced",
        "Summer Vacations",
        "Availed only after completion of all evaluation-related work; announced by the Principal.",
        EventCategory.VACATION
    )
)

private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy")

/** Filter chips offered on the timeline; everything else stays under "All". */
private val timelineFilters = listOf(
    Triple("all", "All", Icons.Default.Timeline),
    Triple("exams", "Exams", Icons.Default.Assignment),
    Triple("events", "Events", Icons.Default.Celebration)
)

/** Pre-computed flat list entries: a month header or one calendar event. */
private sealed interface TimelineEntry {
    data class Header(val month: YearMonth, val count: Int) : TimelineEntry
    data class Row(val event: AcademicEvent) : TimelineEntry
}

/**
 * Amber for examination rows. The theme's vivid tertiary measures about 2.3:1
 * against a white surface — fine as a fill, unreadable as text — so light mode
 * steps down to a darker orange that still reads as orange but clears AA for
 * body text (the same approach as the restricted-holiday amber in Notice).
 */
@Composable
private fun examAmber(): Color =
    if (MaterialTheme.colorScheme.background.luminance() > 0.5f) Color(0xFFC2410C)
    else MaterialTheme.colorScheme.tertiary

/** The accent for a category: carried only by the row bar and the badge text. */
@Composable
private fun categoryColor(category: EventCategory): Color = when (category) {
    EventCategory.EXAM -> examAmber()
    EventCategory.EVENT -> MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.primary
}

@Composable
fun EventTimelineScreen(
    onBack: () -> Unit
) {
    val today = remember { LocalDate.now() }
    // The event whose window contains today, else the next one starting later.
    val activeEvent = remember(today) {
        events.firstOrNull { event ->
            val started = !event.start.isAfter(today)
            val notEnded = event.end?.let { !today.isAfter(it) } ?: (today == event.start)
            started && notEnded
        }
    }
    val nextEvent = remember(today) { events.firstOrNull { it.start.isAfter(today) } }
    val heroEvent = activeEvent ?: nextEvent

    var filter by rememberSaveable { mutableStateOf("all") }

    val entries = remember(filter) {
        val visible = when (filter) {
            "exams" -> events.filter { it.category == EventCategory.EXAM }
            "events" -> events.filter { it.category == EventCategory.EVENT }
            else -> events
        }
        buildList {
            visible.groupBy { YearMonth.from(it.start) }.forEach { (month, monthEvents) ->
                add(TimelineEntry.Header(month, monthEvents.size))
                monthEvents.forEach { add(TimelineEntry.Row(it)) }
            }
        }
    }
    val visibleCount = when (filter) {
        "exams" -> events.count { it.category == EventCategory.EXAM }
        "events" -> events.count { it.category == EventCategory.EVENT }
        else -> events.size
    }

    PremiumScreenBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                PremiumPageHeader(
                    title = "Event Timeline",
                    subtitle = "Even semester 2026-27 · official academic calendar",
                    onBack = onBack
                )
            }
            item(key = "hero") {
                EventHeroCard(
                    event = heroEvent,
                    today = today,
                    isActive = activeEvent != null,
                    modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(0)
                )
            }
            item(key = "stats") {
                SemesterStatsCard(
                    totalEvents = events.size,
                    modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(1)
                )
            }
            item(key = "filters") {
                TimelineFilterRow(
                    selected = filter,
                    onSelect = { filter = it },
                    modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(2)
                )
            }
            item(key = "list-label") {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "SEMESTER TIMELINE",
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    )
                    Text(
                        if (filter == "all") "Total ${events.size} events" else "Showing $visibleCount",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            item(key = "entries") {
                AnimatedContent(
                    targetState = entries,
                    transitionSpec = { fadeIn(motionTween(Motion.Normal)) togetherWith fadeOut(motionTween(Motion.Fast)) },
                    label = "timelineEntries"
                ) { list ->
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        list.forEach { entry ->
                            when (entry) {
                                is TimelineEntry.Header -> TimelineMonthHeader(entry.month, entry.count)
                                is TimelineEntry.Row -> {
                                    val event = entry.event
                                    val past = (event.end ?: event.start).isBefore(today)
                                    EventRowCard(
                                        event = event,
                                        isNext = nextEvent != null && event === nextEvent,
                                        isActive = activeEvent != null && event === activeEvent,
                                        daysUntil = ChronoUnit.DAYS.between(today, event.start).coerceAtLeast(0),
                                        isPast = past
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item(key = "source") {
                Text(
                    "From the official academic calendar issued by the Dept. of Applied Sciences, GNDEC Ludhiana · 10 Dec 2026",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 2.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * The hero card, mirroring the Notice tab's next-holiday hero: a small
 * uppercase label, the event name in headline size, a countdown line with the
 * number in the accent colour, the date with a calendar icon, and a glyph.
 */
@Composable
private fun EventHeroCard(
    event: AcademicEvent?,
    today: LocalDate,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                val days = event?.let { ChronoUnit.DAYS.between(today, it.start).coerceAtLeast(0) }
                Text(
                    when {
                        event == null -> "SEMESTER COMPLETE"
                        isActive -> "TODAY"
                        days == 0L -> "TOMORROW"
                        else -> "NEXT UP"
                    },
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    event?.title ?: "Even semester 2026-27",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                if (event != null && !isActive && days != null && days > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("in ", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "$days",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (days == 1L) " day" else " days",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else if (event != null) {
                    Text(
                        event.detail,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (event != null) {
                    Spacer(Modifier.height(9.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            event.whenText,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            EventGlyph()
        }
    }
}

/** Decorative calendar mark, the same construction as the Notice tab's holiday glyph. */
@Composable
private fun EventGlyph() {
    Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(64.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape))
        listOf(
            Alignment.TopStart to 6.dp,
            Alignment.BottomEnd to 4.dp,
            Alignment.CenterEnd to 0.dp
        ).forEach { (alignment, inset) ->
            Box(
                Modifier
                    .align(alignment)
                    .padding(inset)
                    .size(6.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), CircleShape)
            )
        }
        Icon(
            Icons.Default.Event,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(36.dp)
        )
    }
}

/** Semester at a glance: teaching days, timeline events, last day of classes. */
@Composable
private fun SemesterStatsCard(totalEvents: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 16.dp)) {
            Row(Modifier.fillMaxWidth()) {
                StatColumn("71.5", "TEACHING DAYS", Modifier.weight(1f))
                StatColumn("$totalEvents", "TIMELINE EVENTS", Modifier.weight(1f))
                StatColumn("13 May", "LAST CLASS", Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))
            Text(
                "A half day (second-half holiday) counts as 0.5 teaching day. This calendar is subject to change in view of the Punjab Legislative Assembly Elections 2027.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun StatColumn(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            maxLines = 1
        )
    }
}

/** Filter chips, built like the Notice tab selector: animated fills, haptic on change. */
@Composable
private fun TimelineFilterRow(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        timelineFilters.forEach { (key, label, icon) ->
            val active = key == selected
            val containerColor by animateColorAsState(
                targetValue = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                animationSpec = motionTween(Motion.Normal),
                label = "timelineFilterContainer"
            )
            val borderColor by animateColorAsState(
                targetValue = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                animationSpec = motionTween(Motion.Normal),
                label = "timelineFilterBorder"
            )
            val contentColor by animateColorAsState(
                targetValue = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                animationSpec = motionTween(Motion.Normal),
                label = "timelineFilterContent"
            )
            val pressInteraction = remember { MutableInteractionSource() }
            Card(
                onClick = {
                    if (key != selected) view.hapticTick()
                    onSelect(key)
                },
                modifier = Modifier.weight(1f).pressFeedback(pressInteraction, pressedScale = 0.96f),
                interactionSource = pressInteraction,
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = containerColor),
                border = BorderStroke(1.dp, borderColor),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        label,
                        color = contentColor,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Month header, like the Notice tab's holiday month header: month + count + divider. */
@Composable
private fun TimelineMonthHeader(month: YearMonth, count: Int) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                month.format(monthFormat).uppercase(),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "$count",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.width(10.dp))
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(4.dp))
    }
}

/**
 * One calendar event, laid out like a holiday row: big date column, coloured
 * accent bar, title with a date line and category badge underneath, and a
 * countdown pill on the next upcoming event. The event happening today gets
 * the same selected treatment as the faculty day card — a primary border and
 * an "TODAY" pill — never a container fill, so every line stays readable in
 * both modes.
 */
@Composable
private fun EventRowCard(
    event: AcademicEvent,
    isNext: Boolean,
    isActive: Boolean,
    daysUntil: Long,
    isPast: Boolean
) {
    val typeColor = categoryColor(event.category)
    val lineColor = if (isPast) MaterialTheme.colorScheme.onSurfaceVariant else typeColor
    val borderColor by animateColorAsState(
        targetValue = when {
            isActive -> MaterialTheme.colorScheme.primary
            isPast -> MaterialTheme.colorScheme.outlineVariant
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        animationSpec = motionTween(Motion.Normal),
        label = "eventRowBorder"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .then(if (isPast) Modifier.alpha(0.42f) else Modifier),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.width(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    event.start.dayOfMonth.toString(),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    event.start.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(Modifier.width(3.dp).height(52.dp).background(lineColor, RoundedCornerShape(2.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    event.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    event.whenText,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    event.category.label.uppercase(),
                    color = lineColor,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isNext && daysUntil in 1L..365L) {
                Spacer(Modifier.width(8.dp))
                EventCountdownPill(daysUntil)
            }
            if (isActive) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        "TODAY",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun EventCountdownPill(days: Long) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            if (days <= 1L) "TOMORROW" else "IN $days DAYS",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            maxLines = 1
        )
    }
}
