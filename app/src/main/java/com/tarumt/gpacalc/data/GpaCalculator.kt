package com.tarumt.gpacalc.data

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * GPA / CGPA arithmetic.
 *
 *   GPA  = sum(quality points x credit hours) / sum(credit hours)   [one semester]
 *   CGPA = the same sums accumulated across every semester so far
 *
 * Failed subjects still count in the denominator - you attempted the credit
 * hours - but they earn no credit hours, which is why "Credit Hours Earned"
 * can be lower than the hours you registered.
 *
 * Verified against a real TAR UMT transcript:
 *   202509: 39.01 / 10 = 3.9010 GPA, 169.03 / 50 = 3.3806 CGPA at 202601.
 */
object GpaCalculator {

    /** TAR UMT shows GPA and CGPA to four decimal places. */
    const val DECIMAL_PLACES = 4

    fun round(value: Double): Double =
        BigDecimal(value).setScale(DECIMAL_PLACES, RoundingMode.HALF_UP).toDouble()

    fun format(value: Double): String = String.format("%.${DECIMAL_PLACES}f", value)

    /** Credit hours attempted - the GPA denominator, F included. */
    fun creditsAttempted(courses: List<CourseEntry>): Int =
        courses.sumOf { it.creditHours }

    /** Credit hours actually earned - passes only. */
    fun creditsEarned(courses: List<CourseEntry>): Int =
        courses.filter { it.grade.isPass }.sumOf { it.creditHours }

    fun qualityPoints(courses: List<CourseEntry>): Double =
        courses.sumOf { it.qualityPoints }

    /** GPA for a single set of subjects. Returns 0.0 when nothing is registered. */
    fun gpa(courses: List<CourseEntry>): Double {
        val credits = creditsAttempted(courses)
        if (credits == 0) return 0.0
        return round(qualityPoints(courses) / credits)
    }

    /**
     * Walks the semesters oldest-first and produces, for each one, its own GPA
     * and the CGPA as it stood at the end of that semester - the same running
     * figures the student intranet displays.
     */
    fun resultsFor(semesters: List<Semester>): List<SemesterResult> {
        var runningPoints = 0.0
        var runningCredits = 0
        var runningEarned = 0

        return semesters.sortedBy { it.code }.map { semester ->
            runningPoints += qualityPoints(semester.courses)
            runningCredits += creditsAttempted(semester.courses)
            runningEarned += creditsEarned(semester.courses)

            SemesterResult(
                semester = semester,
                gpa = gpa(semester.courses),
                cgpa = if (runningCredits == 0) 0.0 else round(runningPoints / runningCredits),
                creditsEarned = creditsEarned(semester.courses),
                totalCreditsEarned = runningEarned
            )
        }
    }

    /** Overall CGPA across every semester. */
    fun cgpa(semesters: List<Semester>): Double =
        gpa(semesters.flatMap { it.courses })
}
