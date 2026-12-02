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
package com.king.mlkit.vision.app.text

import android.text.method.ScrollingMovementMethod
import android.widget.TextView
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.king.app.dialog.AppDialog
import com.king.app.dialog.AppDialogConfig
import com.king.camera.scan.AnalyzeResult
import com.king.camera.scan.CameraScan
import com.king.camera.scan.analyze.Analyzer
import com.king.mlkit.vision.app.R
import com.king.mlkit.vision.app.camera.applyGlobalCameraConfig
import com.king.mlkit.vision.text.TextCameraScanActivity
import com.king.mlkit.vision.text.analyze.TextRecognitionAnalyzer

/**
 * 文字识别示例
 *
 * @author <a href="mailto:jenly1314@gmail.com">Jenly</a>
 * <p>
 * <a href="https://github.com/jenly1314">Follow me</a>
 */
class TextRecognitionActivity : TextCameraScanActivity() {

    override fun initCameraScan(cameraScan: CameraScan<Text>) {
        super.initCameraScan(cameraScan)
        cameraScan.applyGlobalCameraConfig(this, previewView)
    }

    override fun onScanResultCallback(result: AnalyzeResult<Text>) {
        if (result.result.text.isEmpty()) {
            // 过滤掉空数据
            return
        }

        cameraScan.setAnalyzeImage(false)

        val config = AppDialogConfig(this, R.layout.text_result_dialog)
        config.viewHolder.getView<TextView>(R.id.tvDialogContent).movementMethod =
            ScrollingMovementMethod.getInstance()
        config.setContent(result.result.text)
            .setOnClickConfirm {
                AppDialog.dismissDialog()
                cameraScan.setAnalyzeImage(true)
            }.setOnClickCancel {
                AppDialog.dismissDialog()
                finish()
            }
        AppDialog.showDialog(config, false)
    }

    override fun createAnalyzer(): Analyzer<Text> {
        return TextRecognitionAnalyzer(ChineseTextRecognizerOptions.Builder().build())
    }
}
