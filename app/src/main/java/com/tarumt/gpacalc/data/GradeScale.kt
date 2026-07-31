package com.tarumt.gpacalc.data

/**
 * TAR UMT grade distribution criteria.
 *
 * Marks -> Grade -> Quality Points, exactly as published:
 *   90-100 A+ 4.00 | 80-89 A 4.00 | 75-79 A- 3.67 | 70-74 B+ 3.33 | 65-69 B 3.00
 *   60-64 B- 2.67  | 55-59 C+ 2.33 | 50-54 C 2.00 | 0-49 F 0.00
 */
enum class Grade(val label: String, val points: Double, val minMarks: Int) {
    A_PLUS("A+", 4.00, 90),
    A("A", 4.00, 80),
    A_MINUS("A-", 3.67, 75),
    B_PLUS("B+", 3.33, 70),
    B("B", 3.00, 65),
    B_MINUS("B-", 2.67, 60),
    C_PLUS("C+", 2.33, 55),
    C("C", 2.00, 50),
    F("F", 0.00, 0);

    /** A pass earns its credit hours; an F earns none. */
    val isPass: Boolean get() = this != F

    /** Upper bound of this band, for display ("75 - 79"). */
    val maxMarks: Int
        get() = when (this) {
            A_PLUS -> 100
            else -> entries[ordinal - 1].minMarks - 1
        }

    val range: String get() = "$minMarks - $maxMarks"

    companion object {
        /**
         * Converts marks to the grade band that contains them. Uses lower-bound
         * comparison so decimal marks (79.5) land in the band below the next
         * threshold rather than falling through a gap.
         */
        fun fromMarks(marks: Double): Grade =
            entries.firstOrNull { marks >= it.minMarks } ?: F

        fun fromLabel(label: String): Grade? =
            entries.firstOrNull { it.label == label }
    }
}
