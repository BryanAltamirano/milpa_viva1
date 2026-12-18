// Archivo de construcción raíz del proyecto: declara los plugins (aplicación Android y compilador de Compose) sin aplicarlos; cada módulo los aplica por su cuenta.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}