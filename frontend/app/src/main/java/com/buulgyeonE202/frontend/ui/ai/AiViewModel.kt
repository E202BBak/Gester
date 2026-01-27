package com.buulgyeonE202.frontend.ui.ai // 이 파일이 저장된 주소

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// 개발자 디버깅용 log
import android.util.Log

// 안드로이드 생명주기
// LiveData: 밖에서 읽기만 할 수 있음
// MutableLiveData: 내부에서 값 변경 가능
// -> AI가 인식한 ID가 바뀌면 화면 UI에 다시 그리라고 실시간으로 알려주는 역할
// ViewModel: 화면이 회전하거나 잠시 꺼져도 AI 연산 데이터가 삭제되지 않도록 보호
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

// 프로젝트 전용 데이터 및 관리
// BluetoothManager: 블루투스 쏴주는 매니저
// GestureClassifier: 각도, 거리 등 연동 제스처 계산기
import com.buulgyeonE202.frontend.data.manager.BluetoothManager
import com.buulgyeonE202.frontend.utils.GestureClassifier

// 데이터 저장 및 계산
import android.graphics.PointF // 손가락 좌표
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult
import kotlin.collections.ArrayDeque

// 데이터 송신용
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.buulgyeonE202.frontend.data.manager.HidControlManager



@HiltViewModel
class AiViewModel @Inject constructor(
    private val hidControlManager: HidControlManager
) : ViewModel() {

    // 제스처 판정 임계값
    private val frameLen = 5
    private val angleThreshold = 30.0
    private val distThreshold = 0.05f

    // 디버깅 및 로그용 LiveData
    private val _gestureLog = MutableLiveData<String>()
    val gestureLog: LiveData<String> get() = _gestureLog

    // 1. 제스처 레이블 버퍼(최빈값 추출)
    private val gestureBuffer = ArrayDeque<String>(frameLen)

    // 2. 좌표 버퍼(각도 계산용)
    private val coordinateBuffer = ArrayDeque<Pair<PointF, PointF>>(frameLen)
    private var lastSentGesture = ""

    /**
     * MediaPipe에서 인식된 클래스명(Label)을 받아 처리
     */
    fun onGestureDetected(result: GestureRecognizerResult) {

        // result.landmarks().firstOrNull(): 화면에서 감지된 첫 번째 손의 21개 마디 좌표 리스트
        // result.gestures().firstOrNull(): 첫 번째 손이 취하고 있는 제스처 후보들의 리스트
        val landmarks = result.landmarks().firstOrNull() ?: return
        val label = result.gestures().firstOrNull()?.firstOrNull()?.categoryName() ?: "None"

        // 버퍼 업데이트
        updateBuffers(label, landmarks)

        // frameLen에 따라 로직 실행
        if (gestureBuffer.size == frameLen) {
            val smoothedGesture = calculateMode(gestureBuffer) // 최빈값 계산

            // 기하학 분석
            val finalActionId = processHybridLogic(smoothedGesture, landmarks)
            sendToReceiver(finalActionId)
            Log.d("AiViewModel", "Final Action Sent: $finalActionId")
        }
    }

    // 버퍼 업데이트용
    private fun updateBuffers(
        label: String,
        landmarks: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>
    ) {
        if (gestureBuffer.size >= frameLen) gestureBuffer.removeFirst()
        gestureBuffer.addLast(label)

        if (coordinateBuffer.size >= frameLen) coordinateBuffer.removeFirst()
        // Wrist(0)와 Index Tip(8) 좌표 저장
        coordinateBuffer.addLast(
            Pair(
                PointF(landmarks[0].x(), landmarks[0].y()),
                PointF(landmarks[8].x(), landmarks[8].y())
            )
        )
    }

    // 거리, 각도 계산 후 최종 label 추출용
    private fun processHybridLogic(
        smoothedGesture: String,
        landmarks: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>
    ): String {
        // 기본값 설정
        var actionId = "ID_${smoothedGesture.uppercase()}"

        // A. 젓가락 제스처 (Victory 형태일 때 거리 추가 체크)
        if (smoothedGesture == "Victory" || smoothedGesture == "Victory_90") {
            val dist = GestureClassifier.getDistance(landmarks[8], landmarks[12])
            if (dist < distThreshold) {
                actionId =
                    if (smoothedGesture == "Victory") "ID_CHOPSTICKS_HORIZONTAL" else "ID_CHOPSTICKS_VERTICAL"
            }
        }

        // B. 다이얼 제스처 (버퍼가 꽉 찼을 때 각도 변화량 체크)
        if (coordinateBuffer.size == frameLen) {
            val start = coordinateBuffer.first()
            val end = coordinateBuffer.last()
            val angleDiff = GestureClassifier.calculateAngleDiff(
                start.first,
                start.second,
                end.first,
                end.second
            )

            if (angleDiff >= angleThreshold) {
                coordinateBuffer.clear() // 중복 인식 방지
                return "ID_DIAL_TURN"
            }
        }

        return actionId
    }

    // 최빈값 계산용
    private fun calculateMode(buffer: List<String>): String {
        return buffer.groupBy { it }
            .maxByOrNull { it.value.size }
            ?.key ?: "None"
    }

    val gestureToKeyCode = mapOf(
            "ID_THUMB_UP"              to 0x1E.toByte(),
            "ID_VICTORY"               to 0x1F.toByte(),
            "ID_CHOPSTICKS_HORIZONTAL" to 0x20.toByte(),
            "ID_CHOPSTICKS_VERTICAL"   to 0x21.toByte(),
            "ID_DIAL_TURN"             to 0x22.toByte(),
    )//추후 연결 로직바뀔예정이다 : message값 -> 키보드 바이트값으로

    // 블루투스 통신용
    private fun sendToReceiver(message: String) {
        if (!hidControlManager.connectionState.value) {
            Log.d("AiViewModel", "HID 연결 안됨")
            return
        }

        val keyCode = gestureToKeyCode[message] ?: return
        hidControlManager.sendKey(keyCode)
    }
}