package com.buulgyeonE202.frontend.data.api

import DeleteMappingItemResponse
import com.buulgyeonE202.frontend.data.model.request.MappingModifyRequest
import com.buulgyeonE202.frontend.data.model.request.preset.AddPresetItemRequest
import com.buulgyeonE202.frontend.data.model.request.preset.CreatePresetRequest
import com.buulgyeonE202.frontend.data.model.request.preset.MappingNameChangeRequest
import com.buulgyeonE202.frontend.data.model.request.preset.MappingUpdateRequest
import com.buulgyeonE202.frontend.data.model.response.CommonResponse
import com.buulgyeonE202.frontend.data.model.response.action.ActionItem
import com.buulgyeonE202.frontend.data.model.response.gesture.GestureResponseItem
import com.buulgyeonE202.frontend.data.model.response.mapping.AppliedMappingItem
import com.buulgyeonE202.frontend.data.model.response.mapping.MappingDetailData
import com.buulgyeonE202.frontend.data.model.response.preset.CreatePresetResponse
import com.buulgyeonE202.frontend.data.model.response.preset.PresetItem
import com.buulgyeonE202.frontend.data.model.response.preset.RepresentativeResponse
import retrofit2.Response
import retrofit2.http.*

interface GestureService {

    // 매핑(프리셋) 목록 조회
    @GET("v1/mappings/list")
    suspend fun getMappingList(): Response<CommonResponse<List<PresetItem>>>

    // 프리셋 생성
    @POST("v1/mappings/create")
    suspend fun createPreset(@Body request: CreatePresetRequest): Response<CreatePresetResponse>

    // 3.11 사용 가능한 액션 조회
    @GET("v1/mappings/meta/actions/{mappingId}")
    suspend fun getAvailableActions(
        @Path("mappingId") mappingId: Int
    ): Response<List<ActionItem>>

    // 3.10 사용 가능한 제스처 조회
    @GET("v1/mappings/active/gestures/{mappingId}")
    suspend fun getAvailableGestures(
        @Path("mappingId") mappingId: Int
    ): Response<List<GestureResponseItem>>

    // 3.2 매핑 아이템 추가
    @POST("v1/mappings/{mappingId}/add-item")
    suspend fun addMappingItem(
        @Path("mappingId") mappingId: Int,
        @Body request: AddPresetItemRequest
    ): Response<CommonResponse<Any>>

    // 3.3 매핑셋 상세 조회
    @GET("v1/mappings/{mappingId}")
    suspend fun getMappingDetail(
        @Path("mappingId") mappingId: Int
    ): Response<CommonResponse<MappingDetailData>>

    // 2. 제스처 매핑 수정 (PATCH)
    @PATCH("v1/presets/mappings/{mappingId}")
    suspend fun updateMapping(
        @Path("mappingId") mappingId: Int,
        @Body request: MappingUpdateRequest
    ): Response<CommonResponse<Any>>

    // 특정 기능에 할당할 제스처 목록 조회 (수정 모드)
    @GET("v1/mappings/meta/gestures/{mappingId}/fix/{actionId}")
    suspend fun getGesturesForAction(
        @Path("mappingId") mappingId: Int,
        @Path("actionId") actionId: Int
    ): Response<List<GestureResponseItem>>

    // 명세: PATCH /v1/mappings/meta/actions
    @PATCH("v1/mappings/meta/actions")
    suspend fun modifyMappingItem(
        @Body request: MappingModifyRequest
    ): Response<Unit>

    // 3.6 이름 변경
    @PATCH("v1/mappings/{mappingId}/change-name")
    suspend fun updateMappingName(
        @Path("mappingId") mappingId: Int,
        @Body request: MappingNameChangeRequest
    ): Response<CommonResponse<Any>>

    // 3.7 삭제
    @DELETE("v1/mappings/{mappingId}")
    suspend fun deleteMapping(
        @Path("mappingId") mappingId: Int
    ): Response<CommonResponse<Any>>

    // 3.4 대표 설정
    @POST("v1/mappings/{mappingId}/apply")
    suspend fun applyRepresentative(
        @Path("mappingId") mappingId: Int
    ): Response<CommonResponse<RepresentativeResponse>>

    // 응답으로 적용된 매핑 리스트(List<AppliedMappingItem>)를 받아옴
    @POST("v1/mappings/{mappingId}/apply")
    suspend fun applyPreset(
        @Path("mappingId") mappingId: Int
    ): Response<CommonResponse<List<AppliedMappingItem>>>

    // 매핑 아이템 삭제
    @DELETE("v1/mappings/{mappingId}/delete-item/{mappingItemId}")
    suspend fun deleteMappingItem(
        @Path("mappingId") mappingId: Int,
        @Path("mappingItemId") mappingItemId: Int
    ): Response<DeleteMappingItemResponse>
}