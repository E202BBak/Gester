package com.buulgyeonE202.frontend.ui.gesture.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.gesture.model.GestureAction
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureHomeViewModel
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun GestureDetailScreen(
    navController: NavController,
    presetName: String,
    viewModel: GestureHomeViewModel = hiltViewModel()
) {
    // 1. 데이터 구독
    val serverPresets by viewModel.serverPresets.collectAsState()

    // 2. 화면 진입 시 데이터 갱신
    LaunchedEffect(Unit) {
        viewModel.fetchUserPresets()
    }

    // 3. 현재 프리셋 필터링
    val actions = remember(serverPresets, presetName) {
        serverPresets
            .filter { it.name == presetName }
            .map { preset ->
                GestureAction(
                    id = preset.id?.hashCode()?.toLong() ?: 0L,
                    title = preset.actionTitle,
                    description = if (preset.actionDescription.isNullOrEmpty()) "설명이 없습니다." else preset.actionDescription,
                    assignedGestureId = preset.gestureId
                )
            }
    }

    // 4. 템플릿 적용
    ScrollableScreenTemplate(
        title = presetName,
        onBackClick = { navController.popBackStack() },
        actions = {
            IconButton(onClick = {
                val encodedName = URLEncoder.encode(presetName, StandardCharsets.UTF_8.toString())
                navController.navigate("gesture_action_selection/$encodedName")
            }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    tint = Color.Black
                )
            }
        },
        bottomBar = {
            // 🔥 [수정] 이동 로직 연결
            MainBottomBar(
                currentRoute = "gesture_home", // 상세 화면도 gesture 탭의 일부로 취급
                onNavigate = { route ->
                    if (route != "gesture_home") {
                        navController.navigate(route) {
                            popUpTo("gesture_home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    } else {
                        // (선택) 제스처 탭을 또 누르면 목록으로 돌아가기
                        navController.popBackStack("gesture_home", inclusive = false)
                    }
                }
            )
        }
    ) { paddingValues ->

        // 5. 컨텐츠 영역
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                // 🔥 [수정] 템플릿과 동일한 색상(0xFFF5F5F5)으로 변경
                .background(Color(0xFFF5F5F5))
        ) {
            if (actions.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("등록된 기능이 없습니다.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // (선택사항) 리스트 상단 헤더
                    item {
                        Text(
                            text = "Actions",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                        )
                    }

                    items(actions) { item ->
                        ActionItemCard(
                            action = item,
                            onClick = { /* 아이템 클릭 시 동작 */ }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionItemCard(
    action: GestureAction,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // [A] 기능 제목
            Text(
                text = action.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            // [B] 기능 설명
            Text(
                text = action.description,
                fontSize = 14.sp,
                color = Color(0xFF8E8E93), // 설명 텍스트 색상은 유지 (가독성)
                lineHeight = 20.sp
            )
        }
    }
}