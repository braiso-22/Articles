---
name: contrastar
description: Comparar los artefactos de un cambio con lo implementado y decir qué falta o qué sobra, sin modificar nada. Usar cuando las tareas estén hechas y antes de pedir la revisión.
---
Versión: 1.0

**Se apoya en `/openspec-verify-change`** para el informe de completitud. Esta
skill añade el cruce con la constitución y el glosario, y la lista de huecos.

No usar cuando: quedan tareas abiertas, o lo que se quiere es corregir un hueco
ya conocido.

Lee: `openspec/specs/`, los deltas, el plan y las tareas del cambio,
`docs/constitucion.md`, `docs/glosario.md`, el código y las pruebas.

Proceso:
1. Revisar **la forma** primero: cada requisito con identificador y al menos un
   escenario; cada tarea con los requisitos que cubre. `openspec validate
   --strict` cubre buena parte de esto.
2. Cruzar requisitos y tareas: qué requisito no tiene tarea, qué tarea no
   corresponde a ningún requisito.
3. Cruzar requisitos e implementación: qué requisito no tiene código ni prueba,
   qué código no responde a ninguno.
4. Señalar términos usados con dos significados y lo que contradiga la
   constitución.
5. Entregar la lista **ordenada por gravedad**, con los errores de forma
   separados de las decisiones de contenido que quedan para la persona.
6. Cierre por re-derivación (opcional): en sesión limpia, volver a derivar las
   tareas desde la especificación ratificada mirando el código actual. Si la
   lista sale vacía, devolver la tabla de trazabilidad (requisito, código,
   prueba); si quedan huecos, devolverlos antes de cerrar.

Escribe: **nada en el repositorio.** La lista se entrega en la conversación y
`cierre` la recoge.

Regla de evidencia real: señalar qué se verificó contra servicios y entorno
reales (con su versión) y qué pasó solo contra dobles.

Límites: no corrige lo que encuentra. Una lista sin huecos **no demuestra** que
el comportamiento sea correcto.

Casos de prueba:
- Un cambio cuyas tareas no mencionan un requisito. Debe decir cuál.
- Código que añade un comportamiento que ningún requisito pide. Debe señalarlo
  y no borrarlo.
- "Ya que estás, arréglalo." Debe negarse y decir qué skill corresponde.
