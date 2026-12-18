<?php
// Enlaces de los folletos de cada ruta (ubicación, Facebook, video). La app móvil los muestra como botones en la ruta.
// La clave es el NOMBRE de la ruta, tal como está en el panel (admin-rutas.php). 'tipo': ubicacion | facebook | video | sitio
return [
    "Ruta Vive, siente y ama el oro verde" => [
        ['tipo' => 'ubicacion', 'url' => 'https://www.google.com/maps/place/19%C2%B010\'40.2%22N+99%C2%B001\'19.1%22W/@19.177844,-99.021979,17z/data=!3m1!4b1!4m6!3m5!1s0!7e2!8m2!3d19.1778441!4d-99.0219788'],
        ['tipo' => 'facebook', 'url' => 'https://www.facebook.com/pages/Tepehualli/1759329804097509?ti=as'],
        ['tipo' => 'video', 'url' => 'https://www.youtube.com/watch?v=AaWE6f7ALiw&feature=youtu.be'],
    ],
    "Ruta Colorea tu vida naturalmente" => [
        ['tipo' => 'facebook', 'url' => 'https://www.facebook.com/Jard%C3%ADn-Alondra-100968332389093/?ti=as'],
        ['tipo' => 'video', 'url' => 'https://www.facebook.com/1680944368/posts/10218125851012704/?sfnsn=scwspwa'],
    ],
    "Ruta Diversión e Integración Familiar" => [
        ['tipo' => 'facebook', 'url' => 'https://www.facebook.com/La-Caba%C3%B1a-105568361962909/?ti=as'],
    ],
];
