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
import com.buulgyeonE202.frontend.ui.component.PrimaryButton

@Composable
fun GestureNameInputScreen(
    onBackClick: () -> Unit,
    onNextClick: (String) -> Unit
) {
    var presetName by remember { mutableStateOf("") }
    val isButtonEnabled = presetName.isNotBlank()

    // 팀원 디자인 시안의 배경색 반영
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F2F2)) // 시안의 연회색 배경
            .statusBarsPadding()
    ) {
        // 1. [디자인 요소] 중앙 거대 타이틀
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 80.dp, bottom = 60.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "새 프리셋 추가",
                fontSize = 42.sp, // 시안의 강조된 크기
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )
        }

        // 2. [디자인 요소] 좌측 정렬된 뒤로가기 버튼과 입력창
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

            // [디자인 요소] 둥글고 그림자 느낌 없는 깔끔한 흰색 TextField
            TextField(
                value = presetName,
                onValueChange = { presetName = it },
                placeholder = {
                    Text(
                        "프리셋 이름",
                        color = Color(0xFFBCBCBC),
                        fontSize = 18.sp
                    )
                },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color(0xFF635BFF) // 버튼색과 통일
                ),
                shape = RoundedCornerShape(30.dp), // 시안의 둥근 캡슐 모양
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // 3. [디자인 요소] 하단 여백을 둔 보라색 버튼
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 60.dp)
        ) {
            PrimaryButton(
                text = "다음",
                enabled = isButtonEnabled,
                onClick = { onNextClick(presetName) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}