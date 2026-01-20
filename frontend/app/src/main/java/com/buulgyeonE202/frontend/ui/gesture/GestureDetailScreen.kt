package com.buulgyeonE202.frontend.ui.gesture

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.gesture.model.GestureAction

@Composable
fun GestureDetailScreen(
    presetTitle: String,
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onItemClick: (GestureAction) -> Unit,
    viewModel: GestureHomeViewModel = hiltViewModel()
) {
    // 1. DB 실시간 데이터 구독 (관찰자)
    val dbPresets by viewModel.presets.collectAsState()

    // 2. 🔥 더미 리스트 완전 삭제 및 모델 일치화
    // dbPresets가 바뀌면(저장 후 복귀) 이 actions 리스트가 즉시 재생성됩니다.
    val actions = remember(dbPresets, presetTitle) {
        dbPresets
            .filter { it.name == presetTitle } // 현재 프리셋 이름과 같은 데이터만 필터링
            .map { preset ->
                GestureAction(
                    id = preset.id,            // Long 타입 일치
                    title = preset.name,       // DB의 기능 이름
                    description = preset.description.ifEmpty { "설정된 제스처로 동작합니다." },
                    assignedGestureId = preset.iconName // DB의 실제 제스처 ID
                )
            }
    }

    ScrollableScreenTemplate(
        title = presetTitle,
        onBackClick = onBackClick,
        actions = {
            IconButton(onClick = onAddClick) {
                // 아이콘 리소스를 안전하게 불러오기 위해 안드로이드 기본 아이콘 사용
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_input_add),
                    contentDescription = "Add",
                    tint = Color.Black
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            // 3. DB가 비어있으면 아무것도 뜨지 않음 (검증용)
            if (actions.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("👋 설정된 기능이 없습니다.", color = Color.Gray)
                }
            } else {
                // 4. 리스트 뷰 호출 (카테고리 그룹화 로직 삭제)
                ActionListView(
                    actions = actions,
                    onItemClick = onItemClick
                )
            }
        }
    }
}

@Composable
private fun ActionListView(
    actions: List<GestureAction>,
    onItemClick: (GestureAction) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 🔥 카테고리 속성이 없으므로 그룹화 없이 바로 리스트를 나열합니다.
        items(actions) { item ->
            ActionItemCard(
                action = item,
                onClick = { onItemClick(item) }
            )
        }
    }
}

@Composable
private fun ActionItemCard(
    action: GestureAction,
    onClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = action.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = action.description,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    lineHeight = 18.sp
                )
            }

            // 제스처 아이콘
            action.assignedGestureId?.let { gestureId ->
                val iconRes = when(gestureId) {
                    "1" -> android.R.drawable.ic_menu_camera
                    "2" -> android.R.drawable.ic_menu_gallery
                    "3" -> android.R.drawable.ic_menu_manage
                    "4" -> android.R.drawable.ic_menu_send
                    else -> null
                }
                iconRes?.let {
                    Icon(
                        painter = painterResource(id = it),
                        contentDescription = null,
                        tint = Color(0xFF7C4DFF),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // 🔥 [디자인 반영] 점 세 개 버튼 및 커스텀 드롭다운 메뉴
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_menu_more),
                        contentDescription = "More",
                        tint = Color(0xFFCCCCCC) // 이미지처럼 연한 회색 처리
                    )
                }

                // 이미지와 동일한 라운드(16~20dp)를 주기 위해 테마 재설정
                MaterialTheme(
                    shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(16.dp))
                ) {
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier
                            .width(150.dp) // 이미지 비율에 맞춘 너비
                            .background(Color.White)
                            .padding(vertical = 4.dp)
                    ) {
                        // 1. 편집 메뉴
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "편집",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = android.R.drawable.ic_menu_edit),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = Color.Gray
                                )
                            },
                            onClick = {
                                showMenu = false
                                // 편집 동작 추가
                            },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        )

                        // 이미지에 있는 얇은 구분선
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            thickness = 0.5.dp,
                            color = Color(0xFFF0F0F0)
                        )

                        // 2. 삭제 메뉴 (빨간색 포인트)
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "삭제",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFE57373) // 이미지와 유사한 연한 빨강
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = android.R.drawable.ic_menu_delete),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = Color(0xFFE57373)
                                )
                            },
                            onClick = {
                                showMenu = false
                                // 삭제 동작 추가
                            },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}