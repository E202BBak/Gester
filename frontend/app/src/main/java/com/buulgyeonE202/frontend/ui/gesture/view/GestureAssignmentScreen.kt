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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buulgyeonE202.frontend.ui.component.PrimaryButton
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.gesture.component.GestureSelectRow
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureViewModel
import com.buulgyeonE202.frontend.ui.theme.*
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun GestureAssignmentScreen(
    mappingId: Int,
    actionId: Int,
    actionTitle: String,
    actionDescription: String,
    currentGestureId: Int,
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

    // 초기 선택값 설정
    // currentGestureId가 -1이면(신규) 아직 선택 안 됨, 아니면(수정) 해당 ID 선택
    var selectedGestureId by remember { mutableIntStateOf(currentGestureId) }

    // 화면 진입 시 제스처 목록 로드
    LaunchedEffect(Unit, mappingId) {
        viewModel.fetchGestures(mappingId)
    }

    // 리스트 로드 후 자동 선택 로직
    LaunchedEffect(gestureOptions) {
        // 리스트가 로드되었는데, 선택된 게 없다면(-1) -> 첫 번째 제스처 자동 선택
        // (수정 모드라서 selectedGestureId가 이미 값이 있다면 이 로직은 건너뜀)
        if (gestureOptions.isNotEmpty() && selectedGestureId == -1) {
            selectedGestureId = gestureOptions[0].id
        }
    }

    val scrollState = rememberScrollState()

    ScrollableScreenTemplate(
        title = decodedTitle, // 상단 타이틀 (기능 이름)
        onBackClick = onBackClick,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                PrimaryButton(
                    text = "저장",
                    enabled = selectedGestureId != -1, // 선택된 제스처가 있어야 저장 가능
                    onClick = {
                        if (selectedGestureId != -1) {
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
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(scrollState)
            ) {
                Surface(
                    modifier = Modifier.padding(top = 20.dp),
                    shape = RoundedCornerShape(32.dp),
                    color = Color.White
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        // 1. 기능 설명 섹션
                        Text(
                            text = "설명",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = decodedDescription,
                            fontSize = 14.sp,
                            color = Color.Gray,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                        HorizontalDivider(color = Color(0xFFEEEEEE)) // 구분선 (선택사항)
                        Spacer(modifier = Modifier.height(24.dp))

                        // 2. 제스처 선택 섹션
                        Text(
                            text = "제스처 설정",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // 리스트 상태 분기 (로딩 / 없음 / 있음)
                        if (isLoading) {
                            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Primary500)
                            }
                        } else if (gestureOptions.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                Text("사용 가능한 제스처가 없습니다.", color = Color.Gray)
                            }
                        } else {
                            // 리스트 렌더링 및 체크 확인
                            // gestureOptions 안의 ID와 selectedGestureId가 같으면 체크됨
                            gestureOptions.forEach { option ->
                                GestureSelectRow(
                                    option = option,
                                    isSelected = (selectedGestureId == option.id), // 여기서 매칭
                                    onClick = { selectedGestureId = option.id }
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}