package com.buulgyeonE202.frontend.data.local

import com.buulgyeonE202.frontend.data.model.response.action.ActionItem
import com.buulgyeonE202.frontend.data.model.response.gesture.GestureResponseItem
import com.buulgyeonE202.frontend.data.model.response.mapping.MappingDetailData
import com.buulgyeonE202.frontend.data.model.response.mapping.MappingDetailItem
import com.buulgyeonE202.frontend.data.model.response.preset.PresetItem

object OfflineData {
    val defaultPresetList = listOf(
        PresetItem(
            presetId = 9999,
            orderIndex = 0,
            title = "오프라인 기본 모드",
            isRepresentative = true,
            gestureCount = 10 // 매핑된 개수
        )
    )

    // 오프라인 데이터는 우리가 직접 카테고리를 적어줘야 합니다!
    val defaultMappingDetail = MappingDetailData(
        mappingId = 9999,
        title = "Default",
        category = "기본",
        mappingItems = listOf(
            // --- PPT 제어 ---
            MappingDetailItem(1, 2, "다음 슬라이드", "현재 슬라이드에서 다음 슬라이드로 이동", "PPT 제어", 6, "새끼손가락 횡방향 포즈"),
            MappingDetailItem(2, 3, "이전 슬라이드", "현재 슬라이드에서 이전 슬라이드로 이동", "PPT 제어", 11, "니은 포즈"),
            MappingDetailItem(3, 1, "프레젠테이션 시작", "첫 슬라이드를 시작하고 프레젠테이션 쇼를 시작", "PPT 제어", 9, "브이 횡방향 포즈"),
            MappingDetailItem(4, 8, "영상 재생/일시정지", "영상 재생/일시정지", "PPT 제어", 12, "숫자 4 포즈"),
            // --- WIN 제어 ---
            MappingDetailItem(5, 9, "화면 이동 (오른쪽)", "운영체제의 데스크톱 화면을 우로 전환", "WIN", 5, "오케이 포즈"),
            MappingDetailItem(6, 10, "화면 이동 (왼쪽)", "운영체제의 데스크톱 화면을 좌로 전환", "WIN", 1, "주먹 포즈")
        )
    )

    // AppDatabase와 동일한 14개 제스처
    val gestureList = listOf(
        GestureResponseItem(1, "주먹 포즈", "ID_CLOSED_FIST", false),
        GestureResponseItem(2, "하이파이브 포즈", "ID_OPEN_PALM", false),
        GestureResponseItem(3, "어흥 포즈", "ID_CURVE_PALM", false),
        GestureResponseItem(4, "사랑해 수어 횡방향 포즈", "ID_ILOVEYOU", false),
        GestureResponseItem(5, "오케이 포즈", "ID_OKAY", false),
        GestureResponseItem(6, "새끼손가락 횡방향 포즈", "ID_PINKY_90", false),
        GestureResponseItem(7, "숫자 1 포즈", "ID_POINTING_UP", false),
        GestureResponseItem(8, "브이 포즈", "ID_VICTORY", false),
        GestureResponseItem(9, "브이 횡방향 포즈", "ID_VICTORY_90", false),
        GestureResponseItem(10, "약속 포즈", "ID_CALL_HAND", false),
        GestureResponseItem(11, "니은 포즈", "ID_NIEUN_POSE", false),
        GestureResponseItem(12, "숫자 4 포즈", "ID_NUMBER_4", false),
        GestureResponseItem(13, "토끼 횡방향 포즈", "ID_RABBIT_POSE", false),
        GestureResponseItem(14, "다이얼 회전 포즈", "ID_DIAL_TURN", false),
        GestureResponseItem(15, "숫자 2 포즈", "ID_CHOPSTICKS_VERTICAL", false),
        GestureResponseItem(16, "숫자 2 횡방향 포즈", "ID_CHOPSTICKS_HORIZONTAL", false),
        GestureResponseItem(17, "잼잼 포즈", "ID_JAMJAM", false)
    )

    // AppDatabase와 동일한 11개 액션 (카테고리 포함)
    val actionList = listOf(
        ActionItem(1, "프레젠테이션 시작", "첫 슬라이드 시작", "PPT 제어"),
        ActionItem(2, "다음 슬라이드", "다음 페이지 이동", "PPT 제어"),
        ActionItem(3, "이전 슬라이드", "이전 페이지 이동", "PPT 제어"),
        ActionItem(4, "첫 슬라이드로 이동", "맨 처음으로 이동", "PPT 제어"),
        ActionItem(5, "화면 암전", "화면을 검게 가림", "PPT 제어"),
        ActionItem(6, "화면 백색", "화면을 하얗게 가림", "PPT 제어"),
        ActionItem(7, "프레젠테이션 종료", "쇼 종료", "PPT 제어"),
        ActionItem(8, "영상 재생/일시정지", "미디어 컨트롤", "PPT 제어"),
        ActionItem(9, "가상 데스크탑 전환", "오른쪽 화면으로 이동", "PC 제어"),
        ActionItem(10, "기본 데스크탑 전환", "왼쪽 화면으로 이동", "PC 제어")
    )
}