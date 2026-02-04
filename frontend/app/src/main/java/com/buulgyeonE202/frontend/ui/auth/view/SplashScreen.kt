package com.buulgyeonE202.frontend.ui.auth.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImagePainter.State.Empty.painter
import com.buulgyeonE202.frontend.R // R 클래스 import 확인
import com.buulgyeonE202.frontend.ui.auth.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    // 화면 진입 시 실행되는 로직
    LaunchedEffect(Unit) {
        // 1. 로고를 보여줄 시간 (2초)
        delay(2000)

        // 2. 자동 로그인 체크
        viewModel.checkAutoLogin(
            onAuthorized = {
                // 성공 -> 홈 화면으로 이동 (스플래시 화면은 백스택에서 제거)
                navController.navigate("gesture_home") {
                    popUpTo("splash_screen") { inclusive = true }
                }
            },
            onUnauthorized = {
                // 실패 -> 로그인 화면으로 이동 (스플래시 화면은 백스택에서 제거)
                navController.navigate("login_screen") {
                    popUpTo("splash_screen") { inclusive = true }
                }
            }
        )
    }

    // UI: 화면 중앙에 로고 배치
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.app_logo_final), // 임시 아이콘
            contentDescription = "App Logo",
            modifier = Modifier.size(150.dp)
        )
    }
}