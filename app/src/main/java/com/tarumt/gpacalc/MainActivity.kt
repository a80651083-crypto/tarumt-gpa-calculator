package com.tarumt.gpacalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tarumt.gpacalc.ui.AppNavigation
import com.tarumt.gpacalc.ui.theme.GpaCalculatorTheme

/**
 * TAR UMT GPA / CGPA Calculator.
 *
 * Enter the subjects you are taking, the credit hours, and the marks you expect
 * to score. The app converts marks to grades using TAR UMT's grade distribution
 * criteria and works out the semester GPA and cumulative CGPA.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GpaCalculatorTheme {
                AppNavigation()
            }
        }
    }
}
