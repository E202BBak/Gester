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
            gestureCount = 4
        )
    )

    // 상세 매핑 정보 (Master ID와 일치하도록 수정)
    val defaultMappingDetail = MappingDetailData(
        mappingId = 9999,
        title = "오프라인 기본 모드",
        category = null,
        mappingItems = listOf(
            MappingDetailItem(
                id = 1,
                actionId = 3, // NEXT_SLIDE (ID 3)
                actionName = "다음 슬라이드",
                actionDescription = "다음 페이지로 이동",
                category = null,
                gestureId = 3, // HAND_RAISE (ID 3)
                gestureName = "손 들기"
            ),
            MappingDetailItem(
                id = 2,
                actionId = 4, // PREV_SLIDE (ID 4)
                actionName = "이전 슬라이드",
                actionDescription = "이전 페이지로 이동",
                category = null,
                gestureId = 4, // SWIPE_LEFT (ID 4)
                gestureName = "왼쪽 스와이프"
            ),
            MappingDetailItem(
                id = 3,
                actionId = 7, // MUTE_MIC (ID 7)
                actionName = "마이크 음소거",
                actionDescription = "마이크를 끕니다",
                category = null,
                gestureId = 6, // FIST (ID 6)
                gestureName = "주먹 쥐기"
            ),
            MappingDetailItem(
                id = 4,
                actionId = 6, // END_PRESENTATION (ID 6)
                actionName = "발표 종료",
                actionDescription = "발표를 마칩니다",
                category = null,
                gestureId = 7, // OPEN_PALM (ID 7)
                gestureName = "손바닥 펴기"
            )
        )
    )

    val gestureList = listOf(
        // AppDatabase의 GestureMasterEntity ID와 매칭 (가능한 범위 내)
        GestureResponseItem(6, "주먹 쥐기", "모든 손가락을 꽉 쥔 주먹 상태", false),      // Closed_Fist -> FIST
        GestureResponseItem(7, "손바닥 펴기", "모든 손가락을 쫙 편 상태", false),            // Curve_Palm -> OPEN_PALM (가정)
        GestureResponseItem(3, "손 들기", "한 손을 위로 드는 동작", false),                // ILoveYou -> HAND_RAISE (DB ID 3)
        GestureResponseItem(4, "왼쪽 스와이프", "손을 왼쪽으로 미는 동작", false),           // Okay -> SWIPE_LEFT (DB ID 4)
        GestureResponseItem(5, "오른쪽 스와이프", "손을 오른쪽으로 미는 동작", false),         // Pinky_90 -> SWIPE_RIGHT (DB ID 5)
        GestureResponseItem(8, "양손 들기", "양손을 동시에 위로 드는 동작", false),           // Pointing_Up -> DOUBLE_HAND_RAISE (DB ID 8)

        // 나머지 제스처들 (DB에 없는 경우 임의 ID 부여하되 겹치지 않게)
        GestureResponseItem(101, "사랑해", "엄지, 검지, 새끼손가락을 편 상태", false),
        GestureResponseItem(102, "오케이", "엄지와 검지로 원을 만든 상태", false),
        GestureResponseItem(103, "검지 올리기", "주먹 상태에서 검지만 위로 편 상태", false),
        GestureResponseItem(104, "브이", "검지와 중지를 V자 모양으로 벌린 상태", false),
        GestureResponseItem(105, "브이 90도", "Victory 상태에서 90도 회전", false),
        GestureResponseItem(106, "전화 모양", "엄지와 새끼손가락만 편 상태", false),
        GestureResponseItem(107, "다이얼 돌리기", "다이얼을 돌리는 듯한 동작", false),
        GestureResponseItem(108, "젓가락 세로", "검지와 중지를 세로로 모음", false),
        GestureResponseItem(109, "젓가락 가로", "검지와 중지를 가로로 모음", false),
        GestureResponseItem(110, "11자", "양손 모두 검지만 편 상태", false),
        GestureResponseItem(111, "잼잼", "주먹 쥐었다 폈다 하는 동작", false)
    )

    val emptyActions = emptyList<ActionItem>()
}