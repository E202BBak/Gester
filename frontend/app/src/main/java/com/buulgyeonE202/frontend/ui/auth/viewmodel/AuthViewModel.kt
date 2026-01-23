package com.buulgyeonE202.frontend.ui.auth.viewmodel

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow("IDLE")
    val loginState: StateFlow<String> = _loginState

    // ✅ UI가 이미 이걸 비밀번호 아래에 보여주고 있음
    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError

    fun clearLoginError() {
        _loginError.value = null
    }

    fun login(email: String, pw: String) {
        // ✅ 1) 버튼 클릭 시점에만 "형식" 검증
        // - 이메일: EMAIL_ADDRESS 패턴
        // - 비밀번호: 일단 최소 조건(빈 값 금지)만 적용 (원하면 8자 등으로 강화 가능)
        val isEmailValid = Patterns.EMAIL_ADDRESS.matcher(email).matches()
        val isPasswordValid = pw.isNotBlank()

        if (!isEmailValid || !isPasswordValid) {
            // ✅ 요구사항: 형식이 틀려도 이 문구 하나만
            _loginState.value = "ERROR"
            _loginError.value = "이메일 또는 비밀번호가 올바르지 않습니다."
            return
        }

        viewModelScope.launch {
            _loginState.value = "LOADING"
            _loginError.value = null

            try {
                val response = repository.login(email, pw)

                if (response.isSuccessful) {
                    val tokens = response.body()
                    Log.d("LOGIN", "성공! AccessToken: ${tokens?.accessToken}")
                    _loginState.value = "SUCCESS"
                } else {
                    Log.e("LOGIN", "실패: ${response.code()}")
                    _loginState.value = "ERROR"
                    _loginError.value = "이메일 또는 비밀번호가 올바르지 않습니다."
                }
            } catch (e: Exception) {
                Log.e("LOGIN", "에러 발생: ${e.message}")
                _loginState.value = "ERROR_NETWORK"
                // 네 정책에 따라 네트워크 문구를 따로 보여줄지/같은 문구로 통일할지 선택 가능
                _loginError.value = "네트워크 연결이 불안정합니다."
            }
        }
    }
}
