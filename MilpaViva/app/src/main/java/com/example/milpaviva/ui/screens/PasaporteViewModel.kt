package com.example.milpaviva.ui.screens

import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.milpaviva.data.media.CollageVisita
import com.example.milpaviva.data.media.GaleriaDispositivo
import com.example.milpaviva.data.model.Feria
import com.example.milpaviva.data.model.Simbolo
import com.example.milpaviva.data.model.Visita
import com.example.milpaviva.data.model.feriaDe
import com.example.milpaviva.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// Un pueblo originario dentro de la app: nombre, tipo de ruta, descripción, insignia, si ya fue visitado, color del pin, símbolos y feria.
data class Pueblo(
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    val insignia: String,
    val visitado: Boolean,
    val pin: Color,
    val simbolos: List<Simbolo>,
    val feria: Feria? = null
)

// Lógica del pasaporte (guarda y lee las visitas y fotos en el teléfono). Se comparte entre pantallas para que todas vean los mismos datos. Las fotos se guardan en la carpeta evidencias/pueblo/visita.
class PasaporteViewModel(private val app: Application) : AndroidViewModel(app) {

    // Carpeta donde se guardan todas las visitas.
    private val raiz = File(app.filesDir, "evidencias")

    // Los 12 pueblos originarios con sus datos fijos; "visitado" se actualiza según las fotos.
    var pueblos by mutableStateOf(
        listOf(
            Pueblo("Villa Milpa Alta", "Ruta Principal", "Corazón administrativo y cultural de la demarcación, famosa por su feria anual del mole.", "Fundador", true, PinVerde,
                listOf(Simbolo.IGLESIA, Simbolo.RESTAURANTE, Simbolo.MUSEO, Simbolo.ARTESANIAS), feriaDe("Villa Milpa Alta")),
            Pueblo("San Pedro Atocpan", "Ruta Gastronómica", "Cuna mundial del mole artesanal, rodeado de tradiciones culinarias y sierras.", "Maestro del Mole", false, PinMorado,
                listOf(Simbolo.IGLESIA, Simbolo.RESTAURANTE, Simbolo.ARTESANIAS), feriaDe("San Pedro Atocpan")),
            Pueblo("San Pablo Oztotepec", "Ruta Histórica", "Sede de la firma del Plan de Ayala por Emiliano Zapata, con miradores impresionantes.", "Zapatista", false, PinVerde,
                listOf(Simbolo.IGLESIA, Simbolo.MUSEO, Simbolo.MIRADOR), feriaDe("San Pablo Oztotepec")),
            Pueblo("San Jerónimo Miacatlán", "Ruta Cultural", "Tierra de floricultura y templos coloniales con profunda conexión comunitaria.", "Floricultor", false, PinRojo,
                listOf(Simbolo.IGLESIA, Simbolo.MIRADOR)),
            Pueblo("Santa Ana Tlacotenco", "Ruta Náhuatl", "Bastión vivo de la lengua náhuatl y de la preservación de leyendas milenarias.", "Guardian Náhuatl", false, PinMorado,
                listOf(Simbolo.IGLESIA, Simbolo.NAHUATL, Simbolo.SENDERISMO), feriaDe("Santa Ana Tlacotenco")),
            Pueblo("San Lorenzo Tlacoyucan", "Ruta del Pulque", "Pulque, magueyales y miradores.", "Tlachiquero", false, PinNaranja,
                listOf(Simbolo.IGLESIA, Simbolo.RESTAURANTE, Simbolo.MIRADOR), feriaDe("San Lorenzo Tlacoyucan")),
            Pueblo("San Antonio Tecómitl", "Ruta Cultural", "Pueblo originario con feria tradicional entre marzo y abril.", "Tecomiteño", false, PinNaranja,
                listOf(Simbolo.IGLESIA, Simbolo.RESTAURANTE, Simbolo.HOSPEDAJE), feriaDe("San Antonio Tecómitl")),
            Pueblo("San Salvador Cuauhtenco", "Ruta del Bosque", "Pueblo de bosque y tradición, con feria en diciembre.", "Guardabosques", false, PinRojo,
                listOf(Simbolo.IGLESIA, Simbolo.CAMPISMO, Simbolo.SENDERISMO), feriaDe("San Salvador Cuauhtenco")),
            Pueblo("San Bartolomé Xicomulco", "Ruta Boscosa", "Espacios boscosos y áreas recreativas.", "Caminante", false, PinMagenta,
                listOf(Simbolo.IGLESIA, Simbolo.AREA_RECREATIVA, Simbolo.CAMPISMO)),
            Pueblo("San Juan Tepenahuac", "Ruta Cultural", "Pueblo originario al pie de la sierra.", "Tepenahuense", false, PinAzul,
                listOf(Simbolo.IGLESIA, Simbolo.SENDERISMO)),
            Pueblo("San Agustín Ohtenco", "Ruta Cultural", "Pueblo originario con tradición artesanal.", "Artesano", false, PinMagenta,
                listOf(Simbolo.IGLESIA, Simbolo.ARTESANIAS)),
            Pueblo("San Francisco Tecoxpa", "Ruta Cultural", "Pueblo originario con espacios para campismo.", "Campista", false, PinVerde,
                listOf(Simbolo.IGLESIA, Simbolo.CAMPISMO))
        )
    )
        private set

