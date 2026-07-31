package com.tarumt.gpacalc.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.tarumt.gpacalc.data.GpaCalculator
import com.tarumt.gpacalc.data.GpaRepository
import com.tarumt.gpacalc.data.SemesterResult
import com.tarumt.gpacalc.ui.Routes

/**
 * Examination Result overview: overall CGPA on top, then one card per semester
 * showing its GPA, the CGPA as it stood then, and the credit hours - laid out
 * like the TAR UMT student intranet screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController, repo: GpaRepository) {
    var showAddDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<SemesterResult?>(null) }

    // Newest session first, matching the intranet's ordering.
    val results = repo.results.reversed()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Examination Result", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { navController.navigate(Routes.GRADE_SCALE) }) {
                        Icon(Icons.Outlined.Info, contentDescription = "Grade scale")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Semester") }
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
            item { OverallCard(repo) }

            if (results.isEmpty()) {
                item {
                    EmptyState(
                        title = "No semesters yet",
                        subtitle = "Tap Semester to add one, then add the subjects " +
                            "you are taking and the marks you expect to score."
                    )
                }
            }

            items(results, key = { it.semester.id }) { result ->
                SemesterCard(
                    result = result,
                    onOpen = { navController.navigate(Routes.semester(result.semester.id)) },
                    onDelete = { pendingDelete = result }
                )
            }
        }
    }

    if (showAddDialog) {
        AddSemesterDialog(
            repo = repo,
            onDismiss = { showAddDialog = false },
            onCreated = { id ->
                showAddDialog = false
                navController.navigate(Routes.semester(id))
            }
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete ${target.semester.code}?") },
            text = {
                Text(
                    "This removes the semester and all ${target.semester.courses.size} " +
                        "subject(s) in it. This cannot be undone."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    repo.deleteSemester(target.semester.id)
                    pendingDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}

/** The headline figure - CGPA across every semester entered. */
@Composable
private fun OverallCard(repo: GpaRepository) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("OVERALL CGPA", fontSize = 12.sp, letterSpacing = 1.5.sp)
            Text(
                text = GpaCalculator.format(repo.overallCgpa),
                fontSize = 48.sp,
                fontWeight = FontWeight.Light
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${creditText(repo.totalCreditsEarned)} credit hours earned" +
                    if (repo.totalCreditsAttempted != repo.totalCreditsEarned) {
                        " of ${creditText(repo.totalCreditsAttempted)} taken"
                    } else "",
                fontSize = 12.sp
            )
        }
    }
}

/** One semester, collapsed to its four numbers and expandable to the subject list. */
@Composable
private fun SemesterCard(
    result: SemesterResult,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val semester = result.semester

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = semester.code,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
                val described = SessionCode.describe(semester.code)
                if (described.isNotEmpty()) {
                    Text(
                        text = described,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Delete semester",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 12.dp)
            )
        }

        StatGrid(
            topLeft = GpaCalculator.format(result.gpa) to "GPA",
            topRight = GpaCalculator.format(result.cgpa) to "CGPA",
            bottomLeft = creditText(result.creditsEarned) to "Credit Hours Earned",
            bottomRight = creditText(result.totalCreditsEarned) to "Total Credit Hours Earned"
        )

        AnimatedVisibility(visible = expanded) {
            Column {
                ThinDivider()
                if (semester.courses.isEmpty()) {
                    Text(
                        text = "No subjects added yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    semester.courses.forEach { course ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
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
                                        "${course.marks.toInt()} marks",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            GradeChip(course.grade)
                        }
                        ThinDivider()
                    }
                }
                TextButton(
                    onClick = onOpen,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(8.dp)
                ) { Text("Edit subjects") }
            }
        }
    }
}

/** Asks for the session code, e.g. 202509. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSemesterDialog(
    repo: GpaRepository,
    onDismiss: () -> Unit,
    onCreated: (Long) -> Unit
) {
    var code by remember { mutableStateOf("") }
    val duplicate = repo.hasSemester(code.trim())
    val valid = SessionCode.isValid(code.trim()) && !duplicate

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New semester") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Enter the TAR UMT session code - four digit year followed by the " +
                        "starting month, e.g. 202509 for the September 2025 session.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { input -> code = input.filter { it.isDigit() }.take(6) },
                    label = { Text("Session code") },
                    singleLine = true,
                    isError = code.isNotEmpty() && !valid,
                    supportingText = {
                        val described = SessionCode.describe(code.trim())
                        when {
                            duplicate -> Text("That semester already exists.")
                            described.isNotEmpty() -> Text(described)
                            code.isNotEmpty() -> Text("Six digits, month 01-12.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = { onCreated(repo.addSemester(code.trim())) }
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
