# SoundVault

Aplicación Android de descubrimiento musical con Kotlin, Jetpack Compose, Retrofit y Room.

## Funciones
- Buscar canciones y artistas mediante iTunes Search API.
- Mostrar portada, canción, artista y álbum.
- Guardar y quitar favoritos con persistencia local.
- Mantener en Room la última búsqueda para consulta sin conexión.
- Arquitectura MVVM con Repository, DAO, entidades y Flow.

## Tecnologías
Kotlin, Jetpack Compose Material 3, Retrofit 2, Gson, Room 2, Coroutines, StateFlow y Coil.

## API
GET https://itunes.apple.com/search?term={consulta}&entity=song&limit=30
No requiere API key.

## Ejecutar
Abrir en Android Studio, usar JDK 17 y Android SDK 34, sincronizar Gradle y ejecutar en un dispositivo Android con conexión a internet para buscar.

## Persistencia
La base soundvault.db separa track_cache de favorite_tracks para que una búsqueda nueva no borre los favoritos. Incluye migración Room 1→2.
