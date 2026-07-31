package com.tarumt.gpacalc

import com.tarumt.gpacalc.data.CourseEntry
import com.tarumt.gpacalc.data.GpaCalculator
import com.tarumt.gpacalc.data.Grade
import com.tarumt.gpacalc.data.Semester
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The GPA maths is checked against a real TAR UMT Examination Result screen, so
 * any change to the formula that would drift from the intranet fails here.
 *
 * The published figures - each semester's GPA, CGPA and credit hours - are the
 * fixed points these tests assert on. Where the screenshot did not show every
 * individual grade, the per-subject marks below were reconstructed to add up to
 * the published totals; they are fixtures, not a record of anyone's actual
 * results.
 */
class GpaCalculatorTest {

    private fun course(code: String, credits: Int, marks: Double) =
        CourseEntry(code = code, name = code, creditHours = credits, marks = marks)

    // ---- grade banding ----

    @Test
    fun `marks map to the published grade bands`() {
        assertEquals(Grade.A_PLUS, Grade.fromMarks(90.0))
        assertEquals(Grade.A_PLUS, Grade.fromMarks(100.0))
        assertEquals(Grade.A, Grade.fromMarks(89.0))
        assertEquals(Grade.A, Grade.fromMarks(80.0))
        assertEquals(Grade.A_MINUS, Grade.fromMarks(75.0))
        assertEquals(Grade.B_PLUS, Grade.fromMarks(70.0))
        assertEquals(Grade.B, Grade.fromMarks(65.0))
        assertEquals(Grade.B_MINUS, Grade.fromMarks(60.0))
        assertEquals(Grade.C_PLUS, Grade.fromMarks(55.0))
        assertEquals(Grade.C, Grade.fromMarks(50.0))
        assertEquals(Grade.F, Grade.fromMarks(49.0))
        assertEquals(Grade.F, Grade.fromMarks(0.0))
    }

    @Test
    fun `decimal marks fall into the band below the next threshold`() {
        assertEquals(Grade.A_MINUS, Grade.fromMarks(79.5))
        assertEquals(Grade.C, Grade.fromMarks(54.9))
    }

    @Test
    fun `A plus and A both carry four quality points`() {
        assertEquals(4.00, Grade.A_PLUS.points, 0.0001)
        assertEquals(4.00, Grade.A.points, 0.0001)
    }

    // ---- real transcript: session 202509 ----

    private val sem202509 = Semester(
        id = 2, code = "202509", courses = listOf(
            course("AMCS1034", 4, 85.0),   // A  -> 4.00 x 4 = 16.00
            course("AMCS1043", 3, 77.0),   // A- -> 3.67 x 3 = 11.01
            course("AMMS2613", 3, 82.0)    // A  -> 4.00 x 3 = 12.00
        )
    )

    @Test
    fun `semester 202509 reproduces the intranet GPA`() {
        assertEquals(39.01, GpaCalculator.qualityPoints(sem202509.courses), 0.0001)
        assertEquals(10, GpaCalculator.creditsAttempted(sem202509.courses))
        assertEquals(3.9010, GpaCalculator.gpa(sem202509.courses), 0.00001)
    }

    // ---- running CGPA across three sessions ----

    /** 20 credit hours worth 69.03 quality points, giving the recorded 3.4515 GPA. */
    private val sem202505 = Semester(
        id = 1, code = "202505", courses = listOf(
            course("AJEL1713", 3, 77.0),   // A- -> 11.01
            course("AMCS1013", 3, 62.0),   // B- ->  8.01
            course("AMCS1113", 3, 67.0),   // B  ->  9.00
            course("AMIT1303", 3, 78.0),   // A- -> 11.01
            course("AMMS1623", 3, 95.0),   // A+ -> 12.00
            course("MPU-2302", 2, 67.0),   // B  ->  6.00
            course("MPU-2123", 3, 85.0)    // A  -> 12.00
        )
    )

    /** 20 credit hours worth 60.99 quality points, giving the recorded 3.0495 GPA. */
    private val sem202601 = Semester(
        id = 3, code = "202601", courses = listOf(
            course("AJEL1723", 3, 72.0),   // B+ ->  9.99
            course("AMCS2093", 3, 52.0),   // C  ->  6.00
            course("AMCS2204", 4, 62.0),   // B- -> 10.68
            course("AMIS1013", 3, 77.0),   // A- -> 11.01
            course("AMIT2034", 4, 72.0),   // B+ -> 13.32
            course("AMMS2603", 3, 74.0)    // B+ ->  9.99
        )
    )

    @Test
    fun `running CGPA matches the intranet at every session`() {
        val results = GpaCalculator.resultsFor(listOf(sem202601, sem202509, sem202505))

        // Oldest first, regardless of the order they were supplied in.
        assertEquals(listOf("202505", "202509", "202601"), results.map { it.semester.code })

        assertEquals(3.4515, results[0].gpa, 0.00001)
        assertEquals(3.4515, results[0].cgpa, 0.00001)
        assertEquals(20, results[0].totalCreditsEarned)

        assertEquals(3.9010, results[1].gpa, 0.00001)
        assertEquals(3.6013, results[1].cgpa, 0.00001)   // 108.04 / 30
        assertEquals(30, results[1].totalCreditsEarned)

        assertEquals(3.0495, results[2].gpa, 0.00001)
        assertEquals(3.3806, results[2].cgpa, 0.00001)   // 169.03 / 50
        assertEquals(50, results[2].totalCreditsEarned)
    }

    // ---- failed subjects ----

    @Test
    fun `a fail counts in credit hours taken but earns none`() {
        val courses = listOf(
            course("PASS1", 3, 80.0),   // A -> 12.00
            course("FAIL1", 3, 40.0)    // F ->  0.00
        )
        assertEquals(6, GpaCalculator.creditsAttempted(courses))
        assertEquals(3, GpaCalculator.creditsEarned(courses))
        assertEquals(2.0, GpaCalculator.gpa(courses), 0.0001)   // 12.00 / 6
    }

    @Test
    fun `an empty semester does not divide by zero`() {
        assertEquals(0.0, GpaCalculator.gpa(emptyList()), 0.0001)
        assertEquals(0.0, GpaCalculator.cgpa(emptyList()), 0.0001)
    }

    @Test
    fun `results are reported to four decimal places`() {
        assertEquals("3.9010", GpaCalculator.format(3.901))
        assertEquals("3.6013", GpaCalculator.format(GpaCalculator.round(108.04 / 30)))
    }
}
