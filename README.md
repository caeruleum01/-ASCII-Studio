# ASCII Studio 3.0 · Beta 2 de Android

[Descargar beta y ver capturas](https://github.com/caeruleum01/-ASCII-Studio/releases/tag/android-v3.0.0-beta.2) · [Volver a la versión estable](https://github.com/caeruleum01/-ASCII-Studio/tree/main)

## Novedades de la Beta 2

- El fondo interactivo usa OpenGL ES 3.0 para mover y colorear los caracteres en una sola llamada de dibujo. Si falla la inicialización, vuelve a Canvas. La vista previa del editor sigue usando Canvas.
- Cuatro efectos nuevos. Agujero negro combina giro y atracción, Fluido ondula el texto, Ascua eleva los caracteres y Relámpago crea una descarga al arrastrar.
- El perfil de FPS también limita el redibujado durante el arrastre en la vista previa. Se ajustó el encuadre de Matrix y el botón Ampliar.
- Los proyectos de la Beta 1 se pueden importar. Los cuatro efectos nuevos requieren la Beta 2.
- Las pruebas automáticas de los shaders usan WebGL 2. Falta medir el rendimiento, los gestos del escritorio y el consumo en teléfonos reales.

## Fondos ASCII interactivos para Android 10 o superior

Instala **ASCII-Studio-3-beta2.apk**. Aparecerá como **ASCII Studio 3 β2** y podrás conservar la Beta 1 y la versión estable 2.0.1. Para trasladar tus escenas, expórtalas desde la Beta 1 e impórtalas desde Galería en la Beta 2.

1. Abre **Galería**, elige una de las ocho plantillas y desliza el dedo por la vista previa. También puedes importar una foto o pausar un video en **Editor** y pulsar **Interactivo → Usar editor**.
2. Prueba Ondas, Repulsión, Atracción, Linterna, Revelado, Glitch, Dispersión, Vórtice, Agujero negro, Fluido, Ascua o Relámpago. Ajusta el radio, la fuerza y la duración. Revelado mezcla los colores del diseño con los del origen. Se aprecia mejor con una paleta distinta a la original.
3. Pulsa **Guardar escena** para conservarla en tu galería local o **Aplicar fondo** para abrir el selector de Android. Toca un espacio libre de la pantalla de inicio.

### Rendimiento y compatibilidad

- Recomendamos Equilibrado y reposo Estático. Los perfiles limitan el dibujo a 15, 30, 60 o 90 FPS según el equipo. Brisa y Matrix animan el reposo. El servicio pausa el dibujo cuando el fondo queda oculto.
- El escritorio del teléfono decide qué gestos recibe el fondo. Comprueba primero la vista previa. En modo interactivo se utiliza un fotograma. Para reproducir videos completos sigue disponible el editor de video.
- Aplicar sustituye la escena interactiva de la beta antes de abrir el selector, incluso si luego cancelas. Guarda primero la escena que quieras conservar.
- En **Proyecto y privacidad** puedes exportar e importar archivos .asciistudio. Contienen caracteres y colores que pueden revelar la imagen aunque se omita el archivo original. Procesamiento local, sin permiso de Internet.
- Esta beta tiene firma de compilación independiente. Exporta tus proyectos antes de desinstalarla o cambiar de compilación. La galería local se borra al desinstalar.

## Documentación de la versión estable

<p align="center">
  <img src="docs/portada.gif" alt="ASCII Studio · Fondos animados con caracteres" width="100%">
</p>

<p align="center">
  <a href="https://github.com/caeruleum01/-ASCII-Studio/releases/tag/v2.0.1"><img alt="Versión estable de Android 2.0.1" src="https://img.shields.io/badge/Android-2.0.1-8c68eb?style=flat-square"></a>
  <a href="https://github.com/caeruleum01/-ASCII-Studio/releases"><img alt="Windows y Linux en versión preliminar" src="https://img.shields.io/badge/Windows%20%C2%B7%20Linux-preliminar-54dafa?style=flat-square"></a>
  <a href="https://github.com/caeruleum01/-ASCII-Studio/releases"><img alt="Descargas totales" src="https://img.shields.io/github/downloads/caeruleum01/-ASCII-Studio/total?label=Descargas&color=7746ed&style=flat-square"></a>
  <a href="LICENSE"><img alt="Licencia MIT" src="https://img.shields.io/badge/Licencia-MIT-54dafa?style=flat-square"></a>
</p>

# ASCII Studio

Convierte fotos y videos en fondos de pantalla hechos con caracteres. Elige una paleta, ajusta cuánto detalle conservar y mira el resultado mientras editas. **Tus archivos se procesan en tu dispositivo.**

[Descargas](#descargas) · [Galería](#galería) · [Guía de edición](#formatos-y-edición) · [Licencia](#licencia)

## Descargas

| Plataforma | Estado | Descargar |
| --- | --- | --- |
| Android 10 o superior | Estable · 2.0.1 | [ASCII-Studio.apk](https://github.com/caeruleum01/-ASCII-Studio/releases/download/v2.0.1/ASCII-Studio.apk) |
| Windows 10 y 11 x64 | Preliminar · 2.0.1 · Pendiente de prueba manual | [ASCII-Studio-Windows-x64.exe](https://github.com/caeruleum01/-ASCII-Studio/releases/download/windows-v2.0.1-preview.1/ASCII-Studio-Windows-x64.exe) |
| Linux x86-64 | Preliminar · 2.0.1 · Pendiente de prueba manual | [AppImage](https://github.com/caeruleum01/-ASCII-Studio/releases/download/linux-v2.0.1-preview.1/ASCII-Studio-Linux-x86_64.AppImage) · [tar.gz](https://github.com/caeruleum01/-ASCII-Studio/releases/download/linux-v2.0.1-preview.1/ASCII-Studio-Linux-x86_64.tar.gz) |

[Historial de versiones](https://github.com/caeruleum01/-ASCII-Studio/releases)

## Interfaz 2.0 y exportación

En el teléfono, usa la barra inferior para alternar entre **Formato**, **Ajustes**, **Texto** y **Color**. En el escritorio, las herramientas están a la izquierda y las propiedades a la derecha. Amplía la vista previa con el icono situado junto a la barra de reproducción.

En Android, Windows y Linux 2.0.1 y en el editor web, abre **Exportar** para elegir el movimiento, la duración y los FPS. Hay siete opciones disponibles, de 12 a 90 FPS. La opción inicial es 30 FPS. Si en el escritorio solo aparece hasta 30 FPS, comprueba que abriste la descarga 2.0.1.

La exportación de la versión 2.0.1 procesa cada fotograma con su tiempo de reproducción. Un clip de tres segundos a 60 FPS contiene 180 fotogramas, aunque tarde más en crearse. Si el original tiene menos FPS, pueden repetirse cuadros. La aplicación no interpola el movimiento. Para empezar, usa 720p, 60 FPS y tres segundos. Si el reproductor pierde fluidez, reduce la resolución o los FPS. La exportación tiene un límite de 100 MiB de datos de video.

[Vista móvil](https://github.com/caeruleum01/-ASCII-Studio/releases/download/v2.0.1/editor-360.png) · [Vista ancha](https://github.com/caeruleum01/-ASCII-Studio/releases/download/v2.0.1/editor-1440.png) · [Notas de Android 2.0.1](https://github.com/caeruleum01/-ASCII-Studio/releases/tag/v2.0.1)

### Comprobación de video en escritorio

Las pruebas de la versión 2.0.1 abren el ejecutable de Windows y el contenido extraído de los dos paquetes de Linux. Exportan la animación Eclipse a 60 FPS, vuelven a importar el video y lo exportan a 90 FPS. FFprobe decodifica ambos resultados para comprobar cada marca de tiempo.

| Resolución | Duración | FPS | Fotogramas |
| --- | --- | --- | --- |
| 1280 × 720 | 3 segundos | 60 | 180 |
| 1280 × 720 | 3 segundos | 90 | 270 |

Estas mediciones comprueban los tiempos del archivo. La fluidez al reproducirlo también depende del equipo y de la pantalla.

## Galería

El mismo paisaje, visto con tres juegos de caracteres. Abre cada imagen para distinguir las letras, los números y los símbolos.

| Original | ASCII · Violeta neón |
| --- | --- |
| [![Luna creciente y montañas sobre un lago](docs/luna.webp)](docs/luna.webp) | [![Paisaje en caracteres ASCII violetas](docs/violeta.png)](docs/violeta.png) |
| **Binario · Matrix** | **Hexadecimal · Color original** |
| [![Paisaje verde con ceros y unos](docs/binario.png)](docs/binario.png) | [![Paisaje hexadecimal con los colores de la ilustración](docs/hexadecimal.png)](docs/hexadecimal.png) |

Para reproducir los ejemplos, importa [el paisaje original](docs/luna.webp) y elige **16:9**, lado corto de **720 px**, **144 columnas**, brillo al **170 %** y movimiento **Sin efecto**. Cambia la paleta y los caracteres según la tabla.

## Android 10 o superior

**ASCII Studio 2.0.1** se instala junto a la versión 1.2.4 y la vista previa 2.0. Puedes conservarlas mientras revisas tus fondos. Las copias internas se guardan por separado.

1. Instala el APK. Mantén actualizado Android System WebView.
2. Abre la animación Eclipse o importa una foto o un video. Usa Imagen completa para evitar recortes o Rellenar para cubrir la pantalla. Ajusta zoom y posición.
3. Selecciona vertical, 720 y 80 columnas para comenzar. Ajusta brillo, paleta y movimiento.
4. Abre **Exportar**, selecciona la duración y los FPS y pulsa **Crear video**. Deja el editor visible hasta que termine el proceso. El video se guarda sin audio. Los clips cortos se repiten.
5. Pulsa **Guardar** para conservar una copia en Descargas o **Aplicar como fondo animado** para abrir el selector del sistema. Aplicar otro video reemplaza la copia interna aunque canceles la vista previa.

La app elige MP4 o WebM según el soporte del dispositivo. Para reducir la carga baja las columnas y la resolución. Los controles de fondo y guardado directo son exclusivos de Android.

Antes de desinstalar una versión anterior, guarda tus creaciones en Descargas. Al desinstalar se borra la copia interna del fondo.

## Historial de Android

- [2.0.1 · Estable](https://github.com/caeruleum01/-ASCII-Studio/releases/tag/v2.0.1) — Exportación fotograma por fotograma, hasta 90 FPS, progreso y cancelación.
- [2.0 · Preliminar](https://github.com/caeruleum01/-ASCII-Studio/releases/tag/android-v2.0.0-preview.1) — Nueva interfaz táctil, muestras de color y controles de reproducción y exportación.
- [1.2.4 · Rendimiento](https://github.com/caeruleum01/-ASCII-Studio/releases/tag/v1.2.4) — Vista previa más ágil, menos trabajo al mover los controles y exportación a la resolución elegida.
- [1.1.3 · Formatos y edición](https://github.com/caeruleum01/-ASCII-Studio/releases/tag/v1.1.3) — Medidas personalizadas, encuadre, colores, realce de bordes y hasta 240 columnas.
- [1.0.2 · Primera versión](https://github.com/caeruleum01/-ASCII-Studio/releases/tag/v1.0.2) — Conversión de fotos y videos, exportación y fondos animados en Android.

## Formatos y edición

Elige 9:19.5 y lado corto 1080 para obtener 1080 × 2340. Original conserva la proporción del archivo. Personalizado admite dimensiones pares desde 240 hasta 3840 por lado con límite de unos 8,3 megapíxeles. Revisa las medidas finales sobre el control Detalle. En resoluciones altas la grabación depende del codificador y del rendimiento del equipo.

Detalle controla las columnas de texto. Para distinguir contornos aumenta Realzar bordes. Ajusta el tono y la saturación, o elige el color de los caracteres y el fondo. Restablecer imagen conserva el formato.

## Windows x64 · Pendiente de prueba manual

[Notas de la versión y suma SHA-256](https://github.com/caeruleum01/-ASCII-Studio/releases/tag/windows-v2.0.1-preview.1)

1. Descarga **ASCII-Studio-Windows-x64.exe** y ábrelo. El ejecutable incluye .NET y requiere [Microsoft Edge WebView2 Runtime](https://developer.microsoft.com/microsoft-edge/webview2/). No tiene firma digital.
2. Pulsa **Ctrl + O** para importar una foto o un video. El editor comienza en 16:9 con 144 columnas. Para obtener 1920 × 1080, selecciona 1080 como lado corto.
3. Ajusta la vista previa, abre **Exportar** y elige **Foto PNG** o **Crear video**. Cuando el archivo esté listo, pulsa **Guardar** o cierra el panel y usa **Ctrl + S** para elegir la carpeta.

La exportación de video usa MP4 o WebM según el equipo. Para reproducirlo como fondo de escritorio necesitas una aplicación de fondos animados. La opción de aplicar directamente el fondo está disponible en Android.

El [flujo de Windows](.github/workflows/windows.yml) abre el ejecutable y comprueba que pueda exportar e importar PNG y video a 1280 × 720. Quedan por probar manualmente los diálogos de archivos y el rendimiento en distintos equipos.

## Linux x86-64 · Pendiente de prueba manual

[Notas de la versión y sumas SHA-256](https://github.com/caeruleum01/-ASCII-Studio/releases/tag/linux-v2.0.1-preview.1)

Los dos paquetes contienen el mismo editor e incluyen Electron. Están dirigidos a escritorios Linux de 64 bits con procesador Intel o AMD. Elige un solo formato.

**AppImage** — Descarga el archivo, abre una terminal en la carpeta de descarga y ejecuta como usuario normal

```bash
chmod +x ASCII-Studio-Linux-x86_64.AppImage
./ASCII-Studio-Linux-x86_64.AppImage
```

**tar.gz** — Si tu equipo no puede montar el AppImage o falta FUSE, extrae el archivo completo. Abre la carpeta extraída y ejecuta `./ascii-studio`. Conserva el resto de archivos junto al ejecutable.

Pulsa **Ctrl + O** para importar, **Espacio** para pausar y **Exportar** para crear un archivo. Usa **Guardar** o cierra el panel y pulsa **Ctrl + S** para guardar el último resultado. Para mostrar un video como fondo necesitas un complemento o reproductor compatible con tu escritorio.

| Distribución | Estado |
| --- | --- |
| Fedora | Pendiente de prueba |
| Arch Linux | Pendiente de prueba |
| Ubuntu 22.04 | Exportación e importación verificadas en pantalla virtual. Pendiente de prueba manual. |

El [flujo de Linux](.github/workflows/linux.yml) abre el contenido extraído del AppImage y del tar.gz en Ubuntu 22.04 con pantalla virtual. Comprueba la exportación e importación de PNG y video a 1280 × 720. Durante la prueba la pantalla virtual registró errores gráficos, aunque ambas exportaciones terminaron correctamente. Quedan pendientes las pruebas del montaje con FUSE, los diálogos de archivos y las sesiones Wayland.

## Versión para navegador

Descarga [index.html](https://github.com/caeruleum01/-ASCII-Studio/raw/refs/heads/main/index.html) y ábrelo en un navegador moderno compatible con Canvas y WebCodecs o WebP. Funciona sin servidor.

## Desarrollo

| Plataforma | Estado de la compilación |
| --- | --- |
| Android | [![Estado de android](https://img.shields.io/github/actions/workflow/status/caeruleum01/-ASCII-Studio/android.yml?branch=main&label=Compilaci%C3%B3n&style=flat-square)](https://github.com/caeruleum01/-ASCII-Studio/actions/workflows/android.yml) |
| Windows | [![Estado de windows](https://img.shields.io/github/actions/workflow/status/caeruleum01/-ASCII-Studio/windows.yml?branch=main&label=Compilaci%C3%B3n&style=flat-square)](https://github.com/caeruleum01/-ASCII-Studio/actions/workflows/windows.yml) |
| Linux | [![Estado de linux](https://img.shields.io/github/actions/workflow/status/caeruleum01/-ASCII-Studio/linux.yml?branch=main&label=Compilaci%C3%B3n&style=flat-square)](https://github.com/caeruleum01/-ASCII-Studio/actions/workflows/linux.yml) |

Las insignias indican el resultado de las tareas automáticas. Las pruebas manuales pendientes se detallan en cada plataforma.

El [generador de la galería](docs/galeria.cjs) usa el editor del proyecto en Chrome. La portada y las imágenes de ejemplo se guardan en `docs`, fuera de las aplicaciones.

### Compilación de Windows

Con el SDK de .NET 8 en Windows, ejecuta `dotnet publish windows/Studio.csproj -c Release -o dist` desde la raíz del proyecto. El ejecutable se genera en `dist`.

### Compilación de Android

El [flujo de Android](.github/workflows/android.yml) usa JDK 17, Android SDK 35 y Build Tools 35.0.0. Comprueba la firma del APK y la exportación de imágenes y videos en Chromium. Cada compilación genera su propia clave y se guarda en Actions. Los APK publicados en Releases se conservan por separado.

Para publicar desde Actions, indica la etiqueta de versión y sus cambios al ejecutar el flujo manualmente. Deja la etiqueta en blanco para compilar sin publicar.

### Compilación de Linux

El [flujo de Linux](.github/workflows/linux.yml) prepara el editor con Electron y genera los paquetes AppImage y tar.gz. Los pasos de compilación y verificación están en ese archivo.

## Licencia

El código se distribuye bajo la [licencia MIT](LICENSE). Puedes usarlo, modificarlo y redistribuirlo, incluso en proyectos comerciales, conservando el aviso de autoría y la licencia en las copias o partes sustanciales del software. Se ofrece sin garantía.

El logo y la ilustración lunar se generaron para este proyecto con ayuda de IA. Las tres conversiones de la galería son exportaciones de ASCII Studio.
