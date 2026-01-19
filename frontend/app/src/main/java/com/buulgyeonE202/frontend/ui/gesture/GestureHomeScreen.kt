package com.buulgyeonE202.frontend.ui.gesture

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
import androidx.compose.ui.tooling.preview.Preview

// 커스텀 템플릿 & 모델 Import
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.component.EditBottomBar
import com.buulgyeonE202.frontend.data.model.GesturePreset // DB 모델 사용

// 드래그 라이브러리 Import
import org.burnoutcrew.reorderable.ReorderableItem
import org.burnoutcrew.reorderable.detectReorder
import org.burnoutcrew.reorderable.rememberReorderableLazyGridState
import org.burnoutcrew.reorderable.reorderable

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GestureHomeScreen(
    navController: NavController,
    viewModel: GestureHomeViewModel = hiltViewModel() // 뷰모델 주입
) {
    // 1. DB 데이터 구독 (Flow -> State)
    val dbPresets by viewModel.presets.collectAsState()

    // 2. 드래그 애니메이션을 위한 로컬 리스트 (DB 데이터와 동기화)
    val localPresets = remember { mutableStateListOf<GesturePreset>() }

    // DB 데이터가 바뀌면 로컬 리스트도 갱신 (초기 로딩 및 외부 업데이트 반영)
    LaunchedEffect(dbPresets) {
        localPresets.clear()
        localPresets.addAll(dbPresets)
    }

    // 3. 상태 변수들
    var isEditMode by remember { mutableStateOf(false) }
    var isMenuExpanded by remember { mutableStateOf(false) }

    // 🔥 선택된 아이템의 ID (하나만 선택 가능)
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
                IconButton(onClick = { /* 추가 로직 */ }) {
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
                            onClick = {
                                isEditMode = true
                                isMenuExpanded = false
                            }
                        )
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
                // localPresets(로컬 리스트)를 사용하여 렌더링
                items(localPresets, key = { it.id }) { item ->

                    // 드래그 가능한 아이템 래퍼
                    ReorderableItem(reorderableState = reorderState, key = item.id) { isDragging ->

                        // 선택 여부 확인 (내 ID가 selectedId와 같은가?)
                        val isSelected = (selectedId == item.id)

                        // 테두리 색상 결정
                        val borderColor = if (isEditMode && isSelected) Color(0xFF7C4DFF) else Color.Transparent

                        // 카드 UI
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
                                            // 편집 모드 클릭: 나만 선택 (라디오 버튼)
                                            selectedId = item.id
                                        } else {
                                            // 일반 모드 클릭: 상세 페이지 이동 등
                                            // navController.navigate(...)
                                        }
                                    },
                                    onLongClick = {
                                        if (!isEditMode) {
                                            isEditMode = true
                                            selectedId = item.id // 롱클릭 한 아이템 바로 선택
                                        }
                                    }
                                )
                                .padding(16.dp)
                        ) {
                            // [A] 상단 아이콘 (모드에 따라 다름)
                            if (isEditMode) {
                                // 1. 편집 모드: 체크박스 + 드래그 핸들
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                                    contentDescription = "Select",
                                    tint = if (isSelected) Color(0xFF7C4DFF) else Color.Gray,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .size(24.dp)
                                )
                                Icon(
                                    imageVector = Icons.Default.UnfoldMore,
                                    contentDescription = "Move",
                                    tint = Color.Gray,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(24.dp)
                                        .then(Modifier.detectReorder(reorderState)) // 🔥 여기가 드래그 핸들!
                                )
                            } else {
                                // 2. 일반 모드: 즐겨찾기(대표) 별 표시
                                if (item.isFavorite) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Representative",
                                        tint = Color(0xFF7C4DFF), // 보라색
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    )
                                }
                            }

                            // [B] 중앙 텍스트 (이름)
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                modifier = Modifier.align(Alignment.CenterStart)
                            )

                            // [C] 하단 정보 (아이콘 + 카운트 등)
                            Row(
                                modifier = Modifier.align(Alignment.BottomStart),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WavingHand, // 손 모양 아이콘 (임시)
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "동작", // 임시 텍스트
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