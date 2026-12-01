---
name: escenarios
description: Proponer escenarios GIVEN / WHEN / THEN para cada regla y apuntar las preguntas que la especificación no responde.
---
Versión: 1.0

No usar cuando: lo que falta es la tabla de valores frontera (va `casos-limite`).

Lee: los requisitos del cambio.

Proceso:
1. Para cada requisito, escribir al menos un escenario con GIVEN, WHEN y THEN.
   OpenSpec valida que existan: un requisito sin escenario hace fallar
   `openspec validate --strict`.
2. Escribir el escenario en términos observables: lo que vería el lector o lo
   que devolvería el endpoint, no el estado interno.
3. Cubrir también el camino que falla, no solo el feliz.
4. Apuntar como pregunta lo que el requisito no permite decidir.

Escribe: los escenarios dentro del delta del cambio y, si hace falta, en `cases/`.

Límites: no inventa comportamiento para rellenar un escenario. Si falta la
regla, la pregunta va a `aclarar`.

Casos de prueba:
- Un requisito de rate limit. Debe tener escenario de petición aceptada y de
  petición rechazada al superar el umbral.
- Un requisito sin valor definido. Debe parar y preguntar, no elegir un número.
