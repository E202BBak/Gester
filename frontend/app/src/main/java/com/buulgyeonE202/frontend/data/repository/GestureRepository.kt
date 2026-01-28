package com.buulgyeonE202.frontend.data.repository

import android.util.Log
import com.buulgyeonE202.frontend.data.model.request.preset.CreatePresetRequest
import com.buulgyeonE202.frontend.data.model.response.preset.CreatePresetResponse
import com.buulgyeonE202.frontend.data.api.GestureService
import com.buulgyeonE202.frontend.data.api.MappingUpdateRequest
import com.buulgyeonE202.frontend.data.model.request.preset.AddPresetItemRequest
import com.buulgyeonE202.frontend.data.model.request.preset.MappingNameChangeRequest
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
     * 3.6 매핑셋 이름 변경
     * - 서버 API: PATCH /v1/mappings/{mappingId}/change-name
     */
    suspend fun updateMappingName(mappingId: Int, newTitle: String): CommonResponse<Any>? {
        return try {
            val request = MappingNameChangeRequest(title = newTitle)
            val response = gestureService.updateMappingName(mappingId, request)

            if (response.isSuccessful) {
                response.body()
            } else {
                Log.e("GestureRepo", "이름 변경 실패: ${response.code()}")
                null
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "이름 변경 에러: ${e.message}")
            null
        }
    }

    /**
     * 3.7 매핑셋 삭제
     * - 서버 API: DELETE /v1/mappings/{mappingId}
     * - 기존 deletePreset을 명세서 규격에 맞춰 수정함
     */
    suspend fun deleteMapping(mappingId: Int): CommonResponse<Any>? {
        return try {
            val response = gestureService.deleteMapping(mappingId)

            if (response.isSuccessful) {
                response.body()
            } else {
                Log.e("GestureRepo", "삭제 실패: ${response.code()}")
                null
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "삭제 에러: ${e.message}")
            null
        }
    }

    /**
     * 3.4 대표 매핑셋 적용
     * - 기존 setRepresentative를 명세서 규격(POST) 및 자료형(Int)에 맞춰 수정 권장
     */
    suspend fun setRepresentative(presetId: Int): Boolean {
        return try {
            val response = gestureService.applyRepresentative(presetId)

            if (response.isSuccessful && response.body()?.isSuccess == true) {
                Log.d("GestureRepo", "✅ 대표 설정 성공: $presetId")
                true
            } else {
                Log.e("GestureRepo", "❌ 대표 설정 실패: ${response.code()}")
                false
            }
        } catch (e: Exception) {
            Log.e("GestureRepo", "❌ 대표 설정 에러: ${e.message}")
            false
        }
    }
}