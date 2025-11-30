# Randomizador de Prendas

Aplicación Android desarrollada en Kotlin que permite cargar prendas desde una API y randomizar outfits completos.

## Características

- **Pantalla de Bienvenida**: Interfaz profesional de bienvenida al usuario
- **Carga de Prendas desde API**: Integración con Retrofit para consumir APIs REST
- **Randomizador de Outfits**: Genera combinaciones aleatorias de prendas
- **Categorías de Prendas**:
  - Accesorios de cabeza (gorros, bandanas, etc.)
  - Poleras
  - Pantalones
  - Zapatos

## Tecnologías Utilizadas

- **Kotlin**: Lenguaje de programación principal
- **Retrofit**: Cliente HTTP para consumo de APIs REST
- **Moshi**: Convertidor JSON
- **Coroutines**: Para operaciones asíncronas
- **Material Design**: Componentes de UI modernos
- **ConstraintLayout**: Layouts flexibles y responsivos
- **Glide**: Carga y caché de imágenes
- **OkHttp**: Cliente HTTP con interceptores para logging

## Estructura del Proyecto

```
RandomizadorPrendas/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/randomizadorprendas/
│   │   │   │   ├── API/
│   │   │   │   │   ├── Prenda.kt
│   │   │   │   │   ├── PrendasApiClient.kt
│   │   │   │   │   ├── PrendasService.kt
│   │   │   │   │   └── PrendasRepository.kt
│   │   │   │   ├── funciones/
│   │   │   │   │   └── ValidarConexionWAN.kt
│   │   │   │   ├── WelcomeActivity.kt
│   │   │   │   └── RandomizadorActivity.kt
│   │   │   └── res/
│   │   │       ├── layout/
│   │   │       ├── values/
│   │   │       └── ...
```

## Configuración de la API

La aplicación está configurada para usar la API de ASOS a través de RapidAPI. Por defecto, si la API no está configurada o no está disponible, la aplicación utilizará datos de ejemplo para demostración.

### Configuración de la API Key (Opcional)

Para usar la API real de ASOS, necesitas configurar tu propia API key de RapidAPI:

1. **Obtén una API key de RapidAPI:**
   - Visita [RapidAPI](https://rapidapi.com/) y crea una cuenta
   - Suscríbete a la API de ASOS
   - Copia tu API key

2. **Configura la API key en el código:**
   - Abre `app/src/main/java/com/example/randomizadorprendas/API/PrendasApiClient.kt`
   - En la línea 23, reemplaza `null` con tu API key:
     ```kotlin
     private val RAPIDAPI_KEY: String? = "tu_api_key_aqui"
     ```

3. **Alternativa segura (recomendado para producción):**
   - Usa BuildConfig para almacenar la API key de forma segura
   - Agrega la key a `local.properties` (este archivo ya está en .gitignore):
     ```
     RAPIDAPI_KEY=tu_api_key_aqui
     ```
   - Luego modifica el código para leer desde BuildConfig o desde propiedades

**Nota de Seguridad:** Nunca subas tu API key a un repositorio público. El archivo `local.properties` ya está configurado para ser ignorado por Git.

## Uso

1. **Pantalla de Bienvenida**: Al abrir la aplicación, verás una pantalla de bienvenida
2. **Continuar**: Presiona el botón "Continuar" para ir al randomizador
3. **Cargar Prendas**: Presiona "Cargar Prendas desde API" para obtener las prendas disponibles
4. **Randomizar**: Presiona "Randomizar Outfit" para generar una combinación aleatoria
5. **Seleccionar Manualmente**: También puedes seleccionar prendas manualmente usando los campos desplegables
6. **Agregar Fotos**: Usa los botones de cámara para agregar fotos de tus propias prendas

## Requisitos

- Android Studio Hedgehog o superior
- Android SDK 24 o superior
- Kotlin 1.9.24
- Gradle 8.10.2

## Instalación

1. Clona o descarga el proyecto
2. Abre el proyecto en Android Studio
3. Sincroniza el proyecto con Gradle
4. Ejecuta la aplicación en un emulador o dispositivo físico

## Permisos

La aplicación requiere los siguientes permisos:
- `INTERNET`: Para acceder a la API
- `ACCESS_NETWORK_STATE`: Para verificar el estado de la conexión
- `CAMERA`: Para tomar fotos de prendas (opcional)
- `READ_EXTERNAL_STORAGE`: Para leer imágenes desde el almacenamiento (Android 12 y anteriores)
- `READ_MEDIA_IMAGES`: Para leer imágenes desde el almacenamiento (Android 13+)

## Notas de Seguridad

- ⚠️ **IMPORTANTE**: Este proyecto NO incluye API keys por seguridad. Si deseas usar la API de ASOS, debes configurar tu propia API key siguiendo las instrucciones arriba.
- El archivo `local.properties` está excluido del control de versiones (ver `.gitignore`)
- Nunca commitees archivos que contengan credenciales o API keys

## Licencia

Este proyecto es de código abierto y está disponible para uso educativo.

## Contribuir

Las contribuciones son bienvenidas. Por favor:
1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request
# appRandomizador
