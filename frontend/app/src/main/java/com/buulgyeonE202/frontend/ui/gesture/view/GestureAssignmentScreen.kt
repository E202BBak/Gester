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
import com.buulgyeonE202.frontend.ui.component.CenteredConfirmPopup // 🔥 [추가]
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
    viewModel: GestureViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onSaveComplete: () -> Unit
) {
    val context = LocalContext.current

    val decodedTitle = remember(actionTitle) {
        URLDecoder.decode(actionTitle, StandardCharsets.UTF_8.toString())
    }
    val decodedDescription = remember(actionDescription) {
        URLDecoder.decode(actionDescription, StandardCharsets.UTF_8.toString())
    }

    val gestureOptions by viewModel.gestureList.collectAsState()

    // 🔥 [수정] 화면 진입 시점(Unit)과 mappingId 변경 시점에 즉시 데이터 로드
    LaunchedEffect(Unit, mappingId) {
        viewModel.fetchGestures(mappingId)
    }

    val scrollState = rememberScrollState()
    var selectedGestureId by remember { mutableIntStateOf(-1) }

    // 🔥 [추가] 저장 확인 팝업 상태 관리
    var showSaveConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(gestureOptions) {
        if (gestureOptions.isNotEmpty() && selectedGestureId == -1) {
            selectedGestureId = gestureOptions[0].id
        }
    }

    ScrollableScreenTemplate(
        title = decodedTitle,
        onBackClick = onBackClick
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
                        Text("설명", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(decodedDescription, fontSize = 14.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFEEEEEE))
                        Spacer(modifier = Modifier.height(20.dp))

                        Text("제스처 설정", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))

                        if (gestureOptions.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Primary500) // "로딩 중..." 텍스트 대신 인디케이터 추천
                            }
                        } else {
                            gestureOptions.forEach { option ->
                                GestureSelectRow(
                                    option = option,
                                    isSelected = selectedGestureId == option.id,
                                    onClick = { selectedGestureId = option.id }
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(120.dp))
            }

            // 하단 저장 버튼
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5).copy(alpha = 0.9f))
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                TextButton(
                    onClick = {
                        // 🔥 [수정] 바로 저장하지 않고 확인 팝업을 띄웁니다
                        if (selectedGestureId != -1) showSaveConfirm = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(Primary500, RoundedCornerShape(24.dp)),
                    enabled = selectedGestureId != -1
                ) {
                    Text(
                        text = "저장",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedGestureId != -1) White else Color.Gray
                    )
                }
            }

            // 🔥 [적용] 중앙 저장 확인 팝업
            CenteredConfirmPopup(
                expanded = showSaveConfirm,
                onDismissRequest = { showSaveConfirm = false },
                title = "제스처 할당 확인",
                message = "선택하신 제스처를\n해당 기능에 할당하시겠습니까?",
                confirmText = "할당하기",
                onConfirm = {
                    showSaveConfirm = false
                    viewModel.registerMapping(
                        mappingId = mappingId,
                        actionId = actionId,
                        gestureId = selectedGestureId
                    ) {
                        Toast.makeText(context, "제스처 매핑이 완료되었습니다.", Toast.LENGTH_SHORT).show()
                        onSaveComplete()
                    }
                },
                cancelText = "취소",
                onCancel = { showSaveConfirm = false }
            )
        }
    }
}