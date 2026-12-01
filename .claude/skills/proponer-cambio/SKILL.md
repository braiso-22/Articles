---
name: proponer-cambio
description: Preparar un cambio como propuesta aislada, con su motivo, su alcance y sus deltas, sin tocar la especificación vigente. Usar al empezar cualquier cambio que modifique el comportamiento.
---
Versión: 1.0

**Esta skill se apoya en OpenSpec.** La mecánica de crear la carpeta, el
`proposal.md`, las tareas y los deltas la hace `/openspec-propose`. Lo que
añade esta skill es la clasificación previa y el registro de la ratificación,
que OpenSpec no cubre.

No usar cuando: el cambio respeta el comportamiento y los requisitos vigentes y
lo has comprobado. En ese caso va en un solo commit con sus pruebas y la línea
`Sin-especificación: <motivo>`. Tampoco cuando la petición no está todavía en
`intentions/`; antes va `registrar-intencion`.

Lee: la intención en `intentions/`, los requisitos de `openspec/specs/` sobre la
misma capacidad, los cambios abiertos y `docs/aprendizajes.md`.

Proceso:
1. **Clasificar el cambio.** ¿Toca comportamiento acordado? Si toca los tests
   ocultos, los límites del servidor o el contrato del playground, la
   especificación cambia primero y la revisa una persona.
2. Lanzar `/openspec-propose <nombre>` para crear el cambio y sus deltas.
3. Revisar que cada requisito del delta lleve identificador y **al menos un
   escenario**, y que los modificados traigan el requisito completo.
4. Enlazar desde `proposal.md` los ADR y las propuestas de las que depende.
5. ESPERA: una persona revisa si el motivo y el alcance están bien recogidos.
6. ESPERA: **en sesión distinta de la que escribió el delta**, quien tenga
   autoridad lo ratifica o pide cambios. Anotar identidad, fecha y **la revisión
   exacta ratificada** (commit) en `proposal.md`.

Escribe: `openspec/changes/<nombre>/`. **No modifica `openspec/specs/`.**

Regla contra el "ya que estás": si durante el cambio aparecen peticiones
adicionales, se registran aparte como intención nueva, no se amplía el delta.

Límites: no rebaja el tipo del cambio ni toca la especificación vigente.

Casos de prueba:
- "Añade bloqueo por países al playground." Debe crear el cambio con el
  requisito añadido y sus escenarios, sin editar `openspec/specs/`.
- "Cambia el color de un enlace del blog." Debe comprobar contraste y
  accesibilidad y, si pasa, entregarlo en un commit con `Sin-especificación:`.
