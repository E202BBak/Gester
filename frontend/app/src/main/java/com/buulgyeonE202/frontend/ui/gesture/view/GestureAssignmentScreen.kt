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
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
// ★ 중요: 분리한 컴포넌트 패키지 임포트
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

    // mappingId를 뷰모델에 전달
    LaunchedEffect(mappingId) {
        viewModel.fetchGestures(mappingId)
    }

    val scrollState = rememberScrollState()
    var selectedGestureId by remember { mutableIntStateOf(-1) }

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
                                Text("제스처 목록을 불러오는 중...", color = Color.Gray, fontSize = 14.sp)
                            }
                        } else {
                            gestureOptions.forEach { option ->
                                // ★ 외부 컴포넌트를 호출하여 사용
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

            // 하단 저장 버튼 영역 (기존 유지)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5).copy(alpha = 0.9f))
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                TextButton(
                    onClick = {
                        if (selectedGestureId != -1) {
                            //
                            viewModel.registerMapping(
                                mappingId = mappingId,
                                actionId = actionId,
                                gestureId = selectedGestureId
                            ) {
                                Toast.makeText(context, "제스처 매핑이 완료되었습니다.", Toast.LENGTH_SHORT).show()
                                onSaveComplete()
                            }
                        }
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
        }
    }
}