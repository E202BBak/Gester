package com.buulgyeonE202.frontend.ui.gesture.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buulgyeonE202.frontend.data.repository.GestureRepository
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class GestureViewModel @Inject constructor(
    private val repository: GestureRepository
) : ViewModel() {

    fun updateGestureAssignment(actionTitle: String, gestureId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            // 🔥 상세 로그 추가
            Log.d("GestureDEBUG", "저장 시도 - 제목: '$actionTitle', 제스처ID: $gestureId")

            try {
                repository.updateGestureForAction(actionTitle, gestureId)
                Log.d("GestureDEBUG", "저장 명령 전송 완료")
                onSuccess()
            } catch (e: Exception) {
                Log.e("GestureDEBUG", "저장 실패: ${e.message}")
            }
        }
    }
}
