package com.example.milpaviva.export

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.milpaviva.data.media.Imagenes
import com.example.milpaviva.data.model.feriaDe
import java.io.File

// Una sección del reporte: un pueblo, su tipo, el color de su pin y las fotos tomadas ahí.
data class SeccionReporte(val pueblo: String, val tipo: String, val colorPin: Int, val fotos: List<File>)

// Genera el PDF "Registro de evidencias de campo" con las fotos de los pueblos visitados.
object ReportePdf {
    // Tamaño de página carta (612 x 792) y colores.
    private const val W = 612
    private const val H = 792
    private const val M = 36f
    private const val GUINDA = 0xFF9D2148.toInt()
    private const val ORO = 0xFFBC955C.toInt()
    private const val PERGAMINO = 0xFFF2E8D0.toInt()
    private const val TINTA = 0xFF3B2F25.toInt()

    // Crea el PDF: encabezado en cada página, una franja por pueblo y las fotos en filas de tres. Devuelve el archivo.
    fun generar(ctx: Context, secciones: List<SeccionReporte>, fecha: String, visitante: String = ""): File {
        val doc = PdfDocument()
        val relleno = Paint(Paint.ANTI_ALIAS_FLAG)
        val texto = Paint(Paint.ANTI_ALIAS_FLAG)
        val borde = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f; color = ORO }

        var numPagina = 0
        var pagina: PdfDocument.Page? = null
        lateinit var c: Canvas
        var y = 0f

        // Pone el pie con el número de página y cierra la página actual.
        fun cerrarPagina() {
            pagina?.let {
                texto.apply { color = TINTA; textSize = 9f; typeface = Typeface.DEFAULT; textAlign = Paint.Align.CENTER }
                c.drawText("Milpa Viva · Registro de evidencias de campo · Página $numPagina", W / 2f, H - 18f, texto)
                doc.finishPage(it)
            }
        }

        // Abre una página nueva con la barra guinda de la Alcaldía.
        fun nuevaPagina() {
            cerrarPagina()
            numPagina++
            val p = doc.startPage(PdfDocument.PageInfo.Builder(W, H, numPagina).create())
            pagina = p
            c = p.canvas
            c.drawColor(PERGAMINO)
            relleno.color = GUINDA; c.drawRect(0f, 0f, W.toFloat(), 56f, relleno)
            relleno.color = ORO; c.drawRect(0f, 56f, W.toFloat(), 60f, relleno)
            texto.apply { color = Color.WHITE; textSize = 16f; typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); textAlign = Paint.Align.LEFT }
            c.drawText("ALCALDÍA MILPA ALTA", M, 28f, texto)
            texto.apply { color = 0xFFE6D8B8.toInt(); textSize = 10f; typeface = Typeface.DEFAULT }
            c.drawText("Dirección General de Turismo · Certificación de Ruta Cultural", M, 44f, texto)
            y = 80f
        }

        nuevaPagina()
        // Texto inicial: visitante, fecha y total de evidencias.
        val total = secciones.sumOf { it.fotos.size }
        texto.apply { color = TINTA; textSize = 12f; typeface = Typeface.DEFAULT }
        c.drawText(if (visitante.isNotBlank()) "Visitante: $visitante · Fecha: $fecha" else "Fecha: $fecha", M, y, texto); y += 16f
        c.drawText("$total evidencias fotográficas en ${secciones.size} pueblos originarios.", M, y, texto); y += 26f

        val gap = 10f
        val celda = (W - 2 * M - 2 * gap) / 3f

        // Por cada pueblo: encabezado con su color, número de fotos y feria; si no cabe, salta de página y repite el encabezado con "(cont.)".
        secciones.forEach { s ->
            val feria = feriaDe(s.pueblo)
            fun encabezado(continuacion: Boolean) {
                relleno.color = 0xFFFBF5E6.toInt()
                c.drawRoundRect(RectF(M, y, W - M, y + 30f), 8f, 8f, relleno)
                c.drawRoundRect(RectF(M, y, W - M, y + 30f), 8f, 8f, borde)
                relleno.color = s.colorPin; c.drawCircle(M + 16f, y + 15f, 7f, relleno)
                texto.apply { color = GUINDA; textSize = 13f; typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); textAlign = Paint.Align.LEFT }
                c.drawText(s.pueblo + if (continuacion) " (cont.)" else "", M + 32f, y + 20f, texto)
                texto.apply { color = TINTA; textSize = 10f; typeface = Typeface.DEFAULT; textAlign = Paint.Align.RIGHT }
                val der = buildString { append("${s.fotos.size} fotos"); if (feria != null) append(" · Feria: ${feria.mes}") }
                c.drawText(der, W - M - 10f, y + 19f, texto)
                y += 40f
            }
            if (y + 40f + celda > H - 40f) nuevaPagina()
            encabezado(false)
            s.fotos.chunked(3).forEach { fila ->
                if (y + celda > H - 40f) { nuevaPagina(); encabezado(true) }
                fila.forEachIndexed { i, archivo ->
                    val bmp = Imagenes.cargar(archivo, 1200) ?: return@forEachIndexed
                    val x = M + i * (celda + gap)
                    val dst = RectF(x, y, x + celda, y + celda)
                    val lado = minOf(bmp.width, bmp.height)
                    val src = Rect((bmp.width - lado) / 2, (bmp.height - lado) / 2, (bmp.width + lado) / 2, (bmp.height + lado) / 2)
                    c.drawBitmap(bmp, src, dst, null)
                    c.drawRect(dst, borde)
                    bmp.recycle()
                }
                y += celda + gap
            }
            y += 8f
        }
        cerrarPagina()

        // El PDF se guarda en la carpeta temporal de la app.
        val carpeta = File(ctx.cacheDir, "reportes").apply { mkdirs() }
        val archivo = File(carpeta, "reporte_milpa_viva.pdf")
        archivo.outputStream().use { doc.writeTo(it) }
        doc.close()
        return archivo
    }

    // Abre el menú de compartir de Android para enviar el PDF.
    fun compartir(ctx: Context, archivo: File) {
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", archivo)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ctx.startActivity(Intent.createChooser(intent, "Exportar reporte").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
