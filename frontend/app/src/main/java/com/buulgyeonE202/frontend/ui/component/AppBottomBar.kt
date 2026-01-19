package com.buulgyeonE202.frontend.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController

// ==========================================
// 1. 메인 하단바 (화면 이동용)
// ==========================================
@Composable
fun MainBottomBar(
    currentRoute: String, // 현재 보고 있는 화면이 어디인지
    onNavigate: (String) -> Unit // 탭 클릭 시 이동 로직
) {
    NavigationBar(
        containerColor = Color(0xFFF5F5F5) // 배경색 (회색 톤)
    ) {
        // 1-1. Gesture 탭
        NavigationBarItem(
            selected = currentRoute == "gesture_home",
            onClick = { onNavigate("gesture_home") },
            icon = { Icon(Icons.Default.WavingHand, contentDescription = "Gesture") },
            label = { Text("Gesture") },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = Color.Transparent, // 선택됐을 때 배경 둥근 원 없애기 (디자인에 따라 조절)
                selectedIconColor = Color.Black,
                selectedTextColor = Color.Black,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
        // 1-2. Videos 탭
        NavigationBarItem(
            selected = currentRoute == "videos",
            onClick = { onNavigate("videos") },
            icon = { Icon(Icons.Default.VideoLibrary, contentDescription = "Videos") },
            label = { Text("Videos") },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = Color.Transparent,
                selectedIconColor = Color.Black,
                selectedTextColor = Color.Black,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
        // 1-3. Setting 탭
        NavigationBarItem(
            selected = currentRoute == "setting",
            onClick = { onNavigate("setting") },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Setting") },
            label = { Text("Setting") },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = Color.Transparent,
                selectedIconColor = Color.Black,
                selectedTextColor = Color.Black,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
    }
}

// ==========================================
// 2. 편집 하단바 (기능 실행용)
// ==========================================
@Composable
fun EditBottomBar(
    onSelectClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    NavigationBar(
        containerColor = Color(0xFFF5F5F5)
    ) {
        // 2-1. Select (즐겨찾기/선택) - Star 아이콘
        NavigationBarItem(
            selected = false, // 편집 버튼은 '상태'가 아니라 '클릭'용이므로 항상 false
            onClick = onSelectClick,
            icon = { Icon(Icons.Default.Star, contentDescription = "Select") },
            label = { Text("Select") },
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = Color.Black, // 항상 활성화된 색상처럼 보이게
                unselectedTextColor = Color.Black
            )
        )
        // 2-2. Rename - Edit(연필) 아이콘
        NavigationBarItem(
            selected = false,
            onClick = onRenameClick,
            icon = { Icon(Icons.Default.Edit, contentDescription = "Rename") },
            label = { Text("Rename") },
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = Color.Black,
                unselectedTextColor = Color.Black
            )
        )
        // 2-3. Delete - Trash(휴지통) 아이콘
        NavigationBarItem(
            selected = false,
            onClick = onDeleteClick,
            icon = { Icon(Icons.Default.Delete, contentDescription = "Delete") },
            label = { Text("Delete") },
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = Color.Black,
                unselectedTextColor = Color.Black
            )
        )
    }
}

