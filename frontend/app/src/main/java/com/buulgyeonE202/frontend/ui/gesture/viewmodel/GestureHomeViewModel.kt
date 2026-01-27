package com.buulgyeonE202.frontend.ui.gesture.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.data.model.request.auth.PresetSaveRequest
import com.buulgyeonE202.frontend.data.repository.AuthRepository
import com.buulgyeonE202.frontend.data.repository.GestureRepository
import com.buulgyeonE202.frontend.ui.gesture.model.GestureActionItem
import com.buulgyeonE202.frontend.ui.gesture.model.GestureOption
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GestureHomeViewModel @Inject constructor(
    private val repository: GestureRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    // 1. 서버 프리셋 목록 상태 관리
    private val _serverPresets = MutableStateFlow<List<PresetSaveRequest>>(emptyList())
    val serverPresets: StateFlow<List<PresetSaveRequest>> = _serverPresets.asStateFlow()

    // 2. 메타데이터 목록 (필요 시 사용, 홈 화면에서는 잘 안 쓰일 수 있음)
    private val _actionList = MutableStateFlow<List<GestureActionItem>>(emptyList())
    val actionList: StateFlow<List<GestureActionItem>> = _actionList

    private val _gestureList = MutableStateFlow<List<GestureOption>>(emptyList())
    val gestureList: StateFlow<List<GestureOption>> = _gestureList

    /**
     * 초기 데이터 로드
     */
    fun loadInitialData() {
        fetchActions() // 필요 없으면 주석 처리 가능
        fetchGestures() // 필요 없으면 주석 처리 가능
        fetchUserPresets()
    }

    /**
     * 서버에서 프리셋 목록을 가져와 상태(StateFlow)를 업데이트합니다.
     */
    fun fetchUserPresets() {
        viewModelScope.launch {
            Log.d("GestureDEBUG", "🔄 서버 프리셋 갱신 요청")
            val presets = repository.getPresetsFromApi()
            _serverPresets.value = presets
        }
    }

    // 생성 로직은 GestureViewModel의 createInitialPreset()과
    // registerMapping()으로 이동했습니다.

    /**
     * 서버에 등록된 기능(Action) 목록을 조회합니다.
     */
    fun fetchActions() {
        viewModelScope.launch {
            val response = authRepository.getActions()
            if (response.isSuccessful) {
                _actionList.value = response.body()?.result ?: emptyList()
            }
        }
    }

    /**
     * 서버에 등록된 제스처(Gesture) 종류 목록을 조회합니다.
     */
    fun fetchGestures() {
        viewModelScope.launch {
            val response = authRepository.getGestures()
            if (response.isSuccessful) {
                _gestureList.value = response.body()?.result ?: emptyList()
            }
        }
    }

    /**
     * 특정 프리셋을 대표 제스처로 설정합니다.
     */
    fun setRepresentative(id: String) {
        viewModelScope.launch {
            val success = repository.setRepresentative(id)
            if (success) {
                Log.d("GestureDEBUG", "✅ 대표 설정 성공")
                fetchUserPresets() // 상태 동기화
            }
        }
    }

    /**
     * 특정 프리셋을 삭제합니다.
     */
    fun deletePreset(id: Long) {
        viewModelScope.launch {
            val success = repository.deletePreset(id)
            if (success) {
                Log.d("GestureDEBUG", "✅ 삭제 성공")
                fetchUserPresets() // 삭제 후 목록 갱신
            }
        }
    }
}