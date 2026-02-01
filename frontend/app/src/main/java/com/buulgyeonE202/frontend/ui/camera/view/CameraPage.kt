package com.buulgyeonE202.frontend.ui.camera.view

import LockScreenOrientation
import android.Manifest
import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageAnalysis
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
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

// AI 관련 import
import java.util.concurrent.Executors

import com.buulgyeonE202.frontend.ui.ai.AiViewModel
import com.buulgyeonE202.frontend.ui.ai.GestureRecognizerHelper
import com.buulgyeonE202.frontend.data.manager.HumanTrackingManager
import com.buulgyeonE202.frontend.ui.ai.OverlayView
import com.buulgyeonE202.frontend.ui.ai.PoseLandmarkerHelper
import com.buulgyeonE202.frontend.ui.ai.TrackingOverlayView
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult
import com.buulgyeonE202.frontend.ui.camera.model.LensFacing

@Composable
fun CameraPage(
    navController: NavController,
    modifier: Modifier = Modifier,
    cameraViewModel: CameraViewModel = viewModel(),
    aiViewModel: AiViewModel = hiltViewModel(),
    humanTrackingManager: HumanTrackingManager = hiltViewModel()
) {
    val uiRotation = rememberDeviceRotation()
    LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)

    val context = LocalContext.current
    val state by cameraViewModel.state.collectAsState()
    val recorderController = rememberCameraRecorderController()

    // 결과 시각화 상태
    var latestGestureResult by remember { mutableStateOf<GestureRecognizerResult?>(null) }
    var gestureImgW by remember { mutableIntStateOf(0) }
    var gestureImgH by remember { mutableIntStateOf(0) }
    var gestureRotatedImgW by remember { mutableIntStateOf(0) }
    var gestureRotatedImgH by remember { mutableIntStateOf(0) }
    var Imgrotation by remember { mutableIntStateOf(0) } // [백수연] 각도
    var gestureAppliedRotation by remember { mutableIntStateOf(0) } // 결과에 적용된 회전값
    val trackingState by humanTrackingManager.trackingState.collectAsState()

    // 룰러 UI 상태
    var showRuler by remember { mutableStateOf(false) }
    var lastInteractionTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(lastInteractionTime) {
        if (!showRuler) return@LaunchedEffect
        delay(2000L)
        if (System.currentTimeMillis() - lastInteractionTime >= 2000L) {
            showRuler = false
        }
    }
    fun triggerRuler() { showRuler = true; lastInteractionTime = System.currentTimeMillis() }

    var hasCameraPermission by remember { mutableStateOf(false) }
    var hasAudioPermission by remember { mutableStateOf(false) }
    val isRecordingState = rememberUpdatedState(state.isRecording)

    // [1] AI 헬퍼들 초기화
    // 제스처 인식에 사용된 회전값을 캡처 (비동기 결과와 매칭용)
    var lastSentRotation by remember { mutableIntStateOf(0) }

    val gestureRecognizerHelper = remember {
        GestureRecognizerHelper(context) { result, _, _ ->
            // 🚨 안전장치: 여기서 에러가 나면 AI 파이프라인이 멈추므로 try-catch 필수
            try {
                aiViewModel.onGestureDetected(result)
                latestGestureResult = result
                gestureAppliedRotation = lastSentRotation
            } catch (e: Exception) {
                Log.e("CameraPage", "ViewModel 전달 중 에러: ${e.message}")
            }
        }
    }

    val poseLandmarkerHelper = remember {
        PoseLandmarkerHelper(context) { result, _, _ ->
            try {
                val isFront = state.lensFacing == LensFacing.FRONT
                humanTrackingManager.onPoseDetected(result, gestureImgW, gestureImgH, Imgrotation, isFront)
            } catch (e: Exception) {
                Log.e("CameraPage", "Tracking 전달 중 에러: ${e.message}")
            }
        }
    }

    // 2. 센서 기반 리스너 설정
    val orientationEventListener = remember {
        object : android.view.OrientationEventListener(context) {
            override fun onOrientationChanged(orientation: Int) {
                if (orientation == ORIENTATION_UNKNOWN) return

                // 0, 90, 180, 270도 근처로 값을 보정 (약 45도 기준으로 끊기)
                val newRotation = when (orientation) {
                    in 45..134 -> 270 // 폰을 왼쪽으로 눕힘 (반시계)
                    in 135..224 -> 180 // 거꾸로
                    in 225..314 -> 90  // 폰을 오른쪽으로 눕힘 (시계)
                    else -> 0          // 정방향 세로
                }

                if (Imgrotation != newRotation) {
                    Imgrotation = newRotation
                }
            }
        }
    }

    // [2] 이미지 분석기 (절대 멈추지 않도록 강화됨)
    val analysisExecutor = remember { Executors.newFixedThreadPool(2) }
    val imageAnalyzer = remember {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .apply {
                setAnalyzer(analysisExecutor) { imageProxy ->
                    // 녹화 중이 아니면 닫고 종료
                    if (!isRecordingState.value) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    var bitmapToProcess: Bitmap? = null

                    try {
                        // 1. ImageProxy -> Bitmap 변환 (메모리 카피)
                        val sensorRotation = imageProxy.imageInfo.rotationDegrees
                        val bitmap = imageProxy.toBitmap()
                        Log.d("CameraPage", "sensorRotation=$sensorRotation, Imgrotation=$Imgrotation")

                        val matrix = Matrix().apply { postRotate(sensorRotation.toFloat()) }
                        bitmapToProcess = Bitmap.createBitmap(
                            bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
                        )

                        // 2. 오버레이용 사이즈 업데이트
                        gestureImgW = bitmapToProcess.width
                        gestureImgH = bitmapToProcess.height
                        // CameraPage.kt 의 imageAnalyzer.setAnalyzer 내부에서 bitmapToProcess 생성 직후
                        Log.d("MemoryCheck", "Bitmap 생성됨: ${bitmapToProcess?.width}x${bitmapToProcess?.height}")

                    } catch (e: Exception) {
                        Log.e("CameraPage", "이미지 변환 실패: ${e.message}")
                    } finally {
                        // 3. [핵심] 변환 성공/실패와 상관없이 카메라는 즉시 해방시켜야 함
                        imageProxy.close()
                    }

                    // 4. 변환된 비트맵이 있다면 AI에게 전달 (카메라 닫은 후 실행)
                    bitmapToProcess?.let { bmp ->
                        try {
                            // 제스처 인식용: 폰 기울기 추가 보정된 복사본
                            val gestureBmp = if (Imgrotation != 0) {
                                val extraMatrix = Matrix().apply { postRotate(-Imgrotation.toFloat()) }
                                Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, extraMatrix, true)
                            } else {
                                bmp
                            }
                            gestureRotatedImgW = gestureBmp.width
                            gestureRotatedImgH = gestureBmp.height
                            lastSentRotation = Imgrotation
                            gestureRecognizerHelper.recognizeBitmap(gestureBmp)
                            // pose 인식용: 기존 비트맵 (HumanTrackingManager가 자체 좌표 보정)
                            poseLandmarkerHelper.recognizeBitmap(bmp)
                        } catch (e: Exception) {
                            Log.e("CameraPage", "AI 분석 요청 실패: ${e.message}")
                        }
                    }
                }
            }
    }

    LaunchedEffect(Unit) { humanTrackingManager.connectBluetooth() }
    DisposableEffect(Unit) {
        orientationEventListener.enable() // 리스너 시작
        onDispose {
            gestureRecognizerHelper.clear()
            poseLandmarkerHelper.clear()
            aiViewModel.reset()
            humanTrackingManager.reset()
            analysisExecutor.shutdown()
            orientationEventListener.disable() // 리스너 종료
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        hasCameraPermission = it[Manifest.permission.CAMERA] == true
        hasAudioPermission = it[Manifest.permission.RECORD_AUDIO] == true
    }
    LaunchedEffect(Unit) {
        permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            MainBottomBar(
                currentRoute = "camera",
                onNavigate = { route ->
                    if (route != "camera") navController.navigate(route) {
                        popUpTo("gesture_home") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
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
                        triggerRuler()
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
                    imageAnalysis = imageAnalyzer,
                    onZoomBoundsReady = { l, min, max, c -> cameraViewModel.onIntent(CameraIntent.OnZoomBoundsReady(l, min, max, c)) },
                    onAppliedZoomChanged = { cameraViewModel.onIntent(CameraIntent.OnAppliedZoomChanged(it)) },
                    onRecordingFinalize = { cameraViewModel.onIntent(CameraIntent.OnRecordingFinalize) },
                    onVideoSaved = { cameraViewModel.onIntent(CameraIntent.OnVideoSaved(it)) },
                    onRecordingError = { cameraViewModel.onIntent(CameraIntent.OnRecordingError(it)) }
                )

                AndroidView(
                    factory = { ctx -> OverlayView(ctx, null) },
                    modifier = Modifier.fillMaxSize(),
                    update = { view ->
                        latestGestureResult?.let {
                            val isFront = state.lensFacing == LensFacing.FRONT
                            view.setResults(it, isFront, gestureImgW, gestureImgH, gestureAppliedRotation, gestureRotatedImgW, gestureRotatedImgH)
                        }
                    }
                )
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
                // UI 회전 감지
                uiRotation = uiRotation,

                // 상태 및 콜백 전달
                showRuler = showRuler,
                onRulerInteraction = { triggerRuler() },
                onRequestShowRuler = { triggerRuler() },
                onSwitchLens = { cameraViewModel.onIntent(CameraIntent.OnSwitchLens) },
                onSelectZoom = { cameraViewModel.onIntent(CameraIntent.OnSelectZoom(it)) },
                onToggleRecord = {
                    if (!hasAudioPermission) permissionLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                    else if (state.isRecording) {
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