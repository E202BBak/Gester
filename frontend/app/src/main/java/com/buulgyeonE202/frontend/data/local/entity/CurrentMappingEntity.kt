package com.buulgyeonE202.frontend.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "current_mappings")
data class CurrentMappingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gestureId: Int, // GestureMaster의 ID 참조
    val actionId: Int   // ActionMaster의 ID 참조
)