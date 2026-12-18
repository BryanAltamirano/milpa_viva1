package com.example.milpaviva.data.media

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File

// Guarda las fotos y collages en la galería del teléfono, dentro del álbum "MilpaViva".
object GaleriaDispositivo {
    private const val ALBUM = "MilpaViva"

    // Solo en Android 9 o menor hace falta pedir permiso de escritura; en versiones nuevas no.
    fun necesitaPermiso(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED

    // Guarda una imagen en la galería según la versión de Android. Devuelve verdadero si se guardó.
    fun guardar(context: Context, origen: File, nombreArchivo: String): Boolean {
        if (!origen.exists() || origen.length() == 0L) return false
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) guardarModerno(context, origen, nombreArchivo)
            else guardarAntiguo(context, origen, nombreArchivo)
        } catch (e: Exception) {
            false
        }
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.Q)
    // Android 10 o mayor: usa MediaStore, marcando el archivo como pendiente mientras se copia. Si falla, borra el registro.
    private fun guardarModerno(context: Context, origen: File, nombre: String): Boolean {
        val resolver = context.contentResolver
        val valores = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, nombre)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/$ALBUM")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val destino: Uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valores) ?: return false
        return try {
            resolver.openOutputStream(destino)?.use { salida -> origen.inputStream().use { it.copyTo(salida) } } ?: return false
            valores.clear()
            valores.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(destino, valores, null, null)
            true
        } catch (e: Exception) {
            resolver.delete(destino, null, null)
            false
        }
    }

    @Suppress("DEPRECATION")
    // Android 9 o menor: copia el archivo a Imágenes/MilpaViva y avisa a la galería para que lo muestre.
    private fun guardarAntiguo(context: Context, origen: File, nombre: String): Boolean {
        if (necesitaPermiso(context)) return false
        val carpeta = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), ALBUM).apply { mkdirs() }
        val destino = File(carpeta, nombre)
        origen.copyTo(destino, overwrite = true)
        MediaScannerConnection.scanFile(context, arrayOf(destino.absolutePath), arrayOf("image/jpeg"), null)
        return true
    }
}

// Abre el menú de compartir de Android para enviar el collage (por WhatsApp, correo, etc.) usando un enlace seguro del FileProvider.
fun compartirImagen(context: Context, archivo: File, mensaje: String = "Mi visita con Milpa Viva") {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
    val intento = Intent(Intent.ACTION_SEND).apply {
        type = "image/jpeg"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, mensaje)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intento, "Compartir collage").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
