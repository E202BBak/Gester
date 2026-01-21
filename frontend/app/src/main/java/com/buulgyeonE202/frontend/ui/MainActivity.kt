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
import com.buulgyeonE202.frontend.ui.gesture.view.GestureDetailScreen
import com.buulgyeonE202.frontend.ui.gesture.view.GestureHomeScreen
import com.buulgyeonE202.frontend.ui.gesture.view.GestureActionSelectionScreen
import com.buulgyeonE202.frontend.ui.gesture.view.GestureAssignmentScreen
import com.buulgyeonE202.frontend.ui.gesture.view.GestureNameInputScreen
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
            // 참고: GestureHomeScreen 내부의 + 버튼에서 navController.navigate("gesture_name_input")을 호출해야 합니다.
            GestureHomeScreen(navController = navController)
        }

        // 2. 프리셋 이름 입력 화면
        composable("gesture_name_input") {
            GestureNameInputScreen(
                onBackClick = { navController.popBackStack() },
                onNextClick = { newPresetName ->
                    // 🔥 [핵심 변경] 이름을 정했으면, 바로 '기능 선택 화면'으로 넘어갑니다.
                    // (상세 화면을 거치지 않음)
                    navController.navigate("action_selection/$newPresetName")
                }
            )
        }

        // 3. 기능 선택 화면
        composable(
            route = "action_selection/{presetTitle}",
            arguments = listOf(navArgument("presetTitle") { type = NavType.StringType })
        ) { backStackEntry ->
            val currentPresetTitle = backStackEntry.arguments?.getString("presetTitle") ?: ""

            GestureActionSelectionScreen(
                onBackClick = { navController.popBackStack() },
                onActionSelected = { action ->
                    // 기능을 선택했으면, 해당 기능에 '제스처를 할당'하러 이동합니다.
                    navController.navigate("gesture_assignment/$currentPresetTitle/${action.description}")
                }
            )
        }

        // 4. 제스처 할당 화면 (카메라)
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
                onSaveClick = { savedTitle, _ ->
                    // 저장이 완료되면 비로소 '상세 화면(Detail)'으로 이동합니다.
                    // 이때 popUpTo("home")을 사용하여 '이름입력 -> 기능선택 -> 할당' 과정을 스택에서 지웁니다.
                    // (상세 화면에서 뒤로가기 누르면 바로 홈으로 가도록)
                    navController.navigate("detail/$savedTitle") {
                        popUpTo("home") { inclusive = false }
                    }
                }
            )
        }

        // 5. 상세 화면 (결과 확인)
        composable(
            route = "detail/{title}",
            arguments = listOf(navArgument("title") { type = NavType.StringType })
        ) { backStackEntry ->
            val title = backStackEntry.arguments?.getString("title") ?: "설정"

            GestureDetailScreen(
                actionTitle = title,
                onBackClick = { navController.popBackStack() },
                // 상세 화면에서 추가(+) 버튼을 누르면, 다시 기능 선택부터 시작합니다.
                onAddClick = { navController.navigate("action_selection/$title") },
                onItemClick = { /* 기능 클릭 시 동작 (수정 등) */ }
            )
        }
    }
}