package com.example.milpaviva.ui.screens

import android.content.Context
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.MotionEvent
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.milpaviva.data.model.Contenido
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.MapTileProviderBasic
import org.osmdroid.tileprovider.tilesource.ITileSource
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.TilesOverlay
import java.io.File


// Capas de mapa de Esri: imágenes de satélite, calles y etiquetas. Cada una arma la dirección de sus mosaicos (zoom/y/x).
private object EsriSatelite : OnlineTileSourceBase(
    "Esri World Imagery", 0, 19, 256, ".jpg", arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String =
        baseUrl + MapTileIndex.getZoom(pMapTileIndex) + "/" + MapTileIndex.getY(pMapTileIndex) + "/" + MapTileIndex.getX(pMapTileIndex)
}

private object EsriCalles : OnlineTileSourceBase(
    "Esri World Street Map", 0, 19, 256, ".jpg", arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String =
        baseUrl + MapTileIndex.getZoom(pMapTileIndex) + "/" + MapTileIndex.getY(pMapTileIndex) + "/" + MapTileIndex.getX(pMapTileIndex)
}

private object EsriEtiquetas : OnlineTileSourceBase(
    "Esri Etiquetas", 0, 19, 256, ".png", arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String =
        baseUrl + MapTileIndex.getZoom(pMapTileIndex) + "/" + MapTileIndex.getY(pMapTileIndex) + "/" + MapTileIndex.getX(pMapTileIndex)
}

// Configura osmdroid: identificación de la app y carpeta de caché de mosaicos para ver mapas ya visitados sin internet.
private fun configurarOsmdroid(context: Context) {
    val configuracion = Configuration.getInstance()
    configuracion.userAgentValue = "MilpaViva/1.0 (app turistica de la Alcaldia Milpa Alta; milpa-alta@cdmx.gob.mx)"
    val base = File(context.cacheDir, "osmdroid").apply { mkdirs() }
    configuracion.osmdroidBasePath = base
    configuracion.osmdroidTileCache = File(base, "tiles").apply { mkdirs() }
}

