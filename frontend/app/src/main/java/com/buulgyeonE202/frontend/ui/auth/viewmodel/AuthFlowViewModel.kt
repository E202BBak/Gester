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

    private val _uiState = MutableStateFlow(AuthFlowUiState())
    val uiState: StateFlow<AuthFlowUiState> = _uiState

    private var timerJob: Job? = null

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun onCodeChange(code: String) {
        val max = _uiState.value.codeLength
        val trimmed = code.take(max)

        _uiState.update {
            it.copy(
                code = trimmed,
                codeError = null // ✅ 재입력 시 에러 해제
            )
        }
    }

    fun onPasswordChange(pw: String) {
        _uiState.update {
            it.copy(
                password = pw,
                passwordError = null // ✅ 재입력 시 에러 해제
            )
        }
    }

    fun onPasswordConfirmChange(pwConfirm: String) {
        _uiState.update {
            it.copy(
                passwordConfirm = pwConfirm,
                passwordConfirmError = null // ✅ 재입력 시 에러 해제
            )
        }
    }

    fun onBack() {
        when (_uiState.value.step) {
            AuthStep.EMAIL -> Unit
            AuthStep.CODE -> {
                stopTimer()
                _uiState.update { it.copy(step = AuthStep.EMAIL) }
            }
            AuthStep.PASSWORD -> {
                _uiState.update { it.copy(step = AuthStep.CODE) }
            }
        }
    }

    fun onPrimaryClick() {
        when (_uiState.value.step) {
            AuthStep.EMAIL -> {
                _uiState.update {
                    it.copy(
                        step = AuthStep.CODE,
                        code = "",
                        secondsLeft = 180,
                        codeError = null
                    )
                }
                startTimer()
            }

            AuthStep.CODE -> {
                // ✅ 최소 검증: 코드가 4자리인지 + (예시) "1234"만 통과
                val state = _uiState.value
                val isLengthOk = state.code.length == state.codeLength
                val isValidCode = state.code == "1234"

                if (!isLengthOk) {
                    _uiState.update { it.copy(codeError = "인증번호를 모두 입력해주세요.") }
                    return
                }
                if (!isValidCode) {
                    _uiState.update { it.copy(codeError = "인증번호가 올바르지 않습니다.") }
                    return
                }

                stopTimer()
                _uiState.update { it.copy(step = AuthStep.PASSWORD, codeError = null) }
            }

            AuthStep.PASSWORD -> {
                val state = _uiState.value

                // ✅ 최소 검증: 비번 길이 + 비번 확인 일치
                var pwError: String? = null
                var pwConfirmError: String? = null

                if (state.password.length < 8) {
                    pwError = "비밀번호는 8자 이상이어야 합니다."
                }

                if (state.passwordConfirm.isBlank()) {
                    pwConfirmError = "비밀번호 확인을 입력해주세요."
                } else if (state.password != state.passwordConfirm) {
                    pwConfirmError = "비밀번호가 일치하지 않습니다."
                }

                if (pwError != null || pwConfirmError != null) {
                    _uiState.update {
                        it.copy(
                            passwordError = pwError,
                            passwordConfirmError = pwConfirmError
                        )
                    }
                    return
                }

                // 성공 처리(지금은 UI만)
                _uiState.update { it.copy(passwordError = null, passwordConfirmError = null) }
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
        stopTimer()
        super.onCleared()
    }
}
