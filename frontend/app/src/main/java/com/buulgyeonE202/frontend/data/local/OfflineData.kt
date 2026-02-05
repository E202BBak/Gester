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
        title = "오프라인 기본 모드",
        category = "기본",
        mappingItems = listOf(
            // --- PPT 제어 ---
            MappingDetailItem(1, 1, "프레젠테이션 시작", "첫 슬라이드 시작 (F5)", "PPT 제어", 1, "주먹 쥐기"),
            MappingDetailItem(2, 2, "다음 슬라이드", "다음 페이지 이동 (→)", "PPT 제어", 2, "손바닥 펴기"),
            MappingDetailItem(3, 3, "이전 슬라이드", "이전 페이지 이동 (←)", "PPT 제어", 3, "사랑해(수화)"),
            MappingDetailItem(4, 4, "첫 슬라이드로 이동", "Home 키 입력", "PPT 제어", 4, "오케이"),
            MappingDetailItem(5, 5, "화면 암전", "화면을 검게 가림 (B)", "PPT 제어", 5, "새끼손가락 90도"),
            MappingDetailItem(6, 6, "화면 백색", "화면을 하얗게 가림 (W)", "PPT 제어", 6, "검지 올리기"),
            MappingDetailItem(7, 7, "프레젠테이션 종료", "발표 종료 (ESC)", "PPT 제어", 7, "브이"),
            MappingDetailItem(8, 8, "영상 재생/일시정지", "미디어 토글 (Alt+P)", "미디어 제어", 8, "브이 90도"),
            MappingDetailItem(9, 9, "가상 데스크탑 전환", "오른쪽으로 이동", "PC 제어", 9, "전화 모양"),
            MappingDetailItem(10, 10, "기본 데스크탑 전환", "왼쪽으로 이동", "PC 제어", 10, "다이얼 돌리기")
        )
    )

    // AppDatabase와 동일한 14개 제스처
    val gestureList = listOf(
        GestureResponseItem(1, "주먹 쥐기", "ID_CLOSED_FIST", false),
        GestureResponseItem(2, "펼친 손바닥", "ID_OPEN_PALM", false),
        GestureResponseItem(3, "갈고리 손", "ID_CURVE_PALM", false),
        GestureResponseItem(4, "사랑해", "ID_ILOVEYOU", false),
        GestureResponseItem(5, "오케이", "ID_OKAY", false),
        GestureResponseItem(6, "새끼손가락 90도", "ID_PINKY_90", false),
        GestureResponseItem(7, "검지 올리기", "ID_POINTING_UP", false),
        GestureResponseItem(8, "브이", "ID_VICTORY", false),
        GestureResponseItem(9, "브이 90도", "ID_VICTORY_90", false),
        GestureResponseItem(10, "전화기 모양", "ID_CALL_HAND", false),
        GestureResponseItem(11, "ㄴ 모양", "ID_NIEUN_POSE", false),
        GestureResponseItem(12, "숫자 4", "ID_NUMBER_4", false),
        GestureResponseItem(13, "토끼 모양", "ID_RABBIT_POSE", false),
        GestureResponseItem(14, "다이얼 돌리기", "ID_DIAL_TURN", false),
        GestureResponseItem(15, "젓가락 세로", "ID_CHOPSTICKS_VERTICAL", false),
        GestureResponseItem(16, "젓가락 가로", "ID_CHOPSTICKS_HORIZONTAL", false),
        GestureResponseItem(17, "잼잼", "ID_JAMJAM", false)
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