package com.buulgyeonE202.frontend.ui.gesture

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.tooling.preview.Preview

// 만든 템플릿 Import
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.component.EditBottomBar
import com.buulgyeonE202.frontend.ui.gesture.model.GestureItem

// 드래그 라이브러리 Import
import org.burnoutcrew.reorderable.ReorderableItem
import org.burnoutcrew.reorderable.detectReorder
import org.burnoutcrew.reorderable.rememberReorderableLazyGridState
import org.burnoutcrew.reorderable.reorderable

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GestureHomeScreen(
    navController: NavController
) {
    // 1. 상태 관리
    var isEditMode by remember { mutableStateOf(false) }
    var isMenuExpanded by remember { mutableStateOf(false) }

    // 뒤로가기 시 편집모드 해제
    BackHandler(enabled = isEditMode) { isEditMode = false }

    // 데이터 리스트
    val gestureList = remember {
        mutableStateListOf(
            GestureItem(1, "컨퍼런스", 5, true),
            GestureItem(2, "강의실", 1, false),
            GestureItem(3, "줌", 3, false),
            GestureItem(4, "발표 연습", 12, false),
        )
    }

    // 드래그 앤 드롭 상태 관리
    val reorderState = rememberReorderableLazyGridState(
        onMove = { from, to ->
            gestureList.apply { add(to.index, removeAt(from.index)) }
        }
    )

    // 2. 템플릿 사용 (Scaffold 대신 이걸 씁니다!)
    ScrollableScreenTemplate(
        title = "Gesture", // 큰 타이틀
        onBackClick = null, // 메인이라 뒤로가기 없음

        // 오른쪽 상단 버튼들
        actions = {
            IconButton(onClick = { /* 추가 */ }) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.Black)
            }
            Box {
                IconButton(onClick = { isMenuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.Black)
                }
                DropdownMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = { isMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("편집") },
                        onClick = { isEditMode = true; isMenuExpanded = false }
                    )
                    DropdownMenuItem(text = { Text("설정") }, onClick = { isMenuExpanded = false })
                }
            }
        },

        // 하단바
        bottomBar = {
            if (isEditMode) {
                EditBottomBar({}, {}, { isEditMode = false })
            } else {
                MainBottomBar("gesture_home", {})
            }
        }
    ) { paddingValues ->

        // 3. 내부 컨텐츠 (그리드)
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = reorderState.gridState,
                modifier = Modifier
                    .reorderable(reorderState)
                    .padding(horizontal = 16.dp)
                    .fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
            ) {
                items(gestureList.size, key = { gestureList[it].id }) { index ->
                    val item = gestureList[index]

                    ReorderableItem(reorderableState = reorderState, key = item.id) { _ ->

                        // 4. 카드 UI 직접 구현 (BaseCardTemplate 사용)
                        // 이렇게 하면 제스처 화면만의 독특한 디자인(손 아이콘 등)을 자유롭게 짤 수 있습니다.
                        val borderColor = if (isEditMode && item.isSelected) Color(0xFF7C4DFF) else Color.Transparent

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White)
                                .border(2.dp, borderColor, RoundedCornerShape(24.dp))
                                .combinedClickable(
                                    onClick = {
                                        if (isEditMode) {
                                            gestureList[index] = item.copy(isSelected = !item.isSelected)
                                        }
                                    },
                                    onLongClick = {
                                        if (!isEditMode) {
                                            isEditMode = true
                                            gestureList[index] = item.copy(isSelected = true)
                                        }
                                    }
                                )
                                .padding(16.dp)
                        ) {
                            // [상단 아이콘 영역]
                            if (isEditMode) {
                                // 편집 모드: 체크박스 + 드래그 핸들
                                Icon(
                                    imageVector = if (item.isSelected) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                                    contentDescription = "Select",
                                    tint = if (item.isSelected) Color(0xFF7C4DFF) else Color.Gray,
                                    modifier = Modifier.align(Alignment.TopStart).size(24.dp)
                                )
                                Icon(
                                    imageVector = Icons.Default.UnfoldMore,
                                    contentDescription = "Move",
                                    tint = Color.Gray,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(24.dp)
                                        .then(Modifier.detectReorder(reorderState)) // 🔥 드래그 기능 연결
                                )
                            } else {
                                // 일반 모드: 즐겨찾기 별
                                if (item.isFavorite) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Favorite",
                                        tint = Color(0xFF7C4DFF),
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    )
                                }
                            }

                            // [중앙 텍스트]
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                modifier = Modifier.align(Alignment.CenterStart)
                            )

                            // [하단 정보] (제스처 전용 아이콘 사용)
                            Row(
                                modifier = Modifier.align(Alignment.BottomStart),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WavingHand, // 손 아이콘
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${item.count}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GestureHomeScreenPreview() {
    GestureHomeScreen(navController = rememberNavController())
}