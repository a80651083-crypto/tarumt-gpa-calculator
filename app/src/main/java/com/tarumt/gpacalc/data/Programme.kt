package com.tarumt.gpacalc.data

/** A subject in the programme structure, used to auto-fill the add-subject form. */
data class CourseInfo(
    val code: String,
    val name: String,
    val creditHours: Int
)

/**
 * Programme structure JHMDCS - Diploma in Computer Science, 90 credit hours.
 * Transcribed from the TAR UMT student intranet programme structure sheet.
 *
 * Subjects are grouped the way the intranet lists them so the picker reads in
 * the order a student actually meets them.
 */
object Programme {

    const val NAME = "Diploma in Computer Science (JHMDCS)"
    const val TOTAL_CREDIT_HOURS = 90

    val year1Sem1 = listOf(
        CourseInfo("AMCS1013", "PROBLEM SOLVING AND PROGRAMMING", 3),
        CourseInfo("AMCS1113", "COMPUTER ARCHITECTURE", 3),
        CourseInfo("AMIT1303", "INTRODUCTION TO INTERFACE DESIGN", 3),
        CourseInfo("AMMS1623", "CALCULUS AND ALGEBRA", 3),
        CourseInfo("AJEL1713", "ENGLISH FOR TERTIARY STUDIES", 3),
        CourseInfo("MPU-2302", "INTEGRITY AND ANTI-CORRUPTION", 2),
        CourseInfo("MPU-2123", "PENGHAYATAN ETIKA DAN PERADABAN", 3)
    )

    val year1Sem2 = listOf(
        CourseInfo("AMCS1043", "DATABASE DEVELOPMENT AND APPLICATIONS", 3),
        CourseInfo("AMCS1034", "SOFTWARE DEVELOPMENT FUNDAMENTALS", 4),
        CourseInfo("AMMS2613", "PROBABILITY AND STATISTICS", 3)
    )

    val year1Sem3 = listOf(
        CourseInfo("AMIT2034", "FUNDAMENTALS OF COMPUTER NETWORKS", 4),
        CourseInfo("AMCS2204", "OBJECT-ORIENTED PROGRAMMING TECHNIQUES", 4),
        CourseInfo("AMCS2093", "OPERATING SYSTEMS", 3),
        CourseInfo("AMIS1013", "SYSTEMS ANALYSIS AND DESIGN", 3),
        CourseInfo("AMMS2603", "DISCRETE MATHEMATICS", 3),
        CourseInfo("AJEL1723", "ACADEMIC ENGLISH", 3)
    )

    val year2Sem1 = listOf(
        CourseInfo("ECOQ", "CO-CURRICULAR", 2),
        CourseInfo("AMCS2034", "INTRODUCTION TO DATA STRUCTURES AND ALGORITHMS", 4),
        CourseInfo("AMCS2123", "SYSTEMS AND PROGRAMMING CONCEPTS", 3),
        CourseInfo("AMCS2104", "FUNDAMENTALS OF ARTIFICIAL INTELLIGENCE", 4),
        CourseInfo("AMIT3353", "MOBILE APPLICATION DEVELOPMENT", 3),
        CourseInfo("AMIS1012", "ETHICS IN COMPUTING", 2),
        // EGU2 elective - choose one
        CourseInfo("MPU-2202", "CIVIC CONSCIOUSNESS AND VOLUNTEERISM", 2),
        CourseInfo("MPU-2212", "BAHASA KEBANGSAAN A", 2)
    )

    val year2Sem2 = listOf(
        CourseInfo("AMCS2194", "MINI PROJECT", 4),
        CourseInfo("AMCS2103", "PARALLEL AND DISTRIBUTED COMPUTING", 3),
        CourseInfo("AMIS1003", "INTRODUCTION TO CYBERSECURITY", 3)
    )

    val year2Sem3 = listOf(
        CourseInfo("AMIT320A", "INDUSTRIAL TRAINING", 10)
    )

    /** Every subject, in programme order. */
    val allCourses: List<CourseInfo> =
        year1Sem1 + year1Sem2 + year1Sem3 + year2Sem1 + year2Sem2 + year2Sem3

    /** Credit hour options offered in the picker when typing a subject by hand. */
    val creditHourOptions = listOf(1, 2, 3, 4, 5, 6, 10)

    fun find(code: String): CourseInfo? =
        allCourses.firstOrNull { it.code.equals(code, ignoreCase = true) }

    /** Case-insensitive search over both code and name, for the subject picker. */
    fun search(query: String): List<CourseInfo> {
        val q = query.trim()
        if (q.isEmpty()) return allCourses
        return allCourses.filter {
            it.code.contains(q, ignoreCase = true) || it.name.contains(q, ignoreCase = true)
        }
    }
}
