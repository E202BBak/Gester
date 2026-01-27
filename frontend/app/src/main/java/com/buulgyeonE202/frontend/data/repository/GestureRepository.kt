package com.buulgyeonE202.frontend.data.repository

import android.util.Log
import com.buulgyeonE202.frontend.data.api.CreatePresetResponse
import com.buulgyeonE202.frontend.data.api.GestureService
import com.buulgyeonE202.frontend.data.api.MappingUpdateRequest
import com.buulgyeonE202.frontend.data.model.request.auth.PresetSaveRequest
import javax.inject.Inject

class GestureRepository @Inject constructor(
    private val gestureService: GestureService
) {
    /**
     * 1. [조회] 서버 API를 호출하여 프리셋 목록을 가져옵니다.
     */
    suspend fun getPresetsFromApi(): List<PresetSaveRequest> {
        return try {
            val response = gestureService.getUserPresets()
            if (response.isSuccessful) {
                val serverList = response.body()?.result ?: emptyList()
                serverList.map { dto ->
                    PresetSaveRequest(
                        id = dto.id.toString(),
                        name = dto.title ?: "이름 없음",
                        gestureId = dto.gestureId ?: "POINT",
                        actionTitle = dto.actionTitle ?: dto.title ?: "",
                        actionDescription = dto.actionDescription ?: "",
                        isRepresentative = dto.isRepresentative
                    )
                }
            } else { emptyList() }
        } catch (e: Exception) { emptyList() }
    }

    /**
     * 2. [생성] 프리셋 이름만 먼저 서버에 등록하고 mappingId를 받아옵니다. (Step 5)
     */
    suspend fun createPreset(title: String): CreatePresetResponse? {
        return try {
            val response = gestureService.createPreset(mapOf("title" to title))
            if (response.isSuccessful) {
                response.body()?.result
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "프리셋 생성 실패: ${e.message}")
            null
        }
    }

    /**
     * 3. [수정/등록] 특정 mappingId에 기능(action)과 제스처를 매핑합니다. (Step 7)
     */
    suspend fun updateMapping(mappingId: Int, actionId: Int, gestureId: Int): Boolean {
        return try {
            val request = MappingUpdateRequest(actionId = actionId, gestureId = gestureId)
            val response = gestureService.updateMapping(mappingId, request)
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("GestureRepo", "매핑 업데이트 실패: ${e.message}")
            false
        }
    }

    /**
     * 4. [삭제]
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
     * 5. [대표 설정]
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