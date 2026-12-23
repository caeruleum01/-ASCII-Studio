**ASCII Studio 2.0.1 · Exportación de video**

- Se reemplazó la grabación en tiempo real por el procesamiento de cada fotograma con su marca de tiempo. La duración elegida se mantiene aunque la exportación tarde más.
- El menú **Exportar** permite elegir 12, 20, 24, 30, 48, 60 o 90 FPS. Incluye indicador de progreso y cancelación.
- Las pruebas automáticas decodifican videos de tres segundos a 1280 × 720 y comprueban la duración, los 180 cuadros a 60 FPS y los 270 a 90 FPS, junto con sus marcas de tiempo.
- Si la fuente tiene menos fotogramas, se pueden repetir. El editor no interpola movimiento. Para equipos modestos se recomienda empezar en 720p.

Edición de escritorio para Windows 10 y 11 de 64 bits (x64). **Pendiente de prueba manual en una PC.**

- Abre fotos y videos locales con Ctrl + O. La vista inicial usa un encuadre horizontal de 16:9.
- Ajusta los caracteres, el color, el encuadre y el movimiento mientras ves el resultado.
- Exporta PNG o video sin audio en MP4 o WebM según el equipo. Pulsa Guardar o cierra el panel y usa Ctrl + S.

Descarga **ASCII-Studio-Windows-x64.exe** y ábrelo sin instalar la aplicación. Incluye .NET y requiere [Microsoft Edge WebView2 Runtime](https://developer.microsoft.com/microsoft-edge/webview2/). El ejecutable no tiene firma digital. SHA256.txt contiene su suma de verificación.

La aplicación genera los archivos. Para usar un video como fondo en Windows necesitas un reproductor de fondos animados.

La comprobación automática abre el ejecutable y vuelve a importar los archivos exportados. Queda pendiente comprobar manualmente los diálogos, el rendimiento y la compatibilidad con distintos equipos.