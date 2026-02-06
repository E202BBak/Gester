package com.buulgyeonE202.frontend.ui.ai

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import com.google.mediapipe.tasks.vision.core.ImageProcessingOptions
import java.util.concurrent.atomic.AtomicBoolean

class PoseLandmarkerHelper(
    val context: Context,
    private val resultListener: ((PoseLandmarkerResult, Int, Int) -> Unit)? = null
) {
    private var poseLandmarker: PoseLandmarker? = null

    init {
        setupPoseLandmarker()
    }

    private fun setupPoseLandmarker() {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath("pose_landmarker_lite.task")
            .setDelegate(Delegate.GPU)
            .build()

        val options = PoseLandmarker.PoseLandmarkerOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setNumPoses(1)
            .setMinPoseDetectionConfidence(0.5f)
            .setMinTrackingConfidence(0.5f)
            .setResultListener { result, _ ->
                isProcessing.set(false)
                resultListener?.invoke(result, 0, 0)
            }
            .setErrorListener { _ ->
                isProcessing.set(false)
            }
            .build()

        try {
            poseLandmarker = PoseLandmarker.createFromOptions(context, options)
        } catch (e: Exception) {
            Log.e("PoseHelper", "초기화 실패: ${e.message}")
        }
    }

    // 비동기 인식 돌리는 코드
    private var lastTimestamp = 0L
    private val isProcessing = AtomicBoolean(false)

    fun recognizeBitmap(bitmap: Bitmap, rotationDegrees: Int) {
        // 이전 프레임 처리 중이면 스킵
        if (!isProcessing.compareAndSet(false, true)) {
            return
        }

        try {
            val frameTime = SystemClock.uptimeMillis()
            // 단조 증가 보장: 이전 timestamp와 같거나 작으면 +1
            val safeTime = if (frameTime <= lastTimestamp) lastTimestamp + 1 else frameTime
            lastTimestamp = safeTime

            // 비트맵 복사본 생성 - MediaPipe가 비동기로 처리하는 동안 원본이 recycle되는 문제 방지
            val bitmapCopy = bitmap.copy(bitmap.config ?: Bitmap.Config.ARGB_8888, false)
            val mpImage = BitmapImageBuilder(bitmapCopy).build()

            val imageProcessingOptions = ImageProcessingOptions.builder()
                .setRotationDegrees(rotationDegrees)
                .build()

            // detectAsync에 옵션을 같이 전달
            poseLandmarker?.detectAsync(mpImage, imageProcessingOptions, safeTime)

        } catch (e: Exception) {
            isProcessing.set(false)
            Log.e("PoseHelper", "인식 오류: ${e.message}")
        }
    }

    fun clear() {
        poseLandmarker?.close()
        poseLandmarker = null
    }
}