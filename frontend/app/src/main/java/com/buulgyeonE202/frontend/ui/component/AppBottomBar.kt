package com.buulgyeonE202.frontend.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt // 🔥 카메라 아이콘 추가
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.theme.*

// ==========================================
// 1. 메인 하단바 (화면 이동용)
// ==========================================
@Composable
fun MainBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    uiRotation: Float = 0f
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.background
    ) {
        val items = listOf(
            Triple("gesture_home", Icons.Default.WavingHand, "Gesture"),
            Triple("camera", Icons.Default.CameraAlt, "Camera"),
            Triple("setting", Icons.Default.Settings, "Setting")
        )

        items.forEach { (route, icon, label) ->
            val isSelected = currentRoute == route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(route) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent,
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    // ✅ 미선택 탭: 엄청 연하게 (0.3f 적용)
                    unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
            )
        }
    }
}

@Composable
fun EditBottomBar(
    onSelectClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.background
    ) {
        NavigationBarItem(
            selected = false,
            onClick = onSelectClick,
            icon = { Icon(Icons.Default.Star, contentDescription = "Save") },
            label = { Text("Favorite") },
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = MaterialTheme.colorScheme.primary,
                unselectedTextColor = MaterialTheme.colorScheme.primary
            )
        )
        NavigationBarItem(
            selected = false,
            onClick = onRenameClick,
            icon = { Icon(Icons.Default.Edit, contentDescription = "Rename") },
            label = { Text("Rename") },
            colors = NavigationBarItemDefaults.colors(
                // 🟢 검정 고정 대신 테마 텍스트 컬러 사용
                unselectedIconColor = MaterialTheme.colorScheme.onSurface,
                unselectedTextColor = MaterialTheme.colorScheme.onSurface
            )
        )
        NavigationBarItem(
            selected = false,
            onClick = onDeleteClick,
            icon = { Icon(Icons.Default.Delete, contentDescription = "Delete") },
            label = { Text("Delete") },
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = MaterialTheme.colorScheme.error,
                unselectedTextColor = MaterialTheme.colorScheme.error
            )
        )
    }
}