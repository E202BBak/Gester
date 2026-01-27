package com.buulgyeonE202.frontend.ui.gesture.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.gesture.model.GestureOption
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureViewModel
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun GestureAssignmentScreen(
    presetName: String, // 🔥 MainActivity에서 전달받은 프리셋 그룹 이름 [cite: 5]
    actionTitle: String,
    actionDescription: String,
    viewModel: GestureViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onSaveClick: (String, Int) -> Unit
) {
    val context = LocalContext.current

    // URL 인코딩된 데이터를 한글로 복원 [cite: 5]
    val decodedTitle = remember(actionTitle) {
        URLDecoder.decode(actionTitle, StandardCharsets.UTF_8.toString())
    }
    val decodedDescription = remember(actionDescription) {
        URLDecoder.decode(actionDescription, StandardCharsets.UTF_8.toString())
    }
    val decodedPresetName = remember(presetName) {
        URLDecoder.decode(presetName, StandardCharsets.UTF_8.toString())
    }

    // 서버에서 가져온 제스처 목록 구독 [cite: 20]
    val gestureOptions by viewModel.gestureList.collectAsState()

    // 화면 진입 시 제스처 목록 요청 [cite: 20]
    LaunchedEffect(Unit) {
        viewModel.fetchGestures()
    }

    val scrollState = rememberScrollState()

    // 선택된 제스처 ID 관리 (로드 완료 시 첫 번째 아이템 자동 선택) [cite: 20]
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

            // 하단 고정 저장 버튼 [cite: 5]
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
                            // 🔥 [핵심] 5번 ViewModel 수정 사항 반영: 모든 필드를 넘겨서 INSERT 수행
                            viewModel.updateGestureAssignment(
                                presetName = decodedPresetName,
                                actionTitle = decodedTitle,
                                actionDescription = decodedDescription,
                                gestureId = selectedGestureId
                            ) {
                                Toast.makeText(context, "제스처가 저장되었습니다.", Toast.LENGTH_SHORT).show()
                                onSaveClick(decodedTitle, selectedGestureId)
                            }
                        } else {
                            Toast.makeText(context, "제스처를 선택해주세요.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(Color.White, RoundedCornerShape(24.dp)),
                    enabled = selectedGestureId != -1
                ) {
                    Text(
                        text = "저장",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedGestureId != -1) Color.Black else Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun GestureSelectRow(
    option: GestureOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFF9F9F9)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = option.imageRes),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = Color.LightGray
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = option.name, modifier = Modifier.weight(1f), fontSize = 15.sp, color = if (isSelected) Color.Black else Color.Gray)
        Icon(
            imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Outlined.Circle,
            contentDescription = null,
            tint = if (isSelected) Color(0xFF7C4DFF) else Color(0xFFDDDDDD),
            modifier = Modifier.size(24.dp)
        )
    }
}