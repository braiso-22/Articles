---
name: planificar
description: Contrastar el plan con la constitución, guardarlo en la carpeta del cambio y dividirlo en tareas que anotan los requisitos que cubren.
---
Versión: 1.0

No usar cuando: los deltas no están ratificados todavía.

Lee: los deltas, `docs/constitucion.md`, `adr/` y `docs/aprendizajes.md`.

Proceso:
1. Comprobar que **los deltas están ratificados** y que la revisión anotada
   coincide con el fichero actual. Si cambió después de ratificar, parar.
2. Contrastar el plan con cada principio de la constitución. Si lo contradice,
   se discute el principio antes de implementar.
3. Dividir en tareas pequeñas; **cada tarea anota los requisitos que cubre**.
4. Ordenar: primero la prueba que falla, después el código.
5. Marcar qué tareas son independientes y podrían ir en paralelo.
6. Línea base limpia: al implementar se lee **solo** lo ratificado. Si aparece
   un vacío o una contradicción, no se parchea el código ni se edita la spec:
   se marca **bloqueada solo esa tarea**, con las líneas afectadas, la prueba
   que falla y las opciones, y se sigue con las demás.

Escribe: el plan y las tareas en la carpeta del cambio.

Límites: no escribe código. No amplía el alcance del delta ratificado.

Casos de prueba:
- Un delta ratificado hace dos días y editado ayer. Debe parar y pedir nueva
  ratificación.
- Un plan que incumple el principio del sitio estático. Debe señalarlo.
