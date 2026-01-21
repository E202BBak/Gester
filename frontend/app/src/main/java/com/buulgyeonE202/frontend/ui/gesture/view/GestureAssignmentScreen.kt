package com.buulgyeonE202.frontend.ui.gesture.view

import GestureOption
import android.R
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureViewModel

@Composable
fun GestureAssignmentScreen(
    actionTitle: String,
    actionDescription: String,
    viewModel: GestureViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onSaveClick: (String, Int) -> Unit
) {
    val context = LocalContext.current

    val decodedTitle = remember(actionTitle) {
        URLDecoder.decode(actionTitle, StandardCharsets.UTF_8.toString())
    }
    val decodedDescription = remember(actionDescription) {
        URLDecoder.decode(actionDescription, StandardCharsets.UTF_8.toString())
    }

    val scrollState = rememberScrollState()
    val gestureOptions = remember {
        listOf(
            GestureOption(1, "검지 제스처", R.drawable.ic_menu_camera),
            GestureOption(2, "승리 제스처", R.drawable.ic_menu_gallery),
            GestureOption(3, "오케이 제스처", R.drawable.ic_menu_manage),
            GestureOption(4, "보 제스처", R.drawable.ic_menu_send)
        )
    }
    var selectedGestureId by remember { mutableStateOf(gestureOptions[0].id) }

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

                        gestureOptions.forEach { option ->
                            GestureSelectRow(
                                option = option,
                                isSelected = selectedGestureId == option.id,
                                onClick = { selectedGestureId = option.id }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(120.dp))
            }

            // 하단 고정 저장 버튼
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5).copy(alpha = 0.9f))
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                TextButton(
                    onClick = {
                        viewModel.updateGestureAssignment(decodedTitle, selectedGestureId) {
                            // 1. 시각적 피드백 제공
                            Toast.makeText(context, "제스처가 저장되었습니다.", Toast.LENGTH_SHORT).show()

                            // 2. 네비게이션 콜백 실행
                            onSaveClick(decodedTitle, selectedGestureId)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(Color.White, RoundedCornerShape(24.dp)),
                ) {
                    Text("저장", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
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
            Icon(painter = painterResource(id = option.imageRes), contentDescription = null, modifier = Modifier.size(32.dp), tint = Color.LightGray)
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