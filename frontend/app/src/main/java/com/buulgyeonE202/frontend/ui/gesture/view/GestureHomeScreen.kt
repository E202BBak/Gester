package com.buulgyeonE202.frontend.ui.gesture.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow

// 데이터 모델 (사용자님이 주신 뷰모델에 맞춤: PresetSaveRequest)
import com.buulgyeonE202.frontend.data.model.request.auth.PresetSaveRequest
import com.buulgyeonE202.frontend.ui.gesture.model.GestureItem

// 뷰모델 (gesture 패키지)
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureHomeViewModel

// 컴포넌트
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.component.EditBottomBar
import com.buulgyeonE202.frontend.ui.component.CustomPopupMenu
import com.buulgyeonE202.frontend.ui.component.CustomPopupMenuItem
import com.buulgyeonE202.frontend.ui.gesture.component.GestureCard

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GestureHomeScreen(
    navController: NavController,
    viewModel: GestureHomeViewModel = hiltViewModel()
) {
    // 1. 서버 데이터 구독 (초기값 설정으로 에러 방지)
    val serverPresets by viewModel.serverPresets.collectAsState(initial = emptyList())

    // 2. UI 갱신용 로컬 리스트
    var uiPresets by remember { mutableStateOf<List<PresetSaveRequest>>(emptyList()) }

    LaunchedEffect(serverPresets) {
        uiPresets = serverPresets.distinctBy { it.name }
    }

    // 상태 관리
    var isEditMode by remember { mutableStateOf(false) }
    var isMenuExpanded by remember { mutableStateOf(false) }

    // 🔥 [핵심] 단일 선택 변수
    var selectedPreset by remember { mutableStateOf<PresetSaveRequest?>(null) }

    // ==========================================
    // ✋ 드래그 앤 드롭 상태 관리
    // ==========================================
    val gridState = rememberLazyGridState()
    var draggingItemIndex by remember { mutableStateOf<Int?>(null) }
    var draggingItemOffset by remember { mutableStateOf(Offset.Zero) }

    val scrollChannel = remember { Channel<Float>(Channel.UNLIMITED) }
    LaunchedEffect(scrollChannel) {
        scrollChannel.receiveAsFlow().collectLatest { scrollAmount ->
            gridState.scrollBy(scrollAmount)
        }
    }

    fun moveItem(from: Int, to: Int) {
        val fromItem = uiPresets.getOrNull(from) ?: return
        val toItem = uiPresets.getOrNull(to) ?: return
        if (fromItem == toItem) return

        val newList = uiPresets.toMutableList()
        newList.removeAt(from)
        newList.add(to, fromItem)
        uiPresets = newList
    }

    // 편집 모드 종료 시 초기화
    BackHandler(enabled = isEditMode) {
        isEditMode = false
        selectedPreset = null
    }

    // 데이터 로드
    LaunchedEffect(Unit) {
        viewModel.fetchUserPresets()
    }

    ScrollableScreenTemplate(
        title = "Gesture",
        onBackClick = null,
        actions = {
            if (!isEditMode) {
                IconButton(onClick = { navController.navigate("gesture_name_input") }) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.Black)
                }
                Box {
                    IconButton(onClick = { isMenuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.Black)
                    }
                    CustomPopupMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false },
                        offset = androidx.compose.ui.unit.DpOffset(x = 0.dp, y = 40.dp)
                    ) {
                        CustomPopupMenuItem(
                            text = "편집",
                            icon = Icons.Default.Edit,
                            onClick = { isEditMode = true; isMenuExpanded = false }
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (isEditMode) {
                EditBottomBar(
                    onSelectClick = {
                        // 'Save' 버튼 클릭 시
                        selectedPreset?.let { preset ->
                            preset.id?.let { id -> viewModel.setRepresentative(id) }
                            isEditMode = false
                            selectedPreset = null
                        }
                    },
                    onRenameClick = { },
                    onDeleteClick = { isEditMode = false; selectedPreset = null }
                )
            } else {
                MainBottomBar(currentRoute = "gesture_home", onNavigate = { route ->
                    if (route != "gesture_home") {
                        navController.navigate(route) {
                            popUpTo("gesture_home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                })
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
        ) {
            if (uiPresets.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "등록된 제스처가 없습니다.\n+ 버튼을 눌러 추가해보세요!",
                        color = Color.Gray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
                ) {
                    items(uiPresets, key = { it.name }) { item ->
                        val count = serverPresets.count { it.name == item.name }
                        val isSelected = (selectedPreset?.name == item.name)

                        val isDragging = (uiPresets.indexOf(item) == draggingItemIndex)
                        val elevation by animateDpAsState(if (isDragging) 8.dp else 0.dp)
                        val scale by animateFloatAsState(if (isDragging) 1.05f else 1f)

                        // 🔥 [핵심] 편집 모드일 때만 '꾹 눌러서 드래그' 감지
                        val dragModifier = if (isEditMode) {
                            Modifier.pointerInput(Unit) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingItemIndex = uiPresets.indexOf(item)
                                        draggingItemOffset = Offset.Zero
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        draggingItemOffset += dragAmount

                                        val currentDraggingIndex = draggingItemIndex ?: return@detectDragGesturesAfterLongPress
                                        val currentItem = gridState.layoutInfo.visibleItemsInfo.find { it.index == currentDraggingIndex } ?: return@detectDragGesturesAfterLongPress

                                        val centerX = currentItem.offset.x + draggingItemOffset.x + currentItem.size.width / 2f
                                        val centerY = currentItem.offset.y + draggingItemOffset.y + currentItem.size.height / 2f

                                        val targetItem = gridState.layoutInfo.visibleItemsInfo.find { item ->
                                            centerX.toInt() in item.offset.x..(item.offset.x + item.size.width) &&
                                                    centerY.toInt() in item.offset.y..(item.offset.y + item.size.height)
                                        }

                                        if (targetItem != null && targetItem.index != currentDraggingIndex) {
                                            moveItem(currentDraggingIndex, targetItem.index)
                                            draggingItemIndex = targetItem.index
                                            draggingItemOffset = Offset.Zero
                                        }
                                    },
                                    onDragEnd = {
                                        draggingItemIndex = null
                                        draggingItemOffset = Offset.Zero
                                        // TODO: 뷰모델에 순서 저장 함수가 있다면 여기서 호출하세요.
                                        // viewModel.onReorderFinished(uiPresets)
                                    },
                                    onDragCancel = {
                                        draggingItemIndex = null
                                        draggingItemOffset = Offset.Zero
                                    }
                                )
                            }
                        } else Modifier

                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    if (isDragging) {
                                        translationX = draggingItemOffset.x
                                        translationY = draggingItemOffset.y
                                    }
                                }
                                .zIndex(if (isDragging) 1f else 0f)
                                .shadow(elevation, RoundedCornerShape(24.dp))
                                .animateItemPlacement()
                        ) {
                            val gestureItem = GestureItem(
                                id = item.id?.hashCode() ?: 0,
                                title = item.name,
                                count = count,
                                isFavorite = item.isRepresentative,
                                isSelected = isSelected
                            )

                            // 카드 호출
                            GestureCard(
                                item = gestureItem,
                                isEditMode = isEditMode,
                                onClick = {
                                    if (isEditMode) {
                                        // 편집 모드: 클릭 시 선택 토글 (이미 선택된 것 누르면 해제)
                                        selectedPreset = if (isSelected) null else item
                                    } else {
                                        // 새로운 경로 (ID 기반 이동)
                                        // item.id가 String? 타입이므로 안전하게 처리
                                        item.id?.let { id ->
                                            navController.navigate("gesture_detail/$id")
                                        } ?: run {
                                            // ID가 없는 경우에 대한 예외 처리 (로그 등)
                                            android.util.Log.e("Navigation", "Error: Preset ID is null")
                                        }
                                    }
                                },
                                // 편집 모드에서는 롱클릭 이벤트를 꺼야(null) 드래그 감지기가 작동함
                                onLongClick = if (isEditMode) null else {
                                    {
                                        isEditMode = true
                                        selectedPreset = null // 편집 모드 진입 시 자동 선택 안 함
                                    }
                                },
                                onFavoriteClick = {
                                    item.id?.let { id -> viewModel.setRepresentative(id) }
                                },
                                dragModifier = dragModifier // 카드 전체에 드래그 감지기 적용
                            )
                        }
                    }
                }
            }
        }
    }
}