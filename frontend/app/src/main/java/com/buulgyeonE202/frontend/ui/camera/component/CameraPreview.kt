package com.buulgyeonE202.frontend.ui.camera.component

import android.annotation.SuppressLint
import android.content.ContentValues
import android.net.Uri
import android.provider.MediaStore
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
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

class CameraRecorderController {
    internal var start: (() -> Unit)? = null
    internal var stop: (() -> Unit)? = null

    fun startRecording() = start?.invoke()
    fun stopRecording() = stop?.invoke()
}

@Composable
fun rememberCameraRecorderController(): CameraRecorderController =
    remember { CameraRecorderController() }

@SuppressLint("MissingPermission") // 권한은 상위에서 처리
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    lensFacing: Int,
    zoomRatio: Float,
    recorderController: CameraRecorderController,
    onZoomBoundsReady: (min: Float, max: Float, current: Float) -> Unit,
    onAppliedZoomChanged: (current: Float) -> Unit,
    onVideoSaved: (Uri) -> Unit,
    onRecordingError: (Throwable) -> Unit,
    onRecordingFinalize: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember {
        androidx.camera.view.PreviewView(context).apply {
            implementationMode = androidx.camera.view.PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    var camera: Camera? by remember { mutableStateOf(null) }
    var videoCapture: VideoCapture<Recorder>? by remember { mutableStateOf(null) }
    var recording: Recording? by remember { mutableStateOf(null) }

    // Camera bind / rebind (렌즈 변경 시)
    DisposableEffect(lensFacing) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)

        providerFuture.addListener({
            runCatching {
                val provider = providerFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val recorder = Recorder.Builder().build()
                val vc = VideoCapture.withOutput(recorder)

                val selector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()

                provider.unbindAll()
                val boundCamera = provider.bindToLifecycle(lifecycleOwner, selector, preview, vc)

                camera = boundCamera
                videoCapture = vc

                // 줌 bounds 전달
                val zs = boundCamera.cameraInfo.zoomState.value
                val min = zs?.minZoomRatio ?: CameraConstants.MIN_ZOOM
                val max = zs?.maxZoomRatio ?: CameraConstants.MAX_ZOOM
                val cur = zs?.zoomRatio ?: 1f

                onZoomBoundsReady(min, max, cur)

                // 초기 줌 적용
                boundCamera.cameraControl.setZoomRatio(zoomRatio.coerceIn(min, max))
            }.onFailure { onRecordingError(it) }
        }, executor)

        onDispose {
            runCatching { providerFuture.get().unbindAll() }
            camera = null
            videoCapture = null
            recording = null
        }
    }

    // zoomRatio 변경 즉시 반영
    LaunchedEffect(zoomRatio, camera) {
        val cam = camera ?: return@LaunchedEffect
        val zs = cam.cameraInfo.zoomState.value ?: return@LaunchedEffect
        val min = zs.minZoomRatio
        val max = zs.maxZoomRatio

        cam.cameraControl.setZoomRatio(zoomRatio.coerceIn(min, max))
        onAppliedZoomChanged(zoomRatio.coerceIn(min, max))
    }

    // 녹화 컨트롤 연결
    LaunchedEffect(videoCapture) {
        recorderController.start = start@{
            val vc = videoCapture
            if (vc == null) {
                onRecordingError(IllegalStateException("VideoCapture not ready"))
                onRecordingFinalize()
                return@start
            }

            val name = "VID_${System.currentTimeMillis()}.mp4"
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, name)
                put(MediaStore.Video.Media.MIME_TYPE, CameraConstants.VIDEO_MIME_TYPE)
                put(MediaStore.Video.Media.RELATIVE_PATH, CameraConstants.VIDEO_RELATIVE_PATH)
            }

            val outputOptions =
                MediaStoreOutputOptions.Builder(
                    context.contentResolver,
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                ).setContentValues(values).build()

            try {
                recording = vc.output
                    .prepareRecording(context, outputOptions)
                    .withAudioEnabled()
                    .start(ContextCompat.getMainExecutor(context)) { event ->
                        if (event is VideoRecordEvent.Finalize) {
                            try {
                                if (event.hasError()) {
                                    onRecordingError(RuntimeException("Recording error: ${event.error}"))
                                } else {
                                    onVideoSaved(event.outputResults.outputUri)
                                }
                            } finally {
                                recording = null
                                onRecordingFinalize()
                            }
                        }
                    }
            } catch (t: Throwable) {
                recording = null
                onRecordingError(t)
                onRecordingFinalize()
            }
        }

        // ✅ stop에서는 stop만 요청. finalize는 콜백에서만 처리.
        recorderController.stop = {
            try {
                recording?.stop()
            } catch (t: Throwable) {
                onRecordingError(t)
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { previewView }
    )
}
