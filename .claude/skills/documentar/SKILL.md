---
name: documentar
description: Poner al día la documentación para quien usa, quien mantiene y quien decide, a partir de lo que el cambio ha hecho de verdad.
---
Versión: 1.0

Lee: el cambio, sus requisitos y la documentación existente (`README.md`,
`docs/`, y el contenido público si el cambio afecta al lector).

Proceso:
1. Comprobar **cada afirmación contra el programa**, no contra el plan.
2. Actualizar lo que use quien lee el blog, si el cambio le afecta.
3. Actualizar lo que use quien mantiene: cómo se arranca, cómo se prueba, qué
   variables de entorno hacen falta.
4. Si el cambio no necesita documentación, el commit lleva una línea
   `Sin-documentación: <motivo>`.
5. Citar qué documentos han cambiado, para que `cierre` los recoja.

Escribe: los documentos afectados.

Límites: no inventa comportamiento. Si una afirmación no se puede comprobar
ejecutando, se marca como pendiente.

Casos de prueba:
- Una variable de entorno nueva en el `:server`. Debe aparecer en el README con
  su valor por defecto.
- Un refactor interno. Debe proponer `Sin-documentación:` con su motivo.
