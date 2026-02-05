package com.buulgyeonE202.frontend.ui.gesture.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.component.PrimaryButton
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.gesture.component.GestureSelectRow
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureViewModel
import com.buulgyeonE202.frontend.ui.theme.*
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun GestureAssignmentScreen(
    navController: NavController,
    mappingId: Int,
    actionId: Int,
    actionTitle: String,
    actionDescription: String,
    currentGestureId: Int,
    itemId: Int = -1,
    viewModel: GestureViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onSaveComplete: () -> Unit
) {
    // URL 디코딩 (한글 깨짐 방지)
    val decodedTitle = remember(actionTitle) {
        URLDecoder.decode(actionTitle, StandardCharsets.UTF_8.toString())
    }

    // ViewModel 상태 구독
    val gestureOptions by viewModel.gestureList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // 현재 할당된 제스처가 맨 앞으로 오도록 정렬
    val sortedGestureOptions = remember(gestureOptions, currentGestureId) {
        gestureOptions.sortedByDescending { it.gestureId == currentGestureId }
    }

    val isOffline = viewModel.isOfflineMode
    var selectedGestureId by remember { mutableIntStateOf(currentGestureId) }

    // API 호출
    LaunchedEffect(Unit, mappingId, actionId) {
        viewModel.fetchGesturesForAction(mappingId, actionId)
    }

    // 초기 선택값 설정
    LaunchedEffect(gestureOptions) {
        if (gestureOptions.isNotEmpty() && selectedGestureId == -1) {
            selectedGestureId = gestureOptions[0].gestureId
        }
    }

    ScrollableScreenTemplate(
        title = decodedTitle,
        onBackClick = onBackClick,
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // ✅ LazyColumn으로 변경하여 성능 및 패딩 관리 통일
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                // ✅ 다른 화면과 동일한 상단 여백(20dp) 설정
                contentPadding = PaddingValues(top = 20.dp, bottom = 24.dp)
            ) {
                item {
                    Text(
                        text = "제스처 설정",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp, bottom = 12.dp, start = 24.dp, end = 20.dp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp), // 카드 좌우 여백 20dp
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Primary500,
                                modifier = Modifier.padding(vertical = 40.dp)
                            )
                        } else if (gestureOptions.isEmpty()) {
                            Text(
                                "사용 가능한 제스처가 없습니다.",
                                color = Color.Gray,
                                modifier = Modifier.padding(vertical = 40.dp)
                            )
                        } else {
                            // ✅ 리스트를 감싸는 둥근 박스
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    sortedGestureOptions.forEachIndexed { index, option ->
                                        GestureSelectRow(
                                            title = option.name,
                                            description = option.description,
                                            isSelected = (selectedGestureId == option.gestureId),
                                            imageUrl = viewModel.getIconByGestureId(option.gestureId),
                                            // 마지막 아이템이 아닐 때만 구분선 표시 (필요 시 GestureSelectRow 수정)
                                            onClick = {
                                                if (!isOffline) {
                                                    selectedGestureId = option.gestureId
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // [B] 하단 저장 버튼 영역
            if (!isOffline) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shadowElevation = 12.dp // 상단 경계 구분을 위한 그림자
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        PrimaryButton(
                            text = "저장",
                            enabled = selectedGestureId != -1 && !isLoading,
                            onClick = {
                                if (selectedGestureId != -1) {
                                    if (itemId != -1) {
                                        viewModel.modifyMapping(itemId, mappingId, actionId, selectedGestureId) {
                                            onSaveComplete()
                                        }
                                    } else {
                                        viewModel.registerMapping(mappingId, actionId, selectedGestureId) {
                                            onSaveComplete()
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}