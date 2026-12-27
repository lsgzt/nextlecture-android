package com.gndec.timetable.ui.more

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gndec.timetable.ui.PremiumPageHeader
import com.gndec.timetable.ui.PremiumScreenBackground
import com.gndec.timetable.ui.motion.Motion
import com.gndec.timetable.ui.motion.itemEntrance
import com.gndec.timetable.ui.motion.motionTween
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * The even semester 2026-27 academic calendar for B. Tech Semester 2, as issued
 * by the Dept. of Applied Sciences (circular ref NPS/05/2494, 10/12/2026). The
 * PDF is image-only, so the content is transcribed here once and rendered as the
 * port of the web app's event-timeline page: aqua source card, the teaching-days
 * bar chart, an about card, and the dot-rail timeline whose category palette and
 * focal-card treatment mirror the site exactly.
 */
private data class AcademicEvent(
    /** First day of the event; drives ordering, grouping and countdowns. */
    val start: LocalDate,
    /** Last day when the event spans a range; null for single-day events. */
    val end: LocalDate?,
    /** Human date line kept for reference (hero rows used it). */
    val whenText: String,
    val title: String,
    /** One-line context shown under the title. */
    val detail: String,
    val category: EventCategory,
    /**
     * Override for the card's compact date line ("18–19 Feb 2027"); null means
     * derive it from [start]/[end]. Set only where the circular itself says
     * something a formatter cannot produce ("To be announced", "tentative").
     */
    val dateLabel: String? = null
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
        "Start of even semester 2026-27 — B. Tech Semester 2 classes begin (Thursday).",
        EventCategory.CLASSES
    ),
    AcademicEvent(
        LocalDate.of(2027, 2, 18), LocalDate.of(2027, 2, 19), "18–19 February · Thu–Fri",
        "Athletic Meet",
        "Two-day institute athletic meet (Thursday–Friday).",
        EventCategory.EVENT
    ),
    AcademicEvent(
        LocalDate.of(2027, 2, 26), LocalDate.of(2027, 2, 27), "26–27 February · Fri–Sat",
        "Anand Utsav",
        "Institute celebration (Friday–Saturday).",
        EventCategory.EVENT
    ),
    AcademicEvent(
        LocalDate.of(2027, 3, 8), LocalDate.of(2027, 3, 12), "08–12 March",
        "First Mid Semester Examination — Practical / Viva",
        "Held one week before the written exam, in respective classes on the same weekday as per timetable; if that day is a holiday, the teacher takes the exam as per their choice.",
        EventCategory.EXAM
    ),
    AcademicEvent(
        LocalDate.of(2027, 3, 12), null, "Friday, 12 March",
        "Mid-term attendance compilation",
        "Mid-term attendance compiled by the Department and intimation to all students (Friday).",
        EventCategory.ADMIN
    ),
    AcademicEvent(
        LocalDate.of(2027, 3, 15), LocalDate.of(2027, 3, 19), "15–19 March",
        "First Mid Semester Examination",
        "Written examination week (Monday–Friday).",
        EventCategory.EXAM
    ),
    AcademicEvent(
        LocalDate.of(2027, 3, 22), LocalDate.of(2027, 3, 26), "22–26 March",
        "First MSE — Absentee students",
        "Absentees sit the exam 3:00–4:30 PM in the week after (23 and 26 Mar are holidays).",
        EventCategory.EXAM
    ),
    AcademicEvent(
        LocalDate.of(2027, 4, 8), null, "Thursday, 08 April",
        "College Foundation Day",
        "Institute foundation day (Thursday).",
        EventCategory.EVENT
    ),
    AcademicEvent(
        LocalDate.of(2027, 4, 8), LocalDate.of(2027, 4, 9), "08–09 April · Thu–Fri",
        "Tech Fest",
        "Institute Tech Fest (Thursday–Friday).",
        EventCategory.EVENT
    ),
    AcademicEvent(
        LocalDate.of(2027, 4, 20), LocalDate.of(2027, 4, 30), "20–30 April",
        "Feedback forms",
        "Filling of feedback forms by all students.",
        EventCategory.ADMIN
    ),
    AcademicEvent(
        LocalDate.of(2027, 5, 7), LocalDate.of(2027, 5, 13), "07–13 May",
        "Second MSE — Practical / Viva",
        "Held one week before the written exam, in respective classes on the same weekday as per timetable; if that day is a holiday, the teacher takes the exam as per their choice.",
        EventCategory.EXAM
    ),
    AcademicEvent(
        LocalDate.of(2027, 5, 13), null, "Thursday, 13 May",
        "Last day of classes",
        "71.5 teaching days completed for B. Tech Semester 2 (Thursday).",
        EventCategory.CLASSES
    ),
    AcademicEvent(
        LocalDate.of(2027, 5, 14), LocalDate.of(2027, 5, 21), "14–21 May",
        "Second Mid Semester Examination",
        "Written examination week.",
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
        "Final examinations for the even semester (07 June runs first half only).",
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
        "Academic training, 15 working days; announced by Dean Academic.",
        EventCategory.CLASSES,
        dateLabel = "14 Jun – 05 Jul 2027 (tentative)"
    ),
    AcademicEvent(
        LocalDate.of(2027, 7, 6), null, "To be announced",
        "Summer Vacations",
        "To be availed after the completion of all evaluation-related work, announced by the Principal.",
        EventCategory.VACATION,
        dateLabel = "To be announced"
    )
)

