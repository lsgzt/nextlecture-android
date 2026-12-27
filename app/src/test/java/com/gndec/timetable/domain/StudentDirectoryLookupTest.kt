package com.gndec.timetable.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Official-record lookup rules: names match case-insensitively, 4+ digit runs
 * match CRN and registration numbers, exact CRN matches rank first.
 */
class StudentDirectoryLookupTest {

    private fun student(
        crn: String,
        registration: String = "",
        name: String = "Test Student",
        section: String = "ITB",
        subsection: String = "ITB2"
    ) = StudentDirectoryRecord(
        crn = crn,
        registrationNumber = registration,
        candidateName = name,
        section = section,
        subsection = subsection
    )

    private val directory = listOf(
        student("2621001", "26013653", "Aaditya Koundal"),
        student("2621042", "26013690", "Aarav Sharma"),
        student("2621077", "26013712", "Aaditya Verma"),
        student("2621099", "26014001", "Ishita Bains")
    )

    @Test
    fun nameStillMatchesCaseInsensitively() {
        val matches = matchingStudents(directory, "aaditya")
        assertEquals(2, matches.size)
        assertTrue(matches.all { it.candidateName.startsWith("Aaditya") })
    }

    @Test
    fun partialNameStillMatches() {
        val matches = matchingStudents(directory, "aarav sharma")
        assertEquals(listOf("2621042"), matches.map { it.crn })
    }

    @Test
    fun crnSearchFindsTheExactStudentFirst() {
        val matches = matchingStudents(directory, "2621077")
        assertEquals("2621077", matches.first().crn)
        assertEquals(1, matches.size)
    }

    @Test
    fun registrationNumberSearchFindsTheStudent() {
        val matches = matchingStudents(directory, "26014001")
        assertEquals(listOf("2621099"), matches.map { it.crn })
    }

    @Test
    fun partialCrnPrefixListsMatchingStudentsInCrnOrder() {
        val matches = matchingStudents(directory, "26210")
        assertEquals(listOf("2621001", "2621042", "2621077", "2621099"), matches.map { it.crn })
    }

    @Test
    fun shortDigitRunsDoNotExplodeIntoTheWholeBranch() {
        // "26" would match every 2026 CRN; it must not act as a number search.
        assertTrue(matchingStudents(directory, "26").isEmpty())
    }

    @Test
    fun singleCharacterQueriesReturnNothing() {
        assertTrue(matchingStudents(directory, "a").isEmpty())
        assertTrue(matchingStudents(directory, "").isEmpty())
    }

    @Test
    fun duplicateNamesSurfaceTheirCrn() {
        val twins = listOf(
            student("2621001", "26013653", "Aaditya Koundal", subsection = "ITA1", section = "ITA"),
            student("2621077", "26013712", "Aaditya Koundal", subsection = "ITB2")
        )
        val matches = matchingStudents(twins, "Aaditya")
        assertEquals(2, matches.size)
        assertTrue(studentDisplayName(matches[0], matches).contains(matches[0].crn))
        assertTrue(studentDisplayName(matches[1], matches).contains(matches[1].crn))
    }
}
