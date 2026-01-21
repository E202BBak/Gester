package com.buulgyeonE202.frontend.ui.camera.viewmodel

import androidx.lifecycle.ViewModel
import com.buulgyeonE202.frontend.ui.camera.model.LensFacing
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class CameraViewModel : ViewModel() {

    private val _state = MutableStateFlow(CameraState())
    val state: StateFlow<CameraState> = _state

    fun onIntent(intent: CameraIntent) {
        when (intent) {
            is CameraIntent.OnZoomBoundsReady -> {
                _state.update { s ->
                    val min = intent.minZoom
                    val max = intent.maxZoom
                    val cur = intent.currentZoom.coerceIn(min, max)
                    s.copy(
                        minZoom = min,
                        maxZoom = max,
                        targetZoom = s.targetZoom.coerceIn(min, max),
                        currentZoom = cur
                    )
                }
            }

            is CameraIntent.OnSelectZoom -> {
                _state.update { s ->
                    s.copy(targetZoom = intent.zoom.coerceIn(s.minZoom, s.maxZoom))
                }
            }

            is CameraIntent.OnAppliedZoomChanged -> {
                _state.update { s -> s.copy(currentZoom = intent.currentZoom) }
            }

            CameraIntent.OnSwitchLens -> {
                _state.update { s ->
                    s.copy(
                        lensFacing = if (s.lensFacing == LensFacing.BACK) LensFacing.FRONT else LensFacing.BACK
                    )
                }
            }

            CameraIntent.OnStartRecording -> {
                _state.update { s -> s.copy(isRecording = true, lastErrorMessage = null) }
            }

            CameraIntent.OnStopRecording -> {
                _state.update { s -> s.copy(isRecording = false) }
            }

            CameraIntent.OnRecordingFinalize -> {
                _state.update { s -> s.copy(isRecording = false) }
            }

            is CameraIntent.OnVideoSaved -> {
                // 지금은 저장 완료 이벤트만 받음 (추후 업로드/네비게이션 연결)
            }

            is CameraIntent.OnRecordingError -> {
                _state.update { s ->
                    s.copy(
                        isRecording = false,
                        lastErrorMessage = intent.throwable.message ?: intent.throwable.toString()
                    )
                }
            }

            else -> {}
        }
    }
}