/**
 * Teaching days per month, as printed on the circular (and shown verbatim on
 * the web timeline). A second-half holiday counts 0.5; total 71.5.
 */
private data class TeachingDays(val month: String, val days: Double)

private val teachingDays = listOf(
    TeachingDays("January", 15.0),
    TeachingDays("February", 17.0),
    TeachingDays("March", 13.5),
    TeachingDays("April", 17.0),
    TeachingDays("May", 9.0)
)

private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy")
private val dayFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
private val shortMonthFormat = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

/** Compact date line for a card header, in the site's format ("18–19 Feb 2027"). */
private fun eventDateLabel(event: AcademicEvent): String {
    event.dateLabel?.let { return it }
    val end = event.end ?: return dayFormat.format(event.start)
    return if (event.start.monthValue == end.monthValue && event.start.year == end.year) {
        "${event.start.dayOfMonth}–${end.dayOfMonth} ${dayFormat.format(end).substringAfter(' ')}"
    } else {
        "${shortMonthFormat.format(event.start)} – ${dayFormat.format(end)}"
    }
}

/**
 * The per-category palette ported from the web timeline: a vivid dot colour,
 * a text-safe date colour, and the tinted category pill — each in a light and
 * a dark variant. Values are the site's Tailwind classes resolved to hex
 * (teal-600/orange-500/rose-600/sky-600/stone-400 dots; the 700-tone dates
 * become 300-tones in dark mode; pills pair a 950-on-50 text with a
 * 40-percent-tint container). Vacation stays theme-muted on purpose.
 */
private data class CategoryStyle(
    val dot: Color,
    val date: Color,
    val pillContainer: Color,
    val pillText: Color
)

