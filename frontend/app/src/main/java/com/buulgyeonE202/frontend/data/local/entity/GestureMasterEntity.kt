package com.buulgyeonE202.frontend.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gesture_master")
data class GestureMasterEntity(
    @PrimaryKey val id: Int,       // 서버/로컬 공통 ID (예: 3)
    val gestureCode: String,       // AI가 보낼 코드 (예: "HAND_RAISE")
    val name: String               // 화면 표시용 (예: "손 들기")
)