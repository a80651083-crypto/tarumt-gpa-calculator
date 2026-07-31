package com.tarumt.gpacalc.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Local data storage using SQLite (SQLiteOpenHelper).
 * Tables: semesters, courses.
 */
class DbHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME = "gpacalc.db"
        const val DB_VERSION = 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE semesters(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                code TEXT NOT NULL UNIQUE)"""
        )
        db.execSQL(
            """CREATE TABLE courses(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                semester_id INTEGER NOT NULL,
                code TEXT NOT NULL,
                name TEXT NOT NULL,
                credit_hours INTEGER NOT NULL,
                marks REAL NOT NULL,
                FOREIGN KEY(semester_id) REFERENCES semesters(id))"""
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS courses")
        db.execSQL("DROP TABLE IF EXISTS semesters")
        onCreate(db)
    }

    // ---- semesters ----

    /** Every semester with its subjects attached, oldest session code first. */
    fun loadSemesters(): List<Semester> {
        val semesters = mutableListOf<Semester>()
        readableDatabase.query(
            "semesters", null, null, null, null, null, "code ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
                semesters += Semester(
                    id = id,
                    code = cursor.getString(cursor.getColumnIndexOrThrow("code")),
                    courses = loadCourses(id)
                )
            }
        }
        return semesters
    }

    /** Inserts a semester, or returns the existing id if that code is already there. */
    fun addSemester(code: String): Long {
        existingSemesterId(code)?.let { return it }
        val values = ContentValues().apply { put("code", code) }
        return writableDatabase.insert("semesters", null, values)
    }

    fun renameSemester(id: Long, code: String) {
        val values = ContentValues().apply { put("code", code) }
        writableDatabase.update("semesters", values, "id = ?", arrayOf(id.toString()))
    }

    fun deleteSemester(id: Long) {
        writableDatabase.delete("courses", "semester_id = ?", arrayOf(id.toString()))
        writableDatabase.delete("semesters", "id = ?", arrayOf(id.toString()))
    }

    private fun existingSemesterId(code: String): Long? {
        readableDatabase.query(
            "semesters", arrayOf("id"), "code = ?", arrayOf(code), null, null, null
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getLong(0) else null
        }
    }

    // ---- courses ----

    fun loadCourses(semesterId: Long): List<CourseEntry> {
        val courses = mutableListOf<CourseEntry>()
        readableDatabase.query(
            "courses", null, "semester_id = ?", arrayOf(semesterId.toString()),
            null, null, "id ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                courses += CourseEntry(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    semesterId = semesterId,
                    code = cursor.getString(cursor.getColumnIndexOrThrow("code")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    creditHours = cursor.getInt(cursor.getColumnIndexOrThrow("credit_hours")),
                    marks = cursor.getDouble(cursor.getColumnIndexOrThrow("marks"))
                )
            }
        }
        return courses
    }

    fun addCourse(course: CourseEntry): Long =
        writableDatabase.insert("courses", null, course.toValues())

    fun updateCourse(course: CourseEntry) {
        writableDatabase.update(
            "courses", course.toValues(), "id = ?", arrayOf(course.id.toString())
        )
    }

    fun deleteCourse(id: Long) {
        writableDatabase.delete("courses", "id = ?", arrayOf(id.toString()))
    }

    private fun CourseEntry.toValues() = ContentValues().apply {
        put("semester_id", semesterId)
        put("code", code)
        put("name", name)
        put("credit_hours", creditHours)
        put("marks", marks)
    }
}
