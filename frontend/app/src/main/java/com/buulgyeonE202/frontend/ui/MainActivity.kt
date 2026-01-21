package com.buulgyeonE202.frontend.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.buulgyeonE202.frontend.ui.camera.view.CameraPage
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            FrontendTheme {
                CameraPage() // ✅ 카메라 뷰(프리뷰) 바로 확인
            }
        }
    }
}
