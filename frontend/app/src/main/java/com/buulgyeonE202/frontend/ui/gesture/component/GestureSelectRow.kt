package com.buulgyeonE202.frontend.ui.gesture.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.decode.GifDecoder
import com.buulgyeonE202.frontend.ui.theme.White

// ... imports 동일

@Composable
fun GestureSelectRow(
    title: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    imageUrl: Any? = null,
    placeholderIcon: ImageVector = Icons.Default.TouchApp
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            // 글이 길어지면 아이콘들이 위쪽에 붙는 게 예쁠 수 있습니다.
            // 그럴 땐 Alignment.Top 으로 바꾸세요. 지금은 중앙 정렬입니다.
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. 이미지 영역 (동일)
            Box(
                modifier = Modifier
                    .size(48.dp) // 배경 크기
                    .clip(RoundedCornerShape(12.dp)) // 살짝 둥근 사각형 (원형은 CircleShape)
                    .background(White), // 여기가 핵심: 하얀 배경 추가
                contentAlignment = Alignment.Center
            ) {
                if (imageUrl != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(imageUrl) // 여기서 R.drawable.xxx (GIF)가 들어옴
                            .decoderFactory(GifDecoder.Factory()) // GIF 재생을 위한 디코더
                            .build(),
                        contentDescription = "Gesture GIF",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                } else {
                    Icon(
                        imageVector = placeholderIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 2. 텍스트 영역
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                // 설명 텍스트
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,

                    // 1. 줄 간격 확보 (여러 줄이 되면 겹쳐 보일 수 있음)
                    lineHeight = 18.sp,
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // 3. 체크 박스 (동일)
            Icon(
                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}