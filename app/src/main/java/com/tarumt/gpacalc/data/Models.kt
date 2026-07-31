package com.tarumt.gpacalc.data

/**
 * One subject taken in a semester. The grade is never stored - it is always
 * derived from [marks] through the TAR UMT grade table, so the two can never
 * drift apart.
 */
data class CourseEntry(
    val id: Long = 0,
    val semesterId: Long = 0,
    val code: String,
    val name: String,
    val creditHours: Int,
    val marks: Double
) {
    val grade: Grade get() = Grade.fromMarks(marks)
    val qualityPoints: Double get() = grade.points * creditHours
}

/**
 * A semester, identified by TAR UMT's session code (e.g. "202509").
 * Sorting by that code chronologically is what makes the running CGPA correct.
 */
data class Semester(
    val id: Long = 0,
    val code: String,
    val courses: List<CourseEntry> = emptyList()
)

/**
 * GPA for one semester plus the CGPA up to and including it.
 * Mirrors the four figures the real Examination Result screen shows.
 */
data class SemesterResult(
    val semester: Semester,
    val gpa: Double,
    val cgpa: Double,
    val creditsEarned: Int,
    val totalCreditsEarned: Int
)
