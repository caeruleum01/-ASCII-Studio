# ASCII Studio

Crea fondos animados con caracteres ASCII, binarios y hexadecimales. El procesamiento se hace en el dispositivo, sin subir fotos ni videos.

**[Descargar ASCII-Studio.apk](https://github.com/caeruleum01/-ASCII-Studio/releases/latest/download/ASCII-Studio.apk)** · [Compilaciones](https://github.com/caeruleum01/-ASCII-Studio/actions)

## Android 10 o superior

1. Instala el APK. Mantén actualizado Android System WebView.
2. Prueba Eclipse o importa una foto o un video. El recorte se centra automáticamente.
3. Selecciona vertical, 720 y 80 columnas para comenzar. Ajusta brillo, paleta y movimiento.
4. Pulsa **Crear video** y deja el editor visible. El resultado se graba en tiempo real sin audio, hasta 20 fps. Los clips cortos se repiten.
5. Pulsa **Guardar** para conservar una copia en Descargas o **Aplicar como fondo animado** para abrir el selector del sistema. Aplicar otro video reemplaza la copia interna aunque canceles la vista previa.

La app elige MP4 o WebM según el soporte del dispositivo. Para reducir la carga baja las columnas y la resolución. Los controles de fondo y guardado directo son exclusivos de Android.

## Computadora

Descarga [index.html](https://github.com/caeruleum01/-ASCII-Studio/raw/refs/heads/main/index.html) y ábrelo en un navegador moderno con MediaRecorder. Funciona sin servidor.

## Desarrollo

El [flujo de compilación](.github/workflows/android.yml) usa JDK 17, Android SDK 35 y Build Tools 35.0.0. Verifica la firma y prueba el editor en Chromium. Las compilaciones de prueba usan claves temporales diferentes. Para cambiar de compilación guarda los videos y desinstala primero la versión anterior. Esto borra el fondo interno.
