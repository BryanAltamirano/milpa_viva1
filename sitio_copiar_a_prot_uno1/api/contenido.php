<?php
// La app móvil pide aquí TODO el contenido del sitio: pueblos, rutas, hospedaje, lugares del mapa, datos de inicio y avisos.
// Es la misma información que se edita en el panel de administración, así que la app siempre muestra lo mismo que la página.
// Seguridad: POST con el encabezado X-API-Key (igual que el resto de la API).
// Pedido (JSON, opcional):  {"version": "..."}  -> si la versión no cambió, responde {"ok":true,"sin_cambios":true} y la app se ahorra la descarga.
include __DIR__ . '/../includes/api_comun.php';
include __DIR__ . '/../includes/conexion.php';
include __DIR__ . '/../includes/catalogo.php';
include __DIR__ . '/../includes/calendario.php';   // trae también las funciones del Milpabus (capacidad, fechas)
include __DIR__ . '/../datos/pueblos.php';
include __DIR__ . '/../datos/mapa_pueblos.php';
exigirApp();
// Límite: 120 consultas por hora por conexión (la app consulta al abrirse)
limitarSolicitudes('contenido|' . ($_SERVER['REMOTE_ADDR'] ?? ''), 120, 3600);

$d = json_decode((string)file_get_contents('php://input'), true);
$versionApp = is_array($d) ? (string)($d['version'] ?? '') : '';

// Texto o null (los campos vacíos se mandan como "" para que la app no tenga que revisar nulos)
$t = fn($v) => trim((string)($v ?? ''));
// Coordenada decimal o null si no está ubicada
$num = fn($v) => ($v === null || $v === '') ? null : (float)$v;

// ---- Contenido base ----
$rutasBD = cargarRutas($pdo);                 // activas, en el orden del panel
$hospBD  = cargarHospedajes($pdo);
$lugBD   = cargarLugares($pdo);
$enlacesRuta = is_file(__DIR__ . '/../datos/rutas_enlaces.php') ? (include __DIR__ . '/../datos/rutas_enlaces.php') : [];
$destinosRuta = is_file(__DIR__ . '/../datos/rutas_destinos.php') ? (include __DIR__ . '/../datos/rutas_destinos.php') : [];
// Pueblos por clave (nombre y coordenadas) para armar los destinos que son pueblos
$pueblosPorClave = []; foreach ($mapa_pueblos as $mp) { $pueblosPorClave[$mp['clave']] = $mp; }
$experiencias = is_file(__DIR__ . '/../datos/rutas_experiencias.php') ? (include __DIR__ . '/../datos/rutas_experiencias.php') : [];
// Un destino de ruta -> {nombre, lat, lng, busqueda}; devuelve null si el pueblo no existe
$destino = function (array $d) use ($pueblosPorClave, $t, $num) {
    if (isset($d['pueblo'])) { $p = $pueblosPorClave[$d['pueblo']] ?? null; return $p ? ['nombre' => $t($p['nombre']), 'lat' => (float)$p['lat'], 'lng' => (float)$p['lng'], 'busqueda' => '', 'pueblo' => $d['pueblo']] : null; }
    $nombre = $t($d['nombre'] ?? ''); return $nombre === '' ? null : ['nombre' => $nombre, 'lat' => $num($d['lat'] ?? null), 'lng' => $num($d['lng'] ?? null), 'busqueda' => $t($d['busqueda'] ?? ''), 'pueblo' => $t($d['en'] ?? '')];
};
$avisosArch  = is_file(__DIR__ . '/../datos/avisos.php') ? (include __DIR__ . '/../datos/avisos.php') : [];

