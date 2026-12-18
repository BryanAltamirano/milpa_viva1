<?php
// La app envía aquí la pregunta del visitante; el sitio la manda a Gemini con la clave guardada en el servidor y devuelve la respuesta.
// POST con el encabezado X-API-Key.   Pedido (JSON): {"mensaje": "¿Qué ruta me recomiendas?"}
// Respuesta: {"ok":true,"respuesta":"..."}   Errores: 400 mensaje no válido · 429 demasiadas consultas · 502/503 Gemini no disponible
include __DIR__ . '/../includes/api_comun.php';
include_once __DIR__ . '/../includes/config_lucho.php';
exigirApp();
// Sin clave de Gemini configurada, Lucho IA está apagada
if (LUCHO_API_KEY === '') { respuestaApi(503, ['ok' => false, 'error' => 'Lucho IA no está configurada en el servidor.']); }
limitarSolicitudes('lucho|' . ($_SERVER['REMOTE_ADDR'] ?? ''), LUCHO_MAX_POR_HORA, 3600);

// Lee y limpia la pregunta
$d = json_decode((string)file_get_contents('php://input'), true);
if (!is_array($d)) { $d = $_POST; }
$mensaje = trim(preg_replace('/[\x00-\x08\x0B\x0C\x0E-\x1F]/', '', (string)($d['mensaje'] ?? '')));
if ($mensaje === '' || mb_strlen($mensaje) > LUCHO_MAX_CARACTERES) {
    respuestaApi(400, ['ok' => false, 'error' => 'mensaje: de 1 a ' . LUCHO_MAX_CARACTERES . ' caracteres.']);
}

// Consulta a Gemini (la clave viaja en un encabezado, nunca en la dirección)
$cuerpo = json_encode([
    'system_instruction' => ['parts' => [['text' => LUCHO_INSTRUCCION]]],
    'contents' => [['role' => 'user', 'parts' => [['text' => $mensaje]]]],
], JSON_UNESCAPED_UNICODE);
$ch = curl_init(LUCHO_URL_BASE . rawurlencode(LUCHO_MODELO) . ':generateContent');
curl_setopt_array($ch, [
    CURLOPT_POST => true, CURLOPT_POSTFIELDS => $cuerpo, CURLOPT_RETURNTRANSFER => true,
    CURLOPT_TIMEOUT => 30, CURLOPT_CONNECTTIMEOUT => 8,
    CURLOPT_HTTPHEADER => ['Content-Type: application/json', 'x-goog-api-key: ' . LUCHO_API_KEY],
]);
$resp = curl_exec($ch);
$http = (int)curl_getinfo($ch, CURLINFO_HTTP_CODE);
curl_close($ch);

// Gemini saturado (503) o con límite de uso (429): la app muestra su aviso amable y puede reintentar
if ($resp === false || $http === 503 || $http === 429) { respuestaApi(503, ['ok' => false, 'error' => 'Lucho IA está recibiendo muchas consultas. Intenta de nuevo en un momento.']); }
$json = json_decode((string)$resp, true);
$texto = $json['candidates'][0]['content']['parts'][0]['text'] ?? null;
if ($http !== 200 || !is_string($texto) || $texto === '') {
    // El detalle técnico se guarda en el registro del servidor, no se manda a la app
    error_log('Lucho IA: respuesta inesperada de Gemini (HTTP ' . $http . ')');
    respuestaApi(502, ['ok' => false, 'error' => 'No se pudo obtener una respuesta.']);
}
respuestaApi(200, ['ok' => true, 'respuesta' => $texto]);
