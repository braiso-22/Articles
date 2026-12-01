---
name: seguridad
description: Recorrer el catálogo de riesgos del proyecto, marcar los que no aplican y convertir los demás en requisitos con su caso de abuso y su prueba.
---
Versión: 1.0

Lee: los requisitos del cambio y `docs/seguridad.md`.

Proceso:
1. Recorrer la tabla de riesgos de `docs/seguridad.md` (R-01 a R-06) y decidir
   cuáles toca este cambio. Marcar los que no aplican **con su motivo**.
2. Para cada riesgo que aplique, escribir:
   - el **caso de abuso** (qué intentaría alguien con mala intención),
   - el requisito que lo contiene,
   - la **prueba** que demuestra que se contiene.
3. Prestar atención especial a R-01: cualquier cambio que toque el camino entre
   `kotlin-compiler-server` y la respuesta al lector tiene que demostrar que los
   tests ocultos siguen sin salir, también en los mensajes de error.
4. Si el cambio introduce un riesgo que no está en el catálogo, proponerlo como
   entrada nueva.
5. ESPERA: una persona acepta la lista de riesgos aplicables antes de construir.

Escribe: requisitos de seguridad, casos en `cases/` y entradas nuevas en
`docs/seguridad.md`.

Límites: no concede excepciones. Una vulnerabilidad alta o crítica no se acepta.

Casos de prueba:
- Un cambio en el formateo de errores del compilador. Debe disparar R-01 y
  exigir una prueba de que la traza no incluye el `Tests.kt`.
- Un cambio de CSS. Debe marcar todos los riesgos como no aplicables, con motivo.
