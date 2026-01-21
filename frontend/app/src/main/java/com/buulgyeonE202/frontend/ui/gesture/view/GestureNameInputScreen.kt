package com.buulgyeonE202.frontend.ui.gesture.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.component.PrimaryButton // 🔥 공통 컴포넌트 Import

@Composable
fun GestureNameInputScreen(
    onBackClick: () -> Unit,
    onNextClick: (String) -> Unit
) {
    var presetName by remember { mutableStateOf("") }
    val isButtonEnabled = presetName.isNotBlank()

    ScrollableScreenTemplate(
        title = "새 프리셋 추가",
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
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(40.dp))

                TextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    placeholder = {
                        Text("프리셋 이름", color = Color.Gray, fontSize = 16.sp)
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                )
            }

            // 공통 컴포넌트 사용
            PrimaryButton(
                text = "다음",
                enabled = isButtonEnabled, // 비활성화 상태 전달
                onClick = { onNextClick(presetName) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 32.dp) // 하단 여백 설정
            )
        }
    }
}