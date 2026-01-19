package com.buulgyeonE202.frontend.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScrollableScreenTemplate(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val density = LocalDensity.current

    // 1. 높이 설정
    val expandedHeight = 300.dp
    val collapsedHeight = 80.dp

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val maxOffset = with(density) { (expandedHeight - collapsedHeight).toPx() }

    SideEffect {
        if (scrollBehavior.state.heightOffsetLimit != -maxOffset) {
            scrollBehavior.state.heightOffsetLimit = -maxOffset
        }
    }

    val offset = scrollBehavior.state.heightOffset
    val fraction = if (maxOffset != 0f) ((-offset) / maxOffset).coerceIn(0f, 1f) else 0f

    // 2. 애니메이션 변수
    val titleSize = androidx.compose.ui.unit.lerp(48.sp, 24.sp, fraction)

    // 타이틀 X축: 중앙(0f) -> 왼쪽 끝(-0.95f)
    val titleBiasX = androidx.compose.ui.util.lerp(0f, -0.95f, fraction)

    // Y축: 중앙(0f) 유지
    // 박스 자체가 패딩 때문에 아래로 내려갔으므로, 내용은 박스 안에서 중앙 정렬.
    val titleBiasY = 0f

    // 아이콘 Y축: 바닥(1f) -> 중앙(0f)
    val iconBiasY = androidx.compose.ui.util.lerp(1f, 0f, fraction)

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color(0xFFF5F5F5),

        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(expandedHeight + with(density) { offset.toDp() })
                    .background(Color(0xFFF5F5F5))
                    .padding(horizontal = 16.dp)
                    .padding(top = 24.dp)
            ) {
                // [A] 타이틀
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = BiasAlignment(titleBiasX, titleBiasY)
                ) {
                    Text(
                        text = title,
                        fontSize = titleSize,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.Black
                    )
                }

                // [B] 액션 버튼
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = BiasAlignment(1f, iconBiasY)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        actions()
                    }
                }

                // [C] 뒤로가기 버튼
                if (onBackClick != null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        // 뒤로가기 버튼도 같은 라인에 맞추기 위해 중앙(-1, 0) 또는 상단(-1, -1) 조정
                        contentAlignment = Alignment.TopStart
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                }
            }
        },
        bottomBar = bottomBar
    ) { paddingValues ->
        content(paddingValues)
    }
}

@Composable
fun BaseCardTemplate(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        content()
    }
}