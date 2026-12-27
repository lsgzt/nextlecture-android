package com.gndec.timetable.ui.more

import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gndec.timetable.data.prefs.AppSettings
import com.gndec.timetable.domain.AppContainer
import com.gndec.timetable.domain.StudentDirectoryManager
import com.gndec.timetable.domain.StudentDirectoryRecord
import com.gndec.timetable.domain.StudentDirectoryResult
import com.gndec.timetable.domain.classListScopeLabel
import com.gndec.timetable.domain.classListShareText
import com.gndec.timetable.domain.sortedByCrn
import com.gndec.timetable.domain.studentShareText
import com.gndec.timetable.ui.Header
import com.gndec.timetable.ui.PremiumBottomBarContentClearance
import com.gndec.timetable.ui.PremiumScreenBackground
import com.gndec.timetable.ui.motion.Motion
import com.gndec.timetable.ui.motion.motionTween
import com.gndec.timetable.ui.motion.pressFeedback
import kotlinx.coroutines.launch

/**
 * The official student roster, browsable in one place: pick a branch, narrow it
 * to a class section (ITB) or a permanent subsection (ITB2), and every student
 * appears in ascending CRN order. Tapping a student opens their FULL official
 * record (father, mother, mentor…), and the visible list — or a single student —
 * can be shared as plain text to WhatsApp, email or any notes app.
 *
 * Data comes from the same source as onboarding: the college's permanent-section
 * documents, fetched live with the bundled PDF/JSON as offline fallback.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassListScreen(container: AppContainer, onBack: () -> Unit, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by container.settings.flow.collectAsStateWithLifecycle(initialValue = AppSettings())

    // Branch defaults to the saved profile's branch so the student usually opens
    // straight onto their own class; other branches stay one tap away. The
    // picked value lives on top of the settings default until the user changes
    // it, so a settings re-emission can never yank the chips back.
    var pickedBranch by rememberSaveable { mutableStateOf<String?>(null) }
    val branch = pickedBranch
        ?: settings.branch.trim().uppercase().takeIf { it in StudentDirectoryManager.BRANCHES }
        ?: ""
    var records by remember { mutableStateOf<List<StudentDirectoryRecord>>(emptyList()) }
    var loading by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    // null = whole branch; a section narrows to its classes; a subsection to the permanent class.
    var selectedSection by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedSubsection by rememberSaveable { mutableStateOf<String?>(null) }

    // The student whose full record is open in the detail sheet.
    var detailFor by remember { mutableStateOf<StudentDirectoryRecord?>(null) }

    fun load(force: Boolean) {
        if (branch.isBlank()) return
        scope.launch {
            loading = true
            error = null
            when (val result = container.studentDirectoryManager.load(branch, force)) {
                is StudentDirectoryResult.Ready -> {
                    records = result.records
                    loading = false
                }
                is StudentDirectoryResult.Failed -> {
                    records = result.cached
                    loading = false
                    error = result.reason
                }
            }
        }
    }

    LaunchedEffect(branch) {
        if (branch.isNotBlank()) load(force = false)
    }

    // Whenever the branch or class filters change, the visible roster is
    // recomputed: always CRN-ascending, exactly the scope the user picked.
    val visible = remember(records, selectedSection, selectedSubsection) {
        sortedByCrn(
            records.filter { record ->
                (selectedSection == null || record.section == selectedSection) &&
                    (selectedSubsection == null || record.subsection == selectedSubsection)
            }
        )
    }
    val sections = remember(records) {
        records.map { it.section }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val subsections = remember(records, selectedSection) {
        if (selectedSection == null) emptyList()
        else records.filter { it.section == selectedSection }
            .map { it.subsection }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    fun shareList() {
        val scopeLabel = classListScopeLabel(branch, selectedSection, selectedSubsection)
        val text = classListShareText(scopeLabel, visible)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        // The system chooser resolves everywhere; a hard failure (no share
        // target at all) simply does nothing instead of crashing the roster.
        if (context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY).isNotEmpty()) {
            context.startActivity(Intent.createChooser(intent, "Share $scopeLabel roster"))
        }
    }

    fun shareStudent(record: StudentDirectoryRecord) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, studentShareText(record))
        }
        if (context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY).isNotEmpty()) {
            context.startActivity(Intent.createChooser(intent, "Share student record"))
        }
    }

    PremiumScreenBackground {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 4.dp, bottom = 26.dp + PremiumBottomBarContentClearance),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "header") {
                Header(
                    title = "Class list",
                    subtitle = "Official permanent sections · CRN order",
                    onBack = onBack,
                    onSettings = onOpenSettings
                )
            }

            item(key = "branch-chips") { BranchChipRow(branch, onBranch = { picked ->
                if (picked != branch) {
                    pickedBranch = picked
                    records = emptyList()
                    selectedSection = null
                    selectedSubsection = null
                    error = null
                }
            }) }

            if (branch.isBlank()) {
                item(key = "pick-branch-hint") {
                    HintCard("Pick your branch above to load its official student list.")
                }
            } else if (loading) {
                item(key = "loading") {
                    Card(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text("Loading $branch students…", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                error?.let { message ->
                    item(key = "error") {
                        Card(
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(if (records.isEmpty()) "Could not load the $branch list" else "Showing the saved $branch list", fontWeight = FontWeight.Bold)
                                Text(message, color = MaterialTheme.colorScheme.onTertiaryContainer, style = MaterialTheme.typography.bodySmall)
                                if (records.isEmpty()) {
                                    OutlinedButton(onClick = { load(force = true) }) { Text("Retry") }
                                }
                            }
                        }
                    }
                }

                if (records.isNotEmpty()) {
                    item(key = "section-chips") {
                        ScopeChipRow(
                            options = listOf("All $branch") + sections,
                            selected = selectedSection ?: "All $branch",
                            onSelect = { picked ->
                                selectedSection = if (picked == "All $branch") null else picked
                                selectedSubsection = null
                            }
                        )
                    }
                    if (selectedSection != null && subsections.size > 1) {
                        item(key = "subsection-chips") {
                            ScopeChipRow(
                                options = listOf("All $selectedSection") + subsections,
                                selected = selectedSubsection ?: "All $selectedSection",
                                onSelect = { picked ->
                                    selectedSubsection = if (picked == "All $selectedSection") null else picked
                                }
                            )
                        }
                    }
                    item(key = "toolbar") {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Groups,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "${visible.size} ${if (visible.size == 1) "student" else "students"} · CRN order",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { shareList() },
                                enabled = visible.isNotEmpty(),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Share", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    if (visible.isEmpty()) {
                        item(key = "empty-scope") {
                            HintCard("No students in this class yet — try another section.")
                        }
                    } else {
                        items(visible, key = { it.crn + it.registrationNumber + it.candidateName }) { record ->
                            StudentRow(record, onClick = { detailFor = record })
                        }
                    }
                }
            }
        }
    }

    detailFor?.let { record ->
        StudentRecordSheet(
            record = record,
            onDismiss = { detailFor = null },
            onShare = { shareStudent(record) }
        )
    }
}

@Composable
private fun BranchChipRow(selected: String, onBranch: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        StudentDirectoryManager.BRANCHES.forEach { value ->
            ScopeChip(value, value == selected, onClick = { onBranch(value) })
        }
    }
}

/**
 * One row of class scope chips — branches in the first row, then sections and
 * permanent subsections as the user narrows down. Horizontally scrollable so
 * every option stays reachable even on narrow screens.
 */
