package com.gndec.timetable.ui.faculty

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gndec.timetable.domain.FacultyBirthday
import com.gndec.timetable.domain.FacultyDirectoryManager
import com.gndec.timetable.domain.FacultyRecord
import com.gndec.timetable.domain.birthdayWishFor
import com.gndec.timetable.ui.motion.Motion
import com.gndec.timetable.ui.motion.motionTween
import com.gndec.timetable.ui.motion.pressFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** How many upcoming birthdays the dedicated screen lists (hero included). */
const val FACULTY_BIRTHDAY_LIST_LIMIT = 400

/** How fast the multi-birthday hero card auto-advances to the next teacher. */
private const val HERO_AUTO_ADVANCE_MILLIS = 4_000L

/** After a manual swipe, auto-advancing stays quiet for this long, then resumes. */
private const val HERO_RESUME_AFTER_TOUCH_MILLIS = 8_000L

/** "16 Jul" style — day, short month; year is implied by the countdown. */
internal val birthdayFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

/**
 * The big card for the next birthday — the visual counterpart of the
 * next-lecture hero: badge, photo, name, the age being turned, and the daily
 * wish line. Festive but theme-aware: a warm gradient over the card with the
 * outline border the other hero cards use.
 */
@Composable
internal fun BirthdayHeroCard(
    birthday: FacultyBirthday,
    store: com.gndec.timetable.domain.FacultyPhotoStore,
    onClick: () -> Unit,
    onPhotoClick: () -> Unit
) {
    val record = birthday.record
    val pressInteraction = remember { MutableInteractionSource() }
    val badge = when (birthday.daysUntil) {
        0 -> "TODAY"
        1 -> "TOMORROW"
        else -> "IN ${birthday.daysUntil} DAYS"
    }
    val dateLine = birthdayFormat.format(birthday.nextDate)
    val heroBrush = androidx.compose.ui.graphics.Brush.linearGradient(
        listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.tertiaryContainer
        )
    )
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .pressFeedback(pressInteraction)
            .background(heroBrush, RoundedCornerShape(24.dp)),
        interactionSource = pressInteraction,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                ) {
                    Text(
                        badge,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    Icons.Default.Cake,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    dateLine,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "Open faculty details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(15.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                FacultyAvatar(
                    store = store,
                    url = record.imageUrl,
                    name = record.name,
                    size = 64.dp,
                    onPhotoClick = if (record.imageUrl.isNotBlank()) onPhotoClick else null
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        prettyName(record.name),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Turning ${birthday.turningAge}",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (record.department.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            listOfNotNull(
                                record.designation.takeIf { it.isNotBlank() },
                                FacultyDirectoryManager.shortDepartment(record.department).takeIf { it.isNotBlank() }
                            ).joinToString(" · "),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.height(13.dp))
            Text(
                "“${birthdayWishFor(record.name, LocalDate.now())}”",
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * The top card when several teachers share the same birthday: pages horizontally
 * through each same-day teacher, with the segmented indicator the app's banner
 * carousels use (3dp segments, each an equal-width tap target). A single hero
 * renders as the plain card — no pager, no indicator.
 *
 * The pager keeps swiping BY ITSELF so every same-day teacher gets their moment;
 * a manual swipe pauses the auto-advance for a few seconds, then it resumes — the
 * user always stays in control, but the card never sits frozen on page one.
 */
@Composable
internal fun BirthdayHeroPager(
    birthdays: List<FacultyBirthday>,
    store: com.gndec.timetable.domain.FacultyPhotoStore,
    onOpenFaculty: (FacultyBirthday) -> Unit,
    onPhotoClick: (FacultyRecord) -> Unit
) {
    if (birthdays.isEmpty()) return
    if (birthdays.size == 1) {
        BirthdayHeroCard(
            birthday = birthdays.first(),
            store = store,
            onClick = { onOpenFaculty(birthdays.first()) },
            onPhotoClick = { onPhotoClick(birthdays.first().record) }
        )
        return
    }

    val pagerState = rememberPagerState(pageCount = { birthdays.size })
    val scope = rememberCoroutineScope()

    // When the user last touched the pager — updated by the interaction listener
    // below; the auto-advance loop reads it to stay quiet while they browse.
    val lastUserTouch = remember { mutableLongStateOf(0L) }

    LaunchedEffect(pagerState) {
        pagerState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start || interaction is PressInteraction.Press) {
                lastUserTouch.longValue = System.currentTimeMillis()
            }
        }
    }

    LaunchedEffect(birthdays.size) {
        while (true) {
            delay(HERO_AUTO_ADVANCE_MILLIS)
            val idleFor = System.currentTimeMillis() - lastUserTouch.longValue
            if (idleFor >= HERO_RESUME_AFTER_TOUCH_MILLIS) {
                val next = if (pagerState.currentPage + 1 >= birthdays.size) 0 else pagerState.currentPage + 1
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val birthday = birthdays[page]
            BirthdayHeroCard(
                birthday = birthday,
                store = store,
                onClick = { onOpenFaculty(birthday) },
                onPhotoClick = { onPhotoClick(birthday.record) }
            )
        }
        Spacer(Modifier.height(6.dp))
        // Same segmented indicator as the banner carousels: slim equal-width
        // segments, the visible page in primary, tap to jump.
        Row(
            Modifier.fillMaxWidth().height(10.dp).padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            birthdays.indices.forEach { index ->
                val selected = pagerState.currentPage == index
                val segmentColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                    animationSpec = motionTween(Motion.Normal),
                    label = "birthdayHeroIndicator"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clickable { scope.launch { pagerState.animateScrollToPage(index) } },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(segmentColor)
                    )
                }
            }
        }
    }
}


/** Compact row for one of the following birthdays: photo, name, date + age. */
@Composable
internal fun BirthdayRow(
    birthday: FacultyBirthday,
    store: com.gndec.timetable.domain.FacultyPhotoStore,
    onClick: () -> Unit
) {
    val record = birthday.record
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FacultyAvatar(
                store = store,
                url = record.imageUrl,
                name = record.name,
                size = 34.dp
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    prettyName(record.name),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    listOfNotNull(
                        FacultyDirectoryManager.shortDepartment(record.department).takeIf { it.isNotBlank() },
                        "turns ${birthday.turningAge}"
                    ).joinToString(" · "),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                birthdayFormat.format(birthday.nextDate),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "Open faculty details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
