package com.tarumt.gpacalc.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.tarumt.gpacalc.data.CourseEntry
import com.tarumt.gpacalc.data.GpaCalculator
import com.tarumt.gpacalc.data.GpaRepository
import com.tarumt.gpacalc.ui.Routes

/**
 * The subjects inside one semester, with that semester's GPA recalculated live
 * as subjects are added, edited or removed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SemesterScreen(
    navController: NavHostController,
    repo: GpaRepository,
    semesterId: Long
) {
    val semester = repo.semester(semesterId)
    var pendingDelete by remember { mutableStateOf<CourseEntry?>(null) }

    if (semester == null) {
        // Semester was deleted while this screen was open.
        Scaffold { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                EmptyState("Semester not found", "It may have been deleted.")
                TextButton(onClick = { navController.popBackStack() }) { Text("Go back") }
            }
        }
        return
    }

    val courses = semester.courses
    val gpa = GpaCalculator.gpa(courses)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(semester.code, fontWeight = FontWeight.Bold)
                        val described = SessionCode.describe(semester.code)
                        if (described.isNotEmpty()) {
                            Text(described, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Routes.addCourse(semesterId)) },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Subject") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 12.dp, end = 12.dp, top = 12.dp, bottom = 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    StatGrid(
                        topLeft = GpaCalculator.format(gpa) to "GPA this semester",
                        topRight = "${courses.size}" to "Subjects",
                        bottomLeft = creditText(GpaCalculator.creditsEarned(courses))
                            to "Credit Hours Earned",
                        bottomRight = creditText(GpaCalculator.creditsAttempted(courses))
                            to "Credit Hours Taken"
                    )
                }
            }

            if (courses.isEmpty()) {
                item {
                    EmptyState(
                        title = "No subjects yet",
                        subtitle = "Tap Subject to add one. Pick it from your programme " +
                            "structure and enter the marks you expect to score."
                    )
                }
            } else {
                item { SectionLabel("SUBJECTS") }
            }

            items(courses, key = { it.id }) { course ->
                CourseRow(
                    course = course,
                    onEdit = {
                        navController.navigate(Routes.addCourse(semesterId, course.id))
                    },
                    onDelete = { pendingDelete = course }
                )
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Remove ${target.code}?") },
            text = { Text("${target.name} will be removed from this semester.") },
            confirmButton = {
                TextButton(onClick = {
                    repo.deleteCourse(target.id)
                    pendingDelete = null
                }) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CourseRow(
    course: CourseEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onEdit)
                .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = course.code,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(course.name, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = "${creditText(course.creditHours)} credit hours  -  " +
                        "${course.marks.toInt()} marks  -  " +
                        "${String.format("%.2f", course.grade.points)} points",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GradeChip(course.grade)
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Remove subject",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
