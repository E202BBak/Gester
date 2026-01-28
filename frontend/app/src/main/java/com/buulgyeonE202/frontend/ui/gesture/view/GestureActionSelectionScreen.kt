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
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureViewModel

@Composable
fun GestureActionSelectionScreen(
    onBackClick: () -> Unit,
    onActionSelected: (GestureActionItem) -> Unit,
    // ✅ 1. 뷰모델 주입
    viewModel: GestureViewModel = hiltViewModel()
) {
    // ✅ 2. 뷰모델 데이터 구독
    val actionList by viewModel.actionList.collectAsState()

    // ✅ 3. 화면 진입 시 데이터 요청
    LaunchedEffect(Unit) {
        viewModel.fetchActions()
    }

    // ✅ 4. 카테고리별 그룹화 (서버 데이터 기준)
    val groupedActions = remember(actionList) {
        actionList.groupBy { it.category }
    }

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
            // 데이터가 없을 때 로딩이나 안내 문구 (선택사항)
            if (actionList.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text("데이터를 불러오는 중입니다...", color = Color.Gray)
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
    shape: Shape,
    showDivider: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            // 🔥 [수정] 카드 최소 높이를 96dp로 설정하여 통일감 부여
            .heightIn(min = 96.dp),
        color = Color.White,
        shape = shape,
        onClick = onClick
    ) {
        Column {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 25.dp, end = 15.dp)
            ) {
                // 🔥 [수정] 상단 여백 24dp 적용
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = action.title, // 이제 서버에서 title을 보내주므로 정상 표시됨
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // 🔥 [수정] 텍스트 간 여백 7dp 적용
                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = action.description, // 서버에서 description을 추가해야 나옵니다.
                    fontSize = 12.sp,
                    color = Color.Gray,
                    lineHeight = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // 🔥 [수정] 하단 여백 26dp 적용
                Spacer(modifier = Modifier.height(26.dp))
            }

            if (showDivider) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    thickness = 0.5.dp,
                    color = Color(0xFFF0F0F0)
                )
            }
        }
    }
}