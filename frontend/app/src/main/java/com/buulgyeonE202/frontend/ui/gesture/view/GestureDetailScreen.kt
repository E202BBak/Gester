package com.buulgyeonE202.frontend.ui.gesture.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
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
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureHomeViewModel

@Composable
fun GestureDetailScreen(
    actionTitle: String, // 🔥 [수정] MainActivity의 호출명(actionTitle)과 통일
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onItemClick: (GestureAction) -> Unit,
    viewModel: GestureHomeViewModel = hiltViewModel()
) {
    // 1. DB 실시간 데이터 구독
    val dbPresets by viewModel.presets.collectAsState()

    // 2. 현재 프리셋 이름(actionTitle)에 맞는 데이터만 필터링하여 리스트 생성
    val actions = remember(dbPresets, actionTitle) {
        dbPresets
            .filter { it.name == actionTitle }
            .map { preset ->
                GestureAction(
                    id = preset.id,
                    title = preset.name,
                    description = preset.description.ifEmpty { "설정된 제스처로 동작합니다." },
                    assignedGestureId = preset.iconName
                )
            }
    }

    ScrollableScreenTemplate(
        title = actionTitle,
        onBackClick = onBackClick,
        actions = {
            IconButton(onClick = onAddClick) {
                // 🔥 [수정] 안전한 벡터 아이콘 사용 (Add)
                Icon(
                    imageVector = Icons.Default.Add,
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
            if (actions.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("👋 설정된 기능이 없습니다.", color = Color.Gray)
                }
            } else {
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

            // 제스처 아이콘 (assignedGestureId에 따라 표시)
            action.assignedGestureId?.let { gestureId ->
                // 🔥 [참고] 아이콘 리소스는 프로젝트에 실제로 존재하는지 확인 필요
                // 여기서는 예시로 안드로이드 기본 아이콘을 매핑하지만,
                // 실제로는 R.drawable.ic_custom_gesture 등을 사용하는 것이 좋습니다.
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

            // 메뉴 버튼
            Box {
                IconButton(onClick = { showMenu = true }) {
                    // 🔥 [수정] 안전한 벡터 아이콘 사용 (MoreVert)
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More",
                        tint = Color(0xFFCCCCCC)
                    )
                }

                MaterialTheme(
                    shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(16.dp))
                ) {
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier
                            .width(150.dp)
                            .background(Color.White)
                            .padding(vertical = 4.dp)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text("편집", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = Color.Gray
                                )
                            },
                            onClick = { showMenu = false },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            thickness = 0.5.dp,
                            color = Color(0xFFF0F0F0)
                        )

                        DropdownMenuItem(
                            text = {
                                Text("삭제", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color(0xFFE57373))
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = Color(0xFFE57373)
                                )
                            },
                            onClick = { showMenu = false },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}