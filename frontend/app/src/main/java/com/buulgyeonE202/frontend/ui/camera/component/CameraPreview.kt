package com.buulgyeonE202.frontend.ui.camera.component

import android.annotation.SuppressLint
import android.content.ContentValues
import android.net.Uri
import android.provider.MediaStore
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.buulgyeonE202.frontend.ui.camera.CameraConstants
import com.buulgyeonE202.frontend.ui.camera.model.LensFacing

// 27.01.27 백수연(AI) 관련 import 추가
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult

class CameraRecorderController {
    internal var start: (() -> Unit)? = null
    internal var stop: (() -> Unit)? = null
    fun startRecording() = start?.invoke()
    fun stopRecording() = stop?.invoke()
}

@Composable
fun rememberCameraRecorderController(): CameraRecorderController =
    remember { CameraRecorderController() }

@SuppressLint("MissingPermission")
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    lensFacing: LensFacing,
    zoomRatio: Float,
    recorderController: CameraRecorderController,
    imageAnalysis: ImageAnalysis? = null, // 🔥 AI 분석기 받기
    onZoomBoundsReady: (lens: LensFacing, min: Float, max: Float, current: Float) -> Unit,
    onAppliedZoomChanged: (current: Float) -> Unit,
    onVideoSaved: (Uri) -> Unit,
    onRecordingError: (Throwable) -> Unit,
    onRecordingFinalize: () -> Unit,

    // 26.01.26 백수연(AI) 관련 코드 추가
    onResults: (GestureRecognizerResult) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { androidx.camera.view.PreviewView(context) }

    var camera: Camera? by remember { mutableStateOf(null) }
    var videoCapture: VideoCapture<Recorder>? by remember { mutableStateOf(null) }
    var recording: Recording? by remember { mutableStateOf(null) }

    DisposableEffect(lensFacing) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val zoomObserver = androidx.lifecycle.Observer<androidx.camera.core.ZoomState> { state ->
            onZoomBoundsReady(lensFacing, state.minZoomRatio, state.maxZoomRatio, state.zoomRatio)
        }

        providerFuture.addListener({
            runCatching {
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val recorder = Recorder.Builder().build()
                val vc = VideoCapture.withOutput(recorder)
                val selector = CameraSelector.Builder().requireLensFacing(lensFacing.value).build()

                provider.unbindAll()

                // 🔥 [연결] Preview + VideoCapture + ImageAnalysis(있으면) 모두 바인딩
                val useCases = listOfNotNull(preview, vc, imageAnalysis).toTypedArray()
                val boundCamera = provider.bindToLifecycle(lifecycleOwner, selector, *useCases)

                camera = boundCamera
                videoCapture = vc
                boundCamera.cameraInfo.zoomState.observe(lifecycleOwner, zoomObserver)
                boundCamera.cameraControl.setZoomRatio(zoomRatio)
            }.onFailure { onRecordingError(it) }
        }, executor)

        onDispose {
            runCatching {
                providerFuture.get().unbindAll()
                camera?.cameraInfo?.zoomState?.removeObserver(zoomObserver)
            }
        }
    }

    // 줌 제어 로직
    LaunchedEffect(zoomRatio, camera) {
        camera?.let {
            val zs = it.cameraInfo.zoomState.value
            val target = zoomRatio.coerceIn(zs?.minZoomRatio ?: 1f, zs?.maxZoomRatio ?: 10f)
            it.cameraControl.setZoomRatio(target)
            onAppliedZoomChanged(target)
        }
    }

    // 녹화 제어 로직
    LaunchedEffect(videoCapture) {
        recorderController.start = start@{
            val vc = videoCapture ?: return@start
            val name = "VID_${System.currentTimeMillis()}.mp4"
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, name)
                put(MediaStore.Video.Media.MIME_TYPE, CameraConstants.VIDEO_MIME_TYPE)
                put(MediaStore.Video.Media.RELATIVE_PATH, CameraConstants.VIDEO_RELATIVE_PATH)
            }
            val outputOptions = MediaStoreOutputOptions.Builder(
                context.contentResolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            ).setContentValues(values).build()

            try {
                recording = vc.output.prepareRecording(context, outputOptions)
                    .withAudioEnabled()
                    .start(ContextCompat.getMainExecutor(context)) { event ->
                        if (event is VideoRecordEvent.Finalize) {
                            recording = null
                            if (!event.hasError()) onVideoSaved(event.outputResults.outputUri)
                            onRecordingFinalize()
                        }
                    }
            } catch (t: Throwable) { onRecordingError(t); onRecordingFinalize() }
        }
        recorderController.stop = { recording?.stop() }
    }

    AndroidView(modifier = modifier, factory = { previewView })
}