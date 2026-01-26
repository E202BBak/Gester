package com.buulgyeonE202.frontend.ui.camera.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.camera.model.LensFacing

@Composable
fun CameraControlsBar(
    isRecording: Boolean,
    currentLens: LensFacing,
    selectedZoom: Float,
    minZoom: Float,
    maxZoom: Float,
    showRuler: Boolean,
    onRulerInteraction: () -> Unit,
    onRequestShowRuler: () -> Unit,
    onSwitchLens: () -> Unit,
    onSelectZoom: (Float) -> Unit,
    onToggleRecord: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (currentLens == LensFacing.BACK) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                // 1. [바닥] 버튼 (Presets)
                // 룰러가 뜨면 alpha가 0이 되어 안 보이지만, 터치 드래그는 계속 처리함
                val presetsAlpha by animateFloatAsState(targetValue = if (showRuler) 0f else 1f, label = "presetsAlpha")

                CameraZoomPresets(
                    selectedZoom = selectedZoom,
                    minZoom = minZoom,
                    maxZoom = maxZoom,
                    onSelect = onSelectZoom,
                    onLongPressDrag = { zoom ->
                        onRequestShowRuler() // 룰러 켜기
                        onSelectZoom(zoom)   // 줌 변경
                        onRulerInteraction() // 타이머 연장
                    },
                    modifier = Modifier.alpha(presetsAlpha)
                )

                // 2. [위] 룰러 (Ruler)
                // 버튼 위에 덮어씌워짐 -> 룰러가 활성화되면 버튼 터치 방지됨
                val rulerAlpha by animateFloatAsState(targetValue = if (showRuler) 1f else 0f, label = "rulerAlpha")

                if (showRuler || rulerAlpha > 0f) {
                    CameraRulerSlider(
                        currentZoom = selectedZoom,
                        minZoom = minZoom,
                        maxZoom = maxZoom,
                        onZoomChange = { zoom ->
                            onSelectZoom(zoom)
                            onRulerInteraction()
                        },
                        onInteraction = onRulerInteraction,
                        modifier = Modifier.alpha(rulerAlpha)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            CameraRecordButton(
                isRecording = isRecording,
                onClick = onToggleRecord,
                modifier = Modifier.align(Alignment.Center)
            )

            CameraSwitchLensButton(
                onClick = onSwitchLens,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}