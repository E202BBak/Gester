package com.buulgyeonE202.frontend.ui.gesture.model // 패키지 위치 확인 필요
import com.buulgyeonE202.frontend.R

data class GestureOption(
    val id: Int,
    val code: String,       // 예: "POINT", "VICTORY"
    val name: String,       // 예: "검지 제스처"
    val description: String // 예: "검지 손가락을 펴서..."
) {
    // 🔥 [핵심] 서버가 준 코드("POINT")를 보고 -> 내 앱의 이미지(R.drawable.xxx)로 바꿔주는 함수
    val imageRes: Int
        get() = when (code) {
            "POINT" -> android.R.drawable.ic_menu_camera   // 실제 프로젝트의 R.drawable.ic_point 등으로 교체하세요
            "VICTORY" -> android.R.drawable.ic_menu_gallery // R.drawable.ic_victory
            "OK" -> android.R.drawable.ic_menu_manage       // R.drawable.ic_ok
            "PALM" -> android.R.drawable.ic_menu_send       // R.drawable.ic_palm
            else -> android.R.drawable.ic_delete            // 기본값
        }
}