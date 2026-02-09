package com.buulgyeonE202.frontend.ui.gesture.view

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.navigation.NavController
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.gesture.component.GestureActionItemCard
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureViewModel
import com.buulgyeonE202.frontend.ui.theme.*
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GestureDetailScreen(
    navController: NavController,
    mappingId: Int,
    initialTitle: String, // MainActivity에서 받아온 이름
    onAddClick: () -> Unit,
    viewModel: GestureViewModel = hiltViewModel()
) {
    // 1. 받아온 이름 디코딩 (즉시 사용 가능)
    val decodedTitle = remember(initialTitle) {
        java.net.URLDecoder.decode(initialTitle, "UTF-8")
    }

    // 상태 구독
    val detailItems by viewModel.mappingDetailItems.collectAsState()
    val presetTitle by viewModel.presetTitle.collectAsState() // 서버에서 불러온 이름 (로딩 필요)
    val isLoading by viewModel.isLoading.collectAsState()
    val isEditMode by viewModel.isEditMode.collectAsState()

    // 1. 뒤로가기로 돌아왔을 때 신호를 감시 (remember로 감싸서 Compose 에러 해결)
    val refreshTimestampState = remember(navController.currentBackStackEntry) {
        navController.currentBackStackEntry
            ?.savedStateHandle
            ?.getStateFlow("refresh_timestamp", 0L)
    }

    // 2. StateFlow를 Compose 상태로 변환
    val refreshTimestamp by refreshTimestampState?.collectAsState() ?: remember { mutableStateOf(0L) }

    // 3. 신호가 감지되면(수정 직후) 1초 대기 후 새로고침
    LaunchedEffect(refreshTimestamp) {
        if (refreshTimestamp > 0L) {
            // 서버 DB 반영 시간을 고려해 1초 정도 기다렸다가 요청
            kotlinx.coroutines.delay(1000)

            viewModel.fetchMappingDetail(mappingId) // 데이터 다시 불러오기

            // 4. 신호 초기화 (중요: 그래야 다시 들어왔을 때 또 안 돕니다)
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.set("refresh_timestamp", 0L)
        }
    }

    BackHandler(enabled = isEditMode) {
        viewModel.setEditMode(false)
    }

    LaunchedEffect(mappingId) {
        viewModel.fetchMappingDetail(mappingId)
    }

    LaunchedEffect(refreshTimestamp) {
        if (refreshTimestamp > 0L) {
            // 1. 이미 돌고 있는 로딩이 있다면 기다림
            if (isLoading) return@LaunchedEffect

            // 2. 서버가 202를 줬으므로 1초만 확실히 대기
            kotlinx.coroutines.delay(1000)

            // 3. 데이터 로드
            viewModel.fetchMappingDetail(mappingId)

            // 4. 신호 초기화
            navController.currentBackStackEntry?.savedStateHandle?.set("refresh_timestamp", 0L)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // 저장 직후 대기 신호(timestamp)가 '없을 때만' 자동으로 불러옵니다.
                val currentTimestamp = navController.currentBackStackEntry?.savedStateHandle?.get<Long>("refresh_timestamp") ?: 0L
                if (!isLoading && currentTimestamp == 0L) {
                    viewModel.fetchMappingDetail(mappingId)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val groupedItems = remember(detailItems) {
        detailItems.groupBy { it.category }
    }

    val isOffline = viewModel.isOfflineMode

    ScrollableScreenTemplate(
        // 서버 데이터가 아직 없으면(로딩중이면) 넘겨받은 decodedTitle을 먼저 보여줌
        title = presetTitle.ifEmpty { decodedTitle },
        onBackClick = {
            if (isEditMode) {
                viewModel.setEditMode(false)
            } else {
                navController.popBackStack()
            }
        },
        actions = {
            if (!isEditMode && !isOffline) {
                IconButton(onClick = onAddClick) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.onBackground)
                }
            }
        },
        bottomBar = {
            MainBottomBar(
                currentRoute = "gesture_home",
                onNavigate = { route ->
                    if (route != "gesture_home") {
                        navController.navigate(route) {
                            popUpTo("gesture_home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    } else {
                        navController.popBackStack("gesture_home", inclusive = false)
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (isEditMode) viewModel.setEditMode(false)
                }
        ) {
            if (isLoading && detailItems.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Primary500
                )
            } else if (detailItems.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("등록된 기능이 없습니다.", color = Color.Gray)
                    Text("+ 버튼을 눌러 기능을 추가해보세요!", color = Color.LightGray, fontSize = 12.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    groupedItems.forEach { (category, items) ->
                        item(key = category) {
                            Text(
                                text = category,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 4.dp)
                            )
                        }

                        items(items, key = { it.id }) { item ->
                            GestureActionItemCard(
                                action = item,
                                isEditMode = isEditMode,
                                onClick = {
                                    if (isEditMode) {
                                        // 편집 중엔 클릭 무시
                                    } else {
                                        val encodedTitle = URLEncoder.encode(item.actionName, StandardCharsets.UTF_8.toString())
                                        val encodedDesc = URLEncoder.encode(item.description, StandardCharsets.UTF_8.toString())
                                        // 맨 뒤에 /${item.id} 추가 (수정할 항목의 ID 전달)
                                        navController.navigate("gesture_assignment/$mappingId/${item.actionId}/$encodedTitle/$encodedDesc/${item.gestureId}/${item.id}")
                                    }
                                },
                                // 3. 오프라인이면 롱클릭(편집모드 진입) 차단
                                onLongClick = {
                                    if (!isOffline) {
                                        viewModel.setEditMode(true)
                                    }
                                },
                                onDeleteClick = {
                                    viewModel.deleteItem(mappingId, item.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}