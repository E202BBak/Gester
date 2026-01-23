package com.buulgyeonE202.frontend.ui.ai // 이 파일이 저장된 주소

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
import com.buulgyeonE202.frontend.data.manager.BluetoothManager

// 데이터 저장 및 계산
import java.util.*
import kotlin.collections.ArrayDeque

class AiViewModel(
    private val bluetoothManager: BluetoothManager //
) : ViewModel() {

    // 디버깅 및 로그용 LiveData
    private val _gestureLog = MutableLiveData<String>()
    val gestureLog: LiveData<String> get() = _gestureLog

    // 5프레임 스무딩 버퍼 (String 타입으로 변경)
    private val gestureBuffer = ArrayDeque<String>(5)
    private var lastSentGesture = ""

    /**
     * MediaPipe에서 인식된 클래스명(Label)을 받아 처리
     */
    fun onGestureDetected(label: String) {
        // 1. 버퍼 업데이트 (5프레임 유지)
        if (gestureBuffer.size >= 5) {
            gestureBuffer.removeFirst()
        }
        gestureBuffer.addLast(label)

        // 2. 5개 프레임이 가득 찼을 때만 판정
        if (gestureBuffer.size == 5) {
            val mostFrequentGesture = calculateMode(gestureBuffer)

            // 3. 이전 전송값과 다를 때만 전송 (중복 전송 방지)
            // 테스트 해보고 수정할 필요 있음
            if (mostFrequentGesture != lastSentGesture && mostFrequentGesture != "None") {
                _gestureLog.postValue(mostFrequentGesture) // 로그용 데이터 업데이트
                sendToRobot(mostFrequentGesture)
                lastSentGesture = mostFrequentGesture

                Log.d("AiViewModel", "Final Gesture Sent: $mostFrequentGesture")
            }
        }
    }

    // 프래임 내 최빈값 추출
    private fun calculateMode(buffer: List<String>): String {
        return buffer.groupBy { it } // 같은 제스처끼리 그룹으로 묶기
            .maxByOrNull { it.value.size } // 개수가 가장 많은 그룹 찾기
            ?.key ?: "None" // 그 그룹 이름을 가져오는데 없으면 None
    }

    private fun sendToRobot(message: String) {
        if (bluetoothManager.isConnected()) { //
            bluetoothManager.sendMessage(message)
        }
    }
}