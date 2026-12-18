package com.example.milpaviva.data.model

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.milpaviva.data.network.MilpaApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer


// MODELOS DE DATOS: cada clase representa un tipo de información del sitio (pueblo, enlace, destino, ruta, servicio, hospedaje, lugar, aviso, experiencia y próxima salida del Milpabús).
data class PuebloInfo(val id: String, val nombre: String, val imagen: String, val descripcion: String)

data class EnlaceInfo(val tipo: String, val url: String)

data class DestinoInfo(val nombre: String, val lat: Double?, val lng: Double?, val busqueda: String, val pueblo: String = "")

data class RutaInfo(
    val nombre: String, val icono: String, val imagen: String, val descripcion: String,
    val enlaces: List<EnlaceInfo> = emptyList(),
    val destinos: List<DestinoInfo> = emptyList()
)

data class ServicioInfo(val icono: String, val texto: String)

data class HospedajeInfo(
    val nombre: String,
    val imagen: String,
    val descripcion: String,
    val ubicacion: String,
    val horario: String,
    val contacto: String,
    val servicios: List<ServicioInfo>
)

data class LugarInfo(
    val pueblo: String,
    val tipo: String,
    val nombre: String,
    val lat: Double?,
    val lng: Double?,
    val direccion: String,
    val dias: String,
    val horario: String,
    val costos: String,
    val contacto: String,
    val ruta: String,
    val detalle: String
)

data class AvisoInfo(val titulo: String, val etiqueta: String, val texto: String, val enlace: String, val color: String)

data class ExperienciaInfo(
    val nombre: String, val pueblos: List<String>, val ubicacion: String, val dias: String, val horario: String,
    val costo: String, val descripcion: String, val sitios: List<String>,
    val espacio: String = "", val contacto: String = "", val estado: String = "activa", val notas: String = ""
)

data class ProximaSalida(val ruta: String, val fecha: String, val reservaHasta: String, val ocupados: Int, val capacidad: Int, val estado: String)

