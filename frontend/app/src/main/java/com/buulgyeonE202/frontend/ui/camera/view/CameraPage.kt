package com.buulgyeonE202.frontend.ui.camera.view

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
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.camera.component.CameraControlsBar
import com.buulgyeonE202.frontend.ui.camera.component.CameraPreview
import com.buulgyeonE202.frontend.ui.camera.component.rememberCameraRecorderController
import com.buulgyeonE202.frontend.ui.camera.viewmodel.CameraIntent
import com.buulgyeonE202.frontend.ui.camera.viewmodel.CameraViewModel
import kotlinx.coroutines.delay

// 26.01.26 백수연(AI) 관련 Import 추가
import androidx.hilt.navigation.compose.hiltViewModel
import com.buulgyeonE202.frontend.ui.ai.AiViewModel
import com.buulgyeonE202.frontend.ui.ai.OverlayView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.livedata.observeAsState

@Composable
fun CameraPage(
    modifier: Modifier = Modifier,
    cameraViewModel: CameraViewModel = viewModel(),
    // 26.01.26 백수연(AI) 뷰모델 주입 (BluetoothManager 필요)
    aiViewModel: AiViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by cameraViewModel.state.collectAsState()
    val recorderController = rememberCameraRecorderController()

    // 26.01.26 백수연(AI) 시각화 오버레이 뷰 객체 생성
    val overlayView = remember { OverlayView(context, null) }

    // 🚨 [추가] 룰러 표시 상태 및 타이머 관리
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

    // 26.01.26 백수연(AI) 제스처 -> 카메라 줌 연동 로직
    // 사실상 나중에 필요 없음, 그냥 테스트용
    val aiAction by aiViewModel.gestureLog.observeAsState()
    LaunchedEffect(aiAction) {
        if (aiAction == "ID_DIAL_TURN") {
            // 다이얼 제스처 감지 시 줌 확대 (기존 핀치 줌 로직 활용)
            cameraViewModel.onIntent(CameraIntent.OnZoomPinch(1.1f))
            triggerRuler() // 룰러도 같이 띄워줌
        }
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
        bottomBar = { MainBottomBar("camera", {}) }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // 🚨 [수정] 핀치 줌 발생 시 -> triggerRuler() 호출하여 룰러 켜기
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
                    },
                    // 26.01.26 백수연(AI) 분석 결과 통로 연결
                    onResults = { result ->
                        aiViewModel.onGestureDetected(result) // AI 연산 수행
                        // 나중에 시각화 필요 없으면 주석처리 할 것, 렌더링 부하 생길 수 있음
                        overlayView.setResults(result)        // 화면에 랜드마크 그리기
                    }
                )
            }

            // 26.01.26 백수연(AI) 카메라 위에 투명한 시각화 레이어 얹기
            AndroidView(
                factory = { overlayView },
                modifier = Modifier.fillMaxSize()
            )

            CameraControlsBar(
                isRecording = state.isRecording,
                currentLens = state.lensFacing,
                selectedZoom = state.targetZoom,
                minZoom = state.minZoom,
                maxZoom = state.maxZoom,

                // 🚨 [연결] 상태 및 콜백 전달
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
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}