@Composable
private fun ScopeChipRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        options.forEach { option ->
            ScopeChip(option, option == selected, onClick = { onSelect(option) })
        }
    }
}

@Composable
private fun ScopeChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val chipColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        animationSpec = motionTween(Motion.Normal),
        label = "classListChipColor"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        animationSpec = motionTween(Motion.Normal),
        label = "classListChipText"
    )
    val pressInteraction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(chipColor)
            .pressFeedback(pressInteraction, pressedScale = 0.93f)
            .clickable(interactionSource = pressInteraction, indication = androidx.compose.foundation.LocalIndication.current, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 9.dp)
    ) {
        Text(text, color = textColor, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
private fun HintCard(text: String) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Text(text, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

/** One student: CRN badge, name, class — the whole roster reads at a glance. */
@Composable
private fun StudentRow(record: StudentDirectoryRecord, onClick: () -> Unit) {
    val pressInteraction = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        Modifier.fillMaxWidth().padding(horizontal = 20.dp).pressFeedback(pressInteraction, pressedScale = 0.98f),
        interactionSource = pressInteraction,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    record.crn,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    record.candidateName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (record.subsection.isNotBlank()) {
                    Text(
                        listOfNotNull(
                            record.subsection.takeIf { it.isNotBlank() },
                            record.group.takeIf { it.isNotBlank() }
                        ).joinToString("  ·  "),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "Open full record",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * The full official record of one student — the same fields the Profile's
 * "official record" card shows, in a bottom sheet, plus share.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudentRecordSheet(record: StudentDirectoryRecord, onDismiss: () -> Unit, onShare: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text(
                record.candidateName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SheetDetail("CRN (Class Roll Number)", record.crn)
                    if (record.registrationNumber.isNotBlank()) SheetDetail("Registration number", record.registrationNumber)
                    if (record.branch.isNotBlank()) SheetDetail("Branch", record.branch)
                    if (record.section.isNotBlank()) SheetDetail("Section", record.section)
                    if (record.subsection.isNotBlank()) SheetDetail("Permanent subsection", record.subsection)
                    if (record.group.isNotBlank()) SheetDetail("Mentoring group", record.group)
                    if (record.fatherName.isNotBlank()) SheetDetail("Father name", record.fatherName)
                    if (record.motherName.isNotBlank()) SheetDetail("Mother name", record.motherName)
                    if (record.mentorName.isNotBlank()) SheetDetail("Mentor", record.mentorName)
                    if (record.mentorMobile.isNotBlank()) SheetDetail("Mentor mobile", record.mentorMobile)
                    if (record.venue.isNotBlank()) SheetDetail("Mentor venue", record.venue)
                    if (record.classCoordinator.isNotBlank()) SheetDetail("Class coordinator", record.classCoordinator)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onShare,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("Share record", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = {
                        if (record.crn.isNotBlank()) {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                                as android.content.ClipboardManager
                            clipboard.setPrimaryClip(
                                android.content.ClipData.newPlainText("CRN (Class Roll Number)", record.crn)
                            )
                        }
                    },
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("Copy CRN", fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Source: GNDEC official permanent-section record",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(vertical = 14.dp)
            )
        }
    }
}

@Composable
private fun SheetDetail(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Icon(
            Icons.Default.Badge,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.4.sp)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
    }
}
