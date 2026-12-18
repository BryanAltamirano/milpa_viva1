<?php
// Destinos de cada ruta turística. La app los muestra en la ruta, cada uno con un botón "Cómo llegar".
// La clave es el NOMBRE de la ruta (igual que en el panel). Cada destino puede ser:
//   ['pueblo' => 'atocpan']                                  -> un pueblo (usa su nombre y coordenadas de datos/mapa_pueblos.php)
//   ['nombre' => 'X', 'lat' => 19.1, 'lng' => -99.0]         -> un punto con coordenadas exactas (abre la navegación)
//   ['nombre' => 'X', 'busqueda' => 'X, Milpa Alta, CDMX']   -> un lugar sin coordenadas: la app lo busca por nombre en el mapa
// En cualquiera de los dos últimos, agrega 'en' => 'clave del pueblo' para que el destino salga en "Rutas turísticas" de ese pueblo en el mapa de la app.
// Claves de pueblo: villa milpa alta, tecomitl, atocpan, oztotepec, tlacotenco, cuauhtenco, tlacoyucan, ohtenco, xicomulco, tecoxpa, miacatlan, tepenahuac
// Los destinos salen de las páginas de turismo y de la propia página de rutas de la Alcaldía; revísalos con Turismo y corrígelos aquí.
// Los destinos salen de los folletos oficiales de cada ruta (itinerarios del Milpabus). Todas salen de la explanada de la Alcaldía.
$salida = ['nombre' => 'Punto de reunión: explanada de la Alcaldía', 'en' => 'villa milpa alta', 'busqueda' => 'Alcaldía Milpa Alta, Villa Milpa Alta, CDMX'];
return [
    'Ruta Remembranzas Zapatistas' => [
        $salida,
        ['nombre' => 'Quinta Axayopan', 'en' => 'oztotepec', 'busqueda' => 'Quinta Axayopan, San Pablo Oztotepec, Milpa Alta, CDMX'],
        ['nombre' => 'Ex Cuartel Zapatista', 'en' => 'oztotepec', 'busqueda' => 'Ex Cuartel Zapatista, San Pablo Oztotepec, Milpa Alta, CDMX'],
        ['nombre' => 'Templo del Señor de Chalma', 'busqueda' => 'Templo del Señor de Chalma, Milpa Alta, CDMX'],
    ],
    'Ruta Ecológica' => [
        $salida,
        ['nombre' => 'La Gran Palapa', 'busqueda' => 'La Gran Palapa, carretera Xochimilco-Oaxtepec, Milpa Alta, CDMX'],
        ['nombre' => 'Centro de Educación Ambiental Tepenáhuac (CEAT)', 'en' => 'tepenahuac', 'busqueda' => 'Centro de Educación Ambiental Tepenáhuac, Milpa Alta, CDMX'],
    ],
    'Ruta Ecoturística' => [
        $salida,
        ['nombre' => 'La Gran Palapa', 'busqueda' => 'La Gran Palapa, carretera Xochimilco-Oaxtepec, Milpa Alta, CDMX'],
    ],
    'Ruta del Mole' => [
        $salida,
        ['pueblo' => 'atocpan'],
    ],
    'Ruta Bebida de los Dioses' => [
        $salida,
        ['nombre' => 'Magueyal (proceso de raspado de maguey)', 'en' => 'tlacotenco', 'busqueda' => 'Magueyal, Santa Ana Tlacotenco, Milpa Alta, CDMX'],
        ['nombre' => 'Mirador San Lorenzo Tlacoyucan', 'en' => 'tlacoyucan', 'busqueda' => 'Mirador San Lorenzo Tlacoyucan, Milpa Alta, CDMX'],
    ],
    'Ruta Vive, siente y ama el oro verde' => [
        ['nombre' => 'Mirador Tepehualli', 'en' => 'tlacoyucan', 'lat' => 19.1778441, 'lng' => -99.0219788],   // coordenadas del enlace de ubicación del folleto
    ],
    'Ruta Colorea tu vida naturalmente' => [
        ['nombre' => 'Jardín Alondra', 'en' => 'miacatlan', 'busqueda' => 'Jardín Alondra, Av. Santa Ana 26, San Jerónimo Miacatlán, Milpa Alta, CDMX'],
    ],
    'Ruta Diversión e Integración Familiar' => [
        $salida,
        ['nombre' => 'Centro recreativo "La Cabaña"', 'en' => 'oztotepec', 'busqueda' => 'La Cabaña, Prolongación Guerrero Sur 500, San Pablo Oztotepec, Milpa Alta, CDMX'],
    ],
];
