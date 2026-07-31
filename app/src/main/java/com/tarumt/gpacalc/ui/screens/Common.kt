package com.tarumt.gpacalc.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarumt.gpacalc.data.Grade

/** TAR UMT session codes are YYYYMM, e.g. 202509 = the September 2025 session. */
object SessionCode {

    private val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    /** "202509" -> "September 2025". Returns "" when the code is not a session code. */
    fun describe(code: String): String {
        if (code.length != 6 || !code.all { it.isDigit() }) return ""
        val year = code.substring(0, 4)
        val month = code.substring(4, 6).toInt()
        if (month !in 1..12) return ""
        return "${months[month - 1]} $year"
    }

    fun isValid(code: String): Boolean =
        code.length == 6 && code.all { it.isDigit() } && code.substring(4, 6).toInt() in 1..12
}

/** Grades are colour-coded so a weak subject stands out in a long list. */
fun gradeColor(grade: Grade): Color = when (grade) {
    Grade.A_PLUS, Grade.A -> Color(0xFF2E7D32)   // strong - green
    Grade.A_MINUS, Grade.B_PLUS -> Color(0xFF558B2F)
    Grade.B, Grade.B_MINUS -> Color(0xFF1A4FA0)  // solid - blue
    Grade.C_PLUS, Grade.C -> Color(0xFFE65100)   // borderline - orange
    Grade.F -> Color(0xFFC62828)                 // fail - red
}

/**
 * One of the four big numbers on a result card: a value over its caption,
 * laid out the way the student intranet shows GPA / CGPA / credit hours.
 */
@Composable
fun StatCell(
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(
        modifier = modifier.padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 26.sp,
            fontWeight = FontWeight.Normal,
            color = valueColor
        )
        Text(
            text = caption,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** A 2x2 block of [StatCell]s with the dividers the real screen draws. */
@Composable
fun StatGrid(
    topLeft: Pair<String, String>,
    topRight: Pair<String, String>,
    bottomLeft: Pair<String, String>,
    bottomRight: Pair<String, String>,
    highlightColor: Color = MaterialTheme.colorScheme.primary
) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StatCell(topLeft.first, topLeft.second, Modifier.weight(1f), highlightColor)
            VerticalRule()
            StatCell(topRight.first, topRight.second, Modifier.weight(1f), highlightColor)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StatCell(bottomLeft.first, bottomLeft.second, Modifier.weight(1f))
            VerticalRule()
            StatCell(bottomRight.first, bottomRight.second, Modifier.weight(1f))
        }
    }
}

@Composable
private fun VerticalRule() {
    Box(
        Modifier
            .width(1.dp)
            .height(40.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

/** Small rounded pill showing a grade letter in its colour. */
@Composable
fun GradeChip(grade: Grade) {
    Box(
        Modifier
            .background(gradeColor(grade).copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = grade.label,
            color = gradeColor(grade),
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

/** Section heading used above lists. */
@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
fun ThinDivider() = HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

/** Credit hours read as "3.0" on the intranet, not "3". */
fun creditText(hours: Int): String = String.format("%.1f", hours.toDouble())

/** Empty-state message centred in the remaining space. */
@Composable
fun EmptyState(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
