package com.example.milpaviva.ui.screens

// Saludo "Hola, nombre" que aparece cuando el nombre ya es válido.
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.milpaviva.data.preferencias.Preferencias
import com.example.milpaviva.ui.components.*
import com.example.milpaviva.ui.theme.*

// Pantalla de bienvenida (solo la primera vez): Lucho pide al usuario su nombre o apodo. El nombre se guarda solo en el teléfono.
@Composable
fun BienvenidaScreen(onContinuar: (String) -> Unit) {
    // Texto escrito y si ya se intentó continuar con un nombre inválido.
    var texto by rememberSaveable { mutableStateOf("") }
    var intentoFallido by rememberSaveable { mutableStateOf(false) }
    val foco = LocalFocusManager.current
    val limpio = Preferencias.limpiarNombre(texto).trim()
    val valido = Preferencias.esValido(texto)

    // Si el nombre es válido (mínimo 2 caracteres) lo entrega a MainActivity para guardarlo; si no, marca el error.
    fun continuar() {
        if (valido) { foco.clearFocus(); onContinuar(limpio) } else intentoFallido = true
    }

    Column(
        Modifier.fillMaxSize().mapaFondo().systemBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(Modifier.widthIn(max = 480.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            LuchoAnimado(tamano = 170.dp)

            Text("¡Bienvenido a Milpa Viva!", style = MaterialTheme.typography.headlineMedium, color = GuindaCdmx, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(
                "Soy Lucho y te acompañaré en tu recorrido por los 12 pueblos originarios. Primero dime, ¿cómo quieres aparecer en tu pasaporte?",
                fontSize = 15.sp, color = TintaMapa, textAlign = TextAlign.Center, lineHeight = 22.sp
            )
            Spacer(Modifier.height(20.dp))

            // Campo del nombre: limpia los caracteres no permitidos mientras se escribe, muestra el contador y el error, y confirma con el teclado.
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = Preferencias.limpiarNombre(it); intentoFallido = false },
                label = { Text("Tu nombre o apodo") },
                placeholder = { Text("Por ejemplo: Ana") },
                singleLine = true,
                isError = intentoFallido && !valido,
                supportingText = {
                    Text(
                        if (intentoFallido && !valido) "Escribe al menos ${Preferencias.MINIMO} letras" else "${texto.length}/${Preferencias.MAXIMO}",
                        modifier = Modifier.fillMaxWidth(), textAlign = if (intentoFallido && !valido) TextAlign.Start else TextAlign.End
                    )
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { continuar() }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = RutaCrema, unfocusedContainerColor = RutaCrema,
                    focusedBorderColor = GuindaCdmx, unfocusedBorderColor = DoradoCdmx,
                    focusedTextColor = TintaMapa, unfocusedTextColor = TintaMapa
                ),
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedVisibility(visible = valido, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                Text(
                    "Hola, $limpio", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = BosqueOscuro,
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                )
            }
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { continuar() },
                modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx)
            ) { Text("Comenzar", fontWeight = FontWeight.Bold, fontSize = 16.sp) }

            Spacer(Modifier.height(10.dp))
            Text(
                "Tu nombre solo se guarda en este teléfono.",
                fontSize = 11.sp, color = TintaMapa.copy(alpha = .6f), textAlign = TextAlign.Center
            )
        }
    }
}
