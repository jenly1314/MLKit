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
package com.king.mlkit.vision.app.barcode

import android.widget.ImageView
import com.google.mlkit.vision.barcode.common.Barcode
import com.king.app.dialog.AppDialog
import com.king.app.dialog.AppDialogConfig
import com.king.camera.scan.AnalyzeResult
import com.king.camera.scan.CameraScan
import com.king.mlkit.vision.app.R
import com.king.mlkit.vision.app.camera.applyGlobalCameraConfig
import com.king.mlkit.vision.app.ext.drawRect
import com.king.mlkit.vision.barcode.QRCodeCameraScanActivity

/**
 * 扫描多个二维码示例
 *
 * @author <a href="mailto:jenly1314@gmail.com">Jenly</a>
 * <p>
 * <a href="https://github.com/jenly1314">Follow me</a>
 */
class MultipleQRCodeScanningActivity : QRCodeCameraScanActivity() {

    override fun initCameraScan(cameraScan: CameraScan<List<Barcode>>) {
        super.initCameraScan(cameraScan)
        cameraScan.applyGlobalCameraConfig(this, previewView)
        cameraScan.setPlayBeep(true)
            .setVibrate(true)
    }

    override fun getLayoutId(): Int {
        return R.layout.multiple_qrcode_scan_activity
    }

    override fun onScanResultCallback(result: AnalyzeResult<List<Barcode>>) {
        // 停止分析
        cameraScan.setAnalyzeImage(false)

        val buffer = StringBuilder()
        val bitmap = result.getBitmap()?.drawRect { canvas, paint ->
            for ((index, data) in result.result.withIndex()) {
                buffer.append("[$index] ").append(data.displayValue).append("\n")
                data.boundingBox?.let { box ->
                    canvas.drawRect(box, paint)
                }
            }
        }

        val config = AppDialogConfig(this, R.layout.barcode_result_dialog)
        config.setContent(buffer).setOnClickConfirm {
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
