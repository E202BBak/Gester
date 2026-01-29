package com.buulgyeonE202.frontend.ui.gesture.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.R
import com.buulgyeonE202.frontend.data.model.response.preset.PresetItem
import com.buulgyeonE202.frontend.data.repository.AuthRepository
import com.buulgyeonE202.frontend.data.repository.GestureRepository
import com.buulgyeonE202.frontend.ui.gesture.model.GestureAction
import com.buulgyeonE202.frontend.ui.gesture.model.GestureActionItem
import com.buulgyeonE202.frontend.ui.gesture.model.GestureDetailItem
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

    // 서버 데이터 상태 (PresetItem)
    private val _presetList = MutableStateFlow<List<PresetItem>>(emptyList())
    val presetList: StateFlow<List<PresetItem>> = _presetList.asStateFlow()

    private val _actionList = MutableStateFlow<List<GestureActionItem>>(emptyList())
    val actionList: StateFlow<List<GestureActionItem>> = _actionList.asStateFlow()

    private val _gestureList = MutableStateFlow<List<GestureOption>>(emptyList())
    val gestureList: StateFlow<List<GestureOption>> = _gestureList.asStateFlow()

    // 현재 작업 중인 mappingId 상태
    private val _currentMappingId = MutableStateFlow<Int?>(null)
    val currentMappingId = _currentMappingId.asStateFlow()

    private val _mappingDetailItems = MutableStateFlow<List<GestureDetailItem>>(emptyList())
    val mappingDetailItems: StateFlow<List<GestureDetailItem>> = _mappingDetailItems.asStateFlow()
    private val _presetTitle = MutableStateFlow("")
    val presetTitle = _presetTitle.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun loadInitialData() {
        fetchPresets()
    }

    /**
     * 서버 API(v1/mappings)를 호출하여 프리셋 목록 갱신
     */
    fun fetchPresets() {
        viewModelScope.launch {
            try {
                // Repository의 getMappingList 호출
                val response = repository.getMappingList()

                if (response.isSuccessful) {
                    val wrapper = response.body()
                    if (wrapper != null && wrapper.isSuccess) {
                        // result(data)를 꺼내서 상태 업데이트
                        _presetList.value = wrapper.data ?: emptyList()
                        Log.d("GestureVM", "✅ 프리셋 목록 로드 성공: ${_presetList.value.size}개")
                    } else {
                        Log.e("GestureVM", "❌ 로드 실패 메시지: ${wrapper?.message}")
                    }
                } else {
                    Log.e("GestureVM", "❌ 통신 오류: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("GestureVM", "❌ 네트워크 에러", e)
            }
        }
    }

    // 1. 프리셋 이름 생성 -> mappingId 획득
    fun createInitialPreset(name: String, onSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            val response = repository.createPreset(name)

            // 응답이 있고(null 아님) + 성공(isSuccess)했다면
            if (response != null && response.isSuccess) {
                _currentMappingId.value = response.mappingId
                Log.d("GestureVM", "✅ 프리셋 생성 완료: ID ${response.mappingId}")

                // 성공 콜백 실행 (화면 이동)
                onSuccess(response.mappingId)
            } else {
                Log.e("GestureVM", "❌ 프리셋 생성 실패: ${response?.message}")
            }
        }
    }

    // 2. 상세 매핑 등록 (저장 버튼 클릭 시 호출됨)
    fun registerMapping(mappingId: Int, actionId: Int, gestureId: Int, onComplete: () -> Unit) {
        viewModelScope.launch {
            // 🔥 [수정] updateMapping -> addMappingItem 호출로 변경
            val isSuccess = repository.addMappingItem(mappingId, actionId, gestureId)

            if (isSuccess) {
                Log.d("GestureVM", "✅ 매핑 등록(저장) 성공: ID $mappingId")


                fetchPresets()                // 저장 후 프리셋 목록도 갱신해주면 좋음 (선택 사항)

                // 화면 이동 콜백 실행
                onComplete()
            } else {
                Log.e("GestureVM", "❌ 매핑 등록 실패")
                // 필요하다면 에러 처리 (Toast 등) 콜백 추가 가능
            }
        }
    }

    fun fetchActions(mappingId: Int) {
        viewModelScope.launch {
            // 1. 서버에서 데이터 가져오기
            val actions = repository.getAvailableActions(mappingId)

            // 2. UI 모델로 매핑
            _actionList.value = actions.map { action ->
                GestureActionItem(
                    id = action.actionId,
                    title = action.name,
                    // (서버 값이 null이면 "설명 없음" 같은 기본값 처리)
                    description = action.description ?: "설명 없음",
                    category = action.category ?: "PPT"
                )
            }
        }
    }

    fun fetchGestures(mappingId: Int) {
        viewModelScope.launch {
            // 서버에서 데이터 가져오기
            val gestures = repository.getAvailableGestures(mappingId)

            // UI 모델(GestureOption)로 변환
            _gestureList.value = gestures.map { item ->
                GestureOption(
                    id = item.gestureId,
                    name = item.name,        // name 그대로 전달
                    description = item.description
                )
            }
        }
    }

    // 3.3 상세 정보 가져오기
// 2. 상세 조회 함수 수정
    fun fetchMappingDetail(mappingId: Int) {
        viewModelScope.launch {
            // 로딩 시작: UI에 CircularProgressIndicator를 띄웁니다.
            _isLoading.value = true

            try {
                val data = repository.getMappingDetail(mappingId)

                if (data != null) {
                    _presetTitle.value = data.title

                    _mappingDetailItems.value = data.items.map { item ->
                        GestureDetailItem(
                            id = item.mappingId,
                            category = item.category,
                            actionName = item.actionName,
                            description = item.actionDescription,
                            gestureName = item.gestureName,
                            iconRes = getIconByGestureName(item.gestureName)
                        )
                    }
                    Log.d("GestureVM", "✅ 상세 조회 성공: ${data.title}, 아이템 ${data.items.size}개")
                } else {
                    // 데이터가 null인 경우 초기화
                    _mappingDetailItems.value = emptyList()
                    _presetTitle.value = "정보 없음"
                }
            } catch (e: Exception) {
                // 통신 에러 처리
                Log.e("GestureVM", "❌ 상세 조회 실패: ${e.message}")
                _mappingDetailItems.value = emptyList()
                _presetTitle.value = "불러오기 실패"
            } finally {
                // 🔥 로딩 종료: 성공하든 실패하든 마지막에는 로딩 바를 내립니다.
                _isLoading.value = false
            }
        }
    }

    private fun getIconByGestureName(name: String): Int {
        return when (name) {
            "손 들기" -> R.drawable.ic_launcher_foreground // TODO: 실제 아이콘
            "주먹 쥐기" -> R.drawable.ic_launcher_foreground
            "손바닥 펴기" -> R.drawable.ic_launcher_foreground
            else -> R.drawable.ic_launcher_foreground
        }
    }

    fun setRepresentative(presetId: Int) { // 파라미터가 Int인지 확인
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // repository.setRepresentative 호출 시 presetId(Int)를 그대로 전달
                val success = repository.setRepresentative(presetId)
                if (success) {
                    fetchPresets()
                }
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

                // Safe Call(?.)과 == true를 사용해 null 체크
                if (response?.isSuccess == true) {
                    fetchPresets()
                    Log.d("GestureVM", "✅ 삭제 성공: $mappingId")
                }
            } catch (e: Exception) {
                Log.e("GestureVM", "❌ 삭제 에러: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
}