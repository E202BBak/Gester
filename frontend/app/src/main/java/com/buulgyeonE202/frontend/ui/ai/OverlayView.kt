package com.buulgyeonE202.frontend.ui.ai

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult
import kotlin.math.max

class OverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private var results: GestureRecognizerResult? = null
    private var linePaint = Paint()
    private var pointPaint = Paint()

    init {
        initPaints()
    }

    private fun initPaints() {
        // 선 설정 (손가락 마디 연결)
        linePaint.color = Color.GREEN
        linePaint.strokeWidth = 8f
        linePaint.style = Paint.Style.STROKE

        // 점 설정 (손가락 관절)
        pointPaint.color = Color.YELLOW
        pointPaint.strokeWidth = 15f
        pointPaint.style = Paint.Style.FILL
    }

    /**
     * 분석 결과를 받아 화면을 다시 그립니다.
     */
    fun setResults(gestureRecognizerResult: GestureRecognizerResult) {
        results = gestureRecognizerResult
        invalidate() // onDraw()를 강제로 호출
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        results?.let { gestureRecognizerResult ->
            for (landmarks in gestureRecognizerResult.landmarks()) {
                // 1. 점 그리기 (21개 랜드마크)
                for (landmark in landmarks) {
                    val x = landmark.x() * width
                    val y = landmark.y() * height
                    canvas.drawPoint(x, y, pointPaint)
                }

                // 2. 선 그리기 (손가락 뼈대 연결)
                // 미디어파이프에서 정의한 손가락 연결 규칙을 따릅니다.
                val connections = listOf(
                    // 엄지, 검지, 중지, 약지, 소지 순서
                    0 to 1, 1 to 2, 2 to 3, 3 to 4,
                    0 to 5, 5 to 6, 6 to 7, 7 to 8,
                    0 to 9, 9 to 10, 10 to 11, 11 to 12,
                    0 to 13, 13 to 14, 14 to 15, 15 to 16,
                    0 to 17, 17 to 18, 18 to 19, 19 to 20,
                    5 to 9, 9 to 13, 13 to 17 // 손바닥 연결
                )

                for (connection in connections) {
                    val start = landmarks[connection.first]
                    val end = landmarks[connection.second]
                    canvas.drawLine(
                        start.x() * width, start.y() * height,
                        end.x() * width, end.y() * height,
                        linePaint
                    )
                }
            }
        }
    }
}