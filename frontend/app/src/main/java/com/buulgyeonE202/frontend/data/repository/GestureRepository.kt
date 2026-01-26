package com.buulgyeonE202.frontend.data.repository

import android.util.Log
import com.buulgyeonE202.frontend.data.api.GestureService
import com.buulgyeonE202.frontend.data.model.request.PresetSaveRequest
import javax.inject.Inject

class GestureRepository @Inject constructor(
    private val gestureService: GestureService
) {
    /**
     * 1. [조회] 서버 API를 호출하여 프리셋 목록을 가져옵니다.
     * 반환 타입을 UI에서 바로 사용하는 PresetSaveRequest로 변경하여 로직을 단순화합니다.
     */
    suspend fun getPresetsFromApi(): List<PresetSaveRequest> {
        return try {
            val response = gestureService.getUserPresets()
            if (response.isSuccessful) {
                val serverList = response.body()?.result ?: emptyList()
                serverList.map { dto ->
                    PresetSaveRequest(
                        id = dto.id.toString(),
                        // 🔥 [수정] dto.title(서버의 명칭)을 name 필드에 넣음
                        name = dto.title ?: "이름 없음",
                        gestureId = dto.gestureId ?: "POINT",
                        // 🔥 [수정] 서버에서 actionTitle을 안 보내주면 name을 대신 사용함
                        actionTitle = dto.actionTitle ?: dto.title ?: "",
                        actionDescription = dto.actionDescription ?: "",
                        isRepresentative = dto.isRepresentative
                    )
                }
            } else { emptyList() }
        } catch (e: Exception) { emptyList() }
    }

    /**
     * 2. [저장]
     */
    suspend fun savePreset(request: PresetSaveRequest): Boolean {
        return try {
            val response = gestureService.savePreset(request)
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("GestureRepo", "저장 실패: ${e.message}")
            false
        }
    }

    /**
     * 3. [삭제]
     */
    suspend fun deletePreset(id: Long): Boolean {
        return try {
            val response = gestureService.deletePreset(id)
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("GestureRepo", "삭제 실패: ${e.message}")
            false
        }
    }

    /**
     * 4. [대표 설정]
     */
    suspend fun setRepresentative(id: String): Boolean {
        return try {
            val response = gestureService.toggleRepresentative(id)
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("GestureRepo", "대표 설정 실패: ${e.message}")
            false
        }
    }
}