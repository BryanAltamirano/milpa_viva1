package com.example.milpaviva.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.milpaviva.R
import com.example.milpaviva.data.preferencias.LocalPerfil
import com.example.milpaviva.data.preferencias.Preferencias
import com.example.milpaviva.ui.components.*
import com.example.milpaviva.ui.theme.*

// Pantalla "Mi perfil": credencial de explorador con nombre, nivel y estadísticas (sellos, visitas y fotos). Permite cambiar el nombre y volver a ver el tutorial.
@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    val perfil = LocalPerfil.current
    val activity = context.getActivity()
    // Usa el mismo ViewModel del pasaporte para leer el avance.
    val vm: PasaporteViewModel = if (activity != null) viewModel(viewModelStoreOwner = activity) else viewModel()

    var editando by rememberSaveable { mutableStateOf(false) }

    val sellos = vm.pueblos.count { it.visitado }
    val visitas = vm.visitas.values.sumOf { it.size }
    val totalFotos = vm.fotosPorPueblo.values.sumOf { it.size }
    // El nivel sube cada 3 sellos, hasta un máximo de 5.
    val nivel = (sellos / 3 + 1).coerceAtMost(5)

    Column(Modifier.fillMaxSize().mapaFondo()) {
        EncabezadoInstitucional("Mi Perfil", "Tu credencial de explorador")

        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 600.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {

                    TarjetaMapa(Modifier.fillMaxWidth(), borde = DoradoCdmx) {
                        Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painterResource(R.drawable.lucho), "Lucho", contentScale = ContentScale.Fit,
                                modifier = Modifier.size(96.dp).clip(CircleShape).background(PergaminoOscuro).border(3.dp, DoradoCdmx, CircleShape)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(perfil.nombre, style = MaterialTheme.typography.titleLarge, color = TintaMapa, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(6.dp))
                            Surface(shape = RoundedCornerShape(12.dp), color = BosqueOscuro) {
                                Text("Explorador · Nivel $nivel", fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                            }
                            TextButton(onClick = { editando = true }) {
                                Icon(Icons.Default.Edit, null, tint = GuindaCdmx, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp))
                                Text("Cambiar mi nombre", color = GuindaCdmx, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Tres cuadros con las estadísticas.
                        Dato("Sellos", "$sellos/${vm.pueblos.size}", Modifier.weight(1f))
                        Dato("Visitas", "$visitas", Modifier.weight(1f))
                        Dato("Fotos", "$totalFotos", Modifier.weight(1f))
                    }

                    OutlinedButton(
                        // Botón para ver el tutorial otra vez.
                        onClick = { perfil.reiniciarTutorial() },
                        modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.HelpOutline, null, tint = GuindaCdmx); Spacer(Modifier.width(8.dp))
                        Text("Ver el tutorial de nuevo", color = GuindaCdmx, fontWeight = FontWeight.Bold)
                    }
                }
                PieInstitucional()
            }
        }
    }

    // Ventana para cambiar el nombre, visible solo al editar.
    if (editando) EditarNombreDialog(
        actual = perfil.nombre,
        onGuardar = { perfil.guardarNombre(it); editando = false },
        onCancelar = { editando = false }
    )
}

// Tarjeta con un número grande y su etiqueta.
@Composable
private fun Dato(titulo: String, valor: String, modifier: Modifier) {
    TarjetaMapa(modifier) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(valor, style = MaterialTheme.typography.headlineMedium, color = GuindaCdmx)
            Text(titulo, fontSize = 12.sp, color = TintaMapa.copy(alpha = .7f))
        }
    }
}

// Diálogo para escribir un nuevo nombre; el botón Guardar se habilita solo si es válido.
@Composable
private fun EditarNombreDialog(actual: String, onGuardar: (String) -> Unit, onCancelar: () -> Unit) {
    var texto by rememberSaveable { mutableStateOf(actual) }
    val valido = Preferencias.esValido(texto)
    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = RutaCrema,
        title = { Text("¿Cómo quieres aparecer?", color = GuindaCdmx, style = MaterialTheme.typography.titleLarge) },
        text = {
            OutlinedTextField(
                value = texto, onValueChange = { texto = Preferencias.limpiarNombre(it) },
                label = { Text("Tu nombre o apodo") }, singleLine = true,
                supportingText = { Text("${texto.length}/${Preferencias.MAXIMO}") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (valido) onGuardar(texto) }),
                shape = RoundedCornerShape(14.dp)
            )
        },
        confirmButton = {
            Button(onClick = { onGuardar(texto) }, enabled = valido, colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx)) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar", color = TintaMapa) } }
    )
}
