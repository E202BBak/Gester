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

import android.content.SharedPreferences
import android.util.Log

import retrofit2.Response

import com.buulgyeonE202.frontend.data.local.OfflineData
import com.buulgyeonE202.frontend.data.local.dao.MappingDao
import com.buulgyeonE202.frontend.data.local.entity.CurrentMappingEntity
import com.buulgyeonE202.frontend.data.model.request.MappingModifyRequest

import okhttp3.ResponseBody.Companion.toResponseBody

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GestureRepository @Inject constructor(
    private val gestureService: GestureService,
    private val mappingDao: MappingDao,
    private val sharedPreferences: SharedPreferences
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

    // 스마트한 동기화 함수
    suspend fun syncRepresentative(): Result<Unit> {
        return try {
            if (isOfflineMode) return Result.success(Unit)

            val listResponse = gestureService.getMappingList()
            if (!listResponse.isSuccessful || listResponse.body()?.isSuccess == false) {
                return Result.failure(Exception("목록 조회 실패"))
            }
            val presetList = listResponse.body()?.data ?: emptyList()
            val serverRepresentative = presetList.find { it.isRepresentative }
            val serverRepId = serverRepresentative?.presetId ?: -1
            val localRepId = sharedPreferences.getInt("cached_rep_id", -1)

            if (serverRepId != -1 && serverRepId == localRepId) {
                Log.d("GestureRepository", "이미 최신 상태입니다. (ID: $serverRepId)")
                return Result.success(Unit)
            }

            if (serverRepresentative == null) {
                mappingDao.clearAll()
                saveCachedId(-1)
                return Result.success(Unit)
            }

            val detailResponse = gestureService.getMappingDetail(serverRepresentative.presetId)
            if (detailResponse.isSuccessful && detailResponse.body()?.data != null) {
                val detailData = detailResponse.body()!!.data!!

                val entities = detailData.mappingItems.map { item ->
                    CurrentMappingEntity(
                        gestureId = item.gestureId, // Int 그대로 대입
                        actionId = item.actionId  // Int 그대로 대입
                    )
                }
                mappingDao.overwriteMappings(entities)
                saveCachedId(serverRepId) // 캐시 업데이트

                Result.success(Unit)
            } else {
                Result.failure(Exception("상세 조회 실패"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // [수정] applyAndSyncPreset 함수
    suspend fun applyAndSyncPreset(mappingId: Int): Result<Unit> {
        return try {
            if (isOfflineMode) return Result.success(Unit)

            val applyResponse = gestureService.applyRepresentative(mappingId)

            if (applyResponse.isSuccessful && applyResponse.body()?.isSuccess == true) {
                val detailResponse = gestureService.getMappingDetail(mappingId)

                if (detailResponse.isSuccessful && detailResponse.body()?.data != null) {
                    val detailData = detailResponse.body()!!.data!!

                    val entities = detailData.mappingItems.map { item ->
                        CurrentMappingEntity(
                            gestureId = item.gestureId, // Int
                            actionId = item.actionId  // Int
                        )
                    }
                    mappingDao.overwriteMappings(entities)
                    saveCachedId(mappingId)

                    Log.d("GestureRepository", "DB 저장 및 동기화 완료: $mappingId")
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("상세 정보 조회 실패"))
                }
            } else {
                Result.failure(Exception("대표 설정 API 실패"))
            }
        } catch (e: Exception) {
            Log.e("GestureRepository", "동기화 중 에러", e)
            Result.failure(e)
        }
    }

    // ID 저장 헬퍼 함수
    private fun saveCachedId(id: Int) {
        sharedPreferences.edit().putInt("cached_rep_id", id).apply()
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

    // AI 인식 결과 처리용 함수
    suspend fun getCommandByGesture(gestureString: String): String? {
        return mappingDao.findHidCommand(gestureString)
    }
}