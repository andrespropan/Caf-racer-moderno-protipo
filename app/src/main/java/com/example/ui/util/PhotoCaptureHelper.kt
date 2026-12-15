package com.example.ui.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.opengl.GLSurfaceView
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.PixelCopy
import java.io.File
import java.io.FileOutputStream

object PhotoCaptureHelper {

    fun captureAndSave(
        context: Context,
        glSurfaceView: GLSurfaceView,
        bikeId: String,
        onResult: (Result<String>) -> Unit
    ) {
        val w = glSurfaceView.width
        val h = glSurfaceView.height
        if (w <= 0 || h <= 0) {
            onResult(Result.failure(IllegalStateException("Vista 3D aún no inicializada")))
            return
        }

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val mainHandler = Handler(Looper.getMainLooper())
        try {
            PixelCopy.request(
                glSurfaceView,
                bitmap,
                { copyResult ->
                    if (copyResult == PixelCopy.SUCCESS) {
                        saveBitmapZeroPermission(context, bitmap, bikeId, onResult)
                    } else {
                        bitmap.recycle()
                        onResult(Result.failure(IllegalStateException("No se pudo capturar el cuadro 3D ($copyResult)")))
                    }
                },
                mainHandler
            )
        } catch (t: Throwable) {
            bitmap.recycle()
            onResult(Result.failure(t))
        }
    }

    private fun saveBitmapZeroPermission(
        context: Context,
        bitmap: Bitmap,
        bikeId: String,
        onResult: (Result<String>) -> Unit
    ) {
        val fileName = "GrauPro_${bikeId}_${System.currentTimeMillis()}.png"
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/GrauPro")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("No se pudo crear entrada en galería")
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                bitmap.recycle()
                onResult(Result.success("Foto guardada en Pictures/GrauPro/$fileName"))
            } else {
                val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                bitmap.recycle()
                onResult(Result.success("Foto guardada en ${file.name}"))
            }
        } catch (t: Throwable) {
            bitmap.recycle()
            onResult(Result.failure(t))
        }
    }
}
