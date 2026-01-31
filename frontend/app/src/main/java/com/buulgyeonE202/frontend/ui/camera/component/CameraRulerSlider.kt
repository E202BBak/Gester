package com.buulgyeonE202.frontend.ui.camera.component

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

@Composable
fun CameraRulerSlider(
    currentZoom: Float,
    minZoom: Float,
    maxZoom: Float,
    onZoomChange: (Float) -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val context = LocalContext.current

    // 🚨 [핵심 수정 1] 최신 줌 값을 항상 바라보는 상태 변수 생성
    // 이게 없으면 포인터 입력(pointerInput) 블록 안에서 옛날 줌 값을 계속 참조하게 됨
    val currentZoomState by rememberUpdatedState(currentZoom)

    val vibrator = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    val pixelsPerUnit = 200f

    var dragStartZoom by remember { mutableFloatStateOf(currentZoom) }
    var totalDragDistance by remember { mutableFloatStateOf(0f) }

    var lastIntZoom by remember { mutableIntStateOf(currentZoom.toInt()) }

    // 스타일
    val majorTickHeight = 16.dp
    val middleTickHeight = 12.dp
    val minorTickHeight = 8.dp
    val majorStrokeWidth = 1.5.dp
    val minorStrokeWidth = 1.dp

    val currentZoomTextStyle = TextStyle(
        color = Color.Yellow,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        shadow = Shadow(color = Color.Black, blurRadius = 2f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(Color.Transparent)
            .pointerInput(Unit) { // Unit 키: 한 번만 생성됨 -> 내부 변수 갱신 안 됨 -> State 사용 필수
                detectHorizontalDragGestures(
                    onDragStart = {
                        onInteraction()
                        // 🚨 [핵심 수정 2] 드래그 시작 시, '가장 최신 줌 값(State)'을 가져옴
                        dragStartZoom = currentZoomState
                        totalDragDistance = 0f
                    },
                    onDragEnd = { onInteraction() },
                    onDragCancel = { onInteraction() }
                ) { change, dragAmount ->
                    change.consume()
                    onInteraction()

                    totalDragDistance += dragAmount
                    val zoomChange = -(totalDragDistance / pixelsPerUnit)

                    val newZoom = (dragStartZoom + zoomChange).coerceIn(minZoom, maxZoom)

                    if (newZoom.toInt() != lastIntZoom) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
                        } else {
                            @Suppress("DEPRECATION")
                            vibrator.vibrate(15)
                        }
                        lastIntZoom = newZoom.toInt()
                    }

                    onZoomChange(newZoom)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(60.dp)) {
            val centerX = size.width / 2

            // 그리기 영역은 리컴포지션이 잘 되므로 currentZoom 그대로 사용해도 됨
            val visibleRange = (size.width / 2) / pixelsPerUnit
            val startVal = (currentZoom - visibleRange - 1).toInt()
            val endVal = (currentZoom + visibleRange + 1).toInt()

            for (i in startVal..endVal) {
                for (j in 0..9) {
                    val tickValue = i + (j * 0.1f)
                    if (tickValue < minZoom || tickValue > maxZoom) continue

                    val offsetX = (tickValue - currentZoom) * pixelsPerUnit
                    val drawX = centerX + offsetX

                    if (drawX < 0 || drawX > size.width) continue

                    val isMajor = (j == 0)
                    val isMiddle = (j == 5)

                    val distanceFromCenter = abs(drawX - centerX)
                    val alpha = (1f - (distanceFromCenter / (size.width / 2))).coerceIn(0f, 1f)

                    if (isMajor) {
                        drawLine(
                            color = Color.White.copy(alpha = alpha),
                            start = Offset(drawX, size.height - majorTickHeight.toPx()),
                            end = Offset(drawX, size.height),
                            strokeWidth = majorStrokeWidth.toPx()
                        )
                    } else if (isMiddle) {
                        drawLine(
                            color = Color.White.copy(alpha = alpha * 0.8f),
                            start = Offset(drawX, size.height - middleTickHeight.toPx()),
                            end = Offset(drawX, size.height),
                            strokeWidth = minorStrokeWidth.toPx()
                        )
                    } else {
                        drawLine(
                            color = Color.Gray.copy(alpha = alpha * 0.6f),
                            start = Offset(drawX, size.height - minorTickHeight.toPx()),
                            end = Offset(drawX, size.height),
                            strokeWidth = minorStrokeWidth.toPx()
                        )
                    }
                }
            }

            drawLine(
                color = Color.Yellow,
                start = Offset(centerX, size.height - 20.dp.toPx()),
                end = Offset(centerX, size.height),
                strokeWidth = 2.dp.toPx()
            )

            val currentZoomText = String.format("%.1fx", currentZoom)
            val currentTextLayout = textMeasurer.measure(
                text = currentZoomText,
                style = currentZoomTextStyle
            )
            drawText(
                currentTextLayout,
                topLeft = Offset(
                    centerX - (currentTextLayout.size.width / 2),
                    size.height - 24.dp.toPx() - currentTextLayout.size.height
                )
            )
        }
    }
}