// Quita acentos y pasa a minúsculas para comparar textos (por ejemplo, para buscar un pueblo por su nombre).
fun sinAcentos(texto: String): String =
    Normalizer.normalize(texto, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").lowercase()

// Todo el contenido de la app junto: pueblos, rutas, hospedajes, lugares, ubicaciones, avisos, próxima salida y experiencias. "deSitio" indica si vino del sitio web (verdadero) o de los archivos incluidos en la app.
class Contenido(
    val pueblos: List<PuebloInfo>,
    val rutas: List<RutaInfo>,
    val hospedajes: List<HospedajeInfo>,
    val lugares: List<LugarInfo>,
    val ubicaciones: Map<String, Pair<Double, Double>> = emptyMap(),
    val avisos: List<AvisoInfo> = emptyList(),
    val proxima: ProximaSalida? = null,
    val version: String = "",
    val deSitio: Boolean = false,
    val experiencias: List<ExperienciaInfo> = emptyList()
) {
    // Copia del contenido con otra próxima salida.
    fun conProxima(nueva: ProximaSalida?) = Contenido(pueblos, rutas, hospedajes, lugares, ubicaciones, avisos, nueva, version, deSitio, experiencias)

    // Busca la información de un pueblo por una parte de su nombre (sin acentos).
    fun infoDe(clave: String): PuebloInfo? = pueblos.firstOrNull { sinAcentos(it.nombre).contains(clave) }

    // Experiencias que incluyen a un pueblo.
    fun experienciasDe(clave: String): List<ExperienciaInfo> = experiencias.filter { clave in it.pueblos }

    // Lugares (iglesias, restaurantes, etc.) de un pueblo.
    fun lugaresDe(clave: String): List<LugarInfo> = lugares.filter { it.pueblo == clave }

    // Rutas que pasan por un pueblo, con los destinos que tienen ahí.
    fun rutasDe(clave: String): List<Pair<RutaInfo, List<DestinoInfo>>> =
        rutas.mapNotNull { r -> r.destinos.filter { it.pueblo == clave }.takeIf { it.isNotEmpty() }?.let { r to it } }

    // Primer párrafo descriptivo del pueblo (mínimo 100 caracteres, sin datos de contacto), recortado a un máximo de caracteres.
    fun resumenDe(clave: String, maximo: Int = 170): String? {
        val texto = infoDe(clave)?.descripcion ?: return null
        val parrafo = texto.split("\n\n").map { it.trim() }
            .firstOrNull { it.length >= 100 && !it.startsWith("Domicilio") && !it.contains("Teléfono") }
            ?: return null
        return if (parrafo.length <= maximo) parrafo else parrafo.take(maximo).trimEnd() + "…"
    }
}

// Dirección de una imagen: si viene incluida en la app se usa la copia local; si no, se toma del sitio web.
fun imagenAsset(nombre: String): String {
    val archivo = nombre.substringAfterLast('/')
    if (ContenidoRepo.tieneImagenLocal(archivo)) return "file:///android_asset/img/$archivo"
    val ruta = if (nombre.contains('/')) nombre else "images/$nombre"
    return MilpaApi.urlSitio(Uri.encode(ruta, "/")) ?: "file:///android_asset/img/$archivo"
}

// Función para las pantallas: entrega el contenido ya cargado (y se actualiza cuando el repositorio cambia).
@Composable
fun rememberContenido(): Contenido {
    val contexto = LocalContext.current
    ContenidoRepo.cargar(contexto)
    return ContenidoRepo.estado ?: ContenidoRepo.cargar(contexto)
}

// Repositorio del contenido. Orden de prioridad: 1) copia guardada del sitio, 2) archivos JSON incluidos en la app. Después se actualiza desde el sitio en segundo plano.
object ContenidoRepo {
    // Archivo donde se guarda la última copia descargada del sitio.
    private const val ARCHIVO_CACHE = "contenido_sitio.json"

    // Contenido actual y aviso de red; al cambiar, la interfaz se redibuja sola.
    var estado: Contenido? by mutableStateOf(null)
        private set
    var avisoRed: String by mutableStateOf("")
        private set

    // Imágenes incluidas dentro de la app (carpeta assets/img).
    @Volatile private var imagenesLocales: Set<String> = emptySet()
    fun tieneImagenLocal(archivo: String) = archivo in imagenesLocales

    // Avisos de ejemplo que se muestran cuando aún no se ha descargado nada del sitio.
    private val AVISOS_RESPALDO = listOf(
        AvisoInfo("4° Peque Parque para la Unión Familiar y Cohesión Comunitaria", "Octubre 2026", "", "https://www.milpa-alta.cdmx.gob.mx/", "azul"),
        AvisoInfo("11ª Jornada de Esterilización Canina y Felina", "Gobierno que Lucha", "", "https://www.milpa-alta.cdmx.gob.mx/", "rojo"),
        AvisoInfo("Firma de Convenio Escuela Campesina y Corenadr", "Feria del Nopal", "", "https://www.milpa-alta.cdmx.gob.mx/", "verde"),
        AvisoInfo("Más de 30 mil árboles sembrados en zonas urbanas y bosques", "Milpa Verde", "", "https://www.milpa-alta.cdmx.gob.mx/", "magenta")
    )

    // Ayudas para leer JSON sin fallar cuando falta un dato o viene vacío.
    private fun JSONObject.texto(clave: String): String = if (isNull(clave)) "" else optString(clave, "")
    private fun JSONObject.numero(clave: String): Double? = if (isNull(clave)) null else optDouble(clave)
    private fun <T> JSONArray.mapa(f: (JSONObject) -> T): List<T> = (0 until length()).map { f(getJSONObject(it)) }

    // Respaldo local de experiencias y destinos de rutas, por si el sitio no los envía.
    private var respaldoExperiencias: JSONArray? = null
    private var respaldoDestinos: Map<String, JSONArray> = emptyMap()

    // Lee del respaldo local las experiencias y los destinos de cada ruta.
    private fun cargarRespaldo(app: Context) {
        if (respaldoExperiencias != null) return
        try {
            respaldoExperiencias = JSONArray(app.assets.open("datos/experiencias.json").bufferedReader().use { it.readText() })
            val rutas = JSONArray(app.assets.open("datos/rutas.json").bufferedReader().use { it.readText() })
            respaldoDestinos = (0 until rutas.length()).map { rutas.getJSONObject(it) }
                .filter { it.optJSONArray("destinos") != null }.associate { it.getString("nombre") to it.getJSONArray("destinos") }
        } catch (e: Exception) { respaldoExperiencias = JSONArray() }
    }

    // Convierte los JSON (del sitio o de los archivos locales) en el objeto Contenido.
    private fun construir(
        pueblos: JSONArray, rutas: JSONArray, hospedajes: JSONArray, lugares: JSONArray, ubicaciones: JSONArray,
        avisos: List<AvisoInfo>, proxima: ProximaSalida?, version: String, deSitio: Boolean, experiencias: JSONArray? = null
    ) = Contenido(
        pueblos = pueblos.mapa { PuebloInfo(it.texto("id"), it.texto("nombre"), it.texto("imagen"), it.texto("descripcion")) },
        rutas = rutas.mapa { r ->
            RutaInfo(
                r.texto("nombre"), r.texto("icono"), r.texto("imagen"), r.texto("descripcion"),
                if (r.has("enlaces")) r.getJSONArray("enlaces").mapa { e -> EnlaceInfo(e.texto("tipo"), e.texto("url")) }.filter { it.url.startsWith("https://") }
                else emptyList(),
                (r.optJSONArray("destinos") ?: respaldoDestinos[r.texto("nombre")])?.mapa { d -> DestinoInfo(d.texto("nombre"), d.numero("lat"), d.numero("lng"), d.texto("busqueda"), d.texto("pueblo")) } ?: emptyList()
            )
        },
        hospedajes = hospedajes.mapa { h ->
            HospedajeInfo(
                h.texto("nombre"), h.texto("imagen"), h.texto("descripcion"), h.texto("ubicacion"), h.texto("horario"), h.texto("contacto"),
                h.getJSONArray("servicios").mapa { s -> ServicioInfo(s.texto("icono"), s.texto("texto")) }
            )
        },
        lugares = lugares.mapa {
            LugarInfo(
                it.texto("pueblo"), it.texto("tipo"), it.texto("nombre"), it.numero("lat"), it.numero("lng"),
                it.texto("direccion"), it.texto("dias"), it.texto("horario"), it.texto("costos"),
                it.texto("contacto"), it.texto("ruta"), it.texto("detalle")
            )
        },
        ubicaciones = ubicaciones.mapa { it.texto("clave") to (it.getDouble("lat") to it.getDouble("lng")) }.toMap(),
        avisos = avisos, proxima = proxima, version = version, deSitio = deSitio,
        experiencias = experiencias?.mapa { e ->
            ExperienciaInfo(
                e.texto("nombre"), e.optJSONArray("pueblos")?.let { a -> (0 until a.length()).map { a.optString(it) } } ?: emptyList(),
                e.texto("ubicacion"), e.texto("dias"), e.texto("horario"), e.texto("costo"), e.texto("descripcion"),
                e.optJSONArray("sitios")?.let { a -> (0 until a.length()).map { a.optString(it) } } ?: emptyList(),
                e.texto("espacio"), e.texto("contacto"), e.texto("estado").ifEmpty { "activa" }, e.texto("notas")
            )
        } ?: emptyList()
    )

    // Lee la próxima salida del Milpabús (fecha, ocupación, cierre de reservaciones).
    private fun leerProxima(o: JSONObject?): ProximaSalida? = o?.let {
        ProximaSalida(it.texto("ruta"), it.texto("fecha"), it.texto("reserva_hasta"), it.optInt("ocupados"), it.optInt("capacidad", 29), it.texto("estado"))
    }

    // Construye el contenido a partir de la respuesta del sitio.
    private fun desdeSitio(j: JSONObject): Contenido = construir(
        j.getJSONArray("pueblos"), j.getJSONArray("rutas"), j.getJSONArray("hospedajes"), j.getJSONArray("lugares"), j.getJSONArray("ubicaciones"),
        (j.optJSONArray("avisos") ?: JSONArray()).mapa { AvisoInfo(it.texto("titulo"), it.texto("etiqueta"), it.texto("texto"), it.texto("enlace"), it.texto("color")) },
        leerProxima(j.optJSONObject("proxima_salida")), j.optString("version", ""), true, j.optJSONArray("experiencias") ?: respaldoExperiencias
    )

    // Construye el contenido a partir de los JSON incluidos en la app (funciona sin internet).
    private fun desdeAssets(app: Context): Contenido {
        fun leer(nombre: String) = JSONArray(app.assets.open("datos/$nombre").bufferedReader().use { it.readText() })
        return construir(leer("pueblos.json"), leer("rutas.json"), leer("hospedaje.json"), leer("lugares.json"), leer("pueblos_ubicacion.json"), AVISOS_RESPALDO, null, "", false, respaldoExperiencias)
    }

    // Carga el contenido una sola vez: usa la copia guardada del sitio si existe; si no, los archivos de la app.
    fun cargar(context: Context): Contenido {
        estado?.let { return it }
        synchronized(this) {
            estado?.let { return it }
            val app = context.applicationContext
            cargarRespaldo(app)
            imagenesLocales = try { app.assets.list("img")?.toSet() ?: emptySet() } catch (e: Exception) { emptySet() }
            val guardado = try {
                val f = File(app.filesDir, ARCHIVO_CACHE)
                if (f.exists()) desdeSitio(JSONObject(f.readText())) else null
            } catch (e: Exception) { null }
            val inicial = guardado ?: desdeAssets(app)
            estado = inicial
            return inicial
        }
    }

    // Consulta al sitio si hay contenido nuevo. Si no hubo cambios solo actualiza la próxima salida; si hay cambios, los guarda para usarlos sin internet. Si falla la red, muestra un aviso y conserva lo último.
    suspend fun actualizar(context: Context) {
        if (!MilpaApi.configurada) return
        val app = context.applicationContext
        val actual = cargar(app)
        try {
            val json = MilpaApi.contenido(actual.version)
            if (json.optBoolean("sin_cambios", false)) {
                val prox = leerProxima(json.optJSONObject("proxima_salida"))
                withContext(Dispatchers.Main) { estado = (estado ?: actual).conProxima(prox); avisoRed = "" }
            } else {
                val nuevo = desdeSitio(json)
                withContext(Dispatchers.IO) { File(app.filesDir, ARCHIVO_CACHE).writeText(json.toString()) }
                withContext(Dispatchers.Main) { estado = nuevo; avisoRed = "" }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            withContext(Dispatchers.Main) { avisoRed = "Sin conexión con el sitio: se muestra la última información guardada." }
        }
    }
}
