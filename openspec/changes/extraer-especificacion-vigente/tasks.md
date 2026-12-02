# Tasks

La tarea 1 es la ratificación misma. Lo que sigue a ella no se ejecuta antes.

## 1. Ratificar, requisito a requisito

Todo esto se anota en `ratificacion.md`. **En sesión distinta** de la que escribió
los deltas, como pide la constitución, y leyendo el diff, no estas notas.

- [x] 1.1 Confirmar las cuatro intenciones: que el texto dice lo que se quería
      pedir. Hecho el 2026-12-02. `INT-001` corregida en el acto; las otras tres
      confirmadas tal cual.
- [x] 1.2 Decidir los 17 requisitos de `playground`. **Ninguno entra:** se retira
      la capacidad entera. Ver `INT-005`.
- [x] 1.3 Decidir FR-101 a FR-108, uno a uno. **Entran siete; FR-106 queda
      fuera.** FR-101, FR-107 y FR-108 entran con prueba pendiente: sus etiquetas
      de origen no se sostuvieron.
- [x] 1.4 Responder las preguntas abiertas 4, 5 y 6. Respondidas las tres.
- [x] 1.5 Anotar en `ratificacion.md` quién ratifica, la fecha y la revisión.

## 2. Retirar el playground

- [x] 2.1 Borrar `server/`, `content/articles/playground-demo/` y
      `docker-compose.yml`; descolgar `:server` de `settings.gradle.kts` y el
      plugin de Ktor de `build.gradle.kts`.
- [ ] 2.2 ADR: por qué se retira el playground. Es una decisión de arquitectura,
      no un requisito: deja al proyecto sin backend y sin el riesgo que obligaba
      a los cuatro límites. Recoger también lo que se pierde, porque el *porqué*
      del diseño anterior —el proxy que inyecta los tests en vez del mecanismo
      `hidden-dependency` del widget, que los dejaba visibles en el HTML— no lo
      recupera nadie del historial.
- [x] 2.3 Repasado `docs/seguridad.md` (retirados R-01 a R-04),
      `docs/glosario.md` (retirados cinco términos), `docs/guia-de-pruebas.md` y
      `README.md`. Lo retirado queda nombrado con su fecha, no borrado en
      silencio, y ningún identificador se reutiliza.
- [x] 2.4 Limpiado lo inerte: fuera las entradas de Ktor y logback de
      `gradle/libs.versions.toml` —ningún módulo las usaba— y los permisos
      `Bash(./gradlew :server:*)` de `.claude/settings.json`. El hook
      `tras-editar.sh` ya no llama a `:server:test`.

## 3. Rescatar el porqué antes de borrar nada

- [ ] 3.1 ADR: por qué Astro puro sin islas de UI, y por qué se reemplazó
      `app/webApp` en sitio en vez de crear un módulo nuevo.
- [ ] 3.2 ADR: por qué pnpm y no npm. Se decidió durante la ejecución, no antes,
      y el motivo —el alias de la máquina y el soporte de workspaces— está hoy
      en `CLAUDE.md` como regla sin su razón.
- [ ] 3.3 ADR: por qué el contenido vive en `content/articles/` en la raíz del
      repositorio y no dentro de `app/webApp/src/`.
- [ ] 3.4 Comprobar que ninguna decisión de las cuatro specs de
      `docs/superpowers/specs/` se queda sin ADR, sin requisito y sin intención.
      Lo que sobreviva a esa criba es lo único que se puede borrar sin pérdida.

## 4. Escribir las tres pruebas que faltan

Las tres reglas entraron en la especificación sin nada que las vigile, a
sabiendas. Hasta que existan estas pruebas no se pueden anotar como dientes.

- [x] 4.0a FR-101: `src/lib/static-output.test.ts`. Comprueba que la
      configuración de Astro no declara salida de servidor ni adaptador, que es
      lo que la rompería. Muerde: con `output: 'server'` falla.
