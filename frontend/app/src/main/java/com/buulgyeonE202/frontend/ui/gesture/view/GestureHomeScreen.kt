package com.buulgyeonE202.frontend.ui.gesture.view

import android.R
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.compose.ui.res.painterResource

// 커스텀 템플릿 & 모델 Import
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.component.EditBottomBar
import com.buulgyeonE202.frontend.data.model.GesturePreset // DB 모델 사용
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureHomeViewModel
import com.buulgyeonE202.frontend.ui.component.CustomPopupMenu
import com.buulgyeonE202.frontend.ui.component.CustomPopupMenuItem

// 드래그 라이브러리 Import
import org.burnoutcrew.reorderable.ReorderableItem
import org.burnoutcrew.reorderable.detectReorder
import org.burnoutcrew.reorderable.rememberReorderableLazyGridState
import org.burnoutcrew.reorderable.reorderable

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GestureHomeScreen(
    navController: NavController,
    viewModel: GestureHomeViewModel = hiltViewModel()
) {
    val localPresets = remember { mutableStateListOf<GesturePreset>() }

    val dbPresets by viewModel.presets.collectAsState()

    LaunchedEffect(dbPresets) {
        // 로그를 통해 데이터가 실제로 넘어오는지 확인
        Log.d("GestureHome", "DB 데이터 변경 감지: ${dbPresets.size}개")

        if (dbPresets.isNotEmpty()) {
            localPresets.clear()
            localPresets.addAll(dbPresets)
        }
    }

    // 3. 상태 변수들
    var isEditMode by remember { mutableStateOf(false) }
    var isMenuExpanded by remember { mutableStateOf(false) }

    // 선택된 아이템의 ID (하나만 선택 가능)
    var selectedId by remember { mutableStateOf<Long?>(null) }

    // 뒤로가기 핸들러 (편집 모드일 땐 모드만 종료)
    BackHandler(enabled = isEditMode) {
        isEditMode = false
        selectedId = null
    }

    // 4. 드래그 앤 드롭 상태 관리
    val reorderState = rememberReorderableLazyGridState(
        onMove = { from, to ->
            // 화면상에서 리스트 순서 즉시 변경 (애니메이션)
            localPresets.apply { add(to.index, removeAt(from.index)) }
        },
        onDragEnd = { _, _ ->
            // 손 뗐을 때 -> DB에 변경된 순서 저장 요청
            // (주의: localPresets는 이미 GesturePreset 타입이므로 map 변환 불필요)
            viewModel.onReorderFinished(localPresets)

            // 드래그 후 편집 모드는 끌지 유지할지 결정 (여기선 유지)
            // isEditMode = false
        }
    )

    // 5. 화면 템플릿 적용
    ScrollableScreenTemplate(
        title = "Gesture",
        onBackClick = null, // 메인 화면이라 뒤로가기 없음

        // 상단 액션 버튼
        actions = {
            if (!isEditMode) {
                IconButton(onClick = {
                    navController.navigate("gesture_name_input")
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.Black)
                }

                // 🔥 [수정] 커스텀 팝업 메뉴 적용
                Box {
                    IconButton(onClick = { isMenuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.Black)
                    }

                    CustomPopupMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false },
                        offset = androidx.compose.ui.unit.DpOffset(x = 0.dp, y = 40.dp) // 버튼 아래로 위치 조정
                    ) {
                        CustomPopupMenuItem(
                            text = "편집",
                            icon = Icons.Default.Edit, // 아이콘 추가 가능 (선택사항)
                            onClick = {
                                isEditMode = true
                                isMenuExpanded = false
                            }
                        )
                        // 필요 시 추가 메뉴 아이템 (예: 설정, 삭제 등)
                        // CustomPopupMenuItem(text = "삭제", color = Color.Red, ...)
                    }
                }
            }
        },

        // 하단바
        bottomBar = {
            if (isEditMode) {
                EditBottomBar(
                    // [1번 버튼: 선택/저장]
                    onSelectClick = {
                        selectedId?.let { id ->
                            // 1. [DB 저장] 실제 데이터 변경 (대표 제스처 설정)
                            viewModel.setRepresentative(id)

                            // 2. [UI 갱신] 편집 모드 끄기
                            isEditMode = false

                            // 3. [상태 초기화] 선택된 ID 비우기
                            selectedId = null
                        }
                    },
                    // [2번 버튼: 취소]
                    {
                        // 취소 로직
                    },
                    // [3번 버튼: 삭제/닫기]
                    {
                        isEditMode = false
                        selectedId = null
                    }
                )
            } else {
                MainBottomBar("gesture_home", {})
            }
        }
    ) { paddingValues ->

        // 6. 그리드 컨텐츠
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
                contentPadding = PaddingValues(top = 0.dp, bottom = 16.dp)
            ) {
                items(localPresets, key = { it.id }) { item ->
                    ReorderableItem(
                        reorderableState = reorderState,
                        key = item.id
                    ) { isDragging ->
                        val isSelected = (selectedId == item.id)
                        val borderColor = if (isEditMode && isSelected) Color(0xFF7C4DFF) else Color.Transparent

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
                                            selectedId = item.id
                                        } else {
                                            navController.navigate("detail/${item.name}")
                                        }
                                    },
                                    onLongClick = {
                                        if (!isEditMode) {
                                            isEditMode = true
                                            selectedId = item.id
                                        }
                                    }
                                )
                                .padding(16.dp)
                        ) {
                            // [A] 상단 아이콘 (편집 모드 / 대표 설정)
                            if (isEditMode) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                                    contentDescription = "Select",
                                    tint = if (isSelected) Color(0xFF7C4DFF) else Color.Gray,
                                    modifier = Modifier.align(Alignment.TopStart).size(24.dp)
                                )
                                Icon(
                                    imageVector = Icons.Default.UnfoldMore,
                                    contentDescription = "Move",
                                    tint = Color.Gray,
                                    modifier = Modifier.align(Alignment.TopEnd).size(24.dp).then(Modifier.detectReorder(reorderState))
                                )
                            } else {
                                if (item.isFavorite) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Representative",
                                        tint = Color(0xFF7C4DFF),
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    )
                                }
                            }

                            // [B] 중앙 텍스트 (프리셋 이름)
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                modifier = Modifier.align(Alignment.CenterStart)
                            )

                            // [C] 하단 정보 (수정된 부분: 실시간 데이터 반영)
                            Row(
                                modifier = Modifier.align(Alignment.BottomStart),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 🔥 DB의 iconName 값에 따라 아이콘 결정
                                val gestureIcon = when (item.iconName) {
                                    "1" -> R.drawable.ic_menu_camera
                                    "2" -> R.drawable.ic_menu_gallery
                                    "3" -> R.drawable.ic_menu_manage
                                    "4" -> R.drawable.ic_menu_send
                                    else -> null
                                }

                                if (gestureIcon != null) {
                                    Icon(
                                        painter = painterResource(id = gestureIcon), // 임포트 필요: androidx.compose.ui.res.painterResource
                                        contentDescription = null,
                                        tint = Color(0xFF7C4DFF),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "제스처 설정됨",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Black
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.WavingHand,
                                        contentDescription = null,
                                        tint = Color.Gray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "미설정",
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
}