// Indica si el teléfono tiene conexión a internet.
fun hayInternet(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val capacidades = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
    return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

// Caché de íconos ya dibujados para no repetirlos.
private val cacheIconos = HashMap<String, BitmapDrawable>()

// Ícono del pueblo (se reutiliza si ya estaba dibujado).
private fun iconoPueblo(context: Context, pueblo: Pueblo, elegido: Boolean): BitmapDrawable =
    cacheIconos.getOrPut(pueblo.clave + elegido) { dibujarIconoPueblo(context, pueblo, elegido) }

// Dibuja el pin del pueblo con su emblema; más grande si está seleccionado.
private fun dibujarIconoPueblo(context: Context, pueblo: Pueblo, elegido: Boolean): BitmapDrawable {
    val d = context.resources.displayMetrics.density
    val ancho = ((if (elegido) 48 else 40) * d).toInt()
    val alto = (ancho * 1.27f).toInt()
    val imagen = Bitmap.createBitmap(ancho, alto, Bitmap.Config.ARGB_8888)
    val lienzo = Canvas(imagen)
    val pincel = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    val r = ancho / 2f

    pincel.color = if (elegido) 0xFF9D2148.toInt() else 0xFFE00007.toInt()
    lienzo.drawPath(Path().apply { moveTo(ancho * .15f, r * 1.5f); lineTo(r, alto.toFloat()); lineTo(ancho * .85f, r * 1.5f); close() }, pincel)
    lienzo.drawCircle(r, r, r, pincel)
    pincel.color = Color.WHITE
    lienzo.drawCircle(r, r, r * .80f, pincel)

    BitmapFactory.decodeResource(context.resources, pueblo.emblema)?.let { emblema ->
        val radio = r * .78f
        val destino = RectF(r - radio, r - radio, r + radio, r + radio)
        lienzo.save()
        lienzo.clipPath(Path().apply { addCircle(r, r, radio, Path.Direction.CW) })
        lienzo.drawBitmap(emblema, null, destino, pincel)
        lienzo.restore()
        emblema.recycle()
    }
    return BitmapDrawable(context.resources, imagen)
}

// Ícono pequeño de un lugar.
private fun iconoLugar(context: Context, color: Int): BitmapDrawable =
    cacheIconos.getOrPut("lugar$color") { dibujarIconoLugar(context, color) }

private fun dibujarIconoLugar(context: Context, color: Int): BitmapDrawable {
    val d = context.resources.displayMetrics.density
    val tam = (22 * d).toInt()
    val imagen = Bitmap.createBitmap(tam, tam, Bitmap.Config.ARGB_8888)
    val lienzo = Canvas(imagen)
    val pincel = Paint(Paint.ANTI_ALIAS_FLAG)
    pincel.color = Color.WHITE; lienzo.drawCircle(tam / 2f, tam / 2f, tam / 2f, pincel)
    pincel.color = color; lienzo.drawCircle(tam / 2f, tam / 2f, tam / 2f - 2.5f * d, pincel)
    return BitmapDrawable(context.resources, imagen)
}

// Color de un lugar según su tipo.
private fun colorTipo(tipo: String): Int = when (tipo) {
    "iglesia" -> 0xFF009ED1.toInt()
    "capilla" -> 0xFF6DBE00.toInt()
    "restaurante" -> 0xFFFD4500.toInt()
    else -> 0xFF9D2148.toInt()
}

// Mapa real con osmdroid: centrado en Milpa Alta, zoom de 10 a 19, límites de desplazamiento y pines de los pueblos y lugares. Alterna calles y satélite.
@Composable
fun MapaRealVista(
    modifier: Modifier,
    pueblos: List<Pueblo>,
    contenido: Contenido,
    seleccionado: Pueblo?,
    satelite: Boolean,
    alTocarPueblo: (Pueblo) -> Unit
) {
    val context = LocalContext.current
    val ciclo = LocalLifecycleOwner.current.lifecycle

    // Se crea el mapa una sola vez: controles táctiles, zoom, centro y encuadre de todos los pueblos.
    val mapa = remember {
        configurarOsmdroid(context)
        MapView(context).apply {
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT)
            minZoomLevel = 10.0
            maxZoomLevel = 19.0
            controller.setZoom(12.0)
            controller.setCenter(GeoPoint(19.197, -99.043))
            addOnFirstLayoutListener { _, _, _, _, _ ->
                val puntos = contenido.ubicaciones.values.map { GeoPoint(it.first, it.second) }
                if (puntos.size >= 2) zoomToBoundingBox(BoundingBox.fromGeoPoints(puntos), false, (56 * context.resources.displayMetrics.density).toInt())
            }
            setScrollableAreaLimitDouble(BoundingBox(19.32, -98.85, 19.03, -99.20))
            // Evita que la lista que lo contiene robe los gestos mientras se mueve el mapa.
            setOnTouchListener { vista, evento ->
                when (evento.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> vista.parent?.requestDisallowInterceptTouchEvent(true)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> vista.parent?.requestDisallowInterceptTouchEvent(false)
                }
                false
            }
        }
    }

    // Capa de nombres de calles que se superpone sobre el satélite.
    val etiquetas = remember {
        TilesOverlay(MapTileProviderBasic(context, EsriEtiquetas), context).apply {
            loadingBackgroundColor = Color.TRANSPARENT
            loadingLineColor = Color.TRANSPARENT
        }
    }

    // Pausa y reanuda el mapa según el ciclo de vida de la pantalla y lo libera al salir.
    DisposableEffect(ciclo, mapa) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> mapa.onResume()
                Lifecycle.Event.ON_PAUSE -> mapa.onPause()
                else -> Unit
            }
        }
        ciclo.addObserver(observador)
        if (ciclo.currentState.isAtLeast(Lifecycle.State.RESUMED)) mapa.onResume()
        onDispose { ciclo.removeObserver(observador); mapa.onPause(); mapa.onDetach() }
    }

    LaunchedEffect(seleccionado?.nombre) {
        val ubicacion = seleccionado?.let { contenido.ubicaciones[it.clave] }
        if (ubicacion != null) mapa.controller.animateTo(GeoPoint(ubicacion.first, ubicacion.second), 15.0, 800L)
    }

    // Integra el mapa (vista clásica de Android) dentro de Compose.
    AndroidView(
        factory = { mapa },
        modifier = modifier,
        update = { vista ->
            // Cambia entre calles y satélite y vuelve a dibujar los pines.
            val deseada: ITileSource = if (satelite) EsriSatelite else EsriCalles
            if (vista.tileProvider.tileSource.name() != deseada.name()) vista.setTileSource(deseada)

            vista.overlays.clear()
            if (satelite) vista.overlays.add(etiquetas)
            pueblos.forEach { pueblo ->
                val ubicacion = contenido.ubicaciones[pueblo.clave] ?: return@forEach
                vista.overlays.add(Marker(vista).apply {
                    position = GeoPoint(ubicacion.first, ubicacion.second)
                    icon = iconoPueblo(context, pueblo, pueblo.nombre == seleccionado?.nombre)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = pueblo.nombre
                    setOnMarkerClickListener { _, _ -> alTocarPueblo(pueblo); true }
                })
            }
            contenido.rutas.forEach { ruta ->
                ruta.destinos.filter { it.lat != null && it.lng != null }
                    .filter { d -> contenido.ubicaciones.values.none { Math.abs(it.first - d.lat!!) < 1e-4 && Math.abs(it.second - d.lng!!) < 1e-4 } }
                    .forEach { d ->
                        vista.overlays.add(Marker(vista).apply {
                            position = GeoPoint(d.lat!!, d.lng!!)
                            icon = iconoLugar(context, 0xFF7B2D8E.toInt())
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            title = d.nombre
                            snippet = ruta.nombre
                        })
                    }
            }
            seleccionado?.let { elegido ->
                contenido.lugaresDe(elegido.clave).filter { it.lat != null && it.lng != null }.forEach { lugar ->
                    vista.overlays.add(Marker(vista).apply {
                        position = GeoPoint(lugar.lat!!, lugar.lng!!)
                        icon = iconoLugar(context, colorTipo(lugar.tipo))
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        title = lugar.nombre
                        snippet = when (lugar.tipo) { "iglesia" -> "Iglesia"; "capilla" -> "Capilla"; "restaurante" -> "Restaurante"; else -> lugar.tipo }
                    })
                }
            }
            vista.invalidate()
        }
    )
}
