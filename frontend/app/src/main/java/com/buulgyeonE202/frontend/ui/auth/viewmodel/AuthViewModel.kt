package com.buulgyeonE202.frontend.ui.auth.viewmodel

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.data.manager.TokenManager // ✅ TokenManager 추가
import com.buulgyeonE202.frontend.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val tokenManager: TokenManager // ✅ 토큰 저장을 위해 주입
) : ViewModel() {

    private val _loginState = MutableStateFlow("IDLE")
    val loginState: StateFlow<String> = _loginState

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError

    fun clearLoginError() {
        _loginError.value = null
    }

    fun login(email: String, pw: String) {
        // 1. 입력 형식 검증
        val isEmailValid = Patterns.EMAIL_ADDRESS.matcher(email).matches()
        val isPasswordValid = pw.isNotBlank()

        if (!isEmailValid || !isPasswordValid) {
            _loginState.value = "ERROR"
            _loginError.value = "이메일 또는 비밀번호가 올바르지 않습니다."
            return
        }

        viewModelScope.launch {
            _loginState.value = "LOADING"
            _loginError.value = null

            try {
                // 2. 서버 로그인 요청
                val response = repository.login(email, pw)

                if (response.isSuccessful) {
                    val loginData = response.body()

                    if (loginData != null) {
                        Log.d("LOGIN", "성공! AccessToken: ${loginData.accessToken}")

                        val refreshToken = loginData.refreshToken

                        // ✅ 토큰 저장
                        tokenManager.saveTokens(loginData.accessToken, refreshToken)

                        _loginState.value = "SUCCESS"
                    } else {
                        Log.e("LOGIN", "데이터 없음")
                        _loginState.value = "ERROR"
                        _loginError.value = "서버 응답 오류 (데이터 없음)"
                    }
                } else {
                    Log.e("LOGIN", "실패: ${response.code()}")
                    _loginState.value = "ERROR"
                    _loginError.value = "로그인 실패 (코드를 확인해주세요)"
                }
            } catch (e: Exception) {
                Log.e("LOGIN", "에러 발생: ${e.message}")
                _loginState.value = "ERROR_NETWORK"
                _loginError.value = "네트워크 연결이 불안정합니다."
            }
        }
    }
}