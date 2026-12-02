package com.king.mlkit.vision.app.face

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

/**
 * 人脸检测 / 人脸网格检测的实时叠加层。
 *
 * 坐标使用分析图像（已按 rotationDegrees 旋转）的像素坐标，
 * 绘制时按 PreviewView 默认的 FILL_CENTER 方式映射到 View 坐标。
 */
class FaceOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class OverlayFrame(
        val imageWidth: Int,
        val imageHeight: Int,
        val rects: List<RectF>,
        val points: List<PointF>
    )

    private val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.RED
        style = Paint.Style.STROKE
        strokeWidth = resources.displayMetrics.density * 2f
    }

    private val pointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GREEN
        style = Paint.Style.FILL
    }

    private val pointRadius = resources.displayMetrics.density * 2f

    private var overlayFrame: OverlayFrame? = null

    /**
     * 前置摄像头预览默认会水平镜像，而 ImageAnalysis 不会，
     * 这种情况下需要将叠加层坐标也做水平翻转。
     */
    var isMirrored: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                postInvalidateOnAnimation()
            }
        }

    fun setFrame(frame: OverlayFrame) {
        overlayFrame = frame
        postInvalidateOnAnimation()
    }

    fun clear() {
        if (overlayFrame != null) {
            overlayFrame = null
            postInvalidateOnAnimation()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val frame = overlayFrame ?: return
        if (frame.imageWidth <= 0 || frame.imageHeight <= 0 || width == 0 || height == 0) {
            return
        }

        // PreviewView 默认 FILL_CENTER：等比放大铺满，超出部分居中裁剪
        val scale = max(
            width.toFloat() / frame.imageWidth,
            height.toFloat() / frame.imageHeight
        )
        val offsetX = (width - frame.imageWidth * scale) / 2f
        val offsetY = (height - frame.imageHeight * scale) / 2f

        for (rect in frame.rects) {
            val left = rect.left * scale + offsetX
            val right = rect.right * scale + offsetX
            val top = rect.top * scale + offsetY
            val bottom = rect.bottom * scale + offsetY
            if (isMirrored) {
                canvas.drawRect(width - right, top, width - left, bottom, boxPaint)
            } else {
                canvas.drawRect(left, top, right, bottom, boxPaint)
            }
        }

        for (point in frame.points) {
            val x = point.x * scale + offsetX
            val y = point.y * scale + offsetY
            canvas.drawCircle(if (isMirrored) width - x else x, y, pointRadius, pointPaint)
        }
    }
}