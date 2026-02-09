package com.buulgyeonE202.frontend.ui.gesture.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.R
import com.buulgyeonE202.frontend.data.model.response.gesture.GestureResponseItem
import com.buulgyeonE202.frontend.data.model.response.preset.PresetItem
import com.buulgyeonE202.frontend.data.repository.AuthRepository
import com.buulgyeonE202.frontend.data.repository.GestureRepository
import com.buulgyeonE202.frontend.ui.gesture.model.GestureActionItem
import com.buulgyeonE202.frontend.ui.gesture.model.GestureDetailItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow

import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GestureViewModel @Inject constructor(
    private val repository: GestureRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val isOfflineMode: Boolean = repository.isOfflineMode

    private val _presetList = MutableStateFlow<List<PresetItem>>(emptyList())
    val presetList: StateFlow<List<PresetItem>> = _presetList.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _actionList = MutableStateFlow<List<GestureActionItem>>(emptyList())
    val actionList: StateFlow<List<GestureActionItem>> = _actionList.asStateFlow()

    // 제스처 목록 상태
    private val _gestureList = MutableStateFlow<List<GestureResponseItem>>(emptyList())
    val gestureList: StateFlow<List<GestureResponseItem>> = _gestureList

    private val _currentMappingId = MutableStateFlow<Int?>(null)
    val currentMappingId = _currentMappingId.asStateFlow()

    private val _errorEvent = MutableSharedFlow<String>()
    val errorEvent: SharedFlow<String> = _errorEvent.asSharedFlow()

    private val _mappingDetailItems = MutableStateFlow<List<GestureDetailItem>>(emptyList())
    val mappingDetailItems: StateFlow<List<GestureDetailItem>> = _mappingDetailItems.asStateFlow()

    private val _applyEvent = MutableSharedFlow<String>()
    val applyEvent = _applyEvent.asSharedFlow()

    private val _presetTitle = MutableStateFlow("")
    val presetTitle = _presetTitle.asStateFlow()



    fun loadInitialData() {
        fetchPresets()
    }

    // 프리셋 목록 조회
    fun fetchPresets() {
        viewModelScope.launch {
            try {
                val response = repository.getMappingList()
                if (response.isSuccessful && response.body()?.isSuccess == true) {
                    _presetList.value = response.body()?.data ?: emptyList()
                    Log.d("GestureVM", "✅ 프리셋 목록 로드 성공: ${_presetList.value.size}개")
                }
            } catch (e: Exception) {
                Log.e("GestureVM", "❌ 네트워크 에러", e)
            }
        }
    }

    // 초기 프리셋 생성
    fun createInitialPreset(name: String, onSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            val response = repository.createPreset(name)
            if (response.isSuccessful && response.body()?.isSuccess == true) {
                val id = response.body()?.mappingId ?: 0
                _currentMappingId.value = id
                onSuccess(id)
            }
        }
    }

    // 1. 매핑 등록 (저장)
    fun registerMapping(mappingId: Int, actionId: Int, gestureId: Int, onComplete: () -> Unit) {
        viewModelScope.launch {
            val response = repository.addMappingItem(mappingId, actionId, gestureId)

            if (response.isSuccessful && response.body()?.isSuccess == true) {

                // 🟢 [추가] 서버 저장이 성공하면, 즉시 내 폰 DB(Room)도 최신 상태로 동기화!
                repository.syncRepresentative()

                fetchPresets()
                onComplete()
            } else {
                Log.e("GestureVM", "매핑 등록 실패: ${response.code()}")
                onComplete()
            }
        }
    }

    // 1. 기능 목록 조회
    fun fetchActions(mappingId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.getAvailableActions(mappingId)

                if (response.isSuccessful) {
                    val serverData = response.body() ?: emptyList()

                    _actionList.value = serverData.map { item ->
                        GestureActionItem(
                            id = item.actionId,
                            title = item.name,
                            description = item.description ?: "",
                            category = item.category ?: "기타"
                        )
                    }
                } else if (response.code() == 404) {
                    _actionList.value = emptyList() // 404는 빈 리스트 처리
                }
            } catch (e: Exception) {
                Log.e("GestureVM", "기능 목록 에러", e)
                _actionList.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 2. 제스처 목록 조회
    fun fetchGesturesForAction(mappingId: Int, actionId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Repository 함수 호출 시에도 두 인자를 모두 전달해야 합니다.
                // (Repository에도 getGesturesForAction(mappingId, actionId)가 구현되어 있어야 함)
                val response = repository.getGesturesForAction(mappingId, actionId)

                if (response.isSuccessful && response.body() != null) {
                    _gestureList.value = response.body()!!
                } else {
                    // 에러 처리
                    _errorEvent.emit("제스처 목록을 불러오는데 실패했습니다.")
                }
            } catch (e: Exception) {
                _errorEvent.emit("네트워크 오류가 발생했습니다.")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 상세 조회
    fun fetchMappingDetail(mappingId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 이전 데이터가 화면에 남아있는 것을 방지하기 위해 먼저 비워줍니다.
                _mappingDetailItems.value = emptyList()

                val response = repository.getMappingDetail(mappingId)
                if (response.isSuccessful && response.body()?.isSuccess == true) {
                    val detailData = response.body()?.data
                    val detailItems = detailData?.mappingItems?.map { item ->
                        GestureDetailItem(
                            id = item.id,
                            actionId = item.actionId,
                            gestureId = item.gestureId,
                            category = item.category ?: "발표",
                            actionName = item.actionName,
                            description = item.actionDescription,
                            gestureName = item.gestureName,
                            iconRes = getIconByGestureId(item.gestureId)
                        )
                    } ?: emptyList()

                    // 🔥 [핵심] 새로운 객체 리스트를 할당하여 StateFlow가 변화를 감지하게 합니다.
                    _mappingDetailItems.value = detailItems
                    Log.d("GESTURE", "✅ UI 데이터 갱신 완료: ${detailItems.size}개 항목")
                }
            } catch (e: Exception) {
                Log.e("GESTURE", "상세 조회 실패", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getIconByGestureId(id: Int): Int {
        return when (id) {
            1 -> R.drawable.ic_gesture_closed_fist          // 주먹 쥐기
            2 -> R.drawable.ic_gesture_open_palm            // 보 (펼친 손바닥)
            3 -> R.drawable.ic_gesture_curve_palm           // 갈고리 손
            4 -> R.drawable.ic_gesture_iloveyou           // 사랑해 (🤟)
            5 -> R.drawable.ic_gesture_okay                 // 오케이
            6 -> R.drawable.ic_gesture_pinky_90             // 새끼손가락 90도
            7 -> R.drawable.ic_gesture_pointing_up          // 검지 (☝️)
            8 -> R.drawable.ic_gesture_victory              // 브이 (✌️)
            9 -> R.drawable.ic_gesture_victory_90           // 브이 90도
            10 -> R.drawable.ic_gesture_call_hand           // 전화기 모양 (🤙)
            11 -> R.drawable.ic_gesture_nieun_pose          // ㄴ 모양 (손등)
            12 -> R.drawable.ic_gesture_number_4            // 숫자 4
            13 -> R.drawable.ic_gesture_rabbit_pose         // 토끼 모양 (엄지 접은 ILY)
            14 -> R.drawable.ic_gesture_dial_turn           // 다이얼 돌리기 (연동)
            15 -> R.drawable.ic_gesture_chopsticks_vertical // 젓가락 세로 (연동)
            16 -> R.drawable.ic_gesture_chopsticks_horizontal // 젓가락 가로 (연동)
            17 -> R.drawable.ic_gesture_jamjam              // 잼잼 (연동)

            // 예외 처리: 매칭되는 아이콘이 없으면 기본값 표시
            else -> R.drawable.ic_gesture_open_palm
        }
    }

    // [짝 수정] 기존 매핑된 제스처를 다른 걸로 바꿀 때 실행되는 함수
    fun modifyMapping(itemId: Int, mappingId: Int, actionId: Int, gestureId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 1. 서버에 "이 기능의 짝꿍 제스처를 이걸로 바꿔줘" 라고 요청
                val response = repository.modifyMapping(itemId, mappingId, actionId, gestureId)

                if (response.isSuccessful) {

                    // 서버 수정 성공 후, 내 폰 DB도 최신 짝꿍 정보로 업데이트!
                    repository.syncRepresentative()

                    onSuccess()
                } else {
                    _errorEvent.emit("수정 실패: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                _errorEvent.emit("네트워크 오류가 발생했습니다.")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 3. 매핑 아이템 삭제
    fun deleteItem(mappingId: Int, mappingItemId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.deleteMappingItem(mappingId, mappingItemId)

                if (response.isSuccessful && response.body()?.isSuccess == true) {
                    // 1. 리스트 갱신 (삭제된 아이템 제외)
                    val updatedList = _mappingDetailItems.value.filter { it.id != mappingItemId }
                    _mappingDetailItems.value = updatedList

                    // 리스트가 비어있다면 편집 모드 즉시 종료
                    if (updatedList.isEmpty()) {
                        setEditMode(false)
                    }

                    // 2. 로컬 DB 동기화
                    repository.syncRepresentative()

                    Log.d("GESTURE", "삭제 성공: $mappingItemId")
                } else {
                    Log.e("GESTURE", "삭제 실패: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("GESTURE", "삭제 중 에러", e)
            }
        }
    }

    // 편집 모드 상태 (true면 삭제 버튼 보임)

    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    // 편집 모드 전환 함수
    fun setEditMode(enabled: Boolean) {
        _isEditMode.value = enabled
    }
}