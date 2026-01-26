package com.buulgyeonE202.frontend.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gesture_presets")
data class GesturePreset(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val iconName: String, // 아이콘 식별자
    val description: String = "",

    // 순서를 저장할 필드 (기본값 0)
    val orderIndex: Int = 0,

    val isFavorite: Boolean = false
)