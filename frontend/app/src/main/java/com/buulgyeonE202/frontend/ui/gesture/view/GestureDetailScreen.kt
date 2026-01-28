package com.buulgyeonE202.frontend.ui.gesture.view

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.ui.text.style.TextOverflow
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GestureDetailScreen(
    navController: NavController,
    presetName: String,
    viewModel: GestureHomeViewModel = hiltViewModel()
) {
    // 1. [핵심] ViewModel에서 serverPresets를 상태로 관찰합니다.
    val serverPresets by viewModel.serverPresets.collectAsState()

    // 2. 화면 진입 시 데이터 갱신
    LaunchedEffect(Unit) {
        viewModel.fetchUserPresets()
    }

    // 3. 로컬 상태 (UI 표시용 리스트)
    val localActions = remember { mutableStateListOf<GestureAction>() }

    // 4. 데이터 동기화 로직 (서버 데이터나 프리셋 이름이 바뀔 때 실행)
    LaunchedEffect(serverPresets, presetName) {
        val filtered = serverPresets
            .filter { it.name == presetName }
            .map { preset ->
                GestureAction(
                    // ✅ [해결] String?을 Long으로 변환하여 image_f44c2d.png 에러 해결
                    id = preset.id?.toLongOrNull() ?: 0L,

                    // ✅ [해결] 서버 데이터 필드에 맞춰 title과 description 매핑 (빈 카드 해결)
                    title = preset.actionTitle ?: preset.name,
                    description = preset.actionDescription ?: "설명이 없습니다.",

                    assignedGestureId = preset.gestureId ?: "POINT"
                )
            }
        localActions.clear()
        localActions.addAll(filtered)
    }

    // 5. 템플릿 적용
    ScrollableScreenTemplate(
        title = presetName,
        onBackClick = { navController.popBackStack() },
        actions = {
            IconButton(onClick = {
                val encodedName = URLEncoder.encode(presetName, StandardCharsets.UTF_8.toString())
                navController.navigate("gesture_action_selection/$encodedName")
            }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color.Black)
            }
        },
        bottomBar = {
            MainBottomBar(
                currentRoute = "gesture_home",
                onNavigate = { route ->
                    if (route != "gesture_home") {
                        navController.navigate(route) {
                            popUpTo("gesture_home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    } else {
                        navController.popBackStack("gesture_home", inclusive = false)
                    }
                }
            )
        }
    ) { paddingValues ->
        // 컨텐츠 영역 레이아웃 유지... (생략)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            if (localActions.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("등록된 기능이 없습니다.", color = Color.Gray)
                }
            } else {
                val groupedActions = remember(localActions) {
                    // 실제로는 데이터 모델에 category 필드를 추가하는 것이 가장 좋습니다.
                    localActions.groupBy { "PPT" } // 임시로 PPT 그룹화
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    groupedActions.forEach { (category, actions) ->
                        // ✅ [추가] 카테고리 헤더 (PPT, OBS 등)
                        item {
                            Text(
                                text = category,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        items(actions, key = { it.id }) { item ->
                            ActionItemCard(action = item, onClick = { /* ... */ })
                        }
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
            .heightIn(min = 96.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 25.dp, end = 15.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // [A] 기능 제목 (Text에 null이 들어가지 않도록 위에서 처리했습니다)
            Text(
                text = action.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                lineHeight = 22.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(7.dp))

            // [B] 기능 설명
            Text(
                text = action.description,
                fontSize = 12.sp,
                color = Color(0xFF8E8E93),
                lineHeight = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(26.dp))
        }
    }
}