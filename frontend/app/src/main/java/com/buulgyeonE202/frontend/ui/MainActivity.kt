package com.buulgyeonE202.frontend.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.buulgyeonE202.frontend.ui.gesture.GestureDetailScreen
import com.buulgyeonE202.frontend.ui.gesture.GestureHomeScreen
import com.buulgyeonE202.frontend.ui.gesture.GestureActionSelectionScreen // 🔥 추가
import com.buulgyeonE202.frontend.ui.gesture.GestureAssignmentScreen
import com.buulgyeonE202.frontend.ui.gesture.model.GestureAction
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppNavigation()
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {

        // 1. 홈 화면
        composable("home") {
            GestureHomeScreen(navController = navController)
        }

        // 2. 상세 화면
        composable(
            route = "detail/{title}",
            arguments = listOf(navArgument("title") { type = NavType.StringType })
        ) { backStackEntry ->
            val title = backStackEntry.arguments?.getString("title") ?: "설정"

            GestureDetailScreen(
                presetTitle = title,
                onBackClick = { navController.popBackStack() },
                onAddClick = { navController.navigate("action_selection/$title") },
                onItemClick = { /* 클릭 시 동작 */ }
            )
        }

        // 3. 제스처 기능 선택 화면
        composable(
            route = "action_selection/{presetTitle}",
            arguments = listOf(navArgument("presetTitle") { type = NavType.StringType })
        ) { backStackEntry ->
            val currentPresetTitle = backStackEntry.arguments?.getString("presetTitle") ?: ""

            GestureActionSelectionScreen(
                onBackClick = { navController.popBackStack() },
                onActionSelected = { action ->
                    // ✅ 이 부분에서 엉뚱한 곳에 저장되지 않도록 currentPresetTitle을 정확히 넘깁니다.
                    navController.navigate("gesture_assignment/$currentPresetTitle/${action.description}")
                }
            )
        }

        // 4. 제스처 선택 화면 추가
        composable(
            route = "gesture_assignment/{actionTitle}/{description}",
            arguments = listOf(
                navArgument("actionTitle") { type = NavType.StringType },
                navArgument("description") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val title = backStackEntry.arguments?.getString("actionTitle") ?: ""
            val desc = backStackEntry.arguments?.getString("description") ?: ""

            GestureAssignmentScreen(
                actionTitle = title,
                actionDescription = desc,
                onBackClick = { navController.popBackStack() },
                // 🔥 저장 버튼 클릭 시 수행될 동작 (저장 로직은 Screen 내부 ViewModel이 처리함)
                onSaveClick = { _, _ ->
                    // 저장이 완료되면 상세 페이지(detail)로 돌아갑니다.
                    // popBackStack의 inclusive가 false이므로 detail 화면이 다시 활성화됩니다.
                    navController.popBackStack("detail/{title}", inclusive = false)
                }
            )
        }
    }
}