- [x] 4.0b FR-107: `src/lib/schemas.test.ts`. Los esquemas se sacaron de
      `content.config.ts` a `src/lib/schemas.ts` para poder cargarlos fuera de
      Astro; aquel fichero importa `astro:content`, que solo existe dentro.
      Muerde: relajando `order` o el bloque `en`, fallan tres.
- [x] 4.0c FR-108: `src/lib/i18n.test.ts`. La reserva se hizo **alcanzable**:
      `en` pasa a ser `Partial<Record<UiKey, string>>`, porque con las dos tablas
      exigiendo las mismas claves el `??` no se ejecutaba nunca. La prueba usa
      tablas propias, para no depender de que a la interfaz real le falte una
      traducción. Muerde: quitando la reserva, falla.

Comprobado en las tres que la prueba **falla** al romper la regla, como pide el
principio 9 y la tarea 5.3. El sitio sigue construyendo: 12 páginas.

## 5. Incorporar

- [x] 5.1 Llevados a `openspec/specs/contenido/spec.md` **solo los siete
      ratificados**, sin su marca de origen: en la especificación vigente todo es
      norma. FR-106 no entra, y el hueco en la numeración queda explicado en el
      propio fichero. Comprobado antes que el delta es **idéntico** a la revisión
      ratificada `453bb16`, como exige la skill `incorporar-cambio`.
- [x] 5.2 Anotados los **siete dientes** en `dientes.yaml`, con el nombre exacto
      del caso que vigila cada regla.
- [x] 5.3 Comprobado por mutación que **los siete muerden**: cada entrada lleva
      en `rompe_con` la rotura con la que se verificó. FR-106 no se anota, y
      tampoco por descuido: congelaría el defecto que `INT-006` viene a corregir.
- [x] 5.4 `openspec validate --all --strict` en verde, y el validador propio
      `scripts/dientes.sh` también.
- [ ] 5.5 El expediente **no se archiva todavía**: quedan los ADR (tarea 3) y la
      retirada de `docs/superpowers/` (tarea 6). Mientras siga abierto, el delta
      de `contenido` convive con la especificación vigente y `openspec` avisa de
      que archivar lo rechazaría por duplicado. Es lo esperado.

## 6. Retirar lo viejo

- [ ] 6.1 Borrar `docs/superpowers/`. Los planes ya se fueron en este cambio; lo
      que queda son las cuatro specs, cuyo contenido estará en los ADR, en los
      requisitos ratificados y en `INT-001` a `INT-003`. La del playground se
      borra sin trasladar más que lo que recoja el ADR 2.2.
- [ ] 6.2 Dejar como está la línea 129 de
      `docs/sdd/2026-12-01-lectura-del-libro-sdd.md`. Es un documento fechado que
      describe cómo estaba el repositorio ese día; corregirlo sería falsearlo.

## 7. Lo que sale de este cambio

- [x] 7.1 `INT-006`: la paridad ES/EN la hace cumplir la construcción. Es A-3,
      que al decidirse la pregunta 4 pasa de anomalía a fallo.
- [x] 7.2 `INT-007`: las etiquetas se traducen.
- [x] 7.3 **Las dos confirmadas el 2026-12-02.** `INT-006` se precisó al
      confirmarla: la comprobación es **página a página**, no serie a serie,
      porque FR-104 depende de que los nombres de fichero coincidan entre
      idiomas. Con eso queda resuelto el caso de la serie traducida a medias.
- [ ] 7.5 Abrirles su cambio. `INT-006` va por `corregir-fallo` e `INT-007` por
      `proponer-cambio`. Ninguna de las dos cuesta nada hoy: las dos series
      están emparejadas con nombres idénticos, y la migración de etiquetas son
      2 `series.json` y 8 páginas.
- [ ] 7.4 Volver a proponer FR-106 cuando `INT-006` esté hecha: el requisito se
      quedó fuera porque describía un índice que esconde lo que debería fallar.

A-1 (el límite de tamaño que mezclaba bytes y caracteres) y A-2 (las respuestas
de error en texto plano) se cayeron con el playground. No necesitan intención.
