package com.buulgyeonE202.frontend.ui.gesture.viewmodel

import android.util.Log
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
import kotlinx.coroutines.flow.onEach

@HiltViewModel
class GestureHomeViewModel @Inject constructor(
    private val repository: GestureRepository
) : ViewModel() {

    // GestureHomeViewModel.kt의 presets 선언 부분
    val presets: StateFlow<List<GesturePreset>> = repository.getAllPresets()
        .onEach { list ->
            // 🔥 DB 데이터가 바뀔 때마다 전체 목록과 설정된 제스처를 로그로 출력
            Log.d("GestureDEBUG", "=== 현재 DB 데이터 목록 (총 ${list.size}개) ===")
            list.forEach { item ->
                Log.d("GestureDEBUG", "아이템: [${item.name}], 설정된제스처: [${item.iconName}]")
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun setRepresentative(id: Long) {
        viewModelScope.launch {
            repository.setRepresentativeGesture(id)
        }
    }

    fun onReorderFinished(newPresets: List<GesturePreset>) {
        viewModelScope.launch {
            val updatedList = newPresets.mapIndexed { index, preset ->
                preset.copy(orderIndex = index)
            }
            repository.updatePresetsOrder(updatedList)
        }
    }
}