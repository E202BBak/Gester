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
import com.buulgyeonE202.frontend.ui.component.PrimaryButton // 🔥 성현님 버튼 컴포넌트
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
    val isLoading by viewModel.isLoading.collectAsState()

    // 화면 진입 시 데이터 로드
    LaunchedEffect(Unit, mappingId) {
        viewModel.fetchGestures(mappingId)
    }

    val scrollState = rememberScrollState()
    var selectedGestureId by remember { mutableIntStateOf(-1) }

    // 초기값 설정 (목록이 로드되면 첫 번째 항목 자동 선택)
    LaunchedEffect(gestureOptions) {
        if (gestureOptions.isNotEmpty() && selectedGestureId == -1) {
            selectedGestureId = gestureOptions[0].id
        }
    }

    ScrollableScreenTemplate(
        title = decodedTitle,
        onBackClick = onBackClick,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                PrimaryButton(
                    text = "저장",
                    enabled = selectedGestureId != -1,
                    onClick = {
                        // 팝업 없이 바로 API 호출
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
                        Text("설명", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        // ...

                        Text("제스처 설정", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))

                        // 🔥 [수정] 로딩 / 없음 / 있음 분기
                        if (isLoading) {
                            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Primary500)
                            }
                        } else if (gestureOptions.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                Text("사용 가능한 제스처가 없습니다.", color = Color.Gray)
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
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}