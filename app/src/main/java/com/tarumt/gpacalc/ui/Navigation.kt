package com.tarumt.gpacalc.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tarumt.gpacalc.data.DbHelper
import com.tarumt.gpacalc.data.GpaRepository
import com.tarumt.gpacalc.ui.screens.AddEditCourseScreen
import com.tarumt.gpacalc.ui.screens.GradeScaleScreen
import com.tarumt.gpacalc.ui.screens.HomeScreen
import com.tarumt.gpacalc.ui.screens.SemesterScreen

object Routes {
    const val HOME = "home"
    const val SEMESTER = "semester/{semesterId}"
    const val ADD_COURSE = "add_course/{semesterId}?courseId={courseId}"
    const val GRADE_SCALE = "grade_scale"

    fun semester(semesterId: Long) = "semester/$semesterId"
    fun addCourse(semesterId: Long, courseId: Long = -1L) =
        "add_course/$semesterId?courseId=$courseId"
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val repo = remember { GpaRepository(DbHelper(context)) }
    val navController: NavHostController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) { HomeScreen(navController, repo) }
        composable(Routes.SEMESTER) { backStackEntry ->
            val semesterId = backStackEntry.arguments?.getString("semesterId")?.toLongOrNull() ?: -1L
            SemesterScreen(navController, repo, semesterId)
        }
        composable(Routes.ADD_COURSE) { backStackEntry ->
            val semesterId = backStackEntry.arguments?.getString("semesterId")?.toLongOrNull() ?: -1L
            val courseId = backStackEntry.arguments?.getString("courseId")?.toLongOrNull() ?: -1L
            AddEditCourseScreen(navController, repo, semesterId, courseId)
        }
        composable(Routes.GRADE_SCALE) { GradeScaleScreen(navController) }
    }
}
