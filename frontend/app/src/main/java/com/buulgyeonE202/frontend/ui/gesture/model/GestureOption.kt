package com.buulgyeonE202.frontend.ui.gesture.model

import com.buulgyeonE202.frontend.R

data class GestureOption(
    val id: Int,
    val name: String,       // 서버에서 오는 한글 이름 (예: "손 들기")
    val description: String
) {
    // 제스처 이름에 맞춰 아이콘 매핑
    val imageRes: Int
        get() = when (name) {
            "손 들기" -> R.drawable.ic_gesture_ok // TODO: 손 들기 아이콘 (ic_hand_raise)
            "왼쪽 스와이프" -> R.drawable.ic_gesture_palm // TODO: 왼쪽 화살표 (ic_swipe_left)
            "오른쪽 스와이프" -> R.drawable.ic_gesture_point // TODO: 오른쪽 화살표 (ic_swipe_right)
            "주먹 쥐기" -> R.drawable.ic_gesture_victory // TODO: 주먹 아이콘 (ic_fist)
            "손바닥 펴기" -> R.drawable.ic_gesture_ok // TODO: 손바닥 아이콘 (ic_palm)
            "양손 들기" -> R.drawable.ic_gesture_palm // TODO: 양손 아이콘 (ic_hands_up)

            else -> R.drawable.ic_gesture_point// 기본값
        }
}