package com.buulgyeonE202.frontend.ui.gesture

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.data.model.GesturePreset
import com.buulgyeonE202.frontend.data.repository.GestureRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GestureHomeViewModel @Inject constructor(
    private val repository: GestureRepository
) : ViewModel() {

    // DB의 데이터를 실시간으로 구독 (화면에 자동 반영됨)
    val presets: StateFlow<List<GesturePreset>> = repository.allPresets
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * 드래그 앤 드롭이 끝났을 때 호출하세요.
     * 리스트의 순서대로 index를 0, 1, 2... 다시 매겨서 저장합니다.
     */
    fun onReorderFinished(reorderedList: List<GesturePreset>) {
        viewModelScope.launch {
            val updatedList = reorderedList.mapIndexed { index, item ->
                // 순서가 바뀐 경우에만 orderIndex 갱신
                item.copy(orderIndex = index)
            }
            repository.updatePresetsOrder(updatedList)
        }
    }

    // 대표 제스처 저장 함수
    fun setRepresentative(id: Long) {
        viewModelScope.launch {
            // Repository를 거쳐 DAO의 Transaction 함수 호출
            // (Repository에 해당 함수가 없으면 dao.updateRepresentative(id) 직접 호출하거나 추가하세요)
            repository.setRepresentativeGesture(id)
        }
    }
}