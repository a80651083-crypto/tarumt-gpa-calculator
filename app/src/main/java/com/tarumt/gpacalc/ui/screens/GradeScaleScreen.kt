package com.tarumt.gpacalc.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.tarumt.gpacalc.data.Grade
import com.tarumt.gpacalc.data.Programme

/** Reference screen: the grade distribution criteria and how the GPA is worked out. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradeScaleScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Grade distribution", fontWeight = FontWeight.Bold) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            HeaderCell("Marks", Modifier.weight(1.2f), TextAlign.Start)
                            HeaderCell("Grade", Modifier.weight(1f), TextAlign.Center)
                            HeaderCell("Quality Points", Modifier.weight(1.2f), TextAlign.End)
                        }
                        ThinDivider()
                        Grade.entries.forEach { grade ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = grade.range,
                                    modifier = Modifier.weight(1.2f),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = grade.label,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Bold,
                                    color = gradeColor(grade),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = String.format("%.2f", grade.points),
                                    modifier = Modifier.weight(1.2f),
                                    textAlign = TextAlign.End,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            ThinDivider()
                        }
                    }
                }
            }

            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("How it is calculated", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "GPA = total quality points / total credit hours taken in " +
                                "that semester.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "CGPA = the same totals accumulated across every semester.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "Quality points for a subject = grade points x credit hours. " +
                                "A failed subject still counts in the credit hours taken, " +
                                "but earns no credit hours.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "Both figures are shown to four decimal places.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Programme", style = MaterialTheme.typography.titleMedium)
                        Text(Programme.NAME, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${Programme.TOTAL_CREDIT_HOURS} credit hours - " +
                                "${Programme.allCourses.size} subjects available in the picker.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderCell(text: String, modifier: Modifier, align: TextAlign) {
    Text(
        text = text,
        modifier = modifier,
        textAlign = align,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.labelLarge
    )
}
