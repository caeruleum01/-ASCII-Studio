## Novedades de la Beta 3

Instala **ASCII-Studio-3-beta3.apk** en Android 10 o superior. Aparece como **ASCII Studio 3 β3**. Convive con las versiones anteriores y tiene su propia galería.

### Video interactivo

1. En **Editor** importa un video local. Recomendamos un MP4 H.264 vertical.
2. Abre **Interactivo**. Verás el video convertido a caracteres en bucle y sin audio. Elige uno de los 12 efectos y desliza el dedo. El video en vivo usa su proporción y colores de origen con una cuadrícula automática. **Fotograma** captura una imagen fija con los ajustes del editor. **Usar editor** vuelve al video.
3. Pulsa **Aplicar fondo** y confirma en Android. Prueba sobre una zona libre del escritorio. Algunos lanzadores reservan gestos. El video vuelve a empezar cuando regresas al escritorio después de ocultarlo.

### Fondos infinitos

En **Galería** elige Aurora, Espiral solar o Jardín de luz. Se generan en tiempo real sin archivo de video. Puedes cambiar su reacción táctil y guardar el proyecto con el generador.

### Archivos y límites

- Android conserva el permiso de lectura del video seleccionado al aplicar. Mantenlo en el teléfono. Al sustituirlo por otra fuente se libera ese permiso. La app funciona sin permiso de Internet.
- Guardar una escena de video o exportarla como .asciistudio conserva **solo una captura ASCII** y sus ajustes. Esa imagen puede ser reconocible. Los proyectos anteriores se pueden importar. Exporta los que quieras conservar antes de desinstalar.
- Aplicar cambia la escena de esta beta incluso si cancelas el selector del sistema. Guarda primero tus cambios.
- La animación del fondo requiere OpenGL ES 3 y para video una textura externa compatible y un códec que Android pueda reproducir. Ante un fallo de inicialización se intenta mostrar la captura con Canvas. La vista previa puede funcionar aunque el fondo del sistema no admita el video.
- Recomendamos Equilibrado. Sin tocar, el dibujo animado se limita a 30 FPS y en ahorro de batería a 15. La reproducción se detiene al ocultar el fondo. El rendimiento real depende del dispositivo.
