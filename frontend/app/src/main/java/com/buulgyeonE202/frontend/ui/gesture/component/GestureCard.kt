// ui/gesture/component/GestureCard.kt
package com.buulgyeonE202.frontend.ui.gesture.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buulgyeonE202.frontend.ui.gesture.model.GestureItem

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GestureCard(
    item: GestureItem,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    // 드래그 핸들용 수정자 (기본값은 빈 수정자)
    dragModifier: Modifier = Modifier
) {
    // 카드 테두리: 편집모드이면서 선택되었을 때 보라색 테두리 (선택사항)
    val borderColor = if (isEditMode && item.isSelected) Color(0xFF7C4DFF) else Color.Transparent

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .border(2.dp, borderColor, RoundedCornerShape(24.dp)) // 선택 시 테두리 효과
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(16.dp)
    ) {
        // =================================================
        // 상단 아이콘 영역 (모드에 따라 다름)
        // =================================================
        if (isEditMode) {
            // [편집 모드] 좌측 상단: 체크박스 (동그라미)
            Icon(
                imageVector = if (item.isSelected) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                contentDescription = "Select",
                tint = if (item.isSelected) Color(0xFF7C4DFF) else Color.Gray,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(24.dp)
            )

            // [편집 모드] 우측 상단: 순서 변경 핸들 (화살표)
            Icon(
                imageVector = Icons.Default.UnfoldMore,
                contentDescription = "Move",
                tint = Color.Gray,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(24.dp)
                    .then(dragModifier) // 여기서 드래그 기능을 붙인다
            )
        } else {
            // [일반 모드] 우측 상단: 즐겨찾기 별표
            if (item.isFavorite) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Favorite",
                    tint = Color(0xFF7C4DFF),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .combinedClickable(onClick = onFavoriteClick)
                )
            }
        }

        // =================================================
        // 공통 영역 (제목, 카운트)
        // =================================================
        // 제목 (중앙 좌측)
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            ),
            color = Color.Black,
            modifier = Modifier.align(Alignment.CenterStart)
        )

        // 하단 정보 (손 아이콘 + 개수)
        Row(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.WavingHand,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${item.count}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}