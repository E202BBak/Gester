package com.buulgyeonE202.frontend.ui.camera.view

import LockScreenOrientation
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.camera.component.CameraControlsBar
import com.buulgyeonE202.frontend.ui.camera.component.CameraPreview
import com.buulgyeonE202.frontend.ui.camera.component.rememberCameraRecorderController
import com.buulgyeonE202.frontend.ui.camera.viewmodel.CameraIntent
import com.buulgyeonE202.frontend.ui.camera.viewmodel.CameraViewModel
import kotlinx.coroutines.delay
import android.content.pm.ActivityInfo
import rememberDeviceRotation

@Composable
fun CameraPage(
    navController: NavController, // 🔥 1. NavController 추가
    modifier: Modifier = Modifier,
    cameraViewModel: CameraViewModel = viewModel()
) {
    val uiRotation = rememberDeviceRotation()
    LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)

    val context = LocalContext.current
    val state by cameraViewModel.state.collectAsState()
    val recorderController = rememberCameraRecorderController()

    // 룰러 표시 상태 및 타이머 관리
    var showRuler by remember { mutableStateOf(false) }
    var lastInteractionTime by remember { mutableLongStateOf(0L) }

    // 2초 뒤에 룰러 자동 숨김
    LaunchedEffect(lastInteractionTime) {
        if (!showRuler) return@LaunchedEffect
        delay(2000L)
        if (System.currentTimeMillis() - lastInteractionTime >= 2000L) {
            showRuler = false
        }
    }

    // 룰러를 켜거나 유지하는 함수
    fun triggerRuler() {
        showRuler = true
        lastInteractionTime = System.currentTimeMillis()
    }

    var hasCameraPermission by remember { mutableStateOf(false) }
    var hasAudioPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        hasCameraPermission = perms[Manifest.permission.CAMERA] == true
        hasAudioPermission = perms[Manifest.permission.RECORD_AUDIO] == true
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            // 2. MainBottomBar에 이동 로직 연결
            MainBottomBar(
                currentRoute = "camera", // 현재 탭을 camera로 표시
                onNavigate = { route ->
                    if (route != "camera") { // 다른 탭을 눌렀을 때만 이동
                        navController.navigate(route) {
                            // 백스택 관리 (홈으로 돌아갈 때 스택 쌓임 방지)
                            popUpTo("gesture_home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                uiRotation = uiRotation // 여기서 각도를 넘겨줌
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // 핀치 줌 발생 시 -> triggerRuler() 호출하여 룰러 켜기
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        cameraViewModel.onIntent(CameraIntent.OnZoomPinch(zoom))
                        triggerRuler() // 핀치 할 때 룰러 등장!
                    }
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            if (hasCameraPermission) {
                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    lensFacing = state.lensFacing,
                    zoomRatio = state.targetZoom,
                    recorderController = recorderController,
                    onZoomBoundsReady = { lensEnum, min, max, cur ->
                        cameraViewModel.onIntent(CameraIntent.OnZoomBoundsReady(lensEnum, min, max, cur))
                    },
                    onAppliedZoomChanged = { cur ->
                        cameraViewModel.onIntent(CameraIntent.OnAppliedZoomChanged(cur))
                    },
                    onRecordingFinalize = {
                        cameraViewModel.onIntent(CameraIntent.OnRecordingFinalize)
                    },
                    onVideoSaved = { uri ->
                        cameraViewModel.onIntent(CameraIntent.OnVideoSaved(uri))
                    },
                    onRecordingError = { t ->
                        cameraViewModel.onIntent(CameraIntent.OnRecordingError(t))
                    }
                )
            }

            CameraControlsBar(
                isRecording = state.isRecording,
                currentLens = state.lensFacing,
                selectedZoom = state.targetZoom,
                minZoom = state.minZoom,
                maxZoom = state.maxZoom,
                // UI 회전 감지
                uiRotation = uiRotation,

                // 상태 및 콜백 전달
                showRuler = showRuler,
                onRulerInteraction = { triggerRuler() }, // 룰러 만지면 시간 연장
                onRequestShowRuler = { triggerRuler() }, // 꾹 누르면 룰러 켜기

                onSwitchLens = { cameraViewModel.onIntent(CameraIntent.OnSwitchLens) },
                onSelectZoom = { zoom -> cameraViewModel.onIntent(CameraIntent.OnSelectZoom(zoom)) },
                onToggleRecord = {
                    if (!hasAudioPermission) {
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
                },
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }
    }
}