package com.buulgyeonE202.frontend.ui.camera.view

import android.Manifest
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.camera.component.CameraControlsBar
import com.buulgyeonE202.frontend.ui.camera.component.CameraPreview
import com.buulgyeonE202.frontend.ui.camera.component.rememberCameraRecorderController
import com.buulgyeonE202.frontend.ui.camera.model.LensFacing
import com.buulgyeonE202.frontend.ui.camera.viewmodel.CameraIntent
import com.buulgyeonE202.frontend.ui.camera.viewmodel.CameraViewModel
import kotlinx.coroutines.delay
import java.util.concurrent.Executors

// 26.01.27 백수연(AI) 관련 import 추가
import androidx.hilt.navigation.compose.hiltViewModel
import com.buulgyeonE202.frontend.ui.ai.GestureRecognizerHelper
import com.buulgyeonE202.frontend.ui.ai.AiViewModel

import androidx.compose.ui.viewinterop.AndroidView
import com.buulgyeonE202.frontend.ui.ai.OverlayView
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult

@Composable
fun CameraPage(
    navController: NavController, // 🔥 1. NavController 추가
    modifier: Modifier = Modifier,
    cameraViewModel: CameraViewModel = viewModel(),
    // 26.01.26 백수연(AI) 뷰모델 주입 (BluetoothManager 필요)
    aiViewModel: AiViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by cameraViewModel.state.collectAsState()
    val recorderController = rememberCameraRecorderController()

    // 26.01.27 백수연(AI) AI 결과를 화면에 실시간으로 반영하기 위한 상태값 추가
    var latestResult by remember { mutableStateOf<GestureRecognizerResult?>(null) }

    // 26.01.27 백수연(AI) 관련 AI 헬퍼 초기화 (결과가 나오면 ViewModel과 로컬 State 모두 업데이트)
    val gestureRecognizerHelper = remember {
        GestureRecognizerHelper(
            context = context,
            resultListener = { result ->
                aiViewModel.onGestureDetected(result) // 블루투스 전송용
                latestResult = result // 🔥 시각화 업데이트용
            }
        )
    }

    // 룰러 UI 상태 관리
    var showRuler by remember { mutableStateOf(false) }
    var lastInteractionTime by remember { mutableLongStateOf(0L) }
    LaunchedEffect(lastInteractionTime) {
        if (!showRuler) return@LaunchedEffect
        delay(2000L)
        if (System.currentTimeMillis() - lastInteractionTime >= 2000L) { showRuler = false }
    }
    fun triggerRuler() {
        showRuler = true
        lastInteractionTime = System.currentTimeMillis()
    }

    // 🔥 [핵심] 현재 녹화 중인지 상태를 최신 값으로 유지하는 변수
    // (analyzer 내부에서 실시간으로 접근하기 위함)
    val isRecordingState = rememberUpdatedState(state.isRecording)
    // 🔥 전면/후면 카메라 상태 (AI 회전 보정용)
    val currentLensFacing = rememberUpdatedState(state.lensFacing)

    // --------------------------------------------------------------
    // 🤖 [AI 팀원 구역] 녹화 버튼을 눌러야만 작동하는 AI 분석기
    // --------------------------------------------------------------
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val imageAnalyzer = remember {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .apply {
                setAnalyzer(cameraExecutor) { imageProxy ->
                    // 🚨 [조건 체크] 녹화 중이 아니면 바로 닫고 종료!
                    if (!isRecordingState.value) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    try {
                        // 👇👇👇 팀원: 여기에 AI 모델 코드 작성 👇👇👇
                        // (여기 들어왔다는 건 녹화 버튼을 눌렀다는 뜻!)

                        // 26.01.27 백수연(AI) 관련 내용 추가 (전면 카메라 여부 전달)
                        val isFrontCamera = currentLensFacing.value == LensFacing.FRONT
                        gestureRecognizerHelper.recognizeLiveStream(imageProxy, isFrontCamera)

                        Log.d("AI_TEST", "녹화 중... 실시간 분석 및 좌표 전송 중")
                    } catch (e: Exception) {
                        Log.e("AI_TEST", "분석 오류", e)
                    } finally {

//                        imageProxy.close() // 필수, GestureRecognizerHelper.recognizeLiveStream에서 하고 있어서 일단 주석처리
                    }
                }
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
        permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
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

                    // 🔥 AI 분석기 연결 (항상 연결되어 있지만, 위 로직 때문에 녹화 때만 작동함)
                    imageAnalysis = imageAnalyzer,

                    onZoomBoundsReady = { lensEnum, min, max, cur ->
                        cameraViewModel.onIntent(CameraIntent.OnZoomBoundsReady(lensEnum, min, max, cur))
                    },
                    onAppliedZoomChanged = { cur ->
                        cameraViewModel.onIntent(CameraIntent.OnAppliedZoomChanged(cur))
                    },
                    onRecordingFinalize = { cameraViewModel.onIntent(CameraIntent.OnRecordingFinalize) },
                    onVideoSaved = { uri -> cameraViewModel.onIntent(CameraIntent.OnVideoSaved(uri)) },
                    onRecordingError = {  t -> cameraViewModel.onIntent(CameraIntent.OnRecordingError(t)) },
                    onResults = { result -> Log.d("AI_TEST", "Results received in Preview") }
                )

                // 26.01.27 백수연(AI) OverlayView 연결 (latestResult가 바뀔 때마다 다시 그림)
                // 테스트 끝내면 없애야할 코드 자원 많이 먹을거임
                AndroidView(
                    factory = { ctx -> OverlayView(ctx, null) },
                    modifier = Modifier.fillMaxSize(),
                    update = { view ->
                        latestResult?.let {
                            val isFront = state.lensFacing == LensFacing.FRONT
                            view.setResults(it, isFront)
                        }
                    }
                )
            }
            CameraControlsBar(
                isRecording = state.isRecording,
                currentLens = state.lensFacing,
                selectedZoom = state.targetZoom,
                minZoom = state.minZoom,
                maxZoom = state.maxZoom,
                showRuler = showRuler,
                onRulerInteraction = { triggerRuler() },
                onRequestShowRuler = { triggerRuler() },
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