$contenido = [
    'pueblos' => array_map(fn($p) => ['id' => $t($p['id']), 'nombre' => $t($p['nombre']), 'imagen' => $t($p['imagen']), 'descripcion' => $t($p['descripcion'])], array_values($pueblos)),
    'rutas' => array_map(fn($r) => [
        'id' => (int)($r['id'] ?? 0), 'nombre' => $t($r['nombre']), 'icono' => $t($r['icono']), 'descripcion' => $t($r['descripcion']),
        'imagen' => $t($r['imagen_modal'] ?? ''), 'icono_img' => $t($r['icono_img'] ?? ''),
        'enlaces' => array_values($enlacesRuta[$r['nombre']] ?? []),
        'destinos' => array_values(array_filter(array_map($destino, $destinosRuta[$r['nombre']] ?? []))),   // a dónde ir en esta ruta
    ], $rutasBD),
    'hospedajes' => array_map(fn($h) => [
        'id' => (int)($h['id'] ?? 0), 'nombre' => $t($h['nombre']), 'imagen' => $t($h['imagen'] ?? ''), 'descripcion' => $t($h['descripcion'] ?? ''),
        'ubicacion' => $t($h['ubicacion'] ?? ''), 'horario' => $t($h['horario'] ?? ''), 'contacto' => $t($h['contacto'] ?? ''),
        'servicios' => array_map(fn($s) => ['icono' => $t($s['icono'] ?? ''), 'texto' => $t($s['texto'] ?? '')], (array)($h['servicios'] ?? [])),
    ], $hospBD),
    'lugares' => array_map(fn($l) => [
        'pueblo' => $t($l['pueblo']), 'tipo' => $t($l['tipo']), 'nombre' => $t($l['nombre']), 'lat' => $num($l['lat'] ?? null), 'lng' => $num($l['lng'] ?? null),
        'direccion' => $t($l['direccion'] ?? ''), 'dias' => $t($l['dias'] ?? ''), 'horario' => $t($l['horario'] ?? ''), 'costos' => $t($l['costos'] ?? ''),
        'contacto' => $t($l['contacto'] ?? ''), 'ruta' => $t($l['ruta'] ?? ''), 'detalle' => $t($l['detalle'] ?? ''),
    ], $lugBD),
    'ubicaciones' => array_map(fn($u) => ['clave' => $t($u['clave']), 'nombre' => $t($u['nombre']), 'lat' => (float)$u['lat'], 'lng' => (float)$u['lng']], array_values($mapa_pueblos)),
    'avisos' => array_map(fn($a) => ['titulo' => $t($a['titulo'] ?? ''), 'etiqueta' => $t($a['etiqueta'] ?? ''), 'texto' => $t($a['texto'] ?? ''),
                                    'enlace' => $t($a['enlace'] ?? ''), 'color' => $t($a['color'] ?? 'guinda')], array_values($avisosArch)),
];
$contenido['experiencias'] = array_map(fn($e) => [
    'nombre' => $t($e['nombre'] ?? ''), 'espacio' => $t($e['espacio'] ?? ''), 'contacto' => $t($e['contacto'] ?? ''), 'estado' => $t($e['estado'] ?? 'activa'), 'notas' => $t($e['notas'] ?? ''), 'pueblos' => array_values(array_map('strval', $e['pueblos'] ?? [])), 'ubicacion' => $t($e['ubicacion'] ?? ''),
    'dias' => $t($e['dias'] ?? ''), 'horario' => $t($e['horario'] ?? ''), 'costo' => $t($e['costo'] ?? ''), 'descripcion' => $t($e['descripcion'] ?? ''),
    'sitios' => array_values(array_map('strval', $e['sitios'] ?? [])),
], array_values($experiencias));
// Cifras de la pantalla de inicio (las mismas que muestra la página principal)
$contenido['inicio'] = [
    'pueblos' => count($contenido['pueblos']), 'rutas' => count($contenido['rutas']),
    'hospedajes' => count($contenido['hospedajes']), 'lugares_por_salida' => MILPABUS_CAPACIDAD,
];

// Próxima salida del Milpabus (cambia con cada reservación, por eso no entra en la versión pero se manda siempre). Si la base falla, simplemente no se manda.
$proxima = null;
try {
    prepararCalendario($pdo); evaluarSalidas($pdo);
    $sig = salidasAbiertas($pdo, 1);
    if ($sig) {
        $est = estadoSalida($sig[0], (int)$sig[0]['ocupados']);
        $proxima = ['ruta' => $t($sig[0]['ruta'] ?? ''), 'fecha' => fechaEs($est['salida_ts']), 'reserva_hasta' => fechaEs($est['limite_ts']),
                    'ocupados' => (int)$sig[0]['ocupados'], 'capacidad' => MILPABUS_CAPACIDAD, 'estado' => $est['titulo']];
    }
} catch (Throwable $e) { $proxima = null; }
// La versión identifica este contenido: si no cambia nada, la app no vuelve a descargarlo
$version = md5(json_encode($contenido, JSON_UNESCAPED_UNICODE));
if ($versionApp !== '' && hash_equals($version, $versionApp)) { respuestaApi(200, ['ok' => true, 'sin_cambios' => true, 'version' => $version, 'proxima_salida' => $proxima]); }

$contenido['proxima_salida'] = $proxima;


respuestaApi(200, ['ok' => true, 'version' => $version, 'generado' => date('c')] + $contenido);
