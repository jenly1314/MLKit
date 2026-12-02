/*
 * Copyright (C) Jenly, MLKit Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.king.mlkit.vision.app.face

import android.graphics.PointF
import android.graphics.RectF
import androidx.camera.core.CameraSelector
import com.google.mlkit.vision.facemesh.FaceMesh
import com.king.camera.scan.AnalyzeResult
import com.king.camera.scan.CameraScan
import com.king.mlkit.vision.app.R
import com.king.mlkit.vision.app.camera.applyGlobalCameraConfig
import com.king.mlkit.vision.facemesh.FaceMeshCameraScanActivity

/**
 * 人脸网格检测示例
 *
 * @author <a href="mailto:jenly1314@gmail.com">Jenly</a>
 * <p>
 * <a href="https://github.com/jenly1314">Follow me</a>
 */
open class FaceMeshDetectionActivity : FaceMeshCameraScanActivity() {

    private lateinit var faceOverlay: FaceOverlayView

    override fun getLayoutId(): Int = R.layout.face_scan_activity

    override fun initUI() {
        faceOverlay = findViewById(R.id.faceOverlay)
        super.initUI()
    }

    override fun initCameraScan(cameraScan: CameraScan<List<FaceMesh>>) {
        super.initCameraScan(cameraScan)
        // 实时渲染需要持续分析图像
        cameraScan.setAutoStopAnalyze(false)
        cameraScan.applyGlobalCameraConfig(this, previewView)
    }

    override fun onScanResultCallback(result: AnalyzeResult<List<FaceMesh>>) {
        faceOverlay.isMirrored =
            cameraScan.camera?.cameraInfo?.lensFacing == CameraSelector.LENS_FACING_FRONT
        val rects = ArrayList<RectF>(result.result.size)
        val points = ArrayList<PointF>()
        for (faceMesh in result.result) {
            rects.add(RectF(faceMesh.boundingBox))
            for (point in faceMesh.allPoints) {
                points.add(PointF(point.position.x, point.position.y))
            }
        }
        faceOverlay.setFrame(
            FaceOverlayView.OverlayFrame(
                result.imageWidth,
                result.imageHeight,
                rects,
                points
            )
        )
    }

    override fun onScanResultFailure() {
        // 未检测到人脸时清空上一帧的绘制
        faceOverlay.clear()
    }
}