    // Visitas por pueblo leídas del disco, y fotos agrupadas por pueblo.
    var visitas by mutableStateOf<Map<String, List<Visita>>>(emptyMap())
        private set

    val fotosPorPueblo: Map<String, List<File>>
        get() = visitas.mapValues { (_, lista) -> lista.flatMap { it.fotos } }.filterValues { it.isNotEmpty() }

    // Estados que la interfaz observa: mensaje para mostrar, sello nuevo ganado, collage listo y si se está generando.
    var mensaje by mutableStateOf<String?>(null)
        private set
    var selloNuevo by mutableStateOf<String?>(null)
        private set
    var collageListo by mutableStateOf<Visita?>(null)
        private set
    var generandoCollage by mutableStateOf(false)
        private set

    // Al crearse, lee del disco las visitas ya guardadas.
    init { cargarDeDisco() }

    // Carpeta de un pueblo (su nombre convertido en texto seguro).
    private fun carpetaDe(nombrePueblo: String) =
        File(raiz, nombrePueblo.lowercase().replace(Regex("[^a-z0-9]+"), "_"))

    // Recorre las carpetas: arma cada visita con sus fotos y su collage (si existe) y borra las carpetas vacías.
    private fun cargarDeDisco() {
        val cargadas = mutableMapOf<String, List<Visita>>()
        pueblos.forEach { p ->
            val carpetasVisita = carpetaDe(p.nombre).listFiles { f -> f.isDirectory }?.sortedBy { it.name }.orEmpty()
            val lista = carpetasVisita.mapNotNull { dir ->
                val fotos = dir.listFiles { f -> f.isFile && f.extension == "jpg" && f.name != NOMBRE_COLLAGE && f.length() > 0 }
                    ?.sortedBy { it.name }.orEmpty()
                val collage = File(dir, NOMBRE_COLLAGE).takeIf { it.exists() && it.length() > 0 }
                if (fotos.isEmpty()) { dir.deleteRecursively(); null }
                else Visita(p.nombre, dir.name, dir, fotos, collage)
            }
            if (lista.isNotEmpty()) cargadas[p.nombre] = lista
        }
        visitas = cargadas
        refrescarVisitados()
    }

    // Marca como visitado todo pueblo que tenga al menos una foto.
    private fun refrescarVisitados() {
        pueblos = pueblos.map { it.copy(visitado = visitas[it.nombre].orEmpty().any { v -> v.fotos.isNotEmpty() }) }
    }

    // Visita en curso de un pueblo (la última que aún no tiene collage).
    fun visitaActiva(nombrePueblo: String): Visita? = visitas[nombrePueblo]?.lastOrNull { !it.terminada }

    // Crea el archivo donde la cámara guardará la próxima foto, dentro de la visita en curso o de una visita nueva.
    fun nuevoArchivoFoto(nombrePueblo: String): File {
        val carpeta = visitaActiva(nombrePueblo)?.carpeta
            ?: File(carpetaDe(nombrePueblo), System.currentTimeMillis().toString()).apply { mkdirs() }
        return File(carpeta, "${System.currentTimeMillis()}.jpg").apply { createNewFile() }
    }

    // Borra una foto cancelada y su carpeta si quedó vacía.
    fun descartarArchivo(archivo: File) {
        archivo.delete()
        archivo.parentFile?.let { if (it.listFiles().isNullOrEmpty()) it.delete() }
    }

