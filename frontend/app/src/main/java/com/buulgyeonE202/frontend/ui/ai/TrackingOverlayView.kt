package com.buulgyeonE202.frontend.ui.ai

import com.buulgyeonE202.frontend.data.manager.HumanTrackingManager
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.util.Log

/**
 * 휴먼 트래킹 시각화 오버레이
 * - 눈(파랑), 어깨(녹색), 상체(빨강) 중심점 표시
 * - 1/3, 2/3 가이드라인 표시
 * - 방향 및 속도 텍스트 표시
 */
class TrackingOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val eyePaint = Paint().apply {
        color = Color.BLUE
        style = Paint.Style.FILL
    }

    private val shoulderPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.FILL
    }

    private val torsoPaint = Paint().apply {
        color = Color.RED
        style = Paint.Style.FILL
    }

    private val guidelinePaint = Paint().apply {
        color = Color.LTGRAY
        strokeWidth = 2f
        style = Paint.Style.STROKE
    }

    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 36f
        isAntiAlias = true
        setShadowLayer(3f, 1f, 1f, Color.BLACK)
    }

    private val directionPaint = Paint().apply {
        textSize = 56f
        isAntiAlias = true
        isFakeBoldText = true
        setShadowLayer(4f, 2f, 2f, Color.BLACK)
    }

    private var trackingState: HumanTrackingManager.TrackingState? = null
    private var isFrontCamera: Boolean = true

    fun setResults(state: HumanTrackingManager.TrackingState, isFront: Boolean) {
        trackingState = state
        isFrontCamera = isFront
        invalidate()
    }

    fun clear() {
        trackingState = null
        invalidate()
    }

    private fun normalizedToView(nx: Float, ny: Float, viewW: Int, viewH: Int, imgW: Int, imgH: Int): Pair<Float, Float> {
        if (imgW == 0 || imgH == 0) return Pair(nx * viewW, ny * viewH)

        val imageAspect = imgW.toFloat() / imgH
        val viewAspect = viewW.toFloat() / viewH

        val scaledW: Float
        val scaledH: Float
        if (imageAspect > viewAspect) {
            // 이미지가 더 넓음 → 높이 맞추고 좌우 crop
            scaledH = viewH.toFloat()
            scaledW = viewH * imageAspect
        } else {
            // 이미지가 더 좁음 → 너비 맞추고 상하 crop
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

        val w = width
        val h = height

        // 가이드라인
        val w1_3 = w / 3f
        val w2_3 = (w * 2) / 3f
        canvas.drawLine(w1_3, 0f, w1_3, h.toFloat(), guidelinePaint)
        canvas.drawLine(w2_3, 0f, w2_3, h.toFloat(), guidelinePaint)

        val state = trackingState ?: return
        val imgW = state.imageWidth
        val imgH = state.imageHeight

        // 눈 (정규화 좌표 → FILL_CENTER 보정 → View 좌표)
        state.eyePos?.let { (nx, ny) ->
            val mirroredX = if (isFrontCamera) 1f - nx else nx
            val (drawX, drawY) = normalizedToView(mirroredX, ny, w, h, imgW, imgH)
            canvas.drawCircle(drawX, drawY, 16f, eyePaint)
            Log.d("TrackingOverlayView", "eye nx,ny: $nx $ny / draw x, y: $drawX $drawY")
        }

        // 어깨 (정규화 좌표 → FILL_CENTER 보정 → View 좌표)
        state.shoulderPos?.let { (nx, ny) ->
            val mirroredX = if (isFrontCamera) 1f - nx else nx
            val (drawX, drawY) = normalizedToView(mirroredX, ny, w, h, imgW, imgH)
            canvas.drawCircle(drawX, drawY, 16f, shoulderPaint)
            Log.d("TrackingOverlayView", "shoulder nx,ny: $nx $ny / draw x, y: $drawX $drawY")
        }

        // 상체
//        state.torsoPos?.let { (x, y) ->
//            val drawX = if (isFrontCamera) w - x else x
//            canvas.drawCircle(drawX.toFloat(), y.toFloat(), 16f, torsoPaint)
//        }

        // 속도 텍스트 (일단 필요 없어서 주석처리)
//        textPaint.color = Color.BLUE
//        canvas.drawText("E_Vel: ${state.eyeSpeed}", 20f, 50f, textPaint)
//        textPaint.color = Color.GREEN
//        canvas.drawText("S_Vel: ${state.shoulderSpeed}", 20f, 90f, textPaint)
//        textPaint.color = Color.RED
//        canvas.drawText("T_Vel: ${state.torsoSpeed}", 20f, 130f, textPaint)

        // 방향
        directionPaint.color = if (state.direction != "CENTER") Color.RED else Color.GREEN
        val dirText = "DIR: ${state.direction}"
        val textWidth = directionPaint.measureText(dirText)
        canvas.drawText(dirText, (w - textWidth) / 2, 70f, directionPaint) // 원래 위치(여유되면 상대 위치로 바꿀 것)
//        canvas.drawText(dirText, (w - textWidth) / 2, 150f, directionPaint)
    }
}