@Composable
private fun categoryStyle(category: EventCategory): CategoryStyle {
    val light = MaterialTheme.colorScheme.background.luminance() > 0.5f
    return when (category) {
        EventCategory.CLASSES ->
            if (light) CategoryStyle(Color(0xFF0D9488), Color(0xFF0F766E), Color(0xFFF0FDFA), Color(0xFF115E59))
            else CategoryStyle(Color(0xFF0D9488), Color(0xFF5EEAD4), Color(0x66042F2E), Color(0xFF99F6E4))
        EventCategory.EVENT ->
            if (light) CategoryStyle(Color(0xFFF97316), Color(0xFFC2410C), Color(0xFFFFF7ED), Color(0xFF9A3412))
            else CategoryStyle(Color(0xFFF97316), Color(0xFFFDBA74), Color(0x66431407), Color(0xFFFED7AA))
        EventCategory.EXAM ->
            if (light) CategoryStyle(Color(0xFFE11D48), Color(0xFFBE123C), Color(0xFFFFF1F2), Color(0xFF9F1239))
            else CategoryStyle(Color(0xFFE11D48), Color(0xFFFDA4AF), Color(0x664C0519), Color(0xFFFECDD3))
        EventCategory.ADMIN ->
            if (light) CategoryStyle(Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFFF0F9FF), Color(0xFF075985))
            else CategoryStyle(Color(0xFF0284C7), Color(0xFF7DD3FC), Color(0x66082F49), Color(0xFFBAE6FD))
        EventCategory.VACATION -> CategoryStyle(
            Color(0xFFA8A29E),
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Orange accent the focal (happening-today or next) card uses for dot, date and countdown. */
@Composable
private fun focalAccent(): Color =
    if (MaterialTheme.colorScheme.background.luminance() > 0.5f) Color(0xFFC2410C) else Color(0xFFFDBA74)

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
    val focalEvent = activeEvent ?: nextEvent

    // Month groups in chronological order; the rail draws per row, and only the
    // very last event of the semester omits its connecting line.
    val monthGroups = remember {
        events.groupBy { YearMonth.from(it.start) }.map { (month, monthEvents) -> month to monthEvents }
    }

    PremiumScreenBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header") {
                PremiumPageHeader(
                    title = "Event Timeline",
                    subtitle = "Even semester 2026-27 · B. Tech Semester 2 · Dept. of Applied Sciences",
                    onBack = onBack
                )
            }
            item(key = "source") {
                CalendarSourceCard(modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(0))
            }
            item(key = "teaching") {
                TeachingDaysCard(modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(1))
            }
            item(key = "about") {
                AboutCalendarCard(modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(2))
            }
            item(key = "timeline-heading") {
                Text(
                    "Semester timeline",
                    modifier = Modifier.padding(horizontal = 20.dp).itemEntrance(3),
                    fontFamily = FontFamily.Serif,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.4).sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            item(key = "entries") {
                Column(Modifier.fillMaxWidth().itemEntrance(4)) {
                    monthGroups.forEach { (month, monthEvents) ->
                        Text(
                            month.format(monthFormat),
                            modifier = Modifier.padding(start = 56.dp, end = 20.dp, bottom = 10.dp),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        monthEvents.forEachIndexed { index, event ->
                            val isLastOverall =
                                month == monthGroups.last().first && index == monthEvents.lastIndex
                            TimelineRow(
                                event = event,
                                today = today,
                                isFocal = focalEvent != null && event === focalEvent,
                                isActive = activeEvent != null && event === activeEvent,
                                isPast = (event.end ?: event.start).isBefore(today),
                                showRailLine = !isLastOverall
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * The aqua source card at the top of the page: institution icon, serif title
 * and the election caveat — the site's `bg-teal-50/70 border-teal-200/70` card.
 */
@Composable
private fun CalendarSourceCard(modifier: Modifier = Modifier) {
    val light = MaterialTheme.colorScheme.background.luminance() > 0.5f
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if (light) 0.6f else 0.45f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (light) 0.28f else 0.4f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(
                Icons.Default.AccountBalance,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "Academic Calendar — January to June 2027",
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "This academic calendar is subject to change in view of the Punjab Legislative Assembly Elections 2027.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

/**
 * Teaching days per month as slim progress bars — the site's chart card. Each
 * fill grows in on entrance; the fraction is the month's share of the busiest
 * teaching month, exactly like the web bars.
 */
@Composable
private fun TeachingDaysCard(modifier: Modifier = Modifier) {
    val maxDays = teachingDays.maxOf { it.days }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "Teaching days",
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.3).sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "A half day (second-half holiday) counts as 0.5 day; shortfalls are covered through extra classes.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 17.sp
            )
            Spacer(Modifier.height(14.dp))
            teachingDays.forEach { month ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        month.month,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.width(88.dp)
                    )
                    Box(
                        Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                    ) {
                        val fraction = (month.days / maxDays).toFloat()
                        val progress = remember { Animatable(0f) }
                        // The tween must be built in composition (it observes the
                        // reduced-motion setting), then the effect just runs it.
                        val growSpec = motionTween<Float>(Motion.Emphasized)
                        LaunchedEffect(fraction) {
                            progress.animateTo(fraction, growSpec)
                        }
                        Box(
                            Modifier
                                .fillMaxWidth(progress.value)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        if (month.days % 1.0 == 0.0) "${month.days.toInt()}" else "${month.days}",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(34.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Right
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    "Total: 71.5 teaching days",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/** "About this calendar" card: calendar glyph + the source citation. */
@Composable
private fun AboutCalendarCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "About this calendar",
                    fontFamily = FontFamily.Serif,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Source: Academic Calendar for Even Semester 2026-27 issued by the Dept. of Applied Sciences, GNDEC Ludhiana. Admission desk duty runs from 01 Jan 2027 until the last date of admission.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 18.sp
            )
        }
    }
}

/**
 * One timeline row in the site's construction: a rail column (category dot,
 * glowing when focal; 2dp connecting line to the next row) and the event card
 * with the compact date line, category pill, title and description. The focal
 * event wears the site's soft teal wash + teal border and the trophy countdown.
 */
@Composable
private fun TimelineRow(
    event: AcademicEvent,
    today: LocalDate,
    isFocal: Boolean,
    isActive: Boolean,
    isPast: Boolean,
    showRailLine: Boolean
) {
    val style = categoryStyle(event.category)
    val accent = focalAccent()
    val dotColor = if (isFocal) Color(0xFFF97316) else style.dot
    val lineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            Modifier.width(24.dp).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(6.dp))
            if (isFocal) {
                // 14dp dot inside a 4dp glow ring, like the site's ring-4 highlight.
                Box(
                    Modifier.size(22.dp).background(dotColor.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(14.dp).background(dotColor, CircleShape))
                }
            } else {
                Box(Modifier.size(10.dp).background(dotColor, CircleShape))
            }
            if (showRailLine) {
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(lineColor, RoundedCornerShape(2.dp))
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        TimelineEventCard(
            event = event,
            today = today,
            isFocal = isFocal,
            isActive = isActive,
            isPast = isPast,
            accent = accent,
            style = style,
            modifier = Modifier.weight(1f).padding(bottom = 14.dp)
        )
    }
}

@Composable
private fun TimelineEventCard(
    event: AcademicEvent,
    today: LocalDate,
    isFocal: Boolean,
    isActive: Boolean,
    isPast: Boolean,
    accent: Color,
    style: CategoryStyle,
    modifier: Modifier = Modifier
) {
    val light = MaterialTheme.colorScheme.background.luminance() > 0.5f
    // The site's focal card: bg-teal-50/70 + border-teal-300, dark: bg-teal-950/30 + border-teal-800.
    val containerColor = if (isFocal) {
        if (light) Color(0xFFF0FDFA).copy(alpha = 0.7f) else Color(0xFF042F2E).copy(alpha = 0.3f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = if (isFocal) {
        if (light) Color(0xFF5EEAD4) else Color(0xFF115E59)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isPast) Modifier.alpha(0.45f) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    eventDateLabel(event),
                    color = if (isFocal) accent else style.date,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)
                )
                Surface(
                    color = style.pillContainer,
                    contentColor = style.pillText,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        event.category.label,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                event.title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 21.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                event.detail,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 20.sp
            )
            if (isFocal) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    val days = ChronoUnit.DAYS.between(today, event.start)
                    Text(
                        when {
                            isActive -> "Happening now"
                            days <= 1L -> "Tomorrow"
                            else -> "In $days days"
                        },
                        color = accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
