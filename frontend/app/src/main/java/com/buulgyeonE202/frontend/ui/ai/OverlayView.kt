package com.buulgyeonE202.frontend.ui.ai

import android.content.Context
import android.graphics.* // Canvas, Color, Paint 통합
import android.util.AttributeSet
import android.view.View
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult
import android.util.Log
class OverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private var results: GestureRecognizerResult? = null
    private var linePaint = Paint()
    private var pointPaint = Paint()

    // 전면 카메라 여부 (좌표 변환용)
    private var isFrontCamera: Boolean = true

    // 카메라 이미지 크기 (FILL_CENTER 보정용) — sensorRotation 적용 후, 폰 회전 적용 전
    private var imageWidth: Int = 0
    private var imageHeight: Int = 0

    // 폰 기울기 회전 각도 (0, 90, 180, 270)
    private var phoneRotation: Int = 0

    init {
        initPaints()
    }

    // 260201 [백수연] 보기 깔끔하게 정리
    private fun initPaints() {
        // 선 설정 (손가락 마디 연결)
        linePaint.apply{
            color = Color.GREEN
            strokeWidth = 8f // 굵기
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND // 선 관절 마감
        }

        // 점 설정 (손가락 관절)
        pointPaint.apply {
            color = Color.YELLOW
//            strokeWidth = 15f
            style = Paint.Style.FILL
        }
    }

    /**
     * 분석 결과와 카메라 방향을 받아 화면을 다시 그립니다.
     */
    fun setResults(
        gestureRecognizerResult: GestureRecognizerResult,
        frontCamera: Boolean = true,
        imgW: Int = 0,
        imgH: Int = 0,
        rotation: Int = 0,
    ) {
        results = gestureRecognizerResult
        isFrontCamera = frontCamera
        imageWidth = imgW
        imageHeight = imgH
        phoneRotation = rotation
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val result = results ?: return // 분석 결과 없으면 안그림

        // 화면 비율 계산 (손 크기 비율 왜곡을 잡기 위해)
        val viewW = width.toFloat()
        val viewH = height.toFloat()

//        val isRotated = phoneRotation == 90 || phoneRotation == 270 || phoneRotation == 0 // 환경에 따라 확인 필요

        // 모델이 90도/270도 회전 처리를 했다면 실제 분석된 결과의 가로세로는 원본과 반대입니다.
//        val actualImgW = if (phoneRotation == 0 || phoneRotation == 180) imageHeight else imageWidth
//        val actualImgH = if (phoneRotation == 0 || phoneRotation == 180) imageWidth else imageHeight
        val actualImgW = imageHeight.toFloat()
        val actualImgH = imageWidth.toFloat()

        val scale: Float
        val offsetX: Float
        val offsetY: Float

        // 이미지가 화면보다 너비가 넓을 때
        if (actualImgW / actualImgH > viewW / viewH) {
            scale = viewH / actualImgH
            offsetX = (viewW - actualImgW * scale) / 2f
            offsetY = 0f
        }
        // 이미지가 화면보다 높이가 높을 때
        else {
            scale = viewW / actualImgW
            offsetX = 0f
            offsetY = (viewH - actualImgH * scale) / 2f
        }

        for (landmarks in result.landmarks()) {
            // 연결선 그리기
            drawHandConnections(canvas, landmarks, scale, offsetX, offsetY, actualImgW, actualImgH)

            // 점 그리기
            for (landmark in landmarks) {
                val (vx, vy) = getSimpleTransformedPoint(
                    landmark.x(),
                    landmark.y(),
                    scale,
                    offsetX,
                    offsetY,
                    actualImgW,
                    actualImgH
                )
                canvas.drawCircle(vx, vy, 10f, pointPaint)
            }
        }
    }

    private fun getSimpleTransformedPoint(
        nx: Float, ny: Float,
        scale: Float, oX: Float, oY: Float,
        aW: Float, aH: Float // 타입을 Float으로 통일하여 정밀도 유지
    ): Pair<Float, Float> {
        // 모델이 이미 회전시켰으므로 여기서는 전면 카메라 반전만 처리합니다.
        var tx = 1f - ny
        var ty = nx

        // 전면 카메라 좌우 반전 (현재 구현 X)

        val x = tx * aW * scale + oX
        val y = ty * aH * scale + oY
        return Pair(x, y)
    }

//    // 좌표 역회전 및 뷰 스케일 변환 통합 함수
//    private fun getTransformedPoint(nx: Float, ny: Float, scale: Float, oX: Float, oY: Float, aW: Int, aH: Int): Pair<Float, Float> {
//        var finalX = nx
//        var finalY = ny
//        Log.d("OverlayView", "before rotate: $finalX $finalY")
//        // AI가 본 가로 이미지를 다시 사용자가 보는 각도로 역회전
//        when (phoneRotation) {
//            0 -> {}
//            90 -> { finalX = 1f - ny; finalY = nx }
//            180 -> { finalX = 1f - nx; finalY = 1f - ny }
//            270 -> { finalX = ny; finalY = 1f - nx }
//        }
//
//        // 전면 카메라 좌우 반전
//        if (isFrontCamera) finalX = 1f - finalX
//
//        // 정규화 좌표(0~1)를 실제 뷰 좌표로 변환
//        val x = finalX * aW * scale + oX
//        val y = finalY * aH * scale + oY
//        return Pair(x, y)
//    }

    private fun drawHandConnections(canvas: Canvas, landmarks: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>, scale: Float, oX: Float, oY: Float, aW: Float, aH: Float) {
        val connections = listOf(
            0 to 1, 1 to 2, 2 to 3, 3 to 4, 0 to 5, 5 to 6, 6 to 7, 7 to 8,
            0 to 9, 9 to 10, 10 to 11, 11 to 12, 0 to 13, 13 to 14, 14 to 15, 15 to 16,
            0 to 17, 17 to 18, 18 to 19, 19 to 20, 5 to 9, 9 to 13, 13 to 17
        )
        for (conn in connections) {
            val s = landmarks[conn.first]
            val e = landmarks[conn.second]
            val (sx, sy) = getSimpleTransformedPoint(s.x(), s.y(), scale, oX, oY, aW, aH)
            val (ex, ey) = getSimpleTransformedPoint(e.x(), e.y(), scale, oX, oY, aW, aH)
            canvas.drawLine(sx, sy, ex, ey, linePaint)
        }
    }
}
