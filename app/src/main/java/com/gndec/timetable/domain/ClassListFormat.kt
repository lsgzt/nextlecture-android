package com.gndec.timetable.domain

/**
 * Pure formatting helpers for the Class list screen — the whole "view every
 * student of a branch / section / permanent subsection, CRN-sorted, share as
 * text" feature, kept free of UI dependencies so it is unit-testable.
 */

/**
 * CRNs are 7-digit official roll numbers, so numeric and lexicographic order
 * agree — but the sort still goes through [Long] parsing so a malformed CRN can
 * never shuffle the list: unparsable values sink to the bottom instead.
 */
fun sortedByCrn(records: List<StudentDirectoryRecord>): List<StudentDirectoryRecord> =
    records.sortedWith(
        compareBy({ it.crn.toLongOrNull() ?: Long.MAX_VALUE }, { it.crn })
    )

/** "IT branch" / "ITB section" / "ITB2 permanent section" — what the user picked. */
fun classListScopeLabel(branch: String, section: String?, subsection: String?): String = when {
    !subsection.isNullOrBlank() -> subsection
    !section.isNullOrBlank() -> section
    else -> branch
}

/**
 * "GNDEC ITB2 — 19 students (CRN order)" followed by numbered
 * "Name — CRN" lines: a plain-text roster that reads the same in WhatsApp,
 * email or any notes app.
 */
fun classListShareText(scopeLabel: String, records: List<StudentDirectoryRecord>): String {
    if (records.isEmpty()) return "GNDEC $scopeLabel — no students"
    val header = "GNDEC $scopeLabel — ${records.size} ${if (records.size == 1) "student" else "students"} (CRN order)"
    val lines = records.mapIndexed { index, record ->
        "${index + 1}. ${record.candidateName.ifBlank { "Unnamed student" }} — ${record.crn}"
    }
    return (listOf(header) + lines).joinToString("\n")
}

/**
 * The full official record of ONE student as shareable text — every field the
 * college directory publishes, only the ones that actually have a value.
 */
fun studentShareText(record: StudentDirectoryRecord): String = listOfNotNull(
    record.candidateName.takeIf { it.isNotBlank() },
    "CRN (Class Roll Number): ${record.crn}".takeIf { record.crn.isNotBlank() },
    "Registration no.: ${record.registrationNumber}".takeIf { record.registrationNumber.isNotBlank() },
    "Branch: ${record.branch}".takeIf { record.branch.isNotBlank() },
    "Section: ${record.section}".takeIf { record.section.isNotBlank() },
    "Permanent subsection: ${record.subsection}".takeIf { record.subsection.isNotBlank() },
    "Mentoring group: ${record.group}".takeIf { record.group.isNotBlank() },
    "Father name: ${record.fatherName}".takeIf { record.fatherName.isNotBlank() },
    "Mother name: ${record.motherName}".takeIf { record.motherName.isNotBlank() },
    "Mentor: ${record.mentorName}".takeIf { record.mentorName.isNotBlank() },
    "Mentor mobile: ${record.mentorMobile}".takeIf { record.mentorMobile.isNotBlank() },
    "Mentor venue: ${record.venue}".takeIf { record.venue.isNotBlank() },
    "Class coordinator: ${record.classCoordinator}".takeIf { record.classCoordinator.isNotBlank() }
).joinToString("\n")
