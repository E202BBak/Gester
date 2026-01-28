package com.buulgyeonE202.frontend.ui.gesture.view

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow

import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.DpOffset
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

// 🔥 [수정 1] 새로운 데이터 모델 import
import com.buulgyeonE202.frontend.data.model.response.preset.PresetItem
import com.buulgyeonE202.frontend.ui.component.CustomPopupContainer
import com.buulgyeonE202.frontend.ui.component.CustomPopupMenuItem
import com.buulgyeonE202.frontend.ui.gesture.model.GestureItem

import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureHomeViewModel
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.component.EditBottomBar
import com.buulgyeonE202.frontend.ui.gesture.component.GestureCard

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GestureHomeScreen(
    navController: NavController,
    viewModel: GestureHomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.errorEvent.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    // 1. 서버 데이터 구독
    val serverPresets by viewModel.presetList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // 화면이 Composition(구성)에 진입하자마자 즉시 데이터 로드
    LaunchedEffect(Unit) {
        viewModel.fetchPresets()
    }

    // 2. UI 갱신용 로컬 리스트
    var uiPresets by remember { mutableStateOf<List<PresetItem>>(emptyList()) }

    // 서버 데이터가 바뀌면 UI 리스트도 동기화 (단, 드래그 중이 아닐 때만)
    LaunchedEffect(serverPresets) {
        // 프리셋 제목 중복 제거 로직은 상황에 따라 결정 (지금은 그대로 다 보여줌)
        uiPresets = serverPresets
    }

    // 상태 관리
    var isEditMode by remember { mutableStateOf(false) }
    var isMenuExpanded by remember { mutableStateOf(false) }

    // 선택된 아이템 (PresetItem 타입)
    var selectedPreset by remember { mutableStateOf<PresetItem?>(null) }
    // 삭제 확인 팝업 상태 추가
    var showDeleteDialog by remember { mutableStateOf(false) }
    // 이름 변경 입력값
    var renameInput by remember { mutableStateOf("") }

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

    // 화면 진입 시 데이터 로드 (다른 화면에서 돌아올 때 갱신용)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.fetchPresets()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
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
                    CustomPopupContainer(
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false },
                        offset = DpOffset(x = 0.dp, y = 40.dp) // androidx.compose.ui.unit. 생략 가능
                    ) {
                        CustomPopupMenuItem(
                            text = "편집",
                            icon = Icons.Default.Edit,
                            onClick = {
                                isEditMode = true
                                isMenuExpanded = false
                            }
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (isEditMode) {
                EditBottomBar(
                    onSelectClick = {
                        // '대표 설정' 버튼 클릭 시 (Save 아이콘 사용 중)
                        selectedPreset?.let { preset ->
                            viewModel.setRepresentative(preset.presetId)
                            isEditMode = false
                            selectedPreset = null
                        }
                    },
                    onRenameClick = {
                        selectedPreset?.let { preset ->
                            val encodedName = java.net.URLEncoder.encode(preset.title, "UTF-8")
                            navController.navigate("gesture_name_edit/${preset.presetId}/$encodedName")
                        }
                    },
                    onDeleteClick = {
                        selectedPreset?.let { preset ->
                            viewModel.deletePreset(preset.presetId)
                            isEditMode = false
                            selectedPreset = null
                        }
                    }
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
            if (isLoading && uiPresets.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = com.buulgyeonE202.frontend.ui.theme.Primary500)
                }
            } else if (uiPresets.isEmpty()) {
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
                    items(uiPresets, key = { it.presetId }) { item -> // 키값을 유니크한 ID로 변경

                        val isSelected = (selectedPreset?.presetId == item.presetId)

                        val isDragging = (uiPresets.indexOf(item) == draggingItemIndex)
                        val elevation by animateDpAsState(if (isDragging) 8.dp else 0.dp)
                        val scale by animateFloatAsState(if (isDragging) 1.05f else 1f)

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

                                        val targetItem = gridState.layoutInfo.visibleItemsInfo.find { gridItem ->
                                            centerX.toInt() in gridItem.offset.x..(gridItem.offset.x + gridItem.size.width) &&
                                                    centerY.toInt() in gridItem.offset.y..(gridItem.offset.y + gridItem.size.height)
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
                                        // TODO: 순서 변경 API 호출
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
                            // UI 표시용 모델로 변환
                            val gestureItem = GestureItem(
                                id = item.presetId,
                                title = item.title,
                                count = item.gestureCount, // 서버가 준 갯수 사용
                                isFavorite = item.isRepresentative,
                                isSelected = isSelected
                            )

                            // 카드 컴포넌트 호출
                            GestureCard(
                                item = gestureItem,
                                isEditMode = isEditMode,
                                onClick = {
                                    if (isEditMode) {
                                        selectedPreset = if (isSelected) null else item
                                    } else {
                                        val encodedTitle = java.net.URLEncoder.encode(item.title, "UTF-8")
                                        navController.navigate("gesture_detail/${item.presetId}/$encodedTitle")
                                    }
                                },
                                onLongClick = if (isEditMode) null else {
                                    {
                                        isEditMode = true
                                        selectedPreset = null
                                    }
                                },
                                onFavoriteClick = {
                                    viewModel.setRepresentative(item.presetId)
                                },
                                dragModifier = dragModifier
                            )
                        }
                    }
                }
            }
        }
    }
}