package com.buulgyeonE202.frontend.ui.gesture.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.data.model.response.preset.PresetItem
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

    // 🔥 [수정 1] 서버에서 받아온 프리셋 목록 (PresetItem 타입 사용)
    private val _presetList = MutableStateFlow<List<PresetItem>>(emptyList())
    val presetList: StateFlow<List<PresetItem>> = _presetList.asStateFlow()

    // 2. 메타데이터 목록 (액션, 제스처 종류)
    private val _actionList = MutableStateFlow<List<GestureActionItem>>(emptyList())
    val actionList: StateFlow<List<GestureActionItem>> = _actionList.asStateFlow()

    private val _gestureList = MutableStateFlow<List<GestureOption>>(emptyList())
    val gestureList: StateFlow<List<GestureOption>> = _gestureList.asStateFlow()

    // 로딩 상태
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    /**
     * 초기 데이터 로드
     */
    fun loadInitialData() {
        fetchPresets()    // 🔥 프리셋 목록 조회 (가장 중요)
        fetchActions()    // 기능 목록 (필요시)
        fetchGestures()   // 제스처 종류 (필요시)
    }

    fun fetchPresets() {
        viewModelScope.launch {
            _isLoading.value = true
            Log.d("GestureHome", "🔄 프리셋 목록 갱신 요청")

            try {
                // 아까 만든 레포지토리 함수 호출
                val response = repository.getMappingList()

                if (response.isSuccessful) {
                    val wrapper = response.body()

                    // CommonResponse의 result(==data)를 꺼냄
                    if (wrapper != null && wrapper.isSuccess) {
                        val list = wrapper.data ?: emptyList()
                        _presetList.value = list
                        Log.d("GestureHome", "✅ 목록 로드 성공: ${list.size}개")
                    } else {
                        Log.e("GestureHome", "❌ 로드 실패(서버 메시지): ${wrapper?.message}")
                    }
                } else {
                    Log.e("GestureHome", "❌ 통신 오류: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("GestureHome", "❌ 네트워크 예외: ${e.message}")
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 서버에 등록된 기능(Action) 목록 조회
     */
    fun fetchActions() {
        viewModelScope.launch {
            try {
                val response = authRepository.getActions()
                if (response.isSuccessful) {
                    _actionList.value = response.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * 서버에 등록된 제스처(Gesture) 종류 조회
     */
    fun fetchGestures() {
        viewModelScope.launch {
            try {
                val response = authRepository.getGestures()
                if (response.isSuccessful) {
                    _gestureList.value = response.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * [TODO] 아래 함수들은 나중에 API 나오면 연결해야 합니다.
     * 현재는 껍데기만 유지하거나, 임시로 둡니다.
     */
    fun setRepresentative(presetId: Int) {
        // ... (나중에 구현)
    }

    fun deletePreset(presetId: Int) {
        // ... (나중에 구현)
    }
}