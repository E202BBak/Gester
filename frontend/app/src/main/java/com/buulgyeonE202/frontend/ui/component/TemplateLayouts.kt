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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle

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

    val expandedHeight = 300.dp
    val collapsedHeight = 60.dp

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val maxOffset = with(density) { (expandedHeight - collapsedHeight).toPx() }

    SideEffect {
        if (scrollBehavior.state.heightOffsetLimit != -maxOffset) {
            scrollBehavior.state.heightOffsetLimit = -maxOffset
        }
    }

    val offset = scrollBehavior.state.heightOffset
    val fraction = if (maxOffset != 0f) ((-offset) / maxOffset).coerceIn(0f, 1f) else 0f

    val titleSize = androidx.compose.ui.unit.lerp(48.sp, 24.sp, fraction)
    val titleBiasX = androidx.compose.ui.util.lerp(0f, -1f, fraction)
    val titleBiasY = androidx.compose.ui.util.lerp(0f, 1f, fraction)

    // 뒤로가기 버튼이 있을 때 타이틀을 오른쪽으로 밀어주는 거리 (버튼 크기인 48dp 만큼)
    val titleXOffset = if (onBackClick != null) {
        androidx.compose.ui.unit.lerp(0.dp, 48.dp, fraction)
    } else {
        0.dp
    }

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
                    .padding(bottom = 4.dp) // 하단 여백 살짝 조정
            ) {
                // [A] 뒤로가기 버튼
                if (onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                }

                // [B] 타이틀
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = titleXOffset),
                    contentAlignment = BiasAlignment(titleBiasX, titleBiasY)
                ) {
                    // 🔥 [해결] 글자가 잘리지 않도록 상자 높이를 60dp로 키웁니다.
                    Box(
                        modifier = Modifier
                            .height(60.dp)
                            .wrapContentWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = title,
                            fontSize = titleSize,
                            lineHeight = titleSize, // 줄 간격 강제 조절
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Visible, // 잘림 대신 보이기 허용
                            color = Color.Black,
                            style = androidx.compose.ui.text.TextStyle(
                                platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                                    includeFontPadding = false // 불필요한 위아래 패딩 제거
                                )
                            )
                        )
                    }
                }

                // [C] 액션 버튼 (타이틀 60dp 상자와 중앙을 맞추기 위해 높이 지정)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .height(60.dp), // 타이틀 상자 높이와 통일하여 수직 중앙 정렬
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    actions()
                }
            }
        },
        bottomBar = bottomBar
    ) { paddingValues ->
        content(paddingValues)
    }
}

@Composable
fun GestureMoreMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    // 기본 DropdownMenu의 스타일 제약을 벗어나기 위해 팝업 속성을 직접 제어합니다.
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = Modifier
            .width(210.dp) // 이미지 비율에 맞게 너비 확장
            .background(Color.Transparent) // 배경을 투명하게 하고 내부에서 그림자/라운드 처리
            .padding(top = 8.dp)
    ) {
        // 메뉴 전체를 감싸는 커스텀 컨테이너 (이미지의 큰 라운드 24dp 적용)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            tonalElevation = 0.dp, // 기본 보라색 톤 제거
            shadowElevation = 8.dp, // 이미지처럼 부드러운 그림자
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                // 1. 편집 항목
                DropdownMenuItem(
                    text = {
                        Text(
                            "편집",
                            fontSize = 17.sp, // 이미지처럼 큼직한 폰트
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_menu_edit),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = Color.DarkGray
                        )
                    },
                    onClick = {
                        onEditClick()
                        onDismissRequest()
                    },
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp)
                )

                // 2. 구분선 (이미지처럼 얇고 연하게)
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.8.dp,
                    color = Color(0xFFF5F5F5)
                )

                // 3. 삭제 항목
                DropdownMenuItem(
                    text = {
                        Text(
                            "삭제",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFEB5757) // 이미지의 선명한 레드
                        )
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_menu_delete),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = Color(0xFFEB5757)
                        )
                    },
                    onClick = {
                        onDeleteClick()
                        onDismissRequest()
                    },
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp)
                )
            }
        }
    }
}

// ... BaseCardTemplate (기존 유지)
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