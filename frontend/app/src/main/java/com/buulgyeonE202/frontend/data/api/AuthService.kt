package com.buulgyeonE202.frontend.data.api

import com.buulgyeonE202.frontend.data.model.request.auth.EmailRequest
import com.buulgyeonE202.frontend.data.model.request.auth.EmailVerifyRequest
import com.buulgyeonE202.frontend.data.model.request.auth.LoginRequest
import com.buulgyeonE202.frontend.data.model.request.auth.PasswordChangeRequest
import com.buulgyeonE202.frontend.data.model.request.auth.PresetSaveRequest
import com.buulgyeonE202.frontend.data.model.request.auth.SignupRequest
import com.buulgyeonE202.frontend.data.model.response.auth.CheckEmailResponse
import com.buulgyeonE202.frontend.data.model.response.CommonResponse
import com.buulgyeonE202.frontend.data.model.response.auth.LoginResponse
import com.buulgyeonE202.frontend.data.model.response.auth.VerifyResponse
import com.buulgyeonE202.frontend.ui.gesture.model.GestureActionItem
import com.buulgyeonE202.frontend.ui.gesture.model.GestureOption
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.PATCH
import retrofit2.http.DELETE
import retrofit2.http.Path

interface AuthService {

    // 1. 로그인
    @POST("v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    // 2.이메일 중복 확인
    @POST("v1/auth/signup/checkemail")
    suspend fun checkEmailDuplicate(@Body request: EmailRequest): Response<CheckEmailResponse>

    // 3. 인증코드 발송
    @POST("v1/auth/sendcode")
    suspend fun sendCode(@Body request: EmailRequest): Response<Unit>

    // 4. 인증코드 검증 (수정됨)
    // CommonResponse<String> -> VerifyResponse 로 변경
    @POST("v1/auth/verifycode")
    suspend fun verifyCode(@Body request: EmailVerifyRequest): Response<VerifyResponse>

    // 5. 회원가입
    @POST("v1/auth/signup")
    suspend fun signup(@Body request: SignupRequest): Response<Unit>

    // 6. 기능 목록 가져오기
    @GET("v1/mappings/meta/actions")
    suspend fun getActions(): Response<CommonResponse<List<GestureActionItem>>>

    // 7. 제스처 목록 가져오기
    @GET("v1/mappings/meta/gestures")
    suspend fun getGestures(): Response<CommonResponse<List<GestureOption>>>

    // 8. 프리셋 저장 (POST)
    @POST("v1/mapping-presets")
    suspend fun savePreset(@Body request: PresetSaveRequest): Response<CommonResponse<Unit>>

    // 9. 내 프리셋 목록 가져오기 (GET)
    @GET("v1/mapping-presets")
    suspend fun getUserPresets(): Response<CommonResponse<List<PresetSaveRequest>>>

    // 10. 프리셋 순서 변경 (리스트 전체 전송)
    @PUT("v1/mapping-presets")
    suspend fun updatePresetOrder(@Body newOrderList: List<PresetSaveRequest>): Response<CommonResponse<Unit>>

    // 11. 대표 제스처 설정 (ID 필요)
    @PATCH("v1/mapping-presets/{presetId}")
    suspend fun toggleRepresentative(@Path("presetId") id: String): Response<CommonResponse<Unit>>

    // 12. 삭제
    @DELETE("v1/mapping-presets/{presetId}")
    suspend fun deletePreset(@Path("presetId") id: String): Response<CommonResponse<Unit>>

    // AuthService.kt 내부에 추가
    @POST("v1/auth/password/change")
    suspend fun changePassword(@Body request: PasswordChangeRequest): Response<Unit>

    @DELETE("v1/auth/delete")
    suspend fun withdraw(): Response<Unit>
}