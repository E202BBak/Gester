package com.buulgyeonE202.frontend.data.repository

import com.buulgyeonE202.frontend.data.local.GestureDao
import com.buulgyeonE202.frontend.data.model.GesturePreset
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GestureRepository @Inject constructor(
    private val gestureDao: GestureDao
) {
    // 1. 모든 데이터 관찰
    val allPresets: Flow<List<GesturePreset>> = gestureDao.getAllPresets()

    // 2. 순서 변경 저장
    suspend fun updatePresetsOrder(presets: List<GesturePreset>) {
        gestureDao.updatePresets(presets)
    }

    // 3. 프리셋 추가
    suspend fun addPreset(preset: GesturePreset) {
        gestureDao.insertPreset(preset)
    }

    // 4. 대표 제스처(별) 설정 함수
    suspend fun setRepresentativeGesture(id: Long) {
        gestureDao.updateRepresentative(id)
    }
}