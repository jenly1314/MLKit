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

import android.widget.ImageView
import com.google.mlkit.vision.face.Face
import com.king.app.dialog.AppDialog
import com.king.app.dialog.AppDialogConfig
import com.king.camera.scan.AnalyzeResult
import com.king.camera.scan.CameraScan
import com.king.mlkit.vision.app.R
import com.king.mlkit.vision.app.camera.applyGlobalCameraConfig
import com.king.mlkit.vision.app.ext.drawRect
import com.king.mlkit.vision.face.FaceCameraScanActivity

/**
 * 人脸检测示例
 *
 * @author <a href="mailto:jenly1314@gmail.com">Jenly</a>
 * <p>
 * <a href="https://github.com/jenly1314">Follow me</a>
 */
open class FaceDetectionActivity : FaceCameraScanActivity() {

    override fun initCameraScan(cameraScan: CameraScan<List<Face>>) {
        super.initCameraScan(cameraScan)
        cameraScan.applyGlobalCameraConfig(this, previewView)
    }

    override fun onScanResultCallback(result: AnalyzeResult<List<Face>>) {
        cameraScan.setAnalyzeImage(false)
        val bitmap = result.getBitmap()?.drawRect { canvas, paint ->
            for (data in result.result) {
                canvas.drawRect(data.boundingBox, paint)
                for (contour in data.allContours) {
                    for (point in contour.points) {
                        canvas.drawCircle(point.x, point.y, 2f, paint)
                    }
                }
            }
        }

        val config = AppDialogConfig(this, R.layout.result_dialog)
        config.setOnClickConfirm {
            AppDialog.dismissDialog()
            cameraScan.setAnalyzeImage(true)
        }.setOnClickCancel {
            AppDialog.dismissDialog()
            finish()
        }
        val imageView = config.viewHolder.getView<ImageView>(R.id.ivDialogContent)
        imageView.setImageBitmap(bitmap)
        AppDialog.showDialog(config, false)
    }
}
