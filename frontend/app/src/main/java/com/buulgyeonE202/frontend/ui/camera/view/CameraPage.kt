package com.buulgyeonE202.frontend.ui.camera.view

import android.Manifest
import android.util.Log // [백수연] 추가
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageAnalysis // [백수연] 추가
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView // [백수연] 추가
import androidx.hilt.navigation.compose.hiltViewModel // [백수연] 추가
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.camera.component.CameraControlsBar
import com.buulgyeonE202.frontend.ui.camera.component.CameraPreview
import com.buulgyeonE202.frontend.ui.camera.component.rememberCameraRecorderController
import com.buulgyeonE202.frontend.ui.camera.viewmodel.CameraIntent
import com.buulgyeonE202.frontend.ui.camera.viewmodel.CameraViewModel
import kotlinx.coroutines.delay

// [백수연] 추가
import com.buulgyeonE202.frontend.ui.ai.AiViewModel
import com.buulgyeonE202.frontend.ui.ai.GestureRecognizerHelper
import com.buulgyeonE202.frontend.data.manager.HumanTrackingManager
import com.buulgyeonE202.frontend.ui.ai.OverlayView
import com.buulgyeonE202.frontend.ui.ai.PoseLandmarkerHelper
import com.buulgyeonE202.frontend.ui.ai.TrackingOverlayView
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult
import java.util.concurrent.Executors
import com.buulgyeonE202.frontend.ui.camera.model.LensFacing

@Composable
fun CameraPage(
    navController: NavController, // 🔥 1. NavController 추가
    modifier: Modifier = Modifier,
    cameraViewModel: CameraViewModel = viewModel(),
    aiViewModel: AiViewModel = hiltViewModel(), // [백수연] 추가
    humanTrackingManager: HumanTrackingManager = hiltViewModel() // [백수연] 추가
) {
    val context = LocalContext.current
    val state by cameraViewModel.state.collectAsState()
    val recorderController = rememberCameraRecorderController()

    // [백수연] 추가
    // 제스처 결과 (시각화용)
    var latestGestureResult by remember { mutableStateOf<GestureRecognizerResult?>(null) }

    // 트래킹 상태 (시각화용)
    val trackingState by humanTrackingManager.trackingState.collectAsState()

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

    var hasCameraPermission by remember { mutableStateOf(false) }
    var hasAudioPermission by remember { mutableStateOf(false) }

    // [백수연] 녹화 상태 실시간 추적
    val isRecordingState = rememberUpdatedState(state.isRecording)
    val currentLensFacing = rememberUpdatedState(state.lensFacing)

    // ========== [백수연] 제스처 인식 헬퍼 ==========
    val gestureRecognizerHelper = remember {
        GestureRecognizerHelper(
            context = context,
            resultListener = { result ->
                aiViewModel.onGestureDetected(result)
                latestGestureResult = result
            }
        )
    }

    // ========== [백수연] 포즈 트래킹 헬퍼 ==========
    val poseLandmarkerHelper = remember {
        PoseLandmarkerHelper(
            context = context,
            resultListener = { result, width, height ->
                humanTrackingManager.onPoseDetected(result, width, height)
            }
        )
    }

    // ========== [백수연] ImageAnalysis (녹화 중일 때만 분석) ==========
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val imageAnalyzer = remember {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .apply {
                setAnalyzer(analysisExecutor) { imageProxy ->
                    // 녹화 중이 아니면 스킵
                    if (!isRecordingState.value) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    try {
                        val isFrontCamera = currentLensFacing.value == LensFacing.FRONT

                        // 1. 제스처 분석 실행 (shouldCloseProxy=false: 여기서 닫지 않음)
                        gestureRecognizerHelper.recognizeLiveStream(
                            imageProxy,
                            isFrontCamera,
                            shouldCloseProxy = false
                        )

                        // 2. 포즈 트래킹 분석 실행 (이 헬퍼가 최종적으로 imageProxy.close() 담당)
                        poseLandmarkerHelper.recognizeLiveStream(imageProxy, isFrontCamera)

                        Log.d("CameraPage", "AI 분석 중...")
                    } catch (e: Exception) {
                        Log.e("CameraPage", "분석 오류: ${e.message}")
                        imageProxy.close()
                    }
                }
            }
    }

    // ========== [백수연] 포즈 전용 ImageAnalysis ==========
    val poseExecutor = remember { Executors.newSingleThreadExecutor() }
    val poseAnalyzer = remember {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .apply {
                setAnalyzer(poseExecutor) { imageProxy ->
                    if (!isRecordingState.value) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    try {
                        val isFrontCamera = currentLensFacing.value == LensFacing.FRONT
                        poseLandmarkerHelper.recognizeLiveStream(imageProxy, isFrontCamera)
                    } catch (e: Exception) {
                        Log.e("CameraPage", "포즈 분석 오류: ${e.message}")
                        imageProxy.close()
                    }
                }
            }
    }

    // [백수연] 리소스 정리
    DisposableEffect(Unit) {
        onDispose {
            gestureRecognizerHelper.clear()
            poseLandmarkerHelper.clear()
            aiViewModel.reset()
            humanTrackingManager.reset()
            analysisExecutor.shutdown()
            poseExecutor.shutdown()
        }
    }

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
                }
            )
        }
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
                    // [백수연] 제스처 분석용 ImageAnalysis 연결
                    imageAnalysis = imageAnalyzer,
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

                // [백수연] 제스처 오버레이 (손가락 랜드마크)
                AndroidView(
                    factory = { ctx -> OverlayView(ctx, null) },
                    modifier = Modifier.fillMaxSize(),
                    update = { view ->
                        latestGestureResult?.let {
                            val isFront = state.lensFacing == LensFacing.FRONT
                            view.setResults(it, isFront)
                        }
                    }
                )

                // [백수연] 트래킹 오버레이 (신체 부위 + 방향)
                AndroidView(
                    factory = { ctx -> TrackingOverlayView(ctx, null) },
                    modifier = Modifier.fillMaxSize(),
                    update = { view ->
                        val isFront = state.lensFacing == LensFacing.FRONT
                        view.setResults(trackingState, isFront)
                    }
                )
            }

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