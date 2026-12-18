package com.gndec.timetable.domain

import java.time.LocalDate

/**
 * Semester windows for attendance. Marks are separated by semester: semester 1
 * is everything marked before the even semester begins, and semester 2 starts
 * counting from zero on its first teaching day. The attendance tab, the home
 * summary and the server leaderboard all use the running semester's window, so
 * a new semester restarts the percentage without losing the previous record.
 */
object Semesters {

    /** First teaching day of even semester 2026-27, per the official academic calendar. */
    val SECOND_SEMESTER_START: LocalDate = LocalDate.of(2027, 1, 7)

    /** Last day that still belongs to semester 1. */
    val FIRST_SEMESTER_END: LocalDate = SECOND_SEMESTER_START.minusDays(1)

    data class Semester(
        val label: String,
        /** Inclusive first counted day; null means "everything the server still holds". */
        val start: LocalDate?,
        /** Inclusive last counted day; null means the semester is still running. */
        val end: LocalDate?
    )

    val FIRST = Semester("Semester 1", start = null, end = FIRST_SEMESTER_END)
    val SECOND = Semester("Semester 2", start = SECOND_SEMESTER_START, end = null)

    /** The semester [date]'s marks belong to. */
    fun of(date: LocalDate): Semester = if (date >= SECOND_SEMESTER_START) SECOND else FIRST

    /** The semester whose marks the summary should count on [today]. */
    fun current(today: LocalDate): Semester = of(today)

    /**
     * Inclusive server query range for a semester's records, never reaching past
     * today. Semester 1 keeps the 365-day lookback so all pre-existing marks
     * stay visible; semester 2 loads only from its first day.
     */
    fun loadRange(semester: Semester, today: LocalDate): Pair<LocalDate, LocalDate> {
        val from = semester.start ?: today.minusDays(365)
        val to = minOf(semester.end ?: today, today)
        return from to to
    }
}
