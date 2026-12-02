package com.king.mlkit.vision.app.camera

import android.content.Context
import android.view.Surface
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.view.PreviewView
import com.king.camera.scan.CameraScan
import com.king.camera.scan.config.AdaptiveCameraConfig
import com.king.mlkit.vision.app.BuildConfig

/**
 * 全局相机角度配置。
 *
 * 在 gradle.properties 中修改 cameraRotation：auto / 0 / 90 / 180 / 270
 */
object CameraRotationConfig {

    /**
     * 目标旋转角度；null 表示跟随当前显示方向（CameraX 默认行为）。
     */
    val targetRotation: Int?
        get() = when (BuildConfig.CAMERA_ROTATION) {
            "0" -> Surface.ROTATION_0
            "90" -> Surface.ROTATION_90
            "180" -> Surface.ROTATION_180
            "270" -> Surface.ROTATION_270
            else -> null
        }
}

/**
 * 将全局相机角度应用到相机页。
 */
fun <T> CameraScan<T>.applyGlobalCameraConfig(context: Context, previewView: PreviewView) {
    val rotation = CameraRotationConfig.targetRotation ?: return
    // PreviewView 默认的 SurfaceView 模式会忽略自定义 targetRotation，
    // 固定角度时必须使用 TextureView 模式。
    previewView.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
    setCameraConfig(GlobalCameraConfig(context, rotation))
}

private class GlobalCameraConfig(
    context: Context,
    private val rotation: Int
) : AdaptiveCameraConfig(context) {

    override fun options(builder: Preview.Builder): Preview {
        builder.setTargetRotation(rotation)
        return super.options(builder)
    }

    override fun options(builder: ImageAnalysis.Builder): ImageAnalysis {
        builder.setTargetRotation(rotation)
        return super.options(builder)
    }
}