package com.example.streamvision.ui.camera

import android.graphics.ImageFormat
import android.graphics.YuvImage
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

@Composable
fun CameraPreviewWithFrames(
    modifier: Modifier = Modifier,
    onFrame: (ByteArray) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current
    val executor = Executors.newSingleThreadExecutor()

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx)

            val providerFuture = ProcessCameraProvider.getInstance(ctx)
            providerFuture.addListener({
                val provider = providerFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build().also { imageAnalysis ->
                        imageAnalysis.setAnalyzer(executor) { imageProxy ->
                            try {
                                val jpeg = imageProxy.toJpeg()
                                if (jpeg != null) onFrame(jpeg)
                            } catch (e: Exception) {
                                Log.e("CameraFrames", "Frame error", e)
                            } finally {
                                imageProxy.close()
                            }
                        }
                    }

                try {
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis
                    )
                } catch (e: Exception) {
                    Log.e("CameraFrames", "Bind failed", e)
                }

            }, ContextCompat.getMainExecutor(ctx))

            previewView
        }
    )
}

// Convert ImageProxy JPEG byte[]
private fun ImageProxy.toJpeg(): ByteArray? {
    val nv21 = yuvToNv21() ?: return null
    val yuvImage = YuvImage(nv21, ImageFormat.NV21, width, height, null)
    val out = ByteArrayOutputStream()
    yuvImage.compressToJpeg(android.graphics.Rect(0, 0, width, height), 80, out)
    return out.toByteArray()
}

// Basic YUV420 → NV21 conversion
private fun ImageProxy.yuvToNv21(): ByteArray? {
    val y = planes[0].buffer
    val u = planes[1].buffer
    val v = planes[2].buffer

    val ySize = y.remaining()
    val uSize = u.remaining()
    val vSize = v.remaining()

    val nv21 = ByteArray(ySize + uSize + vSize)

    y.get(nv21, 0, ySize)
    v.get(nv21, ySize, vSize)
    u.get(nv21, ySize + vSize, uSize)

    return nv21
}
