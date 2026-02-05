package com.buulgyeonE202.frontend.ui.ai

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.data.manager.HidControlManager
import com.buulgyeonE202.frontend.data.repository.GestureRepository
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.buulgyeonE202.frontend.data.manager.AiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 제스처 인식 ViewModel
 *
 * 역할:
 * - 상태 관리 (LiveData)
 * - AiManager에 로직 위임
 * - HidControlManager로 통신
 *
 * 통신: HidControlManager → 컴퓨터 (HID Keyboard)
 */
@HiltViewModel
class AiViewModel @Inject constructor(
    private val aiManager: AiManager,              // 순수 로직 담당
    private val hidControlManager: HidControlManager,  // 컴퓨터 HID 통신
    private val repository: GestureRepository // DB 조회를 위해 주입
) : ViewModel() {

    companion object {
        private const val TAG = "AiViewModel"
    }

    // 디버깅 및 UI용 LiveData
    private val _gestureLog = MutableLiveData<String>()
    val gestureLog: LiveData<String> get() = _gestureLog

    private val _lastActionId = MutableLiveData<String>()
    val lastActionId: LiveData<String> get() = _lastActionId

    // ★ 2초 딜레이용
    private var lastSentTime = 0L
    private val sendDelayMs = 5000L  // 2초

    // 제스처 → HID 키코드 매핑 (PPT 단축키 등)
    // (USB HID Usage Table 기준)
    // [1] Modifier 상수 정의 (USB HID 표준)
    private object Modifier {
        const val NONE: Byte = 0x00
        const val CTRL: Byte = 0x01
        const val SHIFT: Byte = 0x02
        const val ALT: Byte = 0x04
        const val WIN: Byte = 0x08
        // 조합: Win + Ctrl = 0x08 | 0x01 = 0x09
        const val WIN_CTRL: Byte = 0x09
    }

    // [2] 맵 구조 변경: String -> Pair<키코드, 모디파이어>
    private val commandToByteMap = mapOf(
        // --- 1. PPT 제어 (단일 키) ---
        "KEY_F5" to Pair(0x3E.toByte(), Modifier.NONE),
        "KEY_RIGHT" to Pair(0x4F.toByte(), Modifier.NONE),
        "KEY_LEFT" to Pair(0x50.toByte(), Modifier.NONE),
        "KEY_HOME" to Pair(0x4A.toByte(), Modifier.NONE),
        "KEY_B" to Pair(0x05.toByte(), Modifier.NONE),
        "KEY_W" to Pair(0x1A.toByte(), Modifier.NONE),
        "KEY_ESC" to Pair(0x29.toByte(), Modifier.NONE),

        // --- 2. 미디어 제어 (Alt + P) ---
        // P(0x13) + Alt(0x04)
        "KEY_ALT_P" to Pair(0x13.toByte(), Modifier.ALT),

        // --- 3. 윈도우/가상 데스크탑 제어 (Win + Ctrl + Arrow) ---
        // Left(0x50) + Win_Ctrl(0x09)
        "KEY_WIN_LEFT" to Pair(0x50.toByte(), Modifier.WIN_CTRL),
        "KEY_WIN_RIGHT" to Pair(0x4F.toByte(), Modifier.WIN_CTRL)
    )

    /**
     * MediaPipe 제스처 인식 결과 처리
     */
    fun onGestureDetected(result: GestureRecognizerResult) {
        // AiManager에 로직 위임
        val actionId = aiManager.processGestureResult(result)
        Log.d("AiViewModel", "$actionId")

        // 버퍼가 아직 안 찼으면 null 반환됨
        if (actionId == null) {
            _gestureLog.postValue("버퍼링 중... ${aiManager.getBufferStatus()}")
            return
        }

        // 2. 변환 없이 바로 DB 조회
        viewModelScope.launch(Dispatchers.IO) {
            val hidCommand = repository.getCommandByGesture(actionId) // 그대로 전달

            if (hidCommand != null) {
                _lastActionId.postValue(hidCommand)
                _gestureLog.postValue("인식: $actionId → 명령: $hidCommand")

                // 3. 전송
                sendToReceiver(hidCommand)
            } else {
                _gestureLog.postValue("매핑 없음: $actionId")
            }
        }
    }

    /**
     * HID 통신 (컴퓨터로 키코드 전송)
     */
    private fun sendToReceiver(commandString: String) {
        if (!hidControlManager.connectionState.value) {
            Log.d(TAG, "HID 연결 안됨")
            return
        }

        // [3] 맵에서 키코드와 모디파이어를 둘 다 꺼냄
        val commandPair = commandToByteMap[commandString]

        if (commandPair == null) {
            Log.d(TAG, "전송 실패: 매핑 없음 ($commandString)")
            return
        }

        val (keyCode, modifier) = commandPair // 구조 분해 선언

        // 딜레이 체크
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastSentTime < sendDelayMs) {
            return
        }
        lastSentTime = currentTime

        // [4] sendKey 호출 시 modifier도 같이 전달
        // (HidControlManager의 sendKey 함수는 이미 modifier 인자를 받도록 되어 있음)
        hidControlManager.sendKey(keyCode, modifier)

        Log.d(TAG, "HID 전송: $commandString (Key:0x${String.format("%02X", keyCode)}, Mod:0x${String.format("%02X", modifier)})")
    }

    /**
     * 버퍼 초기화
     */
    fun reset() {
        aiManager.reset()
        _gestureLog.postValue("초기화됨")
        _lastActionId.postValue("")
    }

    override fun onCleared() {
        super.onCleared()
        aiManager.reset()
    }
}
