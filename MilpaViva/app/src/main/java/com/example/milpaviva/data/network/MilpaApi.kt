package com.example.milpaviva.data.network

import com.example.milpaviva.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

// Conexión con el sitio web (carpeta api/): publicaciones de la Comunidad, contenido actualizado y el asistente Lucho. Todas las llamadas usan POST con la clave de la app.
object MilpaApi {

    // Error con mensaje listo para mostrar al usuario.
    class ApiException(mensaje: String) : Exception(mensaje)

    // Una publicación de la Comunidad (usuario, texto, foto y fecha).
    data class Publicacion(val id: Int, val usuario: String, val descripcion: String, val imagenUrl: String, val creado: String)

    // Una página de publicaciones con el total de páginas.
    data class PaginaPublicaciones(val pagina: Int, val paginas: Int, val publicaciones: List<Publicacion>)

    // Dirección del sitio y clave de la API, tomadas de BuildConfig (se definen en local.properties). La dirección siempre termina en "/".
    private val baseUrl: String = BuildConfig.MILPA_BASE_URL.trim().let { if (it.isEmpty() || it.endsWith("/")) it else "$it/" }
    private val claveApp: String = BuildConfig.MILPA_API_KEY.trim()
    private val JSON_TIPO = "application/json; charset=utf-8".toMediaType()

    // Indica si la app ya tiene dirección y clave configuradas.
    val configurada: Boolean get() = baseUrl.isNotEmpty() && claveApp.isNotEmpty()

    // Cliente HTTP con tiempos de espera.
    private val cliente: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    // Envía un JSON al sitio con la clave en el encabezado X-API-Key y valida la respuesta; si hay error lanza un ApiException con un mensaje claro.
    private fun postJson(ruta: String, cuerpo: JSONObject): JSONObject {
        if (!configurada) throw ApiException("La app aún no tiene configurada la conexión con el sitio.")
        val peticion = Request.Builder()
            .url(baseUrl + ruta)
            .header("X-API-Key", claveApp)
            .post(cuerpo.toString().toRequestBody(JSON_TIPO))
            .build()
        val (codigo, texto) = try {
            cliente.newCall(peticion).execute().use { respuesta -> Pair(respuesta.code, respuesta.body?.string().orEmpty()) }
        } catch (e: java.io.IOException) {
            throw ApiException("No hay conexión con el sitio. Revisa tu internet e inténtalo de nuevo.")
        }
        val json = try { JSONObject(texto) } catch (e: Exception) {
            throw ApiException("Respuesta inesperada del sitio ($codigo).")
        }
        if (codigo !in 200..299 || !json.optBoolean("ok", false)) {
            throw ApiException(json.optString("error", "Error del sitio ($codigo)."))
        }
        return json
    }

    // Pide una página de publicaciones de la Comunidad.
    suspend fun listarPublicaciones(pagina: Int): PaginaPublicaciones = withContext(Dispatchers.IO) {
        val json = postJson("api/publicaciones.php", JSONObject().put("pagina", pagina))
        val arreglo = json.getJSONArray("publicaciones")
        val lista = (0 until arreglo.length()).map { i ->
            val p = arreglo.getJSONObject(i)
            Publicacion(p.getInt("id"), p.getString("usuario"), p.getString("descripcion"), p.getString("imagen_url"), p.optString("creado", ""))
        }
        PaginaPublicaciones(json.optInt("pagina", pagina), json.optInt("paginas", 1), lista)
    }

    // Publica una foto: 1) pide una firma al sitio, 2) sube la imagen directamente a Cloudinary con esa firma (la clave secreta nunca está en la app) y 3) registra la publicación en el sitio.
    suspend fun publicar(usuario: String, descripcion: String, foto: ByteArray, tipoMime: String) = withContext(Dispatchers.IO) {
        // Solo se aceptan fotos JPG, PNG o WebP.
        val extension = when (tipoMime) { "image/jpeg" -> "jpg"; "image/png" -> "png"; "image/webp" -> "webp"; else -> null }
            ?: throw ApiException("Elige una foto JPG, PNG o WebP.")

        // Paso 1: firma para subir la foto.
        val firma = postJson("api/firma.php", JSONObject())

        // Paso 2: subida a Cloudinary.
        val formulario = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("api_key", firma.getString("api_key"))
            .addFormDataPart("timestamp", firma.get("timestamp").toString())
            .addFormDataPart("signature", firma.getString("signature"))
            .addFormDataPart("folder", firma.getString("folder"))
            .addFormDataPart("allowed_formats", firma.getString("allowed_formats"))
            .addFormDataPart("file", "foto.$extension", foto.toRequestBody(tipoMime.toMediaType()))
            .build()
        val subida = Request.Builder()
            .url("https://api.cloudinary.com/v1_1/${firma.getString("cloud")}/image/upload")
            .post(formulario)
            .build()
        val resultado: JSONObject = try {
            cliente.newCall(subida).execute().use { r ->
                val json = try { JSONObject(r.body?.string().orEmpty()) } catch (e: Exception) { JSONObject() }
                if (!r.isSuccessful || !json.has("secure_url")) {
                    val detalle = json.optJSONObject("error")?.optString("message").orEmpty()
                    throw ApiException(if (detalle.isNotEmpty()) "No se pudo subir la foto: $detalle" else "No se pudo subir la foto.")
                }
                json
            }
        } catch (e: java.io.IOException) {
            throw ApiException("No se pudo subir la foto. Revisa tu conexión.")
        }

        // Paso 3: el sitio guarda la dirección de la imagen en la base de datos.
        postJson("api/publicar.php", JSONObject()
            .put("usuario", usuario)
            .put("descripcion", descripcion)
            .put("imagen_url", resultado.getString("secure_url"))
            .put("public_id", resultado.getString("public_id")))
        Unit
    }

    // Arma una dirección completa del sitio (por ejemplo, para abrir una página en el navegador).
    fun urlSitio(ruta: String): String? = if (baseUrl.isEmpty()) null else baseUrl + ruta.trimStart('/')

    // Pide al sitio el contenido más reciente (pueblos, rutas, hospedaje) para actualizar los datos locales.
    suspend fun contenido(version: String): JSONObject = withContext(Dispatchers.IO) {
        postJson("api/contenido.php", JSONObject().put("version", version))
    }

    // Envía una pregunta al asistente Lucho (la clave de IA está en el servidor) y devuelve su respuesta.
    suspend fun lucho(mensaje: String): String = withContext(Dispatchers.IO) {
        postJson("api/lucho.php", JSONObject().put("mensaje", mensaje)).getString("respuesta")
    }
}
