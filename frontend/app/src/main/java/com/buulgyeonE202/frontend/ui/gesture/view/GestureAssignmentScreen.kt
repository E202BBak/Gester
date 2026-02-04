package com.buulgyeonE202.frontend.ui.gesture.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    itemId: Int = -1, // 수정을 위해 itemId가 필요. (기본값 -1)
    viewModel: GestureViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onSaveComplete: () -> Unit
) {
    val context = LocalContext.current

    // URL 디코딩 (한글 깨짐 방지)
    val decodedTitle = remember(actionTitle) {
        URLDecoder.decode(actionTitle, StandardCharsets.UTF_8.toString())
    }
    val decodedDescription = remember(actionDescription) {
        URLDecoder.decode(actionDescription, StandardCharsets.UTF_8.toString())
    }

    // ViewModel 상태 구독
    val gestureOptions by viewModel.gestureList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // 현재 할당된 제스처(currentGestureId)가 있으면 맨 앞으로 오도록 정렬
    // sortedByDescending { 조건 } : 조건이 true인 게 맨 앞으로 옴
    val sortedGestureOptions = remember(gestureOptions, currentGestureId) {
        gestureOptions.sortedByDescending { it.gestureId == currentGestureId }
    }

    // 오프라인 모드 확인
    val isOffline = viewModel.isOfflineMode

    // 선택된 제스처 ID 관리
    var selectedGestureId by remember { mutableIntStateOf(currentGestureId) }

    // 화면 진입 시 '기능 할당용 제스처 목록(fix)' API 호출
    LaunchedEffect(Unit, mappingId, actionId) {
        viewModel.fetchGesturesForAction(mappingId, actionId)
    }

    // 목록이 로드되었을 때, 초기 선택값이 없다면 첫 번째 항목 선택 (UX 옵션)
    LaunchedEffect(gestureOptions) {
        if (gestureOptions.isNotEmpty() && selectedGestureId == -1) {
            selectedGestureId = gestureOptions[0].gestureId // gestureId 주의
        }
    }

    val scrollState = rememberScrollState()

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
            // [A] 스크롤 영역
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp)
            ) {
                Surface(
                    modifier = Modifier.padding(top = 20.dp, bottom = 20.dp),
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "설명",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )
                        Text(
                            text = decodedDescription,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            lineHeight = 20.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(
                            modifier = Modifier.height(24.dp)
                        )
                        HorizontalDivider(
                            color = Color(0xFFEEEEEE)
                        )
                        Spacer(
                            modifier = Modifier.height(24.dp)
                        )

                        Text(
                            "제스처 설정", fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(),
                            contentAlignment = Alignment.TopStart
                        ) {
                            // 1. 리스트 컨텐츠 (로딩 중이어도 사라지지 않음)
                            Column {
                                if (gestureOptions.isEmpty() && !isLoading) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("사용 가능한 제스처가 없습니다.", color = Color.Gray)
                                    }
                                } else {
                                    // 정렬된 리스트 사용
                                    sortedGestureOptions.forEach { option ->

                                        GestureSelectRow(
                                            title = option.name,
                                            description = option.description,
                                            isSelected = (selectedGestureId == option.gestureId),
                                            imageUrl = viewModel.getIconByGestureId(option.gestureId),
                                            onClick = {
                                                if (!isOffline) {
                                                    selectedGestureId = option.gestureId
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            // 2. 로딩 인디케이터 (isLoading일 때만 화면 중앙에 뜸)
                            if (isLoading) {
                                // 배경을 살짝 반투명하게 덮어줌 (선택 사항)
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                                )


                                CircularProgressIndicator(
                                    color = Primary500
                                )
                            }
                        }
                    }
                }
            }

            // [B] 저장 버튼 (오프라인이면 숨김)
            if (!isOffline) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shadowElevation = 8.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        PrimaryButton(
                            text = "저장",
                            enabled = selectedGestureId != -1 && !isLoading, // 로딩 중 클릭 방지
                            onClick = {
                                if (selectedGestureId != -1) {
                                    // [분기 처리] itemId가 유효하면 수정, 아니면 추가
                                    if (itemId != -1) {
                                        // 1. 수정 (PATCH)
                                        viewModel.modifyMapping(
                                            itemId = itemId,
                                            mappingId = mappingId,
                                            actionId = actionId,
                                            gestureId = selectedGestureId
                                        ) {
                                            Toast.makeText(context, "수정되었습니다.", Toast.LENGTH_SHORT).show()
                                            onSaveComplete()
                                        }
                                    } else {
                                        // 2. 추가 (POST)
                                        viewModel.registerMapping(
                                            mappingId = mappingId,
                                            actionId = actionId,
                                            gestureId = selectedGestureId
                                        ) {
                                            Toast.makeText(context, "저장되었습니다.", Toast.LENGTH_SHORT).show()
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