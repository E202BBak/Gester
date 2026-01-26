package com.buulgyeonE202.frontend.data.repository

import com.buulgyeonE202.frontend.data.api.AuthService
import com.buulgyeonE202.frontend.data.model.request.*
import com.buulgyeonE202.frontend.data.model.response.CommonResponse
import com.buulgyeonE202.frontend.data.model.response.LoginResponse
import com.buulgyeonE202.frontend.ui.gesture.model.GestureActionItem
import com.buulgyeonE202.frontend.ui.gesture.model.GestureOption
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authService: AuthService
) {
    // 1. 로그인
    suspend fun login(email: String, password: String): Response<CommonResponse<LoginResponse>> {
        return authService.login(LoginRequest(email, password))
    }

    // 2. 기능 목록 가져오기
    suspend fun getActions(): Response<CommonResponse<List<GestureActionItem>>> {
        return authService.getActions()
    }

    // 3. 제스처 목록 가져오기
    suspend fun getGestures(): Response<CommonResponse<List<GestureOption>>> {
        return authService.getGestures()
    }

    // 4. 프리셋 서버 저장
    suspend fun savePresetOnServer(name: String, title: String, gId: String): Response<CommonResponse<Unit>> {
        return authService.savePreset(
            PresetSaveRequest(
                name = name,
                actionTitle = title,
                gestureId = gId
            )
        )
    }

    // 5. 인증코드 발송
    suspend fun sendCode(email: String): Response<Unit> {
        return authService.sendCode(EmailRequest(email))
    }

    // 6. 인증코드 검증
    suspend fun verifyCode(email: String, code: String): Response<Unit> {
        return authService.verifyCode(EmailVerifyRequest(email, code))
    }

    // 7. 회원가입
    suspend fun signup(email: String, pw: String): Response<Unit> {
        return authService.signup(SignupRequest(email, pw))
    }
}