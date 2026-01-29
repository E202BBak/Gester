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
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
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

    private val _errorEvent = MutableSharedFlow<String>()
    val errorEvent = _errorEvent.asSharedFlow()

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
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val success = repository.setRepresentative(presetId)

                if (success) { // Boolean 반환일 경우 .data 없이 success만 체크
                    fetchPresets()
                    // 필요하다면 로그 출력
                    Log.d("GestureHomeVM", "✅ 대표 설정 성공: $presetId")
                } else {
                    _errorEvent.emit("대표 설정에 실패했습니다.")
                }
            } catch (e: Exception) {
                Log.e("GestureHomeVM", "❌ 에러 발생: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deletePreset(mappingId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.deleteMapping(mappingId)

                if (response?.isSuccess == true) {
                    fetchPresets()
                    // 성공 토스트는 필요 시 추가
                } else {
                    // 🔥 서버에서 보낸 에러 코드에 따른 처리
                    val errorMessage = when (response?.code) {
                        "E409-002" -> "대표 매핑셋은 삭제할 수 없습니다."
                        "E404-001" -> "존재하지 않는 매핑셋입니다."
                        "E403-001" -> "삭제 권한이 없습니다."
                        else -> response?.message ?: "삭제에 실패했습니다."
                    }
                    // 이 메시지를 Toast로 띄워주면 사용자가 상황을 바로 이해합니다.
                    _errorEvent.emit(errorMessage)
                }
            } catch (e: Exception) {
                Log.e("GestureVM", "❌ 삭제 네트워크 에러: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updatePresetName(mappingId: Int, newTitle: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.updateMappingName(mappingId, newTitle)
                // ?.을 사용하고 결과가 true인지 확인.
                if (response?.isSuccess == true) {
                    onSuccess()
                }
            } catch (e: Exception) {
                Log.e("GestureHomeVM", "❌ 이름 변경 실패: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
}