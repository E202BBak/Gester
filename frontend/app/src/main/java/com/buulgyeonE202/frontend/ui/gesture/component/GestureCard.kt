package com.buulgyeonE202.frontend.ui.gesture.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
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
    // 🔥 [수정 중요] 물음표(?)를 붙여서 null을 받을 수 있게 변경해야 합니다!
    onLongClick: (() -> Unit)? = null,
    onFavoriteClick: () -> Unit,
    dragModifier: Modifier = Modifier
) {
    val borderColor = if (isEditMode && item.isSelected) Color(0xFF7C4DFF) else Color.Transparent

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .border(2.dp, borderColor, RoundedCornerShape(24.dp))
            .then(dragModifier)
            .combinedClickable(
                onClick = onClick,
                // 🔥 [확인] 여기에도 null이 전달될 수 있어야 합니다.
                onLongClick = onLongClick
            )
            .padding(16.dp)
    ) {
        // ... (내부 코드는 그대로 두시면 됩니다) ...

        if (isEditMode) {
            Icon(
                imageVector = if (item.isSelected) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                contentDescription = "Select",
                tint = if (item.isSelected) Color(0xFF7C4DFF) else Color.Gray,
                modifier = Modifier.align(Alignment.TopStart).size(24.dp)
            )
            Icon(
                imageVector = Icons.Default.UnfoldMore,
                contentDescription = "Move",
                tint = Color.LightGray,
                modifier = Modifier.align(Alignment.TopEnd).size(24.dp)
            )
        } else {
            if (item.isFavorite) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Favorite",
                    tint = Color(0xFF7C4DFF),
                    modifier = Modifier.align(Alignment.TopEnd).combinedClickable(onClick = onFavoriteClick)
                )
            }
        }

        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
            color = Color.Black,
            modifier = Modifier.align(Alignment.CenterStart)
        )

        Row(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.WavingHand, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "${item.count}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}