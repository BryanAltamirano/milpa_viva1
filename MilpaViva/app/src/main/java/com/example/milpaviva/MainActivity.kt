package com.example.milpaviva

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.milpaviva.data.model.ContenidoRepo
import com.example.milpaviva.data.preferencias.LocalPerfil
import com.example.milpaviva.data.preferencias.PerfilUsuario
import com.example.milpaviva.data.preferencias.Preferencias
import com.example.milpaviva.ui.components.TutorialLucho
import com.example.milpaviva.ui.screens.BienvenidaScreen
import com.example.milpaviva.ui.screens.MainContainerScreen
import com.example.milpaviva.ui.theme.MilpaVivaTheme

// Actividad única de la app: punto de entrada que muestra toda la interfaz hecha con Jetpack Compose.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Dibuja la app a pantalla completa, con barras del sistema transparentes.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        // Carga los datos locales (pueblos, rutas, hospedaje, lugares) desde los archivos JSON de assets.
        ContenidoRepo.cargar(applicationContext)

        // Define la interfaz: tema de la app, perfil del usuario compartido con todas las pantallas y fondo general.
        setContent {
            MilpaVivaTheme {
                // Perfil del usuario (nombre y tutorial visto) guardado en las preferencias del teléfono.
                val perfil = remember { PerfilUsuario(Preferencias(applicationContext)) }

                CompositionLocalProvider(LocalPerfil provides perfil) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        // Si el usuario aún no tiene nombre se muestra la bienvenida; si ya lo tiene, la app principal y, en la primera vez, el tutorial de Lucho.
                        Crossfade(targetState = perfil.nombre.isBlank(), animationSpec = tween(400), label = "inicio") { sinNombre ->
                            if (sinNombre) {
                                BienvenidaScreen(onContinuar = { perfil.guardarNombre(it) })
                            } else {
                                MainContainerScreen()
                                if (!perfil.tutorialVisto) TutorialLucho(onTerminar = { perfil.marcarTutorialVisto() })
                            }
                        }
                    }
                }
            }
        }
    }
}
