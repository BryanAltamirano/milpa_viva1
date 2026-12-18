package com.example.milpaviva

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

// Prueba instrumentada de ejemplo (se ejecuta en un teléfono o emulador).
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    // Comprueba que el identificador de la app es com.example.milpaviva.
    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.milpaviva", appContext.packageName)
    }
}