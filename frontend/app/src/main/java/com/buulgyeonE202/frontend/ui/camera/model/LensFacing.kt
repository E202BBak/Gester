package com.buulgyeonE202.frontend.ui.camera.model

import androidx.camera.core.CameraSelector

enum class LensFacing(val value: Int) {
    BACK(CameraSelector.LENS_FACING_BACK),
    FRONT(CameraSelector.LENS_FACING_FRONT);

    fun toggle(): LensFacing = if (this == BACK) FRONT else BACK
}
