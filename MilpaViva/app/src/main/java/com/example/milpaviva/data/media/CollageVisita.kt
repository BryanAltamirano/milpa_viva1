package com.example.milpaviva.data.media

import android.content.Context
import android.graphics.*
import com.example.milpaviva.R
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Genera el collage de una visita: una imagen JPG con título del pueblo, fotos tipo polaroid, a Lucho con su globo de texto y un sello "VISITADO".
object CollageVisita {
    // Medidas del collage (en píxeles) y número máximo de fotos.
    private const val ANCHO = 1600
    private const val MARGEN = 56f
    private const val ESPACIO = 40f
    private const val ALTO_ENCABEZADO = 360f
    private const val ALTO_LUCHO = 520f
    private const val MAXIMO_FOTOS = 9

    // Colores institucionales y paleta de confeti.
    private const val GUINDA = 0xFF9D2148.toInt()
    private const val GUINDA_OSCURO = 0xFF5E1230.toInt()
    private const val ORO = 0xFFE9C46A.toInt()
    private const val MARFIL = 0xFFFFFDED.toInt()
    private const val TINTA = 0xFF3B2F25.toInt()
    private val COLORES = intArrayOf(0xFFE00007.toInt(), 0xFF6DBE00.toInt(), 0xFF009ED1.toInt(), 0xFFFD4500.toInt(), 0xFFFC0084.toInt())

    // Reparto de fotos por fila según cuántas son (por ejemplo, 5 fotos = 2 arriba y 3 abajo).
    private fun filasPara(total: Int): List<Int> = when (total) {
        1 -> listOf(1)
        2 -> listOf(2)
        3 -> listOf(1, 2)
        4 -> listOf(2, 2)
        5 -> listOf(2, 3)
        6 -> listOf(3, 3)
        7 -> listOf(3, 4)
        8 -> listOf(4, 4)
        else -> listOf(3, 3, 3)
    }

    // Dibuja el collage completo y lo guarda en "destino". Devuelve falso si no hay fotos o si algo falla.
    fun crear(context: Context, pueblo: String, fotos: List<File>, fechaMillis: Long, visitante: String, destino: File): Boolean {
        if (fotos.isEmpty()) return false
        // Solo se usan las primeras 9 fotos; las demás se resumen como "+N".
        val usadas = fotos.take(MAXIMO_FOTOS)
        val sobrantes = fotos.size - usadas.size
        val filas = filasPara(usadas.size)

        val altoFila = when (filas.size) { 1 -> 1150f; 2 -> 700f; else -> 520f }
        val altoArea = filas.size * altoFila + (filas.size - 1) * ESPACIO
        val altoTotal = ALTO_ENCABEZADO + MARGEN + altoArea + MARGEN + ALTO_LUCHO

        // Se crea el lienzo en blanco y el pincel.
        val imagen = Bitmap.createBitmap(ANCHO, altoTotal.toInt(), Bitmap.Config.ARGB_8888)
        val lienzo = Canvas(imagen)
        val pincel = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        try {
            // Fondo degradado guinda y confeti de colores. El azar parte del nombre del pueblo, así el mismo pueblo siempre da el mismo diseño.
            pincel.shader = LinearGradient(0f, 0f, 0f, altoTotal, GUINDA, GUINDA_OSCURO, Shader.TileMode.CLAMP)
            lienzo.drawRect(0f, 0f, ANCHO.toFloat(), altoTotal, pincel)
            pincel.shader = null
            val azar = java.util.Random(pueblo.hashCode().toLong())
            repeat(70) {
                pincel.color = COLORES[azar.nextInt(COLORES.size)]
                pincel.alpha = 150
                val x = azar.nextFloat() * ANCHO; val y = azar.nextFloat() * altoTotal
                val r = 8f + azar.nextFloat() * 16f
                if (azar.nextBoolean()) lienzo.drawCircle(x, y, r, pincel)
                else { lienzo.save(); lienzo.rotate(azar.nextFloat() * 90f, x, y); lienzo.drawRect(x - r, y - r / 2, x + r, y + r / 2, pincel); lienzo.restore() }
            }
            pincel.alpha = 255

            // Encabezado: logo de la alcaldía, "¡MI VISITA A!", nombre del pueblo (se achica si no cabe) y fecha.
            BitmapFactory.decodeResource(context.resources, R.drawable.logo_alcaldia_blanco)?.let { logo ->
                val altoLogo = 90f
                val anchoLogo = logo.width * (altoLogo / logo.height)
                lienzo.drawBitmap(logo, null, RectF(MARGEN, 48f, MARGEN + anchoLogo, 48f + altoLogo), pincel)
                logo.recycle()
            }
            val fecha = SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale("es", "MX")).format(Date(fechaMillis))
            pincel.apply { color = ORO; textSize = 44f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.CENTER }
            lienzo.drawText("¡MI VISITA A!", ANCHO / 2f, 200f, pincel)
            pincel.apply { color = Color.WHITE; textSize = 110f; typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD) }
            while (pincel.measureText(pueblo) > ANCHO - 2 * MARGEN && pincel.textSize > 50f) pincel.textSize -= 4f
            lienzo.drawText(pueblo, ANCHO / 2f, 305f, pincel)
            pincel.apply { color = 0xFFF3E3E8.toInt(); textSize = 36f; typeface = Typeface.DEFAULT }
            lienzo.drawText(fecha, ANCHO / 2f, 352f, pincel)

