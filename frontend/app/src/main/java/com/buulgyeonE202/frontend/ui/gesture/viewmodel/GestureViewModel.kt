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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GestureViewModel @Inject constructor( // 🔥 클래스 이름 확인 (파일과 일치)
    private val repository: GestureRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    // 1. [핵심 변경] DB를 실시간 구독 (getAllPresets)
    // DB 내용이 바뀌면(삭제, 추가 등) 자동으로 UI인 serverPresets가 업데이트됩니다.
    val serverPresets: StateFlow<List<PresetSaveRequest>> = repository.getAllPresets()
        .map { dbList ->
            // DB 데이터(GesturePreset) -> UI 데이터(PresetSaveRequest) 변환
            dbList.map { entity ->
                PresetSaveRequest(
                    // var로 변경한 변수들에 값 채워넣기
                    id = entity.id.toString(),
                    name = entity.name,
                    gestureId = entity.iconName, // iconName을 gestureId로 사용
                    actionTitle = "저장된 액션", // DB에 없는 경우 기본값
                    actionDescription = entity.description,
                    isRepresentative = entity.isFavorite
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 2. 기능 및 제스처 목록 (기존 유지)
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

    // 4. [수정됨] 새로고침 로직
    // 예전처럼 response를 받아서 처리하는 게 아니라,
    // "서버에서 가져와서 DB에 넣어줘"라고 요청(refreshPresets)만 합니다.
    fun fetchUserPresets() {
        viewModelScope.launch {
            Log.d("GestureDEBUG", "🔄 목록 새로고침 요청")
            repository.refreshPresets()
            // refreshPresets가 끝나면 DB가 업데이트되고,
            // 위의 serverPresets가 자동으로 감지해서 화면을 바꿉니다.
        }
    }

    // 5. 저장 로직
    fun updateGestureAssignment(
        presetName: String,
        actionTitle: String,
        actionDescription: String,
        gestureId: Int,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            // 저장 요청 (성공 여부 Boolean 반환)
            val isSuccess = repository.savePreset(
                presetName = presetName,
                actionTitle = actionTitle,
                actionDescription = actionDescription,
                gestureId = gestureId.toString()
            )

            if (isSuccess) {
                Log.d("GestureDEBUG", "✅ 서버 저장 성공")
                onSuccess()
            } else {
                Log.e("GestureDEBUG", "❌ 서버 저장 실패")
                onSuccess()
            }
        }
    }

    // --- 기존 목록 조회 로직 ---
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

    // 대표 설정
    fun setRepresentative(id: String) {
        viewModelScope.launch {
            repository.setRepresentative(id)
        }
    }

    // 삭제 기능
    fun deletePreset(id: Long) {
        viewModelScope.launch {
            repository.deletePreset(id)
        }
    }
}