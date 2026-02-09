package com.buulgyeonE202.frontend.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "action_master")
data class ActionMasterEntity(
    @PrimaryKey val id: Int,      // 서버/로컬 공통 ID (예: 7)
    val actionCode: String,       // 로직용 코드 (예: "MUTE_MIC")
    val hidCommand: String,       // 실제 키보드 입력값 (예: "KEY_F5")
    val name: String              // 화면 표시용 (예: "마이크 음소거")
)