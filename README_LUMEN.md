# Lumen Player

Lumen Player es una aplicación independiente creada para comparar otra dirección de diseño con la aplicación original.

## Idea visual

Lumen usa una interfaz nocturna azul, turquesa y ámbar. El Home funciona como un panel de descubrimiento: saludo personalizado, accesos rápidos, selección horizontal, colecciones, favoritos y creación de playlists. La biblioteca general conserva el acceso a toda la música, mientras las playlists muestran sus portadas 2×2.

## Funciones heredadas como referencia

La aplicación conserva la biblioteca general, playlists, favoritos, búsqueda, lectura de metadatos y carátulas, reproducción en segundo plano con Media3, mini reproductor expandible, reproducción anterior/siguiente, repetición, avance/retroceso y añadir canciones a la cola.

Al mantener presionada una canción aparece un menú contextual con opciones para añadir o quitar favoritos, añadir a la cola, añadir a cualquier playlist creada y, dentro de una playlist editable, quitar la canción de esa playlist.

## Diferencias propuestas

Lumen tiene otro nombre, otro icono, otra paleta, otra jerarquía de navegación y una Home compuesta por módulos independientes. El paquete Android es `com.ludwin.lumen`, por lo que no comparte el identificador de instalación con la app original.

## Comparación inicial

| Área | App original | Lumen Player |
|---|---|---|
| Inicio | Feed musical | Panel de descubrimiento modular |
| Identidad | Hades / morado | Lumen / azul-turquesa |
| Biblioteca | Playlist general | Playlist general |
| Playlists | Portadas 2×2 | Portadas 2×2 |
| Reproductor | Mini reproductor morado | Núcleo Media3 reciclado con nueva experiencia alrededor |
| Cola | Añadir mediante pulsación larga | Añadir mediante pulsación larga con cola pendiente durante la conexión |
