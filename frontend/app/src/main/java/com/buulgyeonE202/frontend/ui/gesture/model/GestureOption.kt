package com.buulgyeonE202.frontend.ui.gesture.model

import com.buulgyeonE202.frontend.R

data class GestureOption(
    val id: Int,
    val name: String,
    val description: String
) {
    val imageRes: Int
        get() = when (id) {
            // [기존 DB ID 순서 1~14]
            1 -> R.drawable.ic_gesture_closed_fist          // 주먹 쥐기
            2 -> R.drawable.ic_gesture_curve_palm           // 손바닥 구부리기 (ID 주의: 3이 아니라 2)
            3 -> R.drawable.ic_gesture_iloveyou             // 사랑해
            4 -> R.drawable.ic_gesture_okay                 // 오케이
            5 -> R.drawable.ic_gesture_pinky_90             // 새끼손가락 90도
            6 -> R.drawable.ic_gesture_pointing_up          // 검지 올리기
            7 -> R.drawable.ic_gesture_victory              // 브이
            8 -> R.drawable.ic_gesture_victory_90           // 브이 90도
            9 -> R.drawable.ic_gesture_call_hand            // 전화 모양
            10 -> R.drawable.ic_gesture_dial_turn           // 다이얼 돌리기
            11 -> R.drawable.ic_gesture_chopsticks_vertical // 젓가락 세로
            12 -> R.drawable.ic_gesture_chopsticks_horizontal // 젓가락 가로
            13 -> R.drawable.ic_gesture_90_iloveyou           // 11자
            14 -> R.drawable.ic_gesture_90_iloveyou              // 잼잼

            // [DB에 없는 제스처들 (임시 제외)]
            // Open_Palm, Nieun_Pose, Number_4, Rabbit_Pose 등은
            // 현재 서버 DB에 ID가 할당되지 않았으므로 제외하거나 기본값 처리

            // [예외 처리]
            else -> R.drawable.ic_gesture_90_iloveyou // 기본 아이콘
        }
}