package com.buulgyeonE202.frontend.ui.gesture.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.gesture.model.GestureActionItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Alignment
import com.buulgyeonE202.frontend.ui.gesture.component.GestureActionSelectionCard
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureViewModel
import com.buulgyeonE202.frontend.ui.theme.Primary500

// ... (imports 생략)

@Composable
fun GestureActionSelectionScreen(
    mappingId: Int,
    onBackClick: () -> Unit,
    onActionSelected: (GestureActionItem) -> Unit,
    viewModel: GestureViewModel = hiltViewModel()
) {
    val actionList by viewModel.actionList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit, mappingId) {
        viewModel.fetchActions(mappingId)
    }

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
            // 🔥 [수정] 로딩 중 / 데이터 없음 / 데이터 있음 분기 처리
            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Primary500)
                    }
                }
            } else if (actionList.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                        Text("추가할 수 있는 기능이 없습니다.", color = Color.Gray)
                    }
                }
            } else {
                // 데이터가 있을 때만 목록 표시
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
}