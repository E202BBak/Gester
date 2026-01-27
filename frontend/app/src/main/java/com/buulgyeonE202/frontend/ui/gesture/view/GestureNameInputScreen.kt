package com.buulgyeonE202.frontend.ui.gesture.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel // ✅ 추가
import com.buulgyeonE202.frontend.ui.component.PrimaryButton
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureViewModel // ✅ 추가

@Composable
fun GestureNameInputScreen(
    onBackClick: () -> Unit,
    // 🔥 [수정] String(이름)이 아니라 Int(매핑ID)를 반환하도록 변경
    onNextClick: (Int) -> Unit,
    // ✅ [추가] 뷰모델 주입
    viewModel: GestureViewModel = hiltViewModel()
) {
    var presetName by remember { mutableStateOf("") }

    // 버튼 중복 클릭 방지용 상태
    var isLoading by remember { mutableStateOf(false) }

    val isButtonEnabled = presetName.isNotBlank() && !isLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F2F2))
            .statusBarsPadding()
    ) {
        // ... (상단 타이틀 및 UI 코드는 기존과 동일하므로 유지) ...
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 80.dp, bottom = 60.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "새 프리셋 추가",
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBackIosNew,
                contentDescription = "Back",
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onBackClick() },
                tint = Color.Black
            )

            Spacer(modifier = Modifier.height(24.dp))

            TextField(
                value = presetName,
                onValueChange = { presetName = it },
                placeholder = {
                    Text("프리셋 이름", color = Color(0xFFBCBCBC), fontSize = 18.sp)
                },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color(0xFF635BFF)
                ),
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 60.dp)
        ) {
            PrimaryButton(
                text = if (isLoading) "생성 중..." else "다음",
                enabled = isButtonEnabled,
                onClick = {
                    if (!isLoading) {
                        isLoading = true
                        // 🔥 [핵심 수정] 서버에 이름을 보내고 ID를 받아옵니다.
                        viewModel.createInitialPreset(presetName) { mappingId ->
                            isLoading = false
                            // 받아온 ID(Int)를 사용하여 네비게이션 이동
                            onNextClick(mappingId)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}