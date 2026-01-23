package com.buulgyeonE202.frontend.ui.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.ui.auth.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthFlowViewModel : ViewModel() {

    // ✅ 화면에 뿌릴 상태
    private val _uiState = MutableStateFlow(AuthFlowUiState())
    val uiState: StateFlow<AuthFlowUiState> = _uiState

    // ✅ 타이머 코루틴 잡(Job) 저장용
    private var timerJob: Job? = null

    /**
     * ✅ 이메일 입력값 변경
     */
    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    /**
     * ✅ 인증번호 입력값 변경
     */
    fun onCodeChange(code: String) {
        // codeLength만큼만 입력되게 제한(예: 4칸이면 4글자까지만)
        val max = _uiState.value.codeLength
        val trimmed = code.take(max)
        _uiState.update { it.copy(code = trimmed) }
    }

    /**
     * ✅ 비밀번호 입력값 변경
     */
    fun onPasswordChange(pw: String) {
        _uiState.update { it.copy(password = pw) }
    }

    /**
     * ✅ 비밀번호 확인 입력값 변경
     */
    fun onPasswordConfirmChange(pwConfirm: String) {
        _uiState.update { it.copy(passwordConfirm = pwConfirm) }
    }

    /**
     * ✅ 상단 뒤로가기 눌렀을 때
     * - 이전 step으로 이동
     */
    fun onBack() {
        when (_uiState.value.step) {
            AuthStep.EMAIL -> {
                // 첫 단계면 더 이상 뒤로갈 곳 없음 (화면 pop은 Screen에서 처리)
            }
            AuthStep.CODE -> {
                stopTimer()
                _uiState.update { it.copy(step = AuthStep.EMAIL) }
            }
            AuthStep.PASSWORD -> {
                _uiState.update { it.copy(step = AuthStep.CODE) }
            }
        }
    }

    /**
     * ✅ 아래 버튼(다음/완료) 눌렀을 때
     * - EMAIL -> CODE (타이머 시작)
     * - CODE -> PASSWORD (타이머 정지)
     * - PASSWORD -> 완료(여기서는 일단 화면만 끝났다고 가정)
     */
    fun onPrimaryClick() {
        when (_uiState.value.step) {
            AuthStep.EMAIL -> {
                // 다음 단계로 이동 + 타이머 시작
                _uiState.update {
                    it.copy(
                        step = AuthStep.CODE,
                        code = "",
                        secondsLeft = 180
                    )
                }
                startTimer()
            }

            AuthStep.CODE -> {
                // 다음 단계로 이동 + 타이머 종료
                stopTimer()
                _uiState.update { it.copy(step = AuthStep.PASSWORD) }
            }

            AuthStep.PASSWORD -> {
                // 여기서 실제론 회원가입/비번변경 API 호출 후 성공 처리
                // 지금은 UI/프리뷰 단계니까 일단 아무것도 안 함
            }
        }
    }

    /**
     * ✅ 인증 타이머 시작
     * - secondsLeft를 1초마다 감소
     */
    private fun startTimer() {
        stopTimer() // 중복 실행 방지

        timerJob = viewModelScope.launch {
            while (_uiState.value.secondsLeft > 0 && _uiState.value.step == AuthStep.CODE) {
                delay(1000)
                _uiState.update { it.copy(secondsLeft = (it.secondsLeft - 1).coerceAtLeast(0)) }
            }
        }
    }

    /**
     * ✅ 인증 타이머 종료
     */
    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }
}
