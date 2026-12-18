package com.example.milpaviva.data.model

import android.content.Context
import org.json.JSONObject


// Modelos del mapa ilustrado: pin (posición y textos), camino (línea de puntos, con flecha opcional) y árbol decorativo.
data class PinIlustrado(
    val clave: String, val x: Float, val y: Float,
    val linea1: String, val linea2: String,
    val ancla: String, val dx: Float, val dy: Float
)

data class CaminoIlustrado(val puntos: List<Pair<Float, Float>>, val flecha: Boolean)

data class ArbolIlustrado(val x: Float, val y: Float, val esPino: Boolean, val escala: Float)

// Mapa ilustrado completo, leído del archivo datos/mapa_ilustrado.json. Las constantes son el origen y el tamaño del dibujo.
data class MapaIlustrado(val pines: List<PinIlustrado>, val caminos: List<CaminoIlustrado>, val arboles: List<ArbolIlustrado>) {
    companion object {
        const val X0 = 500f
        const val Y0 = 100f
        const val ANCHO = 1110f
        const val ALTO = 640f

        // Lee el JSON de assets y construye las listas de pines, caminos y árboles.
        fun cargar(context: Context): MapaIlustrado {
            val texto = context.applicationContext.assets.open("datos/mapa_ilustrado.json").bufferedReader().use { it.readText() }
            val raiz = JSONObject(texto)

            // Pines con su clave, posición, dos líneas de texto y hacia dónde se coloca la etiqueta.
            val pines = raiz.getJSONArray("pines").let { a ->
                (0 until a.length()).map {
                    val p = a.getJSONObject(it)
                    PinIlustrado(
                        p.getString("clave"), p.getDouble("x").toFloat(), p.getDouble("y").toFloat(),
                        p.getString("l1"), p.getString("l2"), p.getString("ancla"),
                        p.getDouble("dx").toFloat(), p.getDouble("dy").toFloat()
                    )
                }
            }
            // Caminos: lista de puntos (x, y) y si terminan en flecha.
            val caminos = raiz.getJSONArray("caminos").let { a ->
                (0 until a.length()).map {
                    val c = a.getJSONObject(it)
                    val pts = c.getJSONArray("puntos")
                    CaminoIlustrado(
                        (0 until pts.length()).map { i -> pts.getJSONArray(i).let { q -> q.getDouble(0).toFloat() to q.getDouble(1).toFloat() } },
                        c.optBoolean("flecha", false)
                    )
                }
            }
            // Árboles: posición, si es pino o no, y escala.
            val arboles = raiz.getJSONArray("arboles").let { a ->
                (0 until a.length()).map {
                    val t = a.getJSONArray(it)
                    ArbolIlustrado(t.getDouble(0).toFloat(), t.getDouble(1).toFloat(), t.getString(2) == "pino", t.getDouble(3).toFloat())
                }
            }
            return MapaIlustrado(pines, caminos, arboles)
        }
    }
}
