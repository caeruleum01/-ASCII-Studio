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
