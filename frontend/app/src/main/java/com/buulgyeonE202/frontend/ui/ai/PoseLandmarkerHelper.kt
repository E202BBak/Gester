package com.buulgyeonE202.frontend.ui.ai

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.ImageProcessingOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult

/**
 * MediaPipe PoseLandmarker 래퍼
 *
 * 최적화:
 * - ImageProcessingOptions로 회전 처리 (Bitmap 회전 제거)
 * - Bitmap 재사용으로 GC 부담 감소
 * - 안전한 리소스 해제
 */
class PoseLandmarkerHelper(
    val context: Context,
    private val resultListener: ((PoseLandmarkerResult, Int, Int) -> Unit)? = null
) {
    private var poseLandmarker: PoseLandmarker? = null

    // 마지막 이미지 크기 저장 (콜백용)
    private var lastImageWidth: Int = 0
    private var lastImageHeight: Int = 0

    // Bitmap 재사용 (같은 크기일 때)
    private var reusableBitmap: Bitmap? = null
    private var lastBitmapWidth: Int = 0
    private var lastBitmapHeight: Int = 0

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
                resultListener?.invoke(result, lastImageWidth, lastImageHeight)
            }
            .build()

        poseLandmarker = PoseLandmarker.createFromOptions(context, options)
    }

    /**
     * 실시간 스트림 분석
     *
     * 최적화:
     * 1. Bitmap 회전 제거 → ImageProcessingOptions 사용
     * 2. Bitmap 재사용 (크기 동일 시)
     */
    fun recognizeLiveStream(imageProxy: ImageProxy, isFrontCamera: Boolean) {
        try {
            val frameTime = SystemClock.uptimeMillis()
            val rotationDegrees = imageProxy.imageInfo.rotationDegrees

            // Bitmap 생성 또는 재사용
            val bitmap = getOrCreateBitmap(imageProxy)

            // 회전 후 실제 크기 계산 (90도, 270도 회전 시 가로세로 바뀜)
            if (rotationDegrees == 90 || rotationDegrees == 270) {
                lastImageWidth = bitmap.height
                lastImageHeight = bitmap.width
            } else {
                lastImageWidth = bitmap.width
                lastImageHeight = bitmap.height
            }

            // MPImage 생성 (Bitmap 회전 없이)
            val mpImage = BitmapImageBuilder(bitmap).build()

            // ImageProcessingOptions로 회전 정보 전달
            val imageProcessingOptions = ImageProcessingOptions.builder()
                .setRotationDegrees(rotationDegrees)
                .build()

            // MediaPipe가 내부적으로 회전 처리
            poseLandmarker?.detectAsync(mpImage, imageProcessingOptions, frameTime)

        } catch (e: Exception) {
            android.util.Log.e("PoseLandmarkerHelper", "분석 오류: ${e.message}")
        } finally {
            imageProxy.close()
        }
    }

    /**
     * Bitmap 재사용 또는 새로 생성
     *
     * 크기가 같으면 기존 Bitmap 재사용
     * 크기가 다르면 새로 생성 (이전 것은 recycle)
     */
    private fun getOrCreateBitmap(imageProxy: ImageProxy): Bitmap {
        val width = imageProxy.width
        val height = imageProxy.height

        // 크기가 같으면 재사용
        val currentBitmap = reusableBitmap
        if (currentBitmap != null &&
            lastBitmapWidth == width &&
            lastBitmapHeight == height &&
            !currentBitmap.isRecycled) {

            // 기존 Bitmap에 새 데이터 복사
            copyImageProxyToBitmap(imageProxy, currentBitmap)
            return currentBitmap
        }

        // 크기가 다르면 새로 생성
        currentBitmap?.recycle()

        val newBitmap = imageProxy.toBitmap()
        reusableBitmap = newBitmap
        lastBitmapWidth = width
        lastBitmapHeight = height

        return newBitmap
    }

    /**
     * ImageProxy 데이터를 기존 Bitmap에 복사
     *
     * 참고: toBitmap()은 항상 새 Bitmap을 생성하므로
     *       재사용하려면 직접 픽셀 복사 필요
     */
    private fun copyImageProxyToBitmap(imageProxy: ImageProxy, bitmap: Bitmap) {
        // 간단한 구현: toBitmap() 후 픽셀 복사
        // 더 최적화하려면 YUV→RGB 직접 변환 필요
        val tempBitmap = imageProxy.toBitmap()
        val pixels = IntArray(bitmap.width * bitmap.height)
        tempBitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        bitmap.setPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        // tempBitmap은 GC가 처리 (recycle 호출 시 setPixels 전에 문제 발생 가능)
    }

    /**
     * 리소스 해제
     */
    fun clear() {
        poseLandmarker?.close()
        poseLandmarker = null
        reusableBitmap?.recycle()
        reusableBitmap = null
    }
}
