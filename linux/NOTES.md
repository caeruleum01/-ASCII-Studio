**ASCII Studio 2.0.1 · Exportación de video**

- Se reemplazó la grabación en tiempo real por el procesamiento de cada fotograma con su marca de tiempo. La duración elegida se mantiene aunque la exportación tarde más.
- El menú **Exportar** permite elegir 12, 20, 24, 30, 48, 60 o 90 FPS. Incluye indicador de progreso y cancelación.
- Las pruebas automáticas decodifican videos de tres segundos a 1280 × 720 y comprueban la duración, los 180 cuadros a 60 FPS y los 270 a 90 FPS, junto con sus marcas de tiempo.
- Si la fuente tiene menos fotogramas, se pueden repetir. El editor no interpola movimiento. Para equipos modestos se recomienda empezar en 720p.

**Linux x86-64 · Versión preliminar, pendiente de prueba manual.**

Editor local con vista previa, controles de color, detalle y encuadre. Importa fotos o videos con Ctrl + O y pulsa Guardar en el panel de exportación. Exporta PNG o video sin audio. La aplicación crea el archivo y el entorno de escritorio se encarga de mostrarlo como fondo.

- **AppImage** — Dale permiso de ejecución y ábrelo como usuario normal.
- **tar.gz** — Extrae la carpeta completa y ejecuta `ascii-studio` desde ella si prefieres evitar el montaje del AppImage.
- **SHA256SUMS** — Sumas de verificación de ambos archivos.

| Distribución | Estado |
| --- | --- |
| Fedora | Pendiente de prueba |
| Arch Linux | Pendiente de prueba |
| Ubuntu 22.04 | Exportación e importación verificadas en pantalla virtual. Pendiente de prueba manual. |

Queda pendiente comprobar ambos paquetes en equipos físicos y en sesiones Wayland.