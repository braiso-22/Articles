# Tasks

Nada de lo que sigue se ejecuta antes de la ratificación. La tarea 1 es la
ratificación misma.

## 1. Ratificar, requisito a requisito

Todo esto se hace en `ratificacion.md`, que ya lleva los 25 requisitos con su
etiqueta de origen y las seis preguntas. **En sesión distinta** de la que
escribió los deltas, como pide la constitución, y leyendo el diff de la revisión
que el acta nombra, no estas notas.

- [ ] 1.1 Confirmar las cuatro intenciones: que el texto dice lo que se quería
      pedir.
- [ ] 1.2 Decidir FR-001 a FR-017 y FR-101 a FR-108, uno a uno. Las marcadas
      **[inferencia]** —FR-009 y la mitad de FR-010— no las sostiene ninguna
      prueba: aceptarlas obliga a escribirla.
- [ ] 1.3 Responder las seis preguntas, o dejarlas marcadas
      `[NECESITA ACLARACIÓN]` con la pregunta concreta.
- [ ] 1.4 Anotar en `ratificacion.md` quién ratifica, la fecha y el commit
      exacto, y copiar el resultado a `proposal.md`.

## 2. Rescatar el porqué antes de borrar nada

- [ ] 2.1 ADR: por qué el servidor es un proxy que inyecta los tests, en vez del
      mecanismo `hidden-dependency` del widget, que los deja visibles en el HTML.
      Sale del apartado «Hotspots resueltos» de la spec del playground.
- [ ] 2.2 ADR: por qué Astro puro sin islas de UI, y por qué se reemplazó
      `app/webApp` en sitio en vez de crear un módulo nuevo.
- [ ] 2.3 ADR: por qué pnpm y no npm. Se decidió durante la ejecución, no antes,
      y el motivo —el alias de la máquina y el soporte de workspaces— está hoy
      en `CLAUDE.md` como regla sin su razón.
- [ ] 2.4 ADR: por qué el contenido vive en `content/articles/` en la raíz del
      repositorio y no dentro de `app/webApp/src/`.
- [ ] 2.5 Comprobar que ninguna decisión de las cuatro specs de
      `docs/superpowers/specs/` se queda sin ADR, sin requisito y sin intención.
      Lo que sobreviva a esa criba es lo único que se puede borrar sin pérdida.

## 3. Incorporar

- [ ] 3.1 Llevar a `openspec/specs/playground/` y `openspec/specs/contenido/`
      **solo lo ratificado**, con `incorporar-cambio`, retirando de cada
      requisito su marca de origen: en la especificación vigente todo es norma,
      y la trazabilidad se queda en el expediente archivado.
- [ ] 3.2 Anotar en `dientes.yaml` las reglas ratificadas que ya tienen prueba
      que las vigila, con el nombre exacto de la prueba. Candidatas directas:
      FR-002 (los tests ocultos no salen), FR-005, FR-007 y FR-008.
- [ ] 3.3 Comprobar, por cada diente anotado, que su prueba **falla** si se rompe
      la regla. Un diente que no muerde no es un diente.
- [ ] 3.4 Pasar `openspec validate --strict`.

## 4. Retirar lo viejo

- [ ] 4.1 Borrar `docs/superpowers/`. Los planes ya se fueron en este cambio; lo
      que queda son las cuatro specs, cuyo contenido estará en los ADR, en los
      requisitos ratificados y en `INT-001` a `INT-003`.
- [ ] 4.2 Dejar como está la línea 129 de
      `docs/sdd/2026-12-01-lectura-del-libro-sdd.md`. Es un documento fechado que
      describe cómo estaba el repositorio ese día; corregirlo sería falsearlo.

## 5. Abrir lo que este cambio no arregla

- [ ] 5.1 Intención para A-1, el límite de tamaño que mezcla bytes y caracteres.
- [ ] 5.2 Intención para A-2, las respuestas de error en texto plano.
- [ ] 5.3 Intención para A-3, la serie a medio traducir que desaparece del
      índice sin avisar. Depende de la respuesta a la pregunta 1 de `contenido`.
