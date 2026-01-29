package com.buulgyeonE202.frontend.ui.gesture.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.* // ✅ collectAsState 등을 위해 필요
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel // ✅ 뷰모델 주입용
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.gesture.model.GestureActionItem
import androidx.compose.material3.HorizontalDivider
import com.buulgyeonE202.frontend.ui.gesture.component.GestureActionSelectionCard
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureViewModel

@Composable
fun GestureActionSelectionScreen(
    mappingId: Int,
    onBackClick: () -> Unit,
    onActionSelected: (GestureActionItem) -> Unit,
    viewModel: GestureViewModel = hiltViewModel()
) {
    // 2. 뷰모델 데이터 구독
    val actionList by viewModel.actionList.collectAsState()

    // 화면 진입 시(Unit) 즉시 데이터 요청하여 깜빡임 최소화
    LaunchedEffect(Unit, mappingId) {
        viewModel.fetchActions(mappingId)
    }

    // 4. 카테고리별 그룹화
    val groupedActions = remember(actionList) {
        actionList.groupBy { it.category }
    }

    ScrollableScreenTemplate(
        title = "기능 선택",
        onBackClick = onBackClick
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5)),
            contentPadding = PaddingValues(20.dp)
        ) {
            // 데이터 로딩 중 표시
            if (actionList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        // 텍스트 대신 로딩바를 써서 사용자가 "작업 중"임을 알게 합니다.
                        CircularProgressIndicator(color = com.buulgyeonE202.frontend.ui.theme.Primary500)
                    }
                }
            }

            groupedActions.forEach { (category, actions) ->
                item {
                    Text(
                        text = category,
                        fontSize = 18.sp,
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

                    GestureActionSelectionCard(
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