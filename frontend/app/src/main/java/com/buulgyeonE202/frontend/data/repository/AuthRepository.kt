package com.buulgyeonE202.frontend.data.repository

import com.buulgyeonE202.frontend.data.api.AuthService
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
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authService: AuthService
) {
    // 0. 이메일 중복 체크
    suspend fun checkEmailDuplicate(email: String): Response<CheckEmailResponse> {
        return authService.checkEmailDuplicate(EmailRequest(email))
    }

    // 1. 로그인
    suspend fun login(email: String, password: String): Response<LoginResponse> {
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

    // 5. [수정] 인증코드 발송 (OTP 파라미터 삭제! 이메일만 보냄)
    suspend fun sendCode(email: String): Response<Unit> {
        // EmailRequest에 email만 담아서 보냄 (서버가 알아서 생성함)
        return authService.sendCode(EmailRequest(email))
    }

    // 6. 인증코드 검증
    suspend fun verifyCode(email: String, code: String): Response<VerifyResponse> {
        // request 변수명은 otp로 유지 (이전 단계에서 수정한 대로)
        return authService.verifyCode(EmailVerifyRequest(email, otp = code))
    }

    /**
     * 7. [수정] 회원가입
     * - verificationToken 파라미터 추가
     * - SignupRequest 객체에도 토큰을 담아서 전송
     */
    suspend fun signup(email: String, password: String, verificationToken: String?): Response<Unit> {
        return authService.signup(SignupRequest(email, password, verificationToken))
    }

    /**
     * 8. 비밀번호 변경 (1.4)
     * @param current 현재 비밀번호
     * @param next 새 비밀번호
     * @param token 인증번호 확인(1.8) 후 얻은 검증 토큰
     */
    suspend fun changePassword(current: String, next: String, token: String): Response<Unit> {
        return authService.changePassword(
            PasswordChangeRequest(current, next, token)
        )
    }

    /**
     * 9. 회원 탈퇴 (1.6)
     */
    suspend fun withdraw(): Response<Unit> {
        return authService.withdraw()
    }
}