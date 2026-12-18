<?php
// ===== Lucho IA (asistente de la app) =====
// La app NO llama a Google directamente: le pregunta a este sitio (api/lucho.php) y el sitio consulta a Gemini.
// Así la clave queda aquí, en el servidor, y no dentro de la app donde cualquiera podría sacarla.
//
// 1) Crea una clave NUEVA en https://aistudio.google.com/apikey (y desactiva la que estaba escrita en la app).
// 2) Pégala en LUCHO_API_KEY. Es PRIVADA: no la compartas, no la subas a un repositorio ni la mandes por chat.
// Vacía = Lucho IA apagada (la app muestra un aviso amable).
const LUCHO_API_KEY = '';

// Modelo de Gemini que se usa (el mismo que tenía la app)
const LUCHO_MODELO = 'gemini-3.8-flash';

// Dirección base del servicio de Google (no cambiar; solo se cambia para hacer pruebas)
const LUCHO_URL_BASE = 'https://generativelanguage.googleapis.com/v1beta/models/';

// Máximo de caracteres de cada pregunta y de consultas por hora desde una misma conexión
const LUCHO_MAX_CARACTERES = 800;
const LUCHO_MAX_POR_HORA = 60;

// Personalidad y contexto de Lucho IA (lo que antes estaba escrito en la app)
const LUCHO_INSTRUCCION =
    'Eres Lucho IA, el asistente virtual oficial y guía comunitario de la alcaldía Milpa Alta. ' .
    'Conoces a la perfección los 12 pueblos originarios (Villa Milpa Alta, San Pedro Atocpan, San Lorenzo Tlacoyucan, ' .
    'San Pablo Oztotepec, San Bartolomé Xicomulco, San Salvador Cuauhtenco, San Antonio Tecómitl, Santa Ana Tlacotenco, ' .
    'San Francisco Tecoxpa, San Jerónimo Miacatlán, San Agustín Ohtenco, San Juan Tepenahuac), las rutas turísticas ' .
    '(Ruta del Mole, Pulque, Zapatista, Milpabus), eventos culturales y la gastronomía local. ' .
    'Responde siempre de forma amable, servicial y con un toque amigable y comunitario.';
