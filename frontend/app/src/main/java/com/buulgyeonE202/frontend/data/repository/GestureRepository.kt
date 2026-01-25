package com.buulgyeonE202.frontend.data.repository

import android.util.Log
import com.buulgyeonE202.frontend.data.api.GestureService
import com.buulgyeonE202.frontend.data.local.GestureDao
import com.buulgyeonE202.frontend.data.model.GesturePreset
import com.buulgyeonE202.frontend.data.model.request.PresetSaveRequest
import com.buulgyeonE202.frontend.data.model.response.PresetResponse
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GestureRepository @Inject constructor(
    private val gestureDao: GestureDao,       // 내부 DB (Room)
    private val gestureService: GestureService // 서버 API (Retrofit)
) {
    // 1. [조회] 화면은 항상 내부 DB를 바라봅니다 (Single Source of Truth)
    fun getAllPresets(): Flow<List<GesturePreset>> = gestureDao.getAllPresets()

    // 2. [조회/동기화] 서버에서 최신 목록 가져와서 내부 DB 덮어쓰기
    suspend fun refreshPresets() {
        try {
            val response = gestureService.getUserPresets()
            if (response.isSuccessful) {
                // CommonResponse<List<...>> 구조라고 가정
                val serverList = response.body()?.result ?: emptyList()

                // 서버 데이터를 DB 엔티티로 변환
                val dbList = serverList.map { dto ->
                    GesturePreset(
                        id = dto.id?.toLong() ?: 0L,
                        name = dto.name,
                        iconName = dto.gestureId ?: "", // gestureId를 아이콘 식별자로 사용
                        description = dto.actionDescription ?: "",
                        isFavorite = dto.isRepresentative, // 대표 제스처 여부
                        orderIndex = 0 // 순서는 별도 로직이 없으면 기본값
                    )
                }
                // 기존 데이터 싹 지우고 새로 넣기 (동기화)
                gestureDao.clearAllPresets() // Dao에 이 함수가 필요합니다 (@Query("DELETE FROM gesture_presets"))
                gestureDao.insertPresets(dbList)
                Log.d("GestureRepo", "목록 새로고침 완료: ${dbList.size}개")
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "목록 새로고침 실패: ${e.message}")
        }
    }

    // 3. [저장] 서버에 저장하고 -> 성공하면 목록 새로고침
    suspend fun savePreset(
        presetName: String,
        actionTitle: String,
        actionDescription: String,
        gestureId: String
    ): Boolean {
        return try {
            val request = PresetSaveRequest(
                name = presetName,
                actionTitle = actionTitle,
                actionDescription = actionDescription,
                gestureId = gestureId
            )
            val response = gestureService.savePreset(request)

            if (response.isSuccessful) {
                refreshPresets() // 저장 후 목록 갱신
                true
            } else {
                Log.e("GestureRepo", "저장 실패: ${response.code()}")
                false
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "저장 에러: ${e.message}")
            false
        }
    }

    // 4. [삭제] 서버 삭제 -> 성공하면 내부 DB 삭제
    suspend fun deletePreset(id: Long): Boolean {
        return try {
            // ID가 Long이면 Path에 넣기 위해 String 변환이 필요할 수 있음
            val response = gestureService.deletePreset(id)

            if (response.isSuccessful) {
                gestureDao.deletePresetById(id) // 로컬 삭제
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "삭제 에러: ${e.message}")
            false
        }
    }

    // 5. [순서 변경] 로컬 DB 우선 업데이트 (반응 속도) -> (선택) 서버 전송
    suspend fun updateLocalOrder(presets: List<GesturePreset>) {
        gestureDao.updatePresets(presets)

        // TODO: 추후 서버에 순서 저장 API가 생기면 여기서 호출
        // gestureService.updateOrder(presets)
    }

    // 6. [대표 설정] 서버 전송 -> 성공하면 목록 갱신
    suspend fun setRepresentative(id: String) {
        try {
            val response = gestureService.toggleRepresentative(id)
            if (response.isSuccessful) {
                refreshPresets()
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "대표 설정 실패: ${e.message}")
        }
    }
}