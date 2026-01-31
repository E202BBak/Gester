package com.buulgyeonE202.frontend.ui.gesture.view

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buulgyeonE202.frontend.ui.component.PrimaryButton
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureHomeViewModel // 홈 뷰모델 사용 추천

@Composable
fun GestureNameEditScreen(
    mappingId: Int,
    currentName: String,
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: GestureHomeViewModel = hiltViewModel()
) {
    // 🔥 [추가] 생성 모드인지 수정 모드인지 판별
    val isCreateMode = mappingId == 0

    var newName by remember { mutableStateOf(currentName) }
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current

    // 🔥 [수정] 버튼 활성화 조건:
    // 생성일 때는 '공백만 아니면 됨', 수정일 때는 '공백이 아니고 기존과 달라야 함'
    val isButtonEnabled = if (isCreateMode) {
        newName.isNotBlank() && !isLoading
    } else {
        newName.isNotBlank() && newName != currentName && !isLoading
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF2F2F2)).statusBarsPadding()
    ) {
        // 1. 헤더 영역 - 🔥 제목 동적 변경
        Box(
            modifier = Modifier.fillMaxWidth().padding(top = 80.dp, bottom = 60.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isCreateMode) "이름 설정" else "이름 수정",
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )
        }

        // 2. 입력 영역
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)) {
            Icon(
                imageVector = Icons.Default.ArrowBackIosNew,
                contentDescription = "Back",
                modifier = Modifier.size(28.dp).clickable { onBackClick() },
                tint = Color.Black
            )
            Spacer(modifier = Modifier.height(24.dp))
            TextField(
                value = newName,
                onValueChange = { newName = it },
                placeholder = { Text("프리셋 이름을 입력하세요", color = Color(0xFFBCBCBC), fontSize = 18.sp) },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color(0xFF635BFF)
                ),
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier.fillMaxWidth().height(64.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // 3. 하단 버튼 영역
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 60.dp)) {
            PrimaryButton(
                // 🔥 버튼 텍스트 동적 변경
                text = if (isLoading) "처리 중..." else if (isCreateMode) "생성 완료" else "수정 완료",
                enabled = isButtonEnabled,
                onClick = {
                    if (isCreateMode) {
                        // ✅ [신규] 3.1 매핑셋 생성 API 호출
                        viewModel.createNewPreset(newName) {
                            Toast.makeText(context, "새 프리셋이 생성되었습니다.", Toast.LENGTH_SHORT).show()
                            onSuccess()
                        }
                    } else {
                        // ✅ [기존] 3.6 매핑셋 이름 변경 API 호출
                        viewModel.updatePresetName(mappingId, newName) {
                            Toast.makeText(context, "이름이 변경되었습니다.", Toast.LENGTH_SHORT).show()
                            onSuccess()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}