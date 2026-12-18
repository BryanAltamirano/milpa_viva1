# Milpa Viva (Android)

Pasaporte cultural de los 12 pueblos originarios de Milpa Alta. Misma información que la página de la Alcaldía.

## Qué hace
- **Bienvenida**: la primera vez pide cómo quieres aparecer (nombre o apodo). Se usa en el inicio, el perfil, Lucho y los collages.
- **Tutorial** de Lucho la primera vez (se puede repetir desde Perfil).
- **Pasaporte**: 12 pueblos con sello. Tocas un pueblo → tomas fotos → "Terminar visita" crea un **collage**.
- Cada foto y cada collage se guardan en la app **y en la galería** (Pictures/MilpaViva).
- **Libro de Expedición**: todas las visitas (en curso y terminadas), con carrusel de fotos y collage.
- **Reporte PDF** para la Alcaldía.
- **Mapa** con dos vistas y un botón para cambiar: **ilustrado** (como el folleto) y **real** (OpenStreetMap o satélite, con iglesias, capillas y restaurantes). Vista completa con zoom en ambas.
- **Explorar**: atajos, avisos (se abren), 12 pueblos, rutas con folleto ampliable y botones de sus QR, hospedaje, lugares de interés, ferias, cómo llegar, contacto de Turismo y consejos. Las imágenes se amplían con zoom.
- **Lucho**: responde con la información de la página, sin internet.

## Estructura
- `data/model/`: contenido de la página (Contenido.kt), mapa (MapaIlustrado.kt), visitas (Visita.kt), simbología.
- `data/media/`: galería, collage, lectura de imágenes.
- `data/preferencias/`: nombre y tutorial.
- `ui/screens/`: pantallas. `ui/components/`: encabezado, pie, carrusel, animaciones, tutorial.
- `assets/datos/*.json` y `assets/img/`: copia de la información de la página.

## Seguridad
- Sin llaves ni contraseñas en el código. Se eliminó el SDK de IA que traía una llave escrita.
- `allowBackup=false`: las fotos no se respaldan en la nube. Sin tráfico HTTP sin cifrar.
- Las fotos viven en almacenamiento privado; solo se comparten por FileProvider.
- El nombre se limpia y se limita a 24 caracteres.

## Lista de pruebas sugerida (antes de entregar)
1. Instalar limpio: aparece Bienvenida → escribir nombre → tutorial → Pasaporte.
2. Tomar 1 foto en un pueblo: sale animación de sello y la foto aparece en la galería del teléfono.
3. Tomar 6+ fotos: el carrusel muestra "+N" y la barra de avance.
4. "Terminar visita": se crea el collage, se guarda en galería y se puede compartir.
5. Libro de Expedición: visita terminada con su collage; eliminar visita.
6. Mapa: abrir pantalla completa, hacer zoom, tocar un pin, "Conocer".
7. Girar el teléfono en todas las pantallas; probar en un teléfono chico y una tableta.
8. Android 9 o menor: confirmar que pide permiso de almacenamiento una sola vez.
9. Perfil: cambiar nombre; "Ver el tutorial de nuevo".

## Pendiente por confirmar
- Rutas de la página de la Alcaldía (Turismo.html): tiene 3 secciones y 20 tarjetas; falta pasar esas imágenes para transcribirlas.
- Dos QR de "Ubicación" (rutas Colorea y Familiar) no se pudieron leer por su tamaño.
- Meses de las ferias (el folleto impreso y otro mapa no coinciden).
- Símbolos asignados a cada pueblo.
- Mapa oficial (el PDF de 600 MB debe convertirse a imagen de ~4000 px).
- iPhone: requiere otro enfoque (ver conversación).
