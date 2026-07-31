package com.tarumt.gpacalc.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.tarumt.gpacalc.data.CourseEntry
import com.tarumt.gpacalc.data.GpaRepository
import com.tarumt.gpacalc.data.Grade
import com.tarumt.gpacalc.data.Programme

/**
 * Add or edit one subject: pick it from the programme structure (which fills in
 * the name and credit hours), then type the marks you expect. The grade and
 * quality points update live underneath so you can see the effect immediately.
 *
 * Pass courseId = -1 to add, or an existing id to edit.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCourseScreen(
    navController: NavHostController,
    repo: GpaRepository,
    semesterId: Long,
    courseId: Long
) {
    val existing = remember(courseId) { if (courseId > 0) repo.course(courseId) else null }

    var code by remember { mutableStateOf(existing?.code ?: "") }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var creditHours by remember { mutableStateOf(existing?.creditHours ?: 3) }
    var marksText by remember {
        mutableStateOf(existing?.marks?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "")
    }

    var subjectMenuOpen by remember { mutableStateOf(false) }
    var creditMenuOpen by remember { mutableStateOf(false) }

    val marks = marksText.toDoubleOrNull()
    val marksValid = marks != null && marks in 0.0..100.0
    val canSave = code.isNotBlank() && name.isNotBlank() && marksValid

    val suggestions = remember(code) { Programme.search(code) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (existing == null) "Add subject" else "Edit subject",
                        fontWeight = FontWeight.Bold
                    )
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ---- subject code, with programme structure autocomplete ----
            ExposedDropdownMenuBox(
                expanded = subjectMenuOpen && suggestions.isNotEmpty(),
                onExpandedChange = { subjectMenuOpen = it }
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = {
                        code = it.uppercase()
                        subjectMenuOpen = true
                        // Typing an exact programme code fills the rest in for you.
                        Programme.find(code)?.let { info ->
                            name = info.name
                            creditHours = info.creditHours
                        }
                    },
                    label = { Text("Subject code") },
                    placeholder = { Text("e.g. AMIT3353") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryEditable),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = subjectMenuOpen
                        )
                    },
                    supportingText = { Text("Pick from ${Programme.NAME} or type your own") }
                )
                ExposedDropdownMenu(
                    expanded = subjectMenuOpen && suggestions.isNotEmpty(),
                    onDismissRequest = { subjectMenuOpen = false },
                    modifier = Modifier.heightIn(max = 320.dp)
                ) {
                    suggestions.forEach { info ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(info.code, fontWeight = FontWeight.Bold)
                                    Text(
                                        info.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            trailingIcon = {
                                Text(
                                    "${info.creditHours} cr",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            onClick = {
                                code = info.code
                                name = info.name
                                creditHours = info.creditHours
                                subjectMenuOpen = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Subject name") },
                placeholder = { Text("e.g. MOBILE APPLICATION DEVELOPMENT") },
                modifier = Modifier.fillMaxWidth()
            )

            // ---- credit hours ----
            ExposedDropdownMenuBox(
                expanded = creditMenuOpen,
                onExpandedChange = { creditMenuOpen = it }
            ) {
                OutlinedTextField(
                    value = creditText(creditHours),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Credit hours") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = creditMenuOpen)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = creditMenuOpen,
                    onDismissRequest = { creditMenuOpen = false }
                ) {
                    Programme.creditHourOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(creditText(option)) },
                            onClick = {
                                creditHours = option
                                creditMenuOpen = false
                            }
                        )
                    }
                }
            }

            // ---- expected marks ----
            OutlinedTextField(
                value = marksText,
                onValueChange = { input ->
                    marksText = input.filter { it.isDigit() || it == '.' }.take(5)
                },
                label = { Text("Expected marks") },
                placeholder = { Text("0 - 100") },
                singleLine = true,
                isError = marksText.isNotEmpty() && !marksValid,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                supportingText = {
                    if (marksText.isNotEmpty() && !marksValid) {
                        Text("Enter a number between 0 and 100")
                    } else {
                        Text("What do you think you will score in this subject?")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // ---- live grade preview ----
            GradePreview(marks = if (marksValid) marks else null, creditHours = creditHours)

            Button(
                enabled = canSave,
                onClick = {
                    val entry = CourseEntry(
                        id = existing?.id ?: 0,
                        semesterId = semesterId,
                        code = code.trim(),
                        name = name.trim(),
                        creditHours = creditHours,
                        marks = marks!!
                    )
                    if (existing == null) repo.addCourse(entry) else repo.updateCourse(entry)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (existing == null) "Add subject" else "Save changes")
            }
        }
    }
}

/** Shows the grade the entered marks map to, and what it contributes to the GPA. */
@Composable
private fun GradePreview(marks: Double?, creditHours: Int) {
    val grade = marks?.let { Grade.fromMarks(it) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("GRADE", style = MaterialTheme.typography.labelSmall)
                if (grade == null) {
                    Text(
                        "Enter marks to see the grade",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "${String.format("%.2f", grade.points)} quality points  x  " +
                            "${creditText(creditHours)} credit hours  =  " +
                            String.format("%.2f", grade.points * creditHours),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Marks band ${grade.range}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (grade != null) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = grade.label,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = gradeColor(grade)
                    )
                }
            }
        }
    }
}
