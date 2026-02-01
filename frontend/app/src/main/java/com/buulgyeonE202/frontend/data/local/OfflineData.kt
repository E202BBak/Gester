package com.buulgyeonE202.frontend.data.local

import com.buulgyeonE202.frontend.data.model.response.action.ActionItem
import com.buulgyeonE202.frontend.data.model.response.gesture.GestureResponseItem
import com.buulgyeonE202.frontend.data.model.response.mapping.MappingDetailData
import com.buulgyeonE202.frontend.data.model.response.mapping.MappingItemDto
import com.buulgyeonE202.frontend.data.model.response.preset.PresetItem

object OfflineData {
    // 1. 오프라인 프리셋 (대표 설정됨)
    val defaultPresetList = listOf(
        PresetItem(
            presetId = 9999,
            orderIndex = 0,
            title = "오프라인 기본 모드",
            isRepresentative = true, // 별 꽉 참
            gestureCount = 4
        )
    )

    // 2. 상세 매핑 정보 (뷰어용)
    // 여기서 사용된 gestureId (3, 4, 5, 6)가 아래 리스트에도 있어야 체크 표시가 됨
    val defaultMappingDetail = MappingDetailData(
        presetId = 9999,
        title = "오프라인 기본 모드",
        items = listOf(
            MappingItemDto(
                mappingId = 1, category = "발표",
                actionId = 1, actionName = "다음 슬라이드", actionDescription = "다음 페이지로 이동",
                gestureId = 3, gestureName = "손 들기"
            ),
            MappingItemDto(
                mappingId = 2, category = "발표",
                actionId = 2, actionName = "이전 슬라이드", actionDescription = "이전 페이지로 이동",
                gestureId = 4, gestureName = "왼쪽 스와이프"
            ),
            MappingItemDto(
                mappingId = 3, category = "도구",
                actionId = 3, actionName = "레이저 포인터", actionDescription = "포인터 활성화",
                gestureId = 5, gestureName = "오른쪽 스와이프"
            ),
            MappingItemDto(
                mappingId = 4, category = "기타",
                actionId = 4, actionName = "발표 종료", actionDescription = "발표를 마칩니다",
                gestureId = 6, gestureName = "주먹 쥐기"
            )
        )
    )

    // 3. 전체 제스처 목록 (할당 화면에서 보여줄 목록)
// 3. 전체 제스처 목록
    val gestureList = listOf(
        GestureResponseItem(
            gestureId = 1, name = "검지 펴기", description = "검지 손가락을 펴는 동작",
            isUsed = true, actionName = "다음 슬라이드"
        ),
        GestureResponseItem(
            gestureId = 2, name = "브이(V)", description = "손가락으로 V를 만드는 동작",
            isUsed = false
        ),
        GestureResponseItem(gestureId = 3, name = "손 들기", description = "손바닥을 펴서 드는 동작"),
        GestureResponseItem(gestureId = 4, name = "왼쪽 스와이프", description = "손을 왼쪽으로 미는 동작"),
        GestureResponseItem(gestureId = 5, name = "오른쪽 스와이프", description = "손을 오른쪽으로 미는 동작"),
        GestureResponseItem(gestureId = 6, name = "주먹 쥐기", description = "주먹을 꽉 쥐는 동작"),
        GestureResponseItem(gestureId = 7, name = "OK 사인", description = "엄지와 검지로 원을 만드는 동작")
    )

    // 4. 빈 리스트 (에러 방지용)
    val emptyActions = emptyList<ActionItem>()
}