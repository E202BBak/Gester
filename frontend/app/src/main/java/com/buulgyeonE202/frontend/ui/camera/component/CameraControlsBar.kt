package com.buulgyeonE202.frontend.ui.camera.component

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CameraControlsBar(
    isRecording: Boolean,
    selectedZoom: Float,
    minZoom: Float,
    maxZoom: Float,
    onSwitchLens: () -> Unit,
    onSelectZoom: (Float) -> Unit,
    onToggleRecord: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CameraZoomPresets(
            selectedZoom = selectedZoom,
            minZoom = minZoom,
            maxZoom = maxZoom,
            onSelect = onSelectZoom
        )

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
