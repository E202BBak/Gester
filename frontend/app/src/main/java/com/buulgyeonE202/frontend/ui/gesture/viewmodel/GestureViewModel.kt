package com.buulgyeonE202.frontend.ui.gesture.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.data.model.request.PresetSaveRequest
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

    // 1. [수정] getAllPresets() 대신 직접 상태를 관리하는 변수를 사용합니다.
    private val _serverPresets = MutableStateFlow<List<PresetSaveRequest>>(emptyList())
    val serverPresets: StateFlow<List<PresetSaveRequest>> = _serverPresets.asStateFlow()

    // 2. 메타데이터 목록
    private val _actionList = MutableStateFlow<List<GestureActionItem>>(emptyList())
    val actionList: StateFlow<List<GestureActionItem>> = _actionList

    private val _gestureList = MutableStateFlow<List<GestureOption>>(emptyList())
    val gestureList: StateFlow<List<GestureOption>> = _gestureList

    // 3. 초기 데이터 로드
    fun loadInitialData() {
        fetchActions()
        fetchGestures()
        fetchUserPresets()
    }

    /**
     * 4. [수정] 서버 API(getPresetsFromApi)를 호출하여 직접 상태를 갱신합니다.
     * 이제 "Unresolved reference: refreshPresets" 에러가 사라집니다.
     */
    fun fetchUserPresets() {
        viewModelScope.launch {
            Log.d("GestureDEBUG", "🔄 서버 프리셋 목록 갱신 요청")
            // 레포지토리에 있는 실제 함수인 getPresetsFromApi()를 호출합니다.
            val result = repository.getPresetsFromApi()
            _serverPresets.value = result // 가져온 결과로 화면 갱신
        }
    }

    /**
     * 5. [수정] 레포지토리의 savePreset(request) 규격에 맞춰 호출합니다.
     */
    fun updateGestureAssignment(
        presetName: String,
        actionTitle: String,
        actionDescription: String,
        gestureId: Int,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            // 저장용 객체 생성
            val request = PresetSaveRequest(
                name = presetName,
                actionTitle = actionTitle,
                actionDescription = actionDescription,
                gestureId = gestureId.toString()
            )

            // 레포지토리의 savePreset(request) 호출
            val isSuccess = repository.savePreset(request)

            if (isSuccess) {
                Log.d("GestureDEBUG", "✅ 서버 저장 성공")
                fetchUserPresets() // 목록 갱신
                onSuccess()
            } else {
                Log.e("GestureDEBUG", "❌ 서버 저장 실패")
                onSuccess()
            }
        }
    }

    // --- 메타데이터 조회 (기존 유지) ---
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

    // 대표 설정 (레포지토리 함수명 확인)
    fun setRepresentative(id: String) {
        viewModelScope.launch {
            if (repository.setRepresentative(id)) fetchUserPresets()
        }
    }

    // 삭제 기능 (레포지토리 함수명 확인)
    fun deletePreset(id: Long) {
        viewModelScope.launch {
            if (repository.deletePreset(id)) fetchUserPresets()
        }
    }
}