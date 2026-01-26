package com.buulgyeonE202.frontend.data.api

import com.buulgyeonE202.frontend.data.model.request.PresetSaveRequest
import com.buulgyeonE202.frontend.data.model.response.CommonResponse
import com.buulgyeonE202.frontend.data.model.response.PresetResponse // 🔥 이거 Import 필수!
import retrofit2.Response
import retrofit2.http.*

interface GestureService {

    // 1. 조회: 반환 타입을 PresetResponse로 변경! (가장 중요)
    @GET("v1/presets")
    suspend fun getUserPresets(): Response<CommonResponse<List<PresetResponse>>>

    // 2. 저장
    @POST("v1/presets")
    suspend fun savePreset(@Body request: PresetSaveRequest): Response<CommonResponse<Unit>>

    // 3. 삭제
    @DELETE("v1/presets/{id}")
    suspend fun deletePreset(@Path("id") id: Long): Response<CommonResponse<Unit>>

    // 4. 대표 설정
    @PATCH("v1/presets/{id}/representative")
    suspend fun toggleRepresentative(@Path("id") id: String): Response<CommonResponse<Unit>>
}