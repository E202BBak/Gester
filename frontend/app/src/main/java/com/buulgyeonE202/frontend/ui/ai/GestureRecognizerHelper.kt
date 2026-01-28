 package com.buulgyeonE202.frontend.ui.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import androidx.camera.core.ImageProxy

// AI모델이 이해할 수 있는 숫자 배열 변환기
import com.google.mediapipe.framework.image.BitmapImageBuilder

import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizer
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult

class GestureRecognizerHelper(
    val context: Context, // 앱이 시스템 자원에 접근할 수 있도록 하는 마스터키
    val resultListener: (GestureRecognizerResult) -> Unit // AiViewModel로 결과를 던져줄 통로
) {
    private var gestureRecognizer: GestureRecognizer? = null

    init {
        setupGestureRecognizer()
    }

    /**
     * S24 하드웨어 가속 및 MediaPipe 엔진 설정
     */
    private fun setupGestureRecognizer() {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath("gesture_recognizer.task") // assets 폴더의 모델 참조
            .setDelegate(Delegate.GPU) // S24의 GPU를 활용해 연산 속도 극대화
            .build()

        val options = GestureRecognizer.GestureRecognizerOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.LIVE_STREAM) // 실시간 카메라 스트림 모드
            .setNumHands(2)
            .setResultListener { result, _ ->
                // 분석 완료 시 콜백 호출
                resultListener(result)
            }
            .build()

        gestureRecognizer = GestureRecognizer.createFromOptions(context, options)
    }

    /**
     * CameraX의 프레임을 MediaPipe용 이미지로 변환하여 분석 시작
     * 카메라가 켜지면 CameraPreview의 ImageAnalysis 루프가 돌아가고
     * 거기서 매 초마다 30번씩 "자, 분석해줘!"라며 이 recognizeLiveStream 함수를 호출
     *
     * @param isFrontCamera 전면 카메라 여부 (true면 미러링 + 회전 보정 적용)
     */
    /**
     * 실시간 스트림 분석
     *
     * @param imageProxy CameraX에서 전달된 이미지 프레임
     * @param isFrontCamera 전면 카메라 여부
     * @param shouldCloseProxy true면 내부에서 imageProxy.close() 호출, false면 호출자가 관리
     */
    fun recognizeLiveStream(
        imageProxy: ImageProxy,
        isFrontCamera: Boolean = false,
        shouldCloseProxy: Boolean = true
    ) {
        try {
            // 실시간 분석을 위한 타임스탬프 생성
            val frameTime = SystemClock.uptimeMillis()

            // 1. ImageProxy -> Bitmap 변환
            val originalBitmap = imageProxy.toBitmap()

            // 2. 회전 및 미러링 보정 적용
            val rotationDegrees = imageProxy.imageInfo.rotationDegrees
            val correctedBitmap = correctBitmapOrientation(originalBitmap, rotationDegrees, isFrontCamera)

            // 3. Bitmap -> MPImage 변환
            val mpImage = BitmapImageBuilder(correctedBitmap).build()

            // 4. 비동기 방식으로 제스처 인식 실행
            gestureRecognizer?.recognizeAsync(mpImage, frameTime)
        } finally {
            // 5. shouldCloseProxy가 true일 때만 닫음
            // 다른 헬퍼와 함께 사용할 때는 false로 설정하고 마지막 헬퍼가 닫도록 함
            if (shouldCloseProxy) {
                imageProxy.close()
            }
        }
    }

    /**
     * 비트맵 회전 보정
     * 주의: 전면 카메라 미러링은 CameraX 프리뷰가 자동으로 처리하므로,
     * AI 분석용 이미지에서는 미러링을 적용하지 않습니다.
     * 대신 OverlayView에서 좌표를 뒤집어 표시합니다.
     */
    private fun correctBitmapOrientation(
        bitmap: Bitmap,
        rotationDegrees: Int,
        isFrontCamera: Boolean
    ): Bitmap {
        val matrix = Matrix()

        // 회전 보정만 적용 (미러링은 OverlayView에서 처리)
        if (rotationDegrees != 0) {
            matrix.postRotate(rotationDegrees.toFloat())
        }

        return if (matrix.isIdentity) {
            bitmap
        } else {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }
    }

    /**
     * 앱 종료 시 자원 해제
     */
    fun clear() {
        gestureRecognizer?.close()
        gestureRecognizer = null
    }
}