            // Fotos en filas como polaroids ligeramente giradas; en la última se muestra "+N" si sobraron fotos.
            var indice = 0
            var y = ALTO_ENCABEZADO + MARGEN
            filas.forEach { cantidad ->
                val anchoCelda = (ANCHO - 2 * MARGEN - (cantidad - 1) * ESPACIO) / cantidad
                for (c in 0 until cantidad) {
                    val x = MARGEN + c * (anchoCelda + ESPACIO)
                    val celda = RectF(x, y, x + anchoCelda, y + altoFila)
                    val giro = if ((indice % 2 == 0)) -2.5f - azar.nextFloat() * 1.5f else 2.5f + azar.nextFloat() * 1.5f
                    dibujarPolaroid(lienzo, usadas[indice], celda, giro, pincel, azar.nextInt(COLORES.size))
                    if (indice == usadas.lastIndex && sobrantes > 0) {
                        lienzo.save(); lienzo.rotate(giro, celda.centerX(), celda.centerY())
                        pincel.color = 0xAA000000.toInt(); pincel.style = Paint.Style.FILL
                        lienzo.drawRoundRect(RectF(celda.left + 26f, celda.top + 26f, celda.right - 26f, celda.bottom - 90f), 14f, 14f, pincel)
                        pincel.apply { color = Color.WHITE; textSize = 130f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
                        lienzo.drawText("+$sobrantes", celda.centerX(), celda.centerY() - 20f, pincel)
                        lienzo.restore()
                    }
                    indice++
                }
                y += altoFila + ESPACIO
            }

            // Parte inferior: Lucho, su globo de diálogo con el nombre del visitante y el sello "VISITADO".
            val yLucho = altoTotal - ALTO_LUCHO
            BitmapFactory.decodeResource(context.resources, R.drawable.lucho)?.let { lucho ->
                val alto = 430f
                val ancho = lucho.width * (alto / lucho.height)
                lienzo.drawBitmap(lucho, null, RectF(MARGEN, yLucho + 20f, MARGEN + ancho, yLucho + 20f + alto), pincel)
                lucho.recycle()
            }
            val globo = RectF(560f, yLucho + 40f, ANCHO - MARGEN, yLucho + 250f)
            pincel.apply { color = MARFIL; style = Paint.Style.FILL; setShadowLayer(14f, 0f, 6f, 0x66000000) }
            lienzo.drawRoundRect(globo, 36f, 36f, pincel)
            lienzo.drawPath(Path().apply { moveTo(600f, yLucho + 150f); lineTo(520f, yLucho + 190f); lineTo(610f, yLucho + 210f); close() }, pincel)
            pincel.clearShadowLayer()
            pincel.apply { color = TINTA; textSize = 46f; typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); textAlign = Paint.Align.LEFT }
            // Frase del globo, partida en líneas (máximo 3).
            val frase = if (visitante.isNotBlank()) "¡Qué gran visita, ${primerNombre(visitante)}! Ya conoces ${pueblo}." else "¡Qué gran visita! Ya conoces ${pueblo}."
            var yTexto = globo.top + 78f
            partirTexto(frase, pincel, globo.width() - 70f).take(3).forEach { linea -> lienzo.drawText(linea, globo.left + 35f, yTexto, pincel); yTexto += 58f }

            // Sello circular "VISITADO / MILPA ALTA" inclinado.
            lienzo.save(); lienzo.rotate(-10f, 1230f, yLucho + 380f)
            pincel.apply { color = ORO; style = Paint.Style.STROKE; strokeWidth = 8f; pathEffect = DashPathEffect(floatArrayOf(22f, 12f), 0f) }
            lienzo.drawCircle(1230f, yLucho + 380f, 105f, pincel)
            pincel.apply { pathEffect = null; style = Paint.Style.FILL; textAlign = Paint.Align.CENTER; textSize = 40f; typeface = Typeface.DEFAULT_BOLD; color = ORO }
            lienzo.drawText("VISITADO", 1230f, yLucho + 380f, pincel)
            pincel.textSize = 28f
            lienzo.drawText("MILPA ALTA", 1230f, yLucho + 420f, pincel)
            lienzo.restore()

