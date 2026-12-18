package com.example.milpaviva.data.media

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import java.io.File

// Utilidades para abrir fotos del teléfono sin gastar demasiada memoria.
object Imagenes {

    // Carga una foto reducida (máximo maxLado) y la gira según su orientación EXIF. Si el archivo no existe o falla devuelve nada.
    fun cargar(archivo: File, maxLado: Int): Bitmap? {
        if (!archivo.exists() || archivo.length() == 0L) return null
        return try {
            // Primero se leen solo las medidas de la imagen, sin cargarla.
            val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(archivo.absolutePath, limites)
            if (limites.outWidth <= 0 || limites.outHeight <= 0) return null

            // Se calcula cuánto reducirla (potencias de 2) para que no pese de más.
            var muestra = 1
            while (maxOf(limites.outWidth, limites.outHeight) / muestra > maxLado * 2) muestra *= 2
            val bmp = BitmapFactory.decodeFile(archivo.absolutePath, BitmapFactory.Options().apply { inSampleSize = muestra }) ?: return null

            // Lee la orientación guardada por la cámara para saber cuánto girar la foto.
            val grados = when (ExifInterface(archivo.absolutePath).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (grados == 0f) return bmp
            val girada = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(grados) }, true)
            if (girada !== bmp) bmp.recycle()
            girada
        } catch (e: Exception) {
            null
        // Si falta memoria, no se cierra la app: simplemente no se muestra la foto.
        } catch (e: OutOfMemoryError) {
            null
        }
    }
}
