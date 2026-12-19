# SENMAX — Android (Java)

Aplicación auxiliar Android, Java, mínimo Android 10 (API 29).

## Compilar con GitHub Actions
1. Crea un repositorio nuevo en GitHub, por ejemplo `SENMAX`.
2. Descomprime el ZIP y sube el contenido de la carpeta `SENMAX` a la raíz del repositorio. Asegúrate de incluir `.github/workflows/build-apk.yml`.
3. Abre la pestaña **Actions** del repositorio y habilita los flujos de trabajo si GitHub lo solicita.
4. El flujo se ejecuta automáticamente al subir cambios a `main`. También puedes elegir **Compilar APK SENMAX** y pulsar **Run workflow**.
5. Abre la ejecución terminada correctamente, baja hasta **Artifacts** y descarga `SENMAX-debug-apk`.
6. Descomprime ese archivo descargado: dentro estará `app-debug.apk`. Ábrelo en tu teléfono para instalarlo. Android puede pedir permiso para instalar desde esa fuente.

## Compilar localmente
Requiere JDK 17, Android SDK y Gradle 8.7. Ejecuta `gradle assembleDebug` desde la raíz. El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Funciones
- Accesos para abrir Free Fire y Free Fire MAX si están instalados y sus identificadores de paquete coinciden.
- Mensaje de bienvenida al pulsar el botón de lanzamiento.
- Consulta de modelo, versión Android, frecuencia informada y estado térmico cuando está disponible.
- Accesos a los ajustes oficiales de pantalla y batería.
- Preferencias locales con confirmación de activación/desactivación.
- Control de perfil de sensibilidad guardado solo dentro de SENMAX.

## Límites
Android no permite que una app normal fuerce 120 FPS, cambie la sensibilidad interna de Free Fire, elimine el retardo táctil del juego, evite todo calentamiento ni muestre texto dentro del juego sin mecanismos y permisos adicionales. La frecuencia de pantalla (Hz) no equivale a los FPS reales del juego. SENMAX no modifica archivos, memoria ni código de Free Fire.
