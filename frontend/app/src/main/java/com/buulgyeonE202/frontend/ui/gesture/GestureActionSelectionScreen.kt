package com.buulgyeonE202.frontend.ui.gesture

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.gesture.model.GestureActionItem

@Composable
fun GestureActionSelectionScreen(
    onBackClick: () -> Unit,
    onActionSelected: (GestureActionItem) -> Unit
) {
    // ... 데이터 리스트는 기존과 동일 ...
    val actionList = listOf(
        GestureActionItem(1, "다음 페이지", "PPT 슬라이드 쇼의 페이지를 다음으로 넘깁니다.", "PPT"),
        GestureActionItem(2, "이전 페이지", "PPT 슬라이드 쇼의 페이지를 이전 페이지로 넘깁니다.", "PPT"),
        GestureActionItem(3, "첫 슬라이드에서 시작", "PPT 슬라이드 쇼의 페이지를 처음부터 시작합니다.", "PPT"),
        GestureActionItem(4, "가상 윈도우 변경", "OBS의 활성화된 가상 윈도우를 변경합니다.", "OBS"),
        GestureActionItem(5, "장면 전환", "OBS의 현재 장면을 다음 장면으로 전환합니다.", "OBS"),
        GestureActionItem(6, "가상 윈도우 변경", "OBS의 활성화된 가상 윈도우를 변경합니다.", "OBS"),
        GestureActionItem(7, "장면 전환", "OBS의 현재 장면을 다음 장면으로 전환합니다.", "OBS")
    )

    val groupedActions = actionList.groupBy { it.category }

    ScrollableScreenTemplate(
        title = "제스처 등록",
        onBackClick = onBackClick
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5)),
            contentPadding = PaddingValues(20.dp)
        ) {
            groupedActions.forEach { (category, actions) ->
                item {
                    Text(
                        text = category,
                        fontSize = 18.sp, // 카테고리 폰트 약간 조정
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp, start = 4.dp)
                    )
                }

                itemsIndexed(actions) { index, action ->
                    val isFirst = index == 0
                    val isLast = index == actions.size - 1

                    val shape = when {
                        isFirst && isLast -> RoundedCornerShape(24.dp)
                        isFirst -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        isLast -> RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                        else -> RoundedCornerShape(0.dp)
                    }

                    ActionSelectionCard(
                        action = action,
                        shape = shape,
                        showDivider = !isLast,
                        onClick = { onActionSelected(action) }
                    )
                }
            }
        }
    }
}

@Composable
fun ActionSelectionCard(
    action: GestureActionItem,
    shape: androidx.compose.ui.graphics.Shape,
    showDivider: Boolean,
    onClick: () -> Unit
) {
    // 카드 전체 배경색과 클릭 효과를 Surface 하나로 통합
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shape = shape, // 바깥쪽 라운드 적용
        onClick = onClick // Surface 자체에 클릭 적용
    ) {
        Column {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = action.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = action.description,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    lineHeight = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 아이템 사이의 구분선 (간격을 줄이기 위해 thickness와 색상 조절)
            if (showDivider) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    thickness = 0.8.dp,
                    color = Color(0xFFF0F0F0)
                )
            }
        }
    }
}