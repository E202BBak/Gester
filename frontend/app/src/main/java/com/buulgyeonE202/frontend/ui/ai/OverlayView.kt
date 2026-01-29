package com.buulgyeonE202.frontend.ui.ai

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult

class OverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private var results: GestureRecognizerResult? = null
    private var linePaint = Paint()
    private var pointPaint = Paint()

    // 전면 카메라 여부 (좌표 변환용)
    private var isFrontCamera: Boolean = true

    // 카메라 이미지 크기 (FILL_CENTER 보정용)
    private var imageWidth: Int = 0
    private var imageHeight: Int = 0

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
     * 분석 결과와 카메라 방향을 받아 화면을 다시 그립니다.
     */
    fun setResults(gestureRecognizerResult: GestureRecognizerResult, frontCamera: Boolean = true, imgW: Int = 0, imgH: Int = 0) {
        results = gestureRecognizerResult
        isFrontCamera = frontCamera
        imageWidth = imgW
        imageHeight = imgH
        postInvalidate()
    }

    /**
     * 정규화 좌표를 PreviewView FILL_CENTER scaleType에 맞게 변환
     */
    private fun normalizedToView(nx: Float, ny: Float, viewW: Int, viewH: Int, imgW: Int, imgH: Int): Pair<Float, Float> {
        if (imgW == 0 || imgH == 0) return Pair(nx * viewW, ny * viewH)

        val imageAspect = imgW.toFloat() / imgH
        val viewAspect = viewW.toFloat() / viewH

        val scaledW: Float
        val scaledH: Float
        if (imageAspect > viewAspect) {
            scaledH = viewH.toFloat()
            scaledW = viewH * imageAspect
        } else {
            scaledW = viewW.toFloat()
            scaledH = viewW / imageAspect
        }

        val offsetX = (scaledW - viewW) / 2f
        val offsetY = (scaledH - viewH) / 2f

        val x = nx * scaledW - offsetX
        val y = ny * scaledH - offsetY
        return Pair(x, y)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        results?.let { gestureRecognizerResult ->
            val vw = width
            val vh = height

            for (landmarks in gestureRecognizerResult.landmarks()) {
                // 1. 점 그리기 (21개 랜드마크)
                for (landmark in landmarks) {
                    val nx = if (isFrontCamera) 1f - landmark.x() else landmark.x()
                    val ny = landmark.y()
                    val (x, y) = normalizedToView(nx, ny, vw, vh, imageWidth, imageHeight)
                    canvas.drawPoint(x, y, pointPaint)
                }

                // 2. 선 그리기 (손가락 뼈대 연결)
                val connections = listOf(
                    0 to 1, 1 to 2, 2 to 3, 3 to 4,
                    0 to 5, 5 to 6, 6 to 7, 7 to 8,
                    0 to 9, 9 to 10, 10 to 11, 11 to 12,
                    0 to 13, 13 to 14, 14 to 15, 15 to 16,
                    0 to 17, 17 to 18, 18 to 19, 19 to 20,
                    5 to 9, 9 to 13, 13 to 17
                )

                for (connection in connections) {
                    val start = landmarks[connection.first]
                    val end = landmarks[connection.second]
                    val snx = if (isFrontCamera) 1f - start.x() else start.x()
                    val enx = if (isFrontCamera) 1f - end.x() else end.x()
                    val (sx, sy) = normalizedToView(snx, start.y(), vw, vh, imageWidth, imageHeight)
                    val (ex, ey) = normalizedToView(enx, end.y(), vw, vh, imageWidth, imageHeight)
                    canvas.drawLine(sx, sy, ex, ey, linePaint)
                }
            }
        }
    }
}