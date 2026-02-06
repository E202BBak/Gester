package com.buulgyeonE202.frontend.ui.ai

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizer
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult
import com.google.mediapipe.tasks.vision.core.ImageProcessingOptions
import java.util.concurrent.atomic.AtomicBoolean

class GestureRecognizerHelper(
    val context: Context,
    private val resultListener: ((GestureRecognizerResult, Int, Int) -> Unit)? = null
) {
    private var gestureRecognizer: GestureRecognizer? = null

    init {
        setupGestureRecognizer()
    }

    private fun setupGestureRecognizer() {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath("gesture_recognizer.task")
            .setDelegate(Delegate.GPU)
            .build()

        val options = GestureRecognizer.GestureRecognizerOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setNumHands(2)
            .setResultListener { result, _ ->
                isProcessing.set(false)
                // 이미지 크기는 CameraPage에서 관리하므로 0으로 넘김 (OverlayView가 최신 크기 사용)
                resultListener?.invoke(result, 0, 0)
            }
            .setErrorListener { _ ->
                isProcessing.set(false)
            }
            .build()

        try {
            gestureRecognizer = GestureRecognizer.createFromOptions(context, options)
        } catch (e: Exception) {
            Log.e("GestureHelper", "초기화 실패: ${e.message}")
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
            gestureRecognizer?.recognizeAsync(mpImage, imageProcessingOptions, safeTime)
        } catch (e: Exception) {
            isProcessing.set(false)
            Log.e("GestureHelper", "인식 오류: ${e.message}")
        }
    }

    fun clear() {
        gestureRecognizer?.close()
        gestureRecognizer = null
    }
}