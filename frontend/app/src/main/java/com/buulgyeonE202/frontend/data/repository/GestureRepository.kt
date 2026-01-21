package com.buulgyeonE202.frontend.data.repository

import com.buulgyeonE202.frontend.data.local.GestureDao
import com.buulgyeonE202.frontend.data.model.GesturePreset
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GestureRepository @Inject constructor(
    private val gestureDao: GestureDao
) {
    // 🔥 함수 형태로 변경하여 ViewModel의 빨간 줄 해결
    fun getAllPresets(): Flow<List<GesturePreset>> = gestureDao.getAllPresets()

    suspend fun updatePresetsOrder(presets: List<GesturePreset>) {
        gestureDao.updatePresets(presets)
    }

    suspend fun addPreset(preset: GesturePreset) {
        gestureDao.insertPreset(preset)
    }

    suspend fun setRepresentativeGesture(id: Long) {
        gestureDao.updateRepresentative(id)
    }

    suspend fun updateGestureForAction(actionTitle: String, gestureId: Int) {
        // gestureId를 String으로 변환하여 iconName 컬럼에 저장
        gestureDao.updateGestureForAction(actionTitle, gestureId.toString())
    }
}