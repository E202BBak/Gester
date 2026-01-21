package com.buulgyeonE202.frontend.ui.camera.viewmodel

import android.net.Uri
import com.buulgyeonE202.frontend.ui.camera.model.LensFacing

sealed interface CameraIntent {
    data class OnZoomBoundsReady(val minZoom: Float, val maxZoom: Float, val currentZoom: Float) : CameraIntent
    data class OnSelectZoom(val zoom: Float) : CameraIntent
    data class OnAppliedZoomChanged(val currentZoom: Float) : CameraIntent

    object OnSwitchLens : CameraIntent

    object OnStartRecording : CameraIntent
    object OnStopRecording : CameraIntent
    object OnRecordingFinalize : CameraIntent

    data class OnVideoSaved(val uri: Uri) : CameraIntent
    data class OnRecordingError(val throwable: Throwable) : CameraIntent
}

data class OnZoomBoundsReady(
    val lens: LensFacing,
    val minZoom: Float,
    val maxZoom: Float,
    val currentZoom: Float
) : CameraIntent