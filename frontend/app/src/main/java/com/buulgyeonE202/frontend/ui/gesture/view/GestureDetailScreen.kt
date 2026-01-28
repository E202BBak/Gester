package com.buulgyeonE202.frontend.ui.gesture.view

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.gesture.component.GestureActionItemCard
import com.buulgyeonE202.frontend.ui.gesture.viewmodel.GestureViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GestureDetailScreen(
    navController: NavController,
    mappingId: Int,
    onAddClick: () -> Unit,
    viewModel: GestureViewModel = hiltViewModel()
) {
    // 1. 상태 구독 (상세 아이템 리스트 및 프리셋 제목)
    val detailItems by viewModel.mappingDetailItems.collectAsState()
    val presetTitle by viewModel.presetTitle.collectAsState()

    // 2. 화면 진입 시 데이터 요청 (3.3 상세 조회 API)
    LaunchedEffect(mappingId) {
        viewModel.fetchMappingDetail(mappingId)
    }

    // 3. 카테고리 그룹화 (데이터가 있을 때만 연산)
    val groupedItems = remember(detailItems) {
        detailItems.groupBy { it.category }
    }

    ScrollableScreenTemplate(
        title = presetTitle.ifEmpty { "프리셋 상세" },
        onBackClick = { navController.popBackStack() },
        actions = {
            IconButton(onClick = onAddClick) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color.Black)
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
        // 전체 배경색을 위해 LazyColumn에 배경 지정
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5)),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (detailItems.isEmpty()) {
                item {
                    // 데이터가 없을 때 중앙 정렬을 위해 fillParentMaxSize 사용
                    Box(
                        modifier = Modifier.fillParentMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("등록된 기능이 없습니다.", color = Color.Gray)
                            Text("+ 버튼을 눌러 기능을 추가해보세요!", color = Color.LightGray, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                // 4. 카테고리별 그룹화 리스트 출력
                groupedItems.forEach { (category, items) ->
                    item(key = category) { // 카테고리 헤더
                        Text(
                            text = category,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 4.dp)
                        )
                    }

                    items(items, key = { it.id }) { item -> // 해당 카테고리의 기능 카드들
                        GestureActionItemCard(
                            action = item,
                            onClick = {
                                // TODO: 클릭 시 수정 혹은 삭제 팝업 로직 추가 가능
                            }
                        )
                    }
                }
            }
        }
    }
}