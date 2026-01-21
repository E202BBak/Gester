package com.buulgyeonE202.frontend.ui.camera.view

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.buulgyeonE202.frontend.ui.camera.component.CameraControlsBar
import com.buulgyeonE202.frontend.ui.camera.component.CameraPreview
import com.buulgyeonE202.frontend.ui.camera.component.rememberCameraRecorderController
import com.buulgyeonE202.frontend.ui.camera.viewmodel.CameraIntent
import com.buulgyeonE202.frontend.ui.camera.viewmodel.CameraViewModel

@Composable
fun CameraPage(
    modifier: Modifier = Modifier,
    cameraViewModel: CameraViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by cameraViewModel.state.collectAsState()
    val recorderController = rememberCameraRecorderController()

    // 현재 권한 상태
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    // 권한 요청 런처
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasCameraPermission = result[Manifest.permission.CAMERA] == true
        hasAudioPermission = result[Manifest.permission.RECORD_AUDIO] == true
    }

    // 최초 진입 시 한 번 권한 요청(원하면 제거하고 버튼으로만 요청해도 됨)
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
        }
    }

    // ✅ CAMERA 권한 없으면 프리뷰를 띄우지 말고 안내 UI만
    if (!hasCameraPermission) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("카메라 권한이 필요합니다.")
                Button(
                    onClick = {
                        permissionLauncher.launch(
                            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                        )
                    }
                ) {
                    Text("권한 허용하기")
                }
            }
        }
        return
    }

    // ✅ 권한 있을 때만 카메라 렌더
    Box(modifier = modifier.fillMaxSize()) {

        CameraPreview(
            lensFacing = state.lensFacing.value,
            zoomRatio = state.targetZoom,
            recorderController = recorderController,

            onZoomBoundsReady = { min, max, current ->
                cameraViewModel.onIntent(CameraIntent.OnZoomBoundsReady(min, max, current))
            },
            onAppliedZoomChanged = { current ->
                cameraViewModel.onIntent(CameraIntent.OnAppliedZoomChanged(current))
            },

            onVideoSaved = { uri ->
                cameraViewModel.onIntent(CameraIntent.OnVideoSaved(uri))
            },
            onRecordingError = { t ->
                cameraViewModel.onIntent(CameraIntent.OnRecordingError(t))
            },
            onRecordingFinalize = {
                cameraViewModel.onIntent(CameraIntent.OnRecordingFinalize)
            },

            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            CameraControlsBar(
                isRecording = state.isRecording,
                selectedZoom = state.targetZoom,
                minZoom = state.minZoom,
                maxZoom = state.maxZoom,
                onSwitchLens = { cameraViewModel.onIntent(CameraIntent.OnSwitchLens) },
                onSelectZoom = { zoom -> cameraViewModel.onIntent(CameraIntent.OnSelectZoom(zoom)) },

                onToggleRecord = {
                    // 오디오 권한 없으면 "무음 녹화" 지원하려면 CameraPreview에 enableAudio를 추가해야 함
                    // 현재 CameraPreview가 무조건 withAudioEnabled()라면,
                    // RECORD_AUDIO 권한이 없을 때 startRecording()이 실패할 수 있음.
                    if (!hasAudioPermission) {
                        // 최소한의 방어: 오디오 권한 다시 요청
                        permissionLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                        return@CameraControlsBar
                    }

                    if (state.isRecording) {
                        recorderController.stopRecording()
                        cameraViewModel.onIntent(CameraIntent.OnStopRecording)
                    } else {
                        recorderController.startRecording()
                        cameraViewModel.onIntent(CameraIntent.OnStartRecording)
                    }
                }
            )
        }
    }
}
