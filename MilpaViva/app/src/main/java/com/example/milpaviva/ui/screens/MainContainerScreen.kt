package com.example.milpaviva.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
// Cada vez que la app vuelve a primer plano se consulta el sitio por contenido nuevo.
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.milpaviva.data.model.ContenidoRepo
import com.example.milpaviva.ui.theme.*

// Las cinco secciones de la barra inferior: Inicio, Explorar, Mapa, Comunidad y Lucho, con su nombre e ícono.
sealed class NavScreen(val route: String, val title: String, val icon: ImageVector) {
    object Inicio : NavScreen("inicio", "Inicio", Icons.Default.Home)
    object Explore : NavScreen("explore", "Explorar", Icons.Default.Explore)
    object Map : NavScreen("map", "Mapa", Icons.Default.Map)
    object Comunidad : NavScreen("comunidad", "Comunidad", Icons.Default.Groups)
    object LuchoAI : NavScreen("lucho_ai", "Lucho", Icons.Default.SmartToy)
}

// Contenedor principal: barra de navegación inferior y la pantalla de la sección elegida. Mi pasaporte y Mi perfil se abren encima de la sección actual.
@Composable
fun MainContainerScreen() {
    val items = listOf(NavScreen.Inicio, NavScreen.Explore, NavScreen.Map, NavScreen.Comunidad, NavScreen.LuchoAI)
    val contexto = LocalContext.current
    // Estado: sección activa, pantalla superpuesta (pasaporte o perfil) y sección de Explorar que se debe abrir.
    var indice by rememberSaveable { mutableIntStateOf(0) }
    var encima by rememberSaveable { mutableStateOf<String?>(null) }
    var seccionExplorar by rememberSaveable { mutableStateOf<String?>(null) }

    var vueltas by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vueltas++ }
    LaunchedEffect(vueltas) { ContenidoRepo.actualizar(contexto) }

    // Botón "atrás": cierra la pantalla superpuesta; si no hay, regresa a Inicio.
    BackHandler(enabled = encima != null) { encima = null }
    BackHandler(enabled = encima == null && indice != 0) { indice = 0 }

    // Estructura de la pantalla: franja superior y barra de navegación inferior.
    Scaffold(
        topBar = { Box(Modifier.fillMaxWidth().background(GuindaCdmx).statusBarsPadding()) },
        bottomBar = {
            NavigationBar(containerColor = RutaCrema) {
                items.forEachIndexed { i, screen ->
                    // Un botón de la barra inferior por cada sección.
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title, fontSize = 11.sp) },
                        alwaysShowLabel = true,
                        selected = encima == null && indice == i,
                        onClick = { encima = null; indice = i },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GuindaCdmx,
                            selectedTextColor = GuindaCdmx,
                            unselectedIconColor = TintaMapa.copy(alpha = 0.6f),
                            unselectedTextColor = TintaMapa.copy(alpha = 0.6f),
                            indicatorColor = DoradoCdmx.copy(alpha = 0.35f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding).consumeWindowInsets(innerPadding).fillMaxSize()) {
            // Muestra la pantalla superpuesta o la sección activa con transición suave.
            when (encima) {
                "pasaporte" -> PantallaEncima("Mi pasaporte", alVolver = { encima = null }) { PasaporteScreen() }
                "perfil" -> PantallaEncima("Mi perfil", alVolver = { encima = null }) { ProfileScreen() }
                else -> {
                    Crossfade(targetState = indice, animationSpec = tween(220), label = "seccion") { i ->
                        when (items[i]) {
                            // Inicio recibe acciones para saltar a Explorar, al mapa, a Lucho, al pasaporte o al perfil.
                            is NavScreen.Inicio -> InicioScreen(
                                alAbrirSeccion = { clave -> seccionExplorar = clave; indice = 1 },
                                alIrAlMapa = { indice = 2 },
                                alIrALucho = { indice = 4 },
                                alAbrirPasaporte = { encima = "pasaporte" },
                                alAbrirPerfil = { encima = "perfil" }
                            )
                            is NavScreen.Explore -> ExploreScreen(seccionInicial = seccionExplorar, alLlegarASeccion = { seccionExplorar = null })
                            is NavScreen.Map -> MapScreen()
                            is NavScreen.Comunidad -> ComunidadScreen()
                            is NavScreen.LuchoAI -> LuchoAIScreen()
                        }
                    }
                }
            }
        }
    }
}

// Marco de las pantallas superpuestas: barra "Volver al inicio" y el contenido debajo.
@Composable
private fun PantallaEncima(titulo: String, alVolver: () -> Unit, contenido: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(DoradoCdmx.copy(alpha = .25f)).clickable(onClick = alVolver).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = GuindaCdmx)
            Spacer(Modifier.width(8.dp))
            Text("Volver al inicio", color = GuindaCdmx, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Text(titulo, color = TintaMapa.copy(alpha = .7f), fontSize = 12.sp)
        }
        Box(Modifier.weight(1f).fillMaxWidth()) { contenido() }
    }
}
