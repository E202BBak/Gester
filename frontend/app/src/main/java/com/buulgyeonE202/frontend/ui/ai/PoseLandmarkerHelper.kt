package com.buulgyeonE202.frontend.ui.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult

class PoseLandmarkerHelper(
    val context: Context,
) {
    private var poseLandmarker: PoseLandmarker? = null

    // 비동기 결과를 코루틴에게 전달
    private var activeContinuation: kotlinx.coroutines.CancellableContinuation<PoseLandmarkerResult?>? = null

    init {
        setupPoseLandmarker()
    }

    private fun setupPoseLandmarker() {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath("pose_landmarker_lite.task") // assets에 있는 파일명 확인 필수
            .setDelegate(Delegate.GPU) // GPU 가속 사용
            .build()

        val options = PoseLandmarker.PoseLandmarkerOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setResultListener { result, _ ->
                activeContinuation?.resume(result)
                activeContinuation = null
//                resultListener(result)
            }
            .build()

        poseLandmarker = PoseLandmarker.createFromOptions(context, options)
    }

    // [핵심] LIVE_STREAM이지만 결과를 기다릴 수 있게 만든 함수
    suspend fun detectPoseAsync(imageProxy: ImageProxy): PoseLandmarkerResult? = suspendCancellableCoroutine { continuation ->

        // 1. 현재 기다릴 코루틴(택배 받을 사람) 등록
        activeContinuation = continuation

        // 2. 이미지 변환 및 전송
        val originalBitmap = imageProxy.toBitmap()
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val correctedBitmap = correctBitmapOrientation(originalBitmap, rotationDegrees)
        val mpImage = BitmapImageBuilder(correctedBitmap).build()
        val frameTime = SystemClock.uptimeMillis()

        // 3. 미디어파이프에 던짐 (결과는 위쪽 setResultListener로 돌아옴)
        poseLandmarker?.detectAsync(mpImage, frameTime)

        // 주의: imageProxy.close()는 여기서 하지 않습니다. (CameraPage가 관리)
    }

    fun recognizeLiveStream(imageProxy: ImageProxy, isFrontCamera: Boolean) {
        val frameTime = SystemClock.uptimeMillis()
        val originalBitmap = imageProxy.toBitmap()

        // 회전 보정 (기존 Helper 코드와 동일)
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val correctedBitmap = correctBitmapOrientation(originalBitmap, rotationDegrees)

        val mpImage = BitmapImageBuilder(correctedBitmap).build()
        poseLandmarker?.detectAsync(mpImage, frameTime)

        imageProxy.close()
    }

    private fun correctBitmapOrientation(bitmap: Bitmap, rotationDegrees: Int): Bitmap {
        val matrix = Matrix()
        if (rotationDegrees != 0) {
            matrix.postRotate(rotationDegrees.toFloat())
        }
        return if (matrix.isIdentity) bitmap else Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun clear() {
        poseLandmarker?.close()
        poseLandmarker = null
    }
}