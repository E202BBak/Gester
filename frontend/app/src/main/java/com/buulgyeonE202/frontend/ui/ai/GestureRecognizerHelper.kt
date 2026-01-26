 package com.buulgyeonE202.frontend.ui.ai

import android.content.Context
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
     */
    fun recognizeLiveStream(imageProxy: ImageProxy) {
        // 실시간 분석을 위한 타임스탬프 생성
        val frameTime = SystemClock.uptimeMillis()

        // 1. ImageProxy -> Bitmap -> MPImage 변환
        val bitmap = imageProxy.toBitmap()
        val mpImage = BitmapImageBuilder(bitmap).build()

        // 2. 비동기 방식으로 제스처 인식 실행
        gestureRecognizer?.recognizeAsync(mpImage, frameTime)

        // 3. 중요: 분석을 위해 복사본을 만들었으므로 원본 ImageProxy는 즉시 닫아줌
        // 이걸 안 하면 카메라 화면이 멈추거나 메모리 부족 에러가 발생
        imageProxy.close()
    }

    /**
     * 앱 종료 시 자원 해제
     */
    fun clear() {
        gestureRecognizer?.close()
        gestureRecognizer = null
    }
}