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

    // 카메라 이미지 크기 (FILL_CENTER 보정용) — sensorRotation 적용 후, 폰 회전 적용 전
    private var imageWidth: Int = 0
    private var imageHeight: Int = 0

    // 폰 기울기 회전 각도 (0, 90, 180, 270)
    private var phoneRotation: Int = 0
    // 회전 후 제스처 비트맵 크기
    private var rotatedImgW: Int = 0
    private var rotatedImgH: Int = 0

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
    fun setResults(gestureRecognizerResult: GestureRecognizerResult, frontCamera: Boolean = true, imgW: Int = 0, imgH: Int = 0, rotation: Int = 0, rotImgW: Int = 0, rotImgH: Int = 0) {
        results = gestureRecognizerResult
        isFrontCamera = frontCamera
        imageWidth = imgW
        imageHeight = imgH
        phoneRotation = rotation
        rotatedImgW = rotImgW
        rotatedImgH = rotImgH
        postInvalidate()
    }

    /**
     * 회전된 비트맵의 정규화 좌표를 회전 전 좌표로 역변환
     * MediaPipe는 회전된 비트맵에서 인식하므로, 오버레이에 그리려면 역회전 필요
     */
    private fun inverseRotateNormalized(nx: Float, ny: Float, rotation: Int): Pair<Float, Float> {
        // CameraPage에서 postRotate(-Imgrotation) 적용:
        //   Imgrotation=90  → postRotate(-90)=postRotate(270): (ox,oy)->(oy,1-ox)  역: (nx,ny)->(1-ny, nx)
        //   Imgrotation=180 → postRotate(-180): (ox,oy)->(1-ox,1-oy)               역: (nx,ny)->(1-nx, 1-ny)
        //   Imgrotation=270 → postRotate(-270)=postRotate(90): (ox,oy)->(1-oy,ox)   역: (nx,ny)->(ny, 1-nx)
        return when (rotation) {
            90 -> Pair(1f - ny, nx)
            180 -> Pair(1f - nx, 1f - ny)
            270 -> Pair(ny, 1f - nx)
            else -> Pair(nx, ny)
        }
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
                    // 회전된 비트맵 좌표를 원본 좌표계로 역변환
                    val (invX, invY) = inverseRotateNormalized(landmark.x(), landmark.y(), phoneRotation)
                    val nx = if (isFrontCamera) 1f - invX else invX
                    val ny = invY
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
                    val (sInvX, sInvY) = inverseRotateNormalized(start.x(), start.y(), phoneRotation)
                    val (eInvX, eInvY) = inverseRotateNormalized(end.x(), end.y(), phoneRotation)
                    val snx = if (isFrontCamera) 1f - sInvX else sInvX
                    val enx = if (isFrontCamera) 1f - eInvX else eInvX
                    val (sx, sy) = normalizedToView(snx, sInvY, vw, vh, imageWidth, imageHeight)
                    val (ex, ey) = normalizedToView(enx, eInvY, vw, vh, imageWidth, imageHeight)
                    canvas.drawLine(sx, sy, ex, ey, linePaint)
                }
            }
        }
    }
}