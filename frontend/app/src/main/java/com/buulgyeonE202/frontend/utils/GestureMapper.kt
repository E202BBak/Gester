package com.buulgyeonE202.frontend.util

object GestureMapper {
    private val nameToCodeMap = mapOf(
        "주먹 쥐기" to "Closed_Fist",
        "손바닥 펴기" to "Curve_Palm", // 또는 "Open_Palm" (AI팀과 확인한 명칭)
        "사랑해(수화)" to "ILoveYou",
        "오케이" to "Okay",
        "새끼손가락 90도" to "Pinky_90",
        "검지 올리기" to "Pointing_Up",
        "브이" to "Victory",
        "브이 90도" to "Victory_90",
        "전화 모양" to "Call_Hand",
        "다이얼 돌리기" to "Dial_Turn",
        "젓가락 세로" to "Chopsticks_Vertical",
        "젓가락 가로" to "Chopsticks_Horizontal",
        "11자" to "Number_11",
        "잼잼" to "Jamjam",
        "손 들기" to "Hand_Raise",    // 예시: 실제 서버 명칭 확인 후 추가
        "양손 들기" to "Double_Raise" // 예시
    )

    fun getCode(serverName: String): String {
        // 맵에 있으면 영어 코드 반환, 없으면 그냥 원래 이름 반환
        return nameToCodeMap[serverName] ?: serverName
    }
}