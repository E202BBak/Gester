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
import com.buulgyeonE202.frontend.ui.gesture.component.GestureActionItemCard
import com.buulgyeonE202.frontend.ui.gesture.model.GestureAction
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureHomeViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GestureDetailScreen(
    navController: NavController,
    mappingId: Int, // 🔥 [수정] String 이름 대신 Int ID를 받습니다.
    viewModel: GestureHomeViewModel = hiltViewModel()
) {
    // 1. ViewModel 데이터 구독
    val serverPresets by viewModel.serverPresets.collectAsState()

    // 2. 화면 진입 시 데이터 갱신
    LaunchedEffect(Unit) {
        viewModel.fetchUserPresets()
    }

    // 3. 현재 프리셋의 제목 찾기 (ID 기반 검색)
    // 데이터가 로딩되기 전이거나 없으면 "로딩 중..." 또는 기본값 표시
    val presetTitle = remember(serverPresets, mappingId) {
        serverPresets.find { it.id?.toIntOrNull() == mappingId }?.name ?: "프리셋 상세"
    }

    // 4. 로컬 상태 (UI 표시용 리스트)
    val localActions = remember { mutableStateListOf<GestureAction>() }

    // 5. 데이터 동기화 로직 (ID 기반 필터링)
    LaunchedEffect(serverPresets, mappingId) {
        val filtered = serverPresets
            .filter { it.id?.toIntOrNull() == mappingId } // 🔥 [수정] 이름 대신 ID로 필터링
            .map { preset ->
                GestureAction(
                    id = preset.id?.toLongOrNull() ?: 0L,
                    // title이 없으면 presetName이 아니라 빈 문자열이나 기본값 사용
                    title = preset.actionTitle ?: "기능 없음",
                    description = preset.actionDescription ?: "설명이 없습니다.",
                    assignedGestureId = preset.gestureId ?: "POINT"
                )
            }
        localActions.clear()
        localActions.addAll(filtered)
    }

    // 6. 템플릿 적용
    ScrollableScreenTemplate(
        title = presetTitle, // 🔥 [수정] 찾은 제목 표시
        onBackClick = { navController.popBackStack() },
        actions = {
            // [추가 버튼]
            IconButton(onClick = {
                // 🔥 [수정] 기능 선택 화면으로 이동 시 mappingId 전달
                navController.navigate("gesture_action_selection/$mappingId")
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            if (localActions.isEmpty()) {
                // 데이터가 없을 때 (아직 매핑된 기능이 없을 때)
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("아직 등록된 기능이 없습니다.", color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("+ 버튼을 눌러 기능을 추가해보세요!", color = Color.LightGray, fontSize = 12.sp)
                    }
                }
            } else {
                val groupedActions = remember(localActions) {
                    // 실제로는 데이터 모델에 category 필드가 있다면 그것을 사용
                    // 현재는 임시로 "Action List"로 그룹화 (필요 시 수정 가능)
                    localActions.groupBy { "등록된 기능" }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    groupedActions.forEach { (category, actions) ->
                        // 카테고리 헤더
                        item {
                            Text(
                                text = category,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                color = Color.Gray
                            )
                        }

                        items(actions, key = { it.id }) { item ->
                            GestureActionItemCard(
                                action = item,
                                onClick = {
                                    // 🔥 [추가 가능] 아이템 클릭 시 수정 화면으로 이동하고 싶다면?
                                    // navController.navigate("gesture_assignment/$mappingId/${item.actionId}/...")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}