            // Pie con el nombre del proyecto y franja de colores.
            pincel.apply { color = Color.WHITE; textSize = 34f; typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); textAlign = Paint.Align.RIGHT; style = Paint.Style.FILL }
            lienzo.drawText("Milpa Viva · Alcaldía Milpa Alta", ANCHO - MARGEN, altoTotal - 60f, pincel)

            val anchoColor = ANCHO / COLORES.size.toFloat()
            COLORES.forEachIndexed { i, c -> pincel.color = c; lienzo.drawRect(i * anchoColor, altoTotal - 22f, (i + 1) * anchoColor, altoTotal, pincel) }

            // Se guarda como JPG (calidad 88). Si ocurre un error o falta memoria devuelve falso; al final siempre se libera la imagen.
            destino.outputStream().use { imagen.compress(Bitmap.CompressFormat.JPEG, 88, it) }
            return destino.length() > 0
        } catch (e: Exception) {
            return false
        } catch (e: OutOfMemoryError) {
            return false
        } finally {
            imagen.recycle()
        }
    }

    // Toma solo el primer nombre del visitante.
    private fun primerNombre(nombre: String): String = nombre.trim().substringBefore(' ')

    // Parte un texto en líneas que quepan en el ancho indicado.
    private fun partirTexto(texto: String, pincel: Paint, anchoMax: Float): List<String> {
        val lineas = mutableListOf<String>(); var actual = ""
        texto.split(' ').forEach { palabra ->
            val prueba = if (actual.isEmpty()) palabra else "$actual $palabra"
            if (pincel.measureText(prueba) <= anchoMax) actual = prueba else { if (actual.isNotEmpty()) lineas += actual; actual = palabra }
        }
        if (actual.isNotEmpty()) lineas += actual
        return lineas
    }

    // Dibuja una foto con marco blanco, sombra, giro y una cinta de color arriba.
    private fun dibujarPolaroid(lienzo: Canvas, archivo: File, celda: RectF, giro: Float, pincel: Paint, colorCinta: Int) {
        lienzo.save()
        lienzo.rotate(giro, celda.centerX(), celda.centerY())
        pincel.apply { style = Paint.Style.FILL; color = Color.WHITE; setShadowLayer(18f, 0f, 8f, 0x77000000) }
        lienzo.drawRoundRect(celda, 12f, 12f, pincel)
        pincel.clearShadowLayer()
        val foto = RectF(celda.left + 22f, celda.top + 22f, celda.right - 22f, celda.bottom - 70f)
        dibujarFoto(lienzo, archivo, foto, pincel)
        lienzo.save(); lienzo.rotate(-6f, celda.centerX(), celda.top)
        pincel.color = (COLORES[colorCinta] and 0x00FFFFFF) or 0xBB000000.toInt()
        lienzo.drawRect(celda.centerX() - 90f, celda.top - 22f, celda.centerX() + 90f, celda.top + 24f, pincel)
        lienzo.restore()
        pincel.alpha = 255
        lienzo.restore()
    }

    // Recorta la foto al centro para llenar la celda (sin deformarla). Si no se puede cargar, deja un recuadro color arena.
    private fun dibujarFoto(lienzo: Canvas, archivo: File, celda: RectF, pincel: Paint) {
        val bmp = Imagenes.cargar(archivo, maxOf(celda.width(), celda.height()).toInt())
        lienzo.save()
        val forma = Path().apply { addRoundRect(celda, 6f, 6f, Path.Direction.CW) }
        lienzo.clipPath(forma)
        if (bmp != null) {
            val escala = maxOf(celda.width() / bmp.width, celda.height() / bmp.height)
            val anchoOrigen = celda.width() / escala
            val altoOrigen = celda.height() / escala
            val izq = (bmp.width - anchoOrigen) / 2f
            val arr = (bmp.height - altoOrigen) / 2f
            lienzo.drawBitmap(bmp, Rect(izq.toInt(), arr.toInt(), (izq + anchoOrigen).toInt(), (arr + altoOrigen).toInt()), celda, pincel)
            bmp.recycle()
        } else {
            pincel.color = 0xFFE6D8B8.toInt(); pincel.style = Paint.Style.FILL
            lienzo.drawRect(celda, pincel)
        }
        lienzo.restore()
        pincel.style = Paint.Style.FILL
    }

    // Acorta un texto con "…" si no cabe en el ancho dado.
    private fun recortarTexto(texto: String, pincel: Paint, anchoMax: Float): String {
        if (pincel.measureText(texto) <= anchoMax) return texto
        var t = texto
        while (t.length > 1 && pincel.measureText("$t…") > anchoMax) t = t.dropLast(1)
        return "$t…"
    }
}
