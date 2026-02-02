package com.buulgyeonE202.frontend.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.buulgyeonE202.frontend.data.local.entity.CurrentMappingEntity

@Dao
interface MappingDao {
    @Query("DELETE FROM current_mappings")
    suspend fun clearAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(mappings: List<CurrentMappingEntity>)

    @Transaction
    suspend fun overwriteMappings(newMappings: List<CurrentMappingEntity>) {
        clearAll()
        insertAll(newMappings)
    }

    @Query("SELECT * FROM current_mappings")
    suspend fun getAllMappings(): List<CurrentMappingEntity>

    // AI 문자열(gestureCode) -> HID 명령어(hidCommand) 한방 검색
    // 예: "HAND_RAISE" 입력 -> "KEY_RIGHT" 리턴
    @Query("""
        SELECT a.hidCommand 
        FROM gesture_master g
        JOIN current_mappings cm ON g.id = cm.gestureId
        JOIN action_master a ON cm.actionId = a.id
        WHERE g.gestureCode = :aiGestureString
    """)
    suspend fun findHidCommand(aiGestureString: String): String?
}