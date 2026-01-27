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
class GestureViewModel @Inject constructor(
    private val repository: GestureRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _serverPresets = MutableStateFlow<List<PresetSaveRequest>>(emptyList())
    val serverPresets: StateFlow<List<PresetSaveRequest>> = _serverPresets.asStateFlow()

    private val _actionList = MutableStateFlow<List<GestureActionItem>>(emptyList())
    val actionList: StateFlow<List<GestureActionItem>> = _actionList

    private val _gestureList = MutableStateFlow<List<GestureOption>>(emptyList())
    val gestureList: StateFlow<List<GestureOption>> = _gestureList

    // 현재 작업 중인 mappingId 상태 관리
    private val _currentMappingId = MutableStateFlow<Int?>(null)
    val currentMappingId = _currentMappingId.asStateFlow()

    fun loadInitialData() {
        fetchActions()
        fetchGestures()
        fetchUserPresets()
    }

    // 프리셋 이름만 먼저 생성하여 mappingId 획득
    fun createInitialPreset(name: String, onSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            val response = repository.createPreset(name)
            if (response != null) {
                _currentMappingId.value = response.mappingId
                onSuccess(response.mappingId)
            } else {
                Log.e("GestureDEBUG", "❌ 프리셋 생성 실패")
            }
        }
    }

    //상세 뷰에서 기능과 제스처를 최종 등록/수정 (PATCH)*/
    fun registerMapping(mappingId: Int, actionId: Int, gestureId: Int, onComplete: () -> Unit) {
        viewModelScope.launch {
            // ✅ 수정: 레포지토리 함수가 직접 Boolean을 반환함
            val isSuccess = repository.updateMapping(mappingId, actionId, gestureId)

            if (isSuccess) {
                Log.d("GestureDEBUG", "✅ 매핑 등록/수정 성공: ID $mappingId")
                fetchUserPresets() // 서버 목록 갱신
                onComplete()
            } else {
                Log.e("GestureDEBUG", "❌ 매핑 등록 실패")
            }
        }
    }

    /**
     * 서버 프리셋 목록 갱신
     */
    fun fetchUserPresets() {
        viewModelScope.launch {
            val result = repository.getPresetsFromApi()
            _serverPresets.value = result
        }
    }

    // --- 메타데이터 조회 ---
    fun fetchActions() {
        viewModelScope.launch {
            val response = authRepository.getActions()
            if (response.isSuccessful) _actionList.value = response.body()?.result ?: emptyList()
        }
    }

    fun fetchGestures() {
        viewModelScope.launch {
            val response = authRepository.getGestures()
            if (response.isSuccessful) _gestureList.value = response.body()?.result ?: emptyList()
        }
    }

    fun setRepresentative(id: String) {
        viewModelScope.launch {
            if (repository.setRepresentative(id)) fetchUserPresets()
        }
    }

    fun deletePreset(id: Long) {
        viewModelScope.launch {
            if (repository.deletePreset(id)) fetchUserPresets()
        }
    }
}