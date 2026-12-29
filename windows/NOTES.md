## ASCII Studio 3.0 para Windows · Beta 1

Descarga **ASCII-Studio-Windows-x64.exe** para Windows 10 u 11 de 64 bits. Incluye .NET y requiere [Microsoft Edge WebView2 Runtime](https://developer.microsoft.com/microsoft-edge/webview2/). El ejecutable es portátil y carece de firma digital. Se incluye SHA256.txt para verificar la descarga.

### Cómo usarlo

1. En **Galería**, elige uno de los tres fondos generativos o una de las ocho plantillas. También puedes importar una imagen o video local con **Ctrl + O** y pulsar **Interactivo**.
2. Mueve el ratón sobre la vista previa y elige entre 12 efectos. Ajusta fuerza, radio y retorno. Prueba **Ampliar** y vuelve con **Esc**.
3. Pulsa **Usar de fondo**. La aplicación permanece abierta y muestra la escena detrás de los iconos del monitor principal. Mueve el ratón por el escritorio para interactuar.
4. En el área de notificaciones, junto al reloj o dentro de los iconos ocultos, haz doble clic en ASCII Studio para recuperar el editor. El botón derecho permite pausar, reanudar o salir. Al salir se retira la escena. No se configura el inicio automático.

### Cambios y límites

- La edición de Windows incorpora un visor de escritorio experimental y un diseño horizontal. Usa Canvas en WebView2. La integración depende de la capa WorkerW de Explorer, que puede cambiar entre versiones. Si no encuentra una capa compatible, el editor se mantiene disponible. Queda pendiente probar esta integración en equipos físicos.
- Los videos interactivos se reproducen en bucle sin audio con sus colores de origen. Ajusta Luz de video si la imagen queda demasiado oscura. Puedes elegir Fotograma para usar el resultado fijo del editor. Al guardar un video como escena se conserva una captura.
- Guarda proyectos .asciistudio con **Ctrl + S** en Interactivo. Para intercambiarlos con Android usa **Galería → Abrir proyecto**. Las escenas contienen colores y caracteres que pueden revelar la imagen de origen.
- El editor mantiene la exportación de PNG y video hasta 90 FPS. El rendimiento del fondo depende del equipo. Para empezar recomendamos Equilibrado.
- Las pruebas automáticas ejercitan el ejecutable, el visor sobre una ventana de prueba, las coordenadas simuladas del ratón, los efectos, la galería y la exportación a 60 y 90 FPS.