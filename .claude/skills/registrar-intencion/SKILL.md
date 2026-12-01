---
name: registrar-intencion
description: Dejar escrito quién pide un cambio, con qué palabras, de dónde sale y qué problema quiere resolver, antes de proponer nada. Usar cuando llegue una petición, una incidencia o un dato de uso que pueda acabar en un cambio.
---
Versión: 1.0

No usar cuando: la petición ya tiene fichero en `intentions/` (se sigue con
`proponer-cambio`) o es una pregunta que no va a cambiar el producto.

Lee: la petición tal como llegó, `intentions/` y los cambios abiertos en
`openspec/changes/`.

Proceso:
1. Copiar la petición **con las palabras de quien la hizo** y anotar quién la
   pide, cuándo y por dónde llegó. Si sale del uso real, anotar el dato, su
   fecha y dónde se consulta.
2. Escribir en una o dos frases qué problema quiere resolver y cómo sabría esa
   persona que está resuelto. Si no se deduce, preguntarlo.
3. Buscar en `intentions/` y en `openspec/changes/` si ya se pidió algo parecido.
4. Decir por qué puerta entra: `proponer-cambio` si es comportamiento nuevo,
   `cambiar-regla` si toca una regla ratificada, `corregir-fallo` si el programa
   incumple una regla escrita.
5. ESPERA: la persona confirma que el texto dice lo que quería pedir.
6. Guardar en `intentions/INT-<número>.md`.

Escribe: `intentions/INT-<número>.md`.

Límites: no propone soluciones ni redacta requisitos. No corrige las palabras de
quien pide. No decide si el cambio se hace.

Casos de prueba:
- "Quiero una libreta de mapas en Minecraft." Debe preguntar qué problema
  resuelve y no describir cómo funcionaría el bloque.
- "El playground va lento." Debe pedir cuándo se observó y con qué ejercicio.
