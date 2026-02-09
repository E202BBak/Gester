// GestureActionItemCard.kt

package com.buulgyeonE202.frontend.ui.gesture.component

import androidx.compose.foundation.ExperimentalFoundationApi // ✅ 추가
import androidx.compose.foundation.combinedClickable // ✅ 추가
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buulgyeonE202.frontend.ui.gesture.model.GestureDetailItem

@OptIn(ExperimentalFoundationApi::class) // ✅ combinedClickable 사용을 위해 필요
@Composable
fun GestureActionItemCard(
    action: GestureDetailItem,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(
            // 🟢 수정: surface 대신 배경보다 한 단계 밝은 surfaceVariant 사용
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = action.actionName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    // 🟢 수정: onSurface 보다는 onSurfaceVariant가 가독성에 더 좋을 수 있습니다.
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = action.description,
                    fontSize = 14.sp,
                    // 🟢 수정: 보조 텍스트용 onSurfaceVariant 사용
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isEditMode) {
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "삭제",
                        // 🟢 수정: 하드코딩된 LightGray 대신 테마의 error 컬러나 outline 사용
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}