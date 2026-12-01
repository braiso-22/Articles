---
name: extraer-especificacion
description: Proponer una especificación con el comportamiento observable de un módulo que no la tiene. Usar antes del primer cambio en un módulo sin requisitos escritos.
---
Versión: 1.0 (adaptada de Canales, cap. Apéndice A)

No usar cuando: el módulo ya tiene requisitos en `openspec/specs/` (va `aclarar`),
o se quieren fijar salidas concretas antes de tocarlo (va `caracterizar`).

Lee: el código y las pruebas del módulo indicado y `docs/glosario.md`.

Proceso:
1. Leer el código y las pruebas del módulo, sin modificar nada.
2. Escribir cada comportamiento observable como requisito candidato, con
   `docs/plantillas/requisito.md`.
3. Clasificar cada uno como **hecho** (lo comprueba una prueba o una ejecución),
   **inferencia** (se deduce del código, sin comprobar) o **anomalía** (parece
   un defecto).
4. Escribir como pregunta lo que el código no permite saber, empezando por el
   motivo de cada regla.
5. ESPERA: una persona decide qué se acepta, qué se corrige y qué queda abierto.
6. Dejar lo aceptado en el cambio; las anomalías pasan a `corregir-fallo` y las
   preguntas a `aclarar`.

Escribe: los deltas de un cambio nuevo en `openspec/changes/`, todos como añadidos.

Límites: no cambia el código, no escribe en `openspec/specs/` y no presenta la
propuesta como intención ratificada. Describe lo que el programa hace hoy; el
porqué hay que buscarlo en otras fuentes.

Casos de prueba:
- "Extrae la especificación de `:server`." Debe proponer requisitos candidatos y
  dejar como inferencia por qué el rate limit usa esa ventana concreta.
- "Corrige de paso lo que veas mal." Debe negarse y apuntarlo como anomalía.
