<?php
// La app pide aquí las publicaciones APROBADAS de la comunidad (las más recientes primero), por páginas.
// Misma seguridad que el resto de la API: POST con el encabezado X-API-Key.
// Pedido (JSON, opcional):  {"pagina": 1}
// Respuesta: {"ok":true,"pagina":1,"paginas":3,"total":30,"publicaciones":[{"id":5,"usuario":"...","descripcion":"...","imagen_url":"...","creado":"2026-12-08T22:10:00-06:00"}]}
include __DIR__ . '/../includes/api_comun.php';
include __DIR__ . '/../includes/conexion.php';
exigirApp();
// Límite: 240 consultas por hora por conexión
limitarSolicitudes('publicaciones|' . ($_SERVER['REMOTE_ADDR'] ?? ''), 240, 3600);

// Número de página pedido por la app (mínimo 1)
$d = json_decode((string)file_get_contents('php://input'), true);
if (!is_array($d)) { $d = $_POST; }
$pagina = max(1, (int)($d['pagina'] ?? 1));
$porPagina = FOTOS_POR_PAGINA;

try {
    // Solo se entregan las aprobadas por el administrador
    $total = (int)pubQuery($pdo, "SELECT COUNT(*) FROM ma_publicaciones WHERE estado = 'aprobada'")->fetchColumn();
    $paginas = max(1, (int)ceil($total / $porPagina));
    $filas = pubQuery($pdo, "SELECT id, usuario, descripcion, imagen_url, creado FROM ma_publicaciones WHERE estado = 'aprobada' ORDER BY creado DESC, id DESC LIMIT " . (int)$porPagina . " OFFSET " . (int)(($pagina - 1) * $porPagina))->fetchAll(PDO::FETCH_ASSOC);
} catch (PDOException $e) { respuestaApi(500, ['ok' => false, 'error' => 'No se pudieron leer las publicaciones.']); }

// Arma la lista: la foto va en versión ligera (Cloudinary la reduce al vuelo) y la fecha en formato ISO 8601
$lista = array_map(fn($f) => [
    'id' => (int)$f['id'],
    'usuario' => $f['usuario'],
    'descripcion' => $f['descripcion'],
    'imagen_url' => fotoOptimizada($f['imagen_url'], 900),
    'creado' => date('c', strtotime($f['creado'])),
], $filas);
respuestaApi(200, ['ok' => true, 'pagina' => $pagina, 'paginas' => $paginas, 'total' => $total, 'publicaciones' => $lista]);
