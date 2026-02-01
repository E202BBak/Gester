package com.buulgyeonE202.frontend.data.repository

import DeleteMappingItemResponse
import com.buulgyeonE202.frontend.data.api.GestureService

import com.buulgyeonE202.frontend.data.model.request.preset.AddPresetItemRequest
import com.buulgyeonE202.frontend.data.model.request.preset.CreatePresetRequest
import com.buulgyeonE202.frontend.data.model.request.preset.MappingNameChangeRequest
import com.buulgyeonE202.frontend.data.model.request.preset.MappingUpdateRequest
import com.buulgyeonE202.frontend.data.model.response.CommonResponse
import com.buulgyeonE202.frontend.data.model.response.action.ActionItem
import com.buulgyeonE202.frontend.data.model.response.gesture.GestureResponseItem
import com.buulgyeonE202.frontend.data.model.response.mapping.MappingDetailData
import com.buulgyeonE202.frontend.data.model.response.preset.CreatePresetResponse
import com.buulgyeonE202.frontend.data.model.response.preset.PresetItem
import com.buulgyeonE202.frontend.data.model.response.preset.RepresentativeResponse

import retrofit2.Response

import com.buulgyeonE202.frontend.data.local.OfflineData
import com.buulgyeonE202.frontend.data.model.request.MappingModifyRequest
import okhttp3.ResponseBody.Companion.toResponseBody

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GestureRepository @Inject constructor(
    private val gestureService: GestureService
) {
    // 오프라인 모드 플래그
    var isOfflineMode: Boolean = false

    // 3.3 상세 화면 (매핑 정보)
    suspend fun getMappingDetail(mappingId: Int): Response<CommonResponse<MappingDetailData>> {
        if (isOfflineMode) {
            return Response.success(CommonResponse(true, "OFFLINE", "오프라인", OfflineData.defaultMappingDetail))
        }
        return gestureService.getMappingDetail(mappingId)
    }

    // 3.4 대표 설정 (오프라인 대응 할 필요 없음)
    suspend fun setRepresentative(presetId: Int): Response<CommonResponse<RepresentativeResponse>> {
        if (isOfflineMode) return errorResponse()
        return gestureService.applyRepresentative(presetId)
    }

    // 3.5 매핑 목록 조회 (홈 화면)
    suspend fun getMappingList(): Response<CommonResponse<List<PresetItem>>> {
        if (isOfflineMode) {
            return Response.success(CommonResponse(true, "OFFLINE", "오프라인", OfflineData.defaultPresetList))
        }
        return gestureService.getMappingList()
    }

    // 헬퍼 함수
    private fun <T> errorResponse(): Response<CommonResponse<T>> {
        return Response.error(400, "오프라인 모드입니다.".toResponseBody(null))
    }

    // (에러 방지용 빈 리스트)
    suspend fun getAvailableActions(mappingId: Int): Response<List<ActionItem>> {
        if (isOfflineMode) return Response.success(emptyList())
        return gestureService.getAvailableActions(mappingId)
    }

    // 제스처 할당 화면용 목록 조회
    suspend fun getGesturesForAction(mappingId: Int, actionId: Int): Response<List<GestureResponseItem>> {
        if (isOfflineMode) {
            return Response.success(OfflineData.gestureList)
        }
        return gestureService.getGesturesForAction(mappingId, actionId)
    }

    suspend fun modifyMapping(itemId: Int, mappingId: Int, actionId: Int, gestureId: Int): Response<Unit> {
        // 오프라인 모드 처리
        if (isOfflineMode) {
            return Response.success(Unit)
        }
        // 요청 객체 생성
        val request = MappingModifyRequest(
            itemId = itemId,
            mappingId = mappingId,
            actionId = actionId,
            gestureId = gestureId
        )
        return gestureService.modifyMappingItem(request)
    }

    // 3.1 프리셋 생성
    // 오프라인일 때 호출되면 [차단] 나머지 쓰기/삭제 기능들
    suspend fun createPreset(title: String): Response<CreatePresetResponse> {
        if (isOfflineMode) return Response.error(400, "오프라인".toResponseBody(null))
        return gestureService.createPreset(CreatePresetRequest(title = title))
    }

    // 3.2 아이템 추가
    suspend fun addMappingItem(mappingId: Int, actionId: Int, gestureId: Int): Response<CommonResponse<Any>> {
        val request = AddPresetItemRequest(actionId, gestureId)
        return gestureService.addMappingItem(mappingId, request)
    }

    // 3.0 매핑 수정
    suspend fun updateMapping(mappingId: Int, actionId: Int, gestureId: Int): Response<CommonResponse<Any>> {
        val request = MappingUpdateRequest(actionId = actionId, gestureId = gestureId)
        return gestureService.updateMapping(mappingId, request)
    }

    // 3.6 이름 변경
    suspend fun updateMappingName(mappingId: Int, newTitle: String): Response<CommonResponse<Any>> {
        val request = MappingNameChangeRequest(title = newTitle)
        return gestureService.updateMappingName(mappingId, request)
    }

    // 3.7 삭제
    suspend fun deleteMapping(mappingId: Int): Response<CommonResponse<Any>> {
        return gestureService.deleteMapping(mappingId)
    }

    // 매핑 아이템 삭제 함수
    suspend fun deleteMappingItem(mappingId: Int, mappingItemId: Int): Response<DeleteMappingItemResponse> {
        return gestureService.deleteMappingItem(mappingId, mappingItemId)
    }
}