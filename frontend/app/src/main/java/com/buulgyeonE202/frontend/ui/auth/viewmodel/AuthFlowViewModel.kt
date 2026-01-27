package com.buulgyeonE202.frontend.ui.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.data.repository.AuthRepository
import com.buulgyeonE202.frontend.data.manager.TokenManager
import com.buulgyeonE202.frontend.ui.auth.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthFlowViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthFlowUiState())
    val uiState: StateFlow<AuthFlowUiState> = _uiState

    private var timerJob: Job? = null

    // --- 입력 값 변경 함수들 ---
    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null) }
    }

    fun onCodeChange(code: String) {
        val trimmed = code.take(_uiState.value.codeLength)
        _uiState.update { it.copy(code = trimmed, codeError = null) }
    }

    fun onPasswordChange(pw: String) {
        _uiState.update { it.copy(password = pw, passwordError = null) }
    }

    fun onPasswordConfirmChange(pw: String) {
        _uiState.update { it.copy(passwordConfirm = pw, passwordConfirmError = null) }
    }

    fun onBack() {
        when (_uiState.value.step) {
            AuthStep.EMAIL -> Unit
            AuthStep.CODE -> {
                stopTimer()
                _uiState.update { it.copy(step = AuthStep.EMAIL, emailError = null) }
            }
            AuthStep.PASSWORD -> {
                _uiState.update { it.copy(step = AuthStep.CODE, codeError = null) }
            }
        }
    }

    // 각 단계별 "다음" 버튼 클릭 시 동작
    fun onPrimaryClick() {
        val currentState = _uiState.value

        when (currentState.step) {

            // 1️⃣ [이메일 단계]
            AuthStep.EMAIL -> {
                // 1. 이메일 유효성 검사
                if (currentState.email.isBlank()) {
                    _uiState.update { it.copy(emailError = "이메일을 입력해주세요.") }
                    return
                }

                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(currentState.email).matches()) {
                    _uiState.update { it.copy(emailError = "올바른 이메일 형식이 아닙니다.") }
                    return
                }

                viewModelScope.launch {
                    try {
                        // 1. 중복 확인 요청
                        val checkResponse = repository.checkEmailDuplicate(currentState.email)

                        if (checkResponse.isSuccessful) {
                            // 내용(isDuplicate)을 확인
                            val result = checkResponse.body()
                            val isDuplicate = result?.isDuplicate == true

                            if (isDuplicate) {
                                // 중복이면 여기서 멈춤
                                _uiState.update { it.copy(emailError = "이미 가입된 이메일입니다.") }
                            } else {
                                // 중복이 아닐 때만(false) -> 인증번호 발송 진행
                                val sendResponse = repository.sendCode(currentState.email)

                                if (sendResponse.isSuccessful) {
                                    _uiState.update {
                                        it.copy(
                                            step = AuthStep.CODE,
                                            code = "",
                                            secondsLeft = 180,
                                            codeError = null,
                                            emailError = null
                                        )
                                    }
                                    startTimer()
                                } else {
                                    _uiState.update { it.copy(emailError = "인증번호 발송 실패") }
                                }
                            }
                        } else {
                            // HTTP 에러 (4xx, 5xx)
                            _uiState.update { it.copy(emailError = "서버 오류: ${checkResponse.code()}") }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        _uiState.update { it.copy(emailError = "네트워크 오류") }
                    }
                }
            }

            // 2️⃣ [인증번호 단계]
            AuthStep.CODE -> {
                if (currentState.code.length != currentState.codeLength) {
                    _uiState.update { it.copy(codeError = "인증번호 ${currentState.codeLength}자리를 입력해주세요.") }
                    return
                }

                viewModelScope.launch {
                    try {
                        val response = repository.verifyCode(currentState.email, currentState.code)

                        if (response.isSuccessful) {
                            stopTimer()

                            // 🔥 [수정] 이제 verificationToken을 직접 꺼낼 수 있습니다!
                            val token = response.body()?.verificationToken ?: ""

                            // 로그로 토큰이 잘 들어왔는지 확인해보세요
                            android.util.Log.d("AuthCheck", "받은 토큰: $token")

                            _uiState.update {
                                it.copy(
                                    step = AuthStep.PASSWORD,
                                    codeError = null,
                                    verificationToken = token // ✅ 꽉 찬 토큰 저장 완료
                                )
                            }
                        } else {
                            _uiState.update { it.copy(codeError = "인증번호가 일치하지 않습니다.") }
                        }
                    } catch (e: Exception) {
                        _uiState.update { it.copy(codeError = "네트워크 오류") }
                    }
                }
            }

            // 3️⃣ [비밀번호 단계]
            AuthStep.PASSWORD -> {
                if (currentState.password.length < 8) {
                    _uiState.update { it.copy(passwordError = "비밀번호는 8자 이상이어야 합니다.") }
                    return
                }

                if (currentState.password != currentState.passwordConfirm) {
                    _uiState.update {
                        it.copy(passwordError = null, passwordConfirmError = "비밀번호가 일치하지 않습니다.")
                    }
                    return
                }

                viewModelScope.launch {
                    try {
                        // 🔥 [수정 2] 회원가입 요청 시 저장해둔 토큰(verificationToken)을 함께 전송
                        // (repository.signup 함수 인자에 verificationToken 추가 필요)
                        val signupResponse = repository.signup(
                            email = currentState.email,
                            password = currentState.password,
                            verificationToken = currentState.verificationToken // ✅ 함께 전송
                        )

                        if (signupResponse.isSuccessful) {
                            // 2. 가입 성공 시 -> 바로 로그인 시도! (자동 로그인)
                            val loginResponse = repository.login(currentState.email, currentState.password)

                            if (loginResponse.isSuccessful) {
                                // 🔥 [수정] 이제 wrapper(.result) 없이 바로 데이터가 들어있습니다.
                                val loginData = loginResponse.body()

                                if (loginData != null) {
                                    // refreshToken이 없으면 빈 문자열("")로 처리
                                    val refreshToken = loginData.refreshToken ?: ""

                                    // 토큰 저장
                                    tokenManager.saveTokens(loginData.accessToken, refreshToken)

                                    // 4. 홈 화면 이동 신호
                                    _uiState.update {
                                        it.copy(navigateToHome = true, passwordError = null)
                                    }
                                } else {
                                    _uiState.update { it.copy(passwordError = "로그인 응답 데이터가 비어있습니다.") }
                                }
                            } else {
                                _uiState.update { it.copy(passwordError = "가입은 성공했으나 로그인 실패") }
                            }
                        } else {
                            _uiState.update { it.copy(passwordError = "가입 실패: ${signupResponse.code()}") }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        _uiState.update { it.copy(passwordError = "네트워크 오류") }
                    }
                }
            }
        }
    }

    private fun startTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (_uiState.value.secondsLeft > 0 && _uiState.value.step == AuthStep.CODE) {
                delay(1000)
                _uiState.update { it.copy(secondsLeft = (it.secondsLeft - 1).coerceAtLeast(0)) }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }
}