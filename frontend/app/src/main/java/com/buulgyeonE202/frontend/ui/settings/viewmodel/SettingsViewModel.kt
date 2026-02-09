package com.buulgyeonE202.frontend.ui.settings.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.data.manager.BluetoothManager
import com.buulgyeonE202.frontend.data.manager.HidControlManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val bluetoothManager: BluetoothManager, // 라즈베리파이(짐벌)
    private val hidControlManager: HidControlManager   // 윈도우(HID)
) : ViewModel() {
    // 🟢 [추가] 화면 진입 시 안전장치
    init {
        viewModelScope.launch {
            if (!bluetoothManager.isConnected) {
                bluetoothManager.connectToPi()
            }
        }
        hidControlManager.initialize()
    }
    // ------------------------------------------------------
    // 1. 짐벌 (라즈베리파이) 상태 관리
    // ------------------------------------------------------
    val gimbalConnected: StateFlow<Boolean> = bluetoothManager.connectionState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val gimbalStatusText: StateFlow<String> = gimbalConnected.map { isConnected ->
        if (isConnected) "연결됨" else "연결 안 됨"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "연결 안 됨"
    )

    fun toggleGimbalConnection() {
        viewModelScope.launch {
            if (gimbalConnected.value) {
                bluetoothManager.disconnect()
            } else {
                // 연결 시도 (블루투스 매니저의 connectToPi 호출)
                bluetoothManager.connectToPi()
            }
        }
    }

    // ------------------------------------------------------
    // 2. PC (HID 윈도우) 상태 관리
    // ------------------------------------------------------
    val pcConnected: StateFlow<Boolean> = hidControlManager.connectionState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val pcStatusText: StateFlow<String> = pcConnected.map { isConnected ->
        if (isConnected) "연결됨" else "연결 안 됨"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "연결 안 됨"
    )

    fun togglePcConnection() {
        // HID는 보통 시스템 설정에서 연결하므로, 앱에서는 초기화/검색 모드 진입 정도만 수행
        if (!pcConnected.value) {
            hidControlManager.initialize() // 검색 가능 모드 등 재활성화
        }
        // HID 연결 해제는 보통 OS단에서 끊기 때문에 별도 로직이 없다면 비워듬.
    }
}