# Guía de Uso - Búsqueda de Ruta A*

El programa ha sido desarrollado en **Java** utilizando la biblioteca Swing para la interfaz gráfica que cumple con todos los requisitos de colores y movimientos limitados a horizontales/verticales.

## Cómo ejecutarlo

1. Abre el archivo `run.bat` que he generado en esta carpeta (haciendo doble clic). Esto abrirá la interfaz del programa.
2. Como alternativa, puedes ejecutar desde una terminal (estando en este mismo directorio):
   ```bash
   javac AStarGridApp.java
   java AStarGridApp
   ```

## Cómo usar el programa (Búsqueda A*)

1. **Selección de Modo:** En la parte inferior de la ventana, usa el menú desplegable (ComboBox) para elegir tu herramienta de diseño:
   - **Colocar Bloqueo (Negro):** Haz clic o mantén presionado el ratón y arrastra sobre la cuadrícula para dibujar paredes/bloqueos (cuadros negros).
   - **Borrar Bloqueo (Blanco):** Haz clic y arrastra para limpiar obstáculos y recuperar los cuadros libres (blancos).
   - **Inicio (Azul):** Haz clic en un cuadro libre para reubicar el punto de partida (azul).
   - **Destino (Rojo):** Haz clic en un cuadro libre para reubicar el punto de destino (rojo).

2. **Acciones:**
   - **Buscar Ruta (A*):** Calcula el camino más óptimo (sin usar diagonales).
     - Si la ruta llega a su destino (hay solución libre), se mostrará de color **verde**.
     - Si el destino está encapsulado/bloqueado, la ruta calculará el camino hacia el cuadro que *minimiza la distancia* al destino (el más cercano posible mediante heurística) y se trazará de color **amarillo**.
   - **Limpiar Ruta:** Borra la ruta pintada, conservando los bloqueos, inicio y fin creados por ti. (Nota: al editar la pantalla, la ruta se limpia automáticamente).
   - **Reiniciar Cuadrícula:** Borra los bloqueos y regresa el inicio y destino a las esquinas.

## Para tu reporte (Evidencia)

Te recomiendo recrear estos escenarios para generar las capturas de imagen de tu documento:
1. Crea un escenario complejo pero transitable, busca la ruta y toma una captura de la pantalla mostrando el camino **verde**.
2. Encierra el nodo destino (rojo) usando bloques negros de tal forma que no exista un camino en lo absoluto hacia el. Presiona buscar, y toma una captura del programa trazando el camino **amarillo** hasta el cuadro más cercano a ese encierro.
