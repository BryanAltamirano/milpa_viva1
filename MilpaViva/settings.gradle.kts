// Dónde se descargan los plugins de Gradle (Google, Maven Central y el portal de plugins).
pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
// Dónde se descargan las librerías: solo Google y Maven Central, y no se permiten repositorios por módulo.
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Nombre del proyecto y módulo incluido (la app vive en :app).
rootProject.name = "MilpaViva"
include(":app")
 