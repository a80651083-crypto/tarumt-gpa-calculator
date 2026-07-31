package com.tarumt.gpacalc.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Single source of truth for the whole app.
 *
 * SQLite holds the data; this class keeps a Compose-observable copy in memory so
 * every screen redraws the moment a subject is added, edited or removed - no
 * manual reloading when navigating back.
 */
class GpaRepository(private val db: DbHelper) {

    var semesters by mutableStateOf<List<Semester>>(emptyList())
        private set

    init {
        refresh()
    }

    private fun refresh() {
        semesters = db.loadSemesters()
    }

    // ---- lookups ----

    fun semester(id: Long): Semester? = semesters.firstOrNull { it.id == id }

    fun course(id: Long): CourseEntry? =
        semesters.flatMap { it.courses }.firstOrNull { it.id == id }

    /** Per-semester GPA plus the running CGPA, oldest session first. */
    val results: List<SemesterResult> get() = GpaCalculator.resultsFor(semesters)

    val overallCgpa: Double get() = GpaCalculator.cgpa(semesters)

    val totalCreditsEarned: Int
        get() = semesters.sumOf { GpaCalculator.creditsEarned(it.courses) }

    val totalCreditsAttempted: Int
        get() = semesters.sumOf { GpaCalculator.creditsAttempted(it.courses) }

    /** True when this session code already exists - used to block duplicates. */
    fun hasSemester(code: String, excludingId: Long = -1L): Boolean =
        semesters.any { it.code.equals(code, ignoreCase = true) && it.id != excludingId }

    // ---- mutations ----

    fun addSemester(code: String): Long {
        val id = db.addSemester(code.trim())
        refresh()
        return id
    }

    fun renameSemester(id: Long, code: String) {
        db.renameSemester(id, code.trim())
        refresh()
    }

    fun deleteSemester(id: Long) {
        db.deleteSemester(id)
        refresh()
    }

    fun addCourse(course: CourseEntry) {
        db.addCourse(course)
        refresh()
    }

    fun updateCourse(course: CourseEntry) {
        db.updateCourse(course)
        refresh()
    }

    fun deleteCourse(id: Long) {
        db.deleteCourse(id)
        refresh()
    }
}
