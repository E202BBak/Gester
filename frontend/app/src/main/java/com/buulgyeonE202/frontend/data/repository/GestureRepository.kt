package com.buulgyeonE202.frontend.data.repository

import android.util.Log
import com.buulgyeonE202.frontend.data.model.request.preset.CreatePresetRequest
import com.buulgyeonE202.frontend.data.model.response.preset.CreatePresetResponse
import com.buulgyeonE202.frontend.data.api.GestureService
import com.buulgyeonE202.frontend.data.api.MappingUpdateRequest
import com.buulgyeonE202.frontend.data.model.request.preset.AddPresetItemRequest
import com.buulgyeonE202.frontend.data.model.response.CommonResponse
import com.buulgyeonE202.frontend.data.model.response.action.ActionItem
import com.buulgyeonE202.frontend.data.model.response.action.GestureResponseItem
import com.buulgyeonE202.frontend.data.model.response.mapping.MappingDetailData
import com.buulgyeonE202.frontend.data.model.response.preset.PresetItem
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GestureRepository @Inject constructor(
    private val gestureService: GestureService
) {
    /**
     * 🔥 [신규 추가] ViewModel에서 호출하는 함수 (매핑 목록 조회)
     * - 서버 API: GET v1/mappings
     */
    suspend fun getMappingList(): Response<CommonResponse<List<PresetItem>>> {
        return gestureService.getMappingList()
    }

    /**
     * 2. [생성] 프리셋 이름만 먼저 서버에 등록하고 mappingId를 받아옵니다.
     */
    suspend fun createPreset(title: String): CreatePresetResponse? {
        return try {
            val request = CreatePresetRequest(title = title)
            val response = gestureService.createPreset(request)

            if (response.isSuccessful) {
                // Body 자체가 CreatePresetResponse 이므로 바로 반환
                response.body()
            } else {
                Log.e("GestureRepo", "생성 실패 코드: ${response.code()}")
                null
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "프리셋 생성 에러: ${e.message}")
            null
        }
    }

    /**
     * 3.11 사용 가능한 기능(액션) 목록 조회
     */
    suspend fun getAvailableActions(mappingId: Int): List<ActionItem> {
        return try {
            val response = gestureService.getAvailableActions(mappingId)
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                Log.e("GestureRepo", "기능 조회 실패: ${response.code()}")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "기능 조회 에러: ${e.message}")
            emptyList()
        }
    }

    /**
     * 3.10 사용 가능한 제스처 목록 조회
     */
    suspend fun getAvailableGestures(mappingId: Int): List<GestureResponseItem> {
        return try {
            val response = gestureService.getAvailableGestures(mappingId)
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                Log.e("GestureRepo", "제스처 조회 실패: ${response.code()}")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "제스처 조회 에러: ${e.message}")
            emptyList()
        }
    }

    /**
     * 3.2 매핑 아이템 추가 (저장)
     */
    suspend fun addMappingItem(mappingId: Int, actionId: Int, gestureId: Int): Boolean {
        return try {
            // 요청 객체 생성
            val request = AddPresetItemRequest(actionId, gestureId)

            // API 호출
            val response = gestureService.addMappingItem(mappingId, request)

            if (response.isSuccessful && response.body()?.isSuccess == true) {
                Log.d("GestureRepo", "매핑 추가 성공: ${response.body()?.message}")
                true
            } else {
                Log.e("GestureRepo", "매핑 추가 실패: ${response.code()} - ${response.errorBody()?.string()}")
                false
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "매핑 추가 네트워크 에러", e)
            false
        }
    }

    /**
     * 3. [수정/등록] 특정 mappingId에 기능(action)과 제스처를 매핑합니다.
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
     * 3.3 매핑셋 상세 조회
     */
    suspend fun getMappingDetail(mappingId: Int): MappingDetailData? {
        return try {
            val response = gestureService.getMappingDetail(mappingId)
            if (response.isSuccessful && response.body()?.isSuccess == true) {
                response.body()?.data
            } else {
                Log.e("GestureRepo", "상세 조회 실패: ${response.code()}")
                null
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "상세 조회 에러", e)
            null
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