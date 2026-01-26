package com.buulgyeonE202.frontend.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.buulgyeonE202.frontend.data.model.GesturePreset
import kotlinx.coroutines.flow.Flow

@Dao
interface GestureDao {
    // 1. 데이터 가져오기
    @Query("SELECT * FROM gesture_presets ORDER BY orderIndex ASC")
    fun getAllPresets(): Flow<List<GesturePreset>>

    // 2. 데이터 넣기
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: GesturePreset)

    // 3. 순서 업데이트 (리스트 통째로 갱신)
    @Update
    suspend fun updatePresets(presets: List<GesturePreset>)

    // 4. 모든 제스처의 별을 해제 (초기화)
    @Query("UPDATE gesture_presets SET isFavorite = 0")
    suspend fun clearAllFavorites()

    // 5. 특정 제스처만 별 달기
    @Query("UPDATE gesture_presets SET isFavorite = 1 WHERE id = :id")
    suspend fun setFavorite(id: Long)

    // 이 두 개를 묶어서 실행하는 Transaction 함수
    @Transaction
    suspend fun updateRepresentative(id: Long) {
        clearAllFavorites()
        setFavorite(id)
    }

    @Query("UPDATE gesture_presets SET iconName = :gestureId WHERE name = :actionTitle")
    suspend fun updateGestureForAction(actionTitle: String, gestureId: String)
}