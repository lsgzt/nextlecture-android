package com.gndec.timetable.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The class-list roster formatting: CRN-ascending order, scope labels for
 * branch / section / permanent subsection, and the shareable text layouts.
 */
class ClassListFormatTest {

    private fun student(crn: String, name: String, subsection: String = "ITB2", section: String = "ITB") =
        StudentDirectoryRecord(
            crn = crn,
            candidateName = name,
            section = section,
            subsection = subsection
        )

    @Test
    fun rosterIsSortedInAscendingCrnOrder() {
        val roster = listOf(
            student("2621099", "C Student"),
            student("2621001", "A Student"),
            student("2621042", "B Student")
        )
        assertEquals(listOf("2621001", "2621042", "2621099"), sortedByCrn(roster).map { it.crn })
    }

    @Test
    fun malformedCrnSinksToTheBottomInsteadOfCrashing() {
        val roster = listOf(student("bad", "Broken"), student("2621001", "Fine"))
        assertEquals("Fine", sortedByCrn(roster).first().candidateName)
    }

    @Test
    fun scopeLabelFallsBackToBranchThenSectionThenSubsection() {
        assertEquals("IT", classListScopeLabel("IT", null, null))
        assertEquals("ITB", classListScopeLabel("IT", "ITB", null))
        assertEquals("ITB2", classListScopeLabel("IT", "ITB", "ITB2"))
    }

    @Test
    fun classListShareTextNumbersEveryStudentNameAndCrn() {
        val roster = listOf(
            student("2621001", "Aaditya Koundal"),
            student("2621042", "Aarav Sharma")
        )
        val text = classListShareText("ITB2", roster)
        assertEquals(
            "GNDEC ITB2 — 2 students (CRN order)\n" +
                "1. Aaditya Koundal — 2621001\n" +
                "2. Aarav Sharma — 2621042",
            text
        )
    }

    @Test
    fun classListShareTextHandlesOneStudentAndEmptyRosters() {
        assertEquals(
            "GNDEC ITB2 — 1 student (CRN order)\n1. Solo — 2621001",
            classListShareText("ITB2", listOf(student("2621001", "Solo")))
        )
        assertEquals("GNDEC ITB2 — no students", classListShareText("ITB2", emptyList()))
    }

    @Test
    fun studentShareTextCarriesEveryOfficialField() {
        val record = StudentDirectoryRecord(
            crn = "2621001",
            registrationNumber = "26013653",
            candidateName = "Aaditya Koundal",
            fatherName = "Kapil Dev",
            motherName = "Monika",
            branch = "IT",
            section = "ITA",
            subsection = "ITA1",
            group = "ITAM1",
            mentorName = "Dr. Palwinder Kaur",
            mentorMobile = "9814828414",
            venue = "S213",
            classCoordinator = "Dr. Rakesh"
        )
        val text = studentShareText(record)
        assertEquals(
            "Aaditya Koundal\n" +
                "CRN (Class Roll Number): 2621001\n" +
                "Registration no.: 26013653\n" +
                "Branch: IT\n" +
                "Section: ITA\n" +
                "Permanent subsection: ITA1\n" +
                "Mentoring group: ITAM1\n" +
                "Father name: Kapil Dev\n" +
                "Mother name: Monika\n" +
                "Mentor: Dr. Palwinder Kaur\n" +
                "Mentor mobile: 9814828414\n" +
                "Mentor venue: S213\n" +
                "Class coordinator: Dr. Rakesh",
            text
        )
    }

    @Test
    fun studentShareTextSkipsBlankFields() {
        val minimal = StudentDirectoryRecord(
            crn = "2621001",
            candidateName = "Only Name",
            section = "",
            subsection = ""
        )
        assertEquals("Only Name\nCRN (Class Roll Number): 2621001", studentShareText(minimal))
    }
}
