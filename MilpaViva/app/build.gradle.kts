// Configuración del módulo de la app Milpa Viva.
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Lee local.properties (archivo que no se sube al repositorio) para obtener la dirección del sitio y la clave de la API sin escribirlas en el código.
val propiedadesLocales = Properties().apply {
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}

// Configuración de Android: identificador, versiones del SDK y opciones de compilación.
android {
    namespace = "com.example.milpaviva"
    // SDK con el que se compila.
    compileSdk = 36

    defaultConfig {
        // Identificador único de la app y versión que ven los usuarios (1.0). minSdk 24 = Android 7.0 en adelante.
        applicationId = "com.example.milpaviva"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        // Constantes disponibles en el código como BuildConfig: dirección base del sitio web y clave de la API, tomadas de local.properties.
        buildConfigField("String", "MILPA_BASE_URL", "\"${propiedadesLocales.getProperty("milpa.baseUrl", "")}\"")
        buildConfigField("String", "MILPA_API_KEY", "\"${propiedadesLocales.getProperty("milpa.apiKey", "")}\"")

        // Ejecutor de pruebas instrumentadas.
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Tipos de compilación: la versión release se firma con la llave de depuración para poder instalarla.
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Se compila con Java 11.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Se activan Jetpack Compose (interfaz) y BuildConfig (las constantes de arriba).
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// Librerías que usa la app: núcleo de Android, Compose y Material 3 (interfaz), iconos, Coil (carga de imágenes), OkHttp (peticiones a la red), osmdroid (mapa real), ViewModel y librerías de pruebas.
dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Iconos extendidos de Material.
    implementation("androidx.compose.material:material-icons-extended:1.7.0")
    // Coil: carga y muestra imágenes de internet o del dispositivo.
    implementation("io.coil-kt:coil-compose:2.7.0")
    // OkHttp: cliente HTTP para hablar con la API del sitio.
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // osmdroid: mapa de OpenStreetMap dentro de la app.
    implementation("org.osmdroid:osmdroid-android:6.1.20")
    // ViewModel y ciclo de vida integrados con Compose.
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.5")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.5")

    // Librerías solo para pruebas y herramientas de depuración.
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}