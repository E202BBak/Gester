package com.buulgyeonE202.frontend.ui.remote.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.data.manager.BluetoothManager // 성현님이 만든 그 파일!
import com.buulgyeonE202.frontend.data.manager.HidControlManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UniversalControlViewModel @Inject constructor(
    private val hidManager: HidControlManager,      // PC 제어 (키보드)
    private val bluetoothManager: BluetoothManager  // 라즈베리파이 제어 (성현님 코드)
) : ViewModel() {

    // [연결] 두 기기 모두 연결 시도
    fun connectAll() {
        // 1. PC (HID) 초기화
        hidManager.initialize()

        // 2. 라즈베리파이 연결 (이미 만든 connectToPi 활용)
        viewModelScope.launch {
            if (!bluetoothManager.isConnected) {
                bluetoothManager.connectToPi()
            }
        }
    }

    // [기능 1] PC만 제어 (PPT 다음장)
    fun pcNextSlide() {
        viewModelScope.launch {
            hidManager.sendKey(0x4F.toByte()) // 오른쪽 화살표
        }
    }

    // [기능 2] 짐벌만 제어 (정면 보기)
    fun gimbalCenter() {
        viewModelScope.launch {
            bluetoothManager.sendCoordinates(0.5f, 0.5f)
        }
    }

    // [기능 3] ★ 동시 제어 (발표 시작!)
    fun startPresentation() {
        viewModelScope.launch {
            // PC에게는 "다음 장 넘겨"
            hidManager.sendKey(0x4F.toByte())

            // 짐벌에게는 "나를 쳐다봐"
            bluetoothManager.sendCoordinates(0.5f, 0.5f)
        }
    }

    // 예: 발표 처음부터 시작 (Shift + F5)
    fun startPptFromBeginning() {
        // 0x3E: F5 키
        // 2: Left Shift (Modifier)
        hidManager.sendKey(0x3E.toByte(), 2)
    }
}