    // Agrega una foto tomada a la visita, da el sello si es la primera del pueblo y la copia a la galería del teléfono.
    fun registrarFoto(nombrePueblo: String, archivo: File) {
        val carpeta = archivo.parentFile ?: return
        val eraPrimera = visitas[nombrePueblo].orEmpty().all { it.fotos.isEmpty() }
        val actuales = visitas[nombrePueblo].orEmpty()
        val nuevas = if (actuales.any { it.carpeta == carpeta })
            actuales.map { if (it.carpeta == carpeta) it.copy(fotos = it.fotos + archivo) else it }
        else actuales + Visita(nombrePueblo, carpeta.name, carpeta, listOf(archivo), null)
        visitas = visitas + (nombrePueblo to nuevas)
        refrescarVisitados()
        if (eraPrimera) selloNuevo = nombrePueblo

        viewModelScope.launch {
            val guardada = withContext(Dispatchers.IO) {
                GaleriaDispositivo.guardar(app, archivo, "MilpaViva_${carpeta.parentFile?.name}_${archivo.nameWithoutExtension}.jpg")
            }
            mensaje = if (guardada) "Foto guardada en tu galería" else "Foto guardada en la app"
        }
    }

    // Borra una foto; si era la última de la visita, borra la visita.
    fun eliminarFoto(nombrePueblo: String, archivo: File) {
        archivo.delete()
        val actualizadas = visitas[nombrePueblo].orEmpty().mapNotNull { v ->
            if (archivo !in v.fotos) v
            else {
                val resto = v.fotos - archivo
                if (resto.isEmpty()) { v.carpeta.deleteRecursively(); null } else v.copy(fotos = resto)
            }
        }
        visitas = if (actualizadas.isEmpty()) visitas - nombrePueblo else visitas + (nombrePueblo to actualizadas)
        refrescarVisitados()
    }

    // Genera el collage de la visita en segundo plano, lo guarda en la galería y lo marca como terminada. Si falla, avisa para reintentar.
    fun terminarVisita(nombrePueblo: String, visitante: String) {
        val visita = visitaActiva(nombrePueblo) ?: return
        if (generandoCollage) return
        generandoCollage = true
        viewModelScope.launch {
            val destino = File(visita.carpeta, NOMBRE_COLLAGE)
            val creado = withContext(Dispatchers.IO) { CollageVisita.crear(app, nombrePueblo, visita.fotos, visita.fechaMillis, visitante, destino) }
            if (!creado) {
                destino.delete()
                mensaje = "No pudimos crear el collage. Inténtalo de nuevo."
                generandoCollage = false
                return@launch
            }
            val enGaleria = withContext(Dispatchers.IO) {
                GaleriaDispositivo.guardar(app, destino, "MilpaViva_collage_${visita.carpeta.parentFile?.name}_${visita.id}.jpg")
            }
            val terminada = visita.copy(collage = destino)
            visitas = visitas + (nombrePueblo to visitas[nombrePueblo].orEmpty().map { if (it.id == visita.id) terminada else it })
            collageListo = terminada
            mensaje = if (enGaleria) "Collage guardado en tu galería" else "Collage creado"
            generandoCollage = false
        }
    }

    // Borra una visita completa (fotos y collage) de la app.
    fun eliminarVisita(visita: Visita) {
        visita.carpeta.deleteRecursively()
        val restantes = visitas[visita.pueblo].orEmpty().filter { it.id != visita.id }
        visitas = if (restantes.isEmpty()) visitas - visita.pueblo else visitas + (visita.pueblo to restantes)
        refrescarVisitados()
    }

    // Funciones para abrir y cerrar el collage y para limpiar los mensajes ya mostrados.
    fun verCollage(visita: Visita) { if (visita.terminada) collageListo = visita }
    fun cerrarCollage() { collageListo = null }
    fun consumirMensaje() { mensaje = null }
    fun consumirSello() { selloNuevo = null }

    // Nombre del archivo del collage.
    private companion object { const val NOMBRE_COLLAGE = "collage.jpg" }
}

// Obtiene la actividad a partir de un contexto (para compartir el ViewModel entre pantallas).
fun Context.getActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.getActivity()
    else -> null
}
