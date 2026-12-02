# Proyecto: Articles

Blog, porfolio y cajón de sastre de Brais. Monorepo con tres piezas:

- **Front**: `app/webApp`, sitio Astro estático, bilingüe ES/EN.
- **Compartido**: `app/sharedLogic`, `app/sharedUI`, `core` (Kotlin
  Multiplatform), más `androidApp`, `desktopApp` e `iosApp`.

No hay back. El `:server` de Ktor que hacía de proxy del playground de Kotlin se
retiró el 2026-12-02; el porqué está en `intentions/INT-005.md`.

**El sitio no depende de Kotlin.** `app/webApp` soltó la dependencia de
`sharedLogic` el 2026-12-02 (`intentions/INT-008.md`) porque no la importaba
nadie y obligaba a pasar por Gradle para construir un blog estático. Los módulos
KMP siguen ahí; el sitio ya no los necesita.

## Dónde está cada cosa

- `docs/constitucion.md`: principios que todo plan debe respetar. Léela al empezar.
- `docs/glosario.md`: términos del dominio; usa esos mismos nombres.
- `docs/plantillas/`: formatos de requisito, delta, ADR, casos y cierre.
- `docs/relevo.md`: estado del trabajo entre sesiones. **Léelo al empezar la sesión.**
- `docs/definicion-de-listo.md`: condiciones para empezar un cambio.
- `docs/guia-de-pruebas.md`: cómo se escribe y se protege cada prueba.
- `docs/seguridad.md`: riesgos que sigue el proyecto y política de excepciones.
- `docs/aprendizajes.md`: hallazgos del proyecto, con su fuente.
- `docs/consumo.md`: registro de tiempo y tokens por sesión.
- `docs/sdd/`: de dónde sale esta forma de trabajar.
- `openspec/specs/`: **especificación vigente** por capacidad. Manda sobre el código.
- `openspec/changes/`: propuestas en curso, con sus deltas.
- `intentions/`: por qué se pidió cada cambio.
- `cases/`: tablas de casos ratificados.
- `adr/`: decisiones de arquitectura y sus motivos.
- `dientes.yaml`: inventario de reglas ratificadas y la prueba que vigila cada una.
- `scripts/`: comprobaciones propias que ejecuta la CI.
- `desechables/`: ficheros auxiliares de usar y tirar; se puede borrar entera.
- `content/articles/`: los artículos, en `es/` y `en/`, con su `series.json`.

## Reglas que valen siempre

- **`npm` aquí es `pnpm`** (la shell lo tiene aliasado). Usa `pnpm` explícitamente.
- Los módulos KMP se construyen con Gradle.
- Front: `pnpm --filter webApp build` y `pnpm --filter webApp test`.
- Escribe cada requisito con identificador (`FR-NNN`) y plantilla EARS.
- **Todo artículo va en ES y EN**, con su `series.json` y las imágenes
  compartidas en la raíz de la carpeta del artículo.
- Identificadores de código y de contratos en inglés; prosa, comentarios y
  documentos en español.
- Ninguna dependencia nueva sin un ADR en `adr/`.
- No añadas nada que no esté en un requisito acordado. Si se te ocurre una
  mejora, anótala como intención en `intentions/`.
- Antes de empezar un cambio, comprueba `docs/definicion-de-listo.md`.
- Antes de escribir pruebas, sigue `docs/guia-de-pruebas.md`.
- Ejecuta las pruebas antes de dar un cambio por terminado.
- Si un commit cambia `app/` o `core/` sin tocar `openspec/`, `cases/` o `adr/`,
  explica por qué en una línea `Sin-especificacion: <motivo>` del mensaje.
  **Sin tilde**: `scripts/spec-y-codigo.sh` busca `[oó]` dentro de una clase de
  caracteres y, con el locale sin definir —como corre aquí y en la CI—, la `ó`
  son dos bytes y el patrón no casa. Anotar una intención **no** cuenta como
  tocar la especificación: una intención es el porqué, no un acuerdo.
- Si un commit **borra un fichero de prueba**, explica por qué en una línea
  `Bajas-de-prueba: <motivo>` del mensaje. Sin ella, la CI lo rechaza.
- Al terminar cada tarea, actualiza `docs/relevo.md` y haz commit.
- **Una sesión nueva por tarea.** Arrastrar la conversación anterior multiplica
  el coste sin aportar nada (ver `docs/sdd/`).
- Si no encuentras respaldo en estos ficheros, dilo y pregunta.
- Si un cambio que te pido altera estas reglas, pregúntame si las actualizamos.
- Antes de lanzar un subagente, di para qué lo necesitas y con qué herramientas.

## Cómo se trabaja un cambio

La especificación vigente vive en `openspec/specs/`. Ningún cambio la toca
directamente: se propone en `openspec/changes/<nombre>/` como delta, se
ratifica, se implementa y solo entonces se incorpora.

Las skills de `.claude/skills/` cubren cada momento del recorrido;
`docs/sdd/cuando-usar-cada-skill.md` dice cuál toca. Las que escriben en
`openspec/specs/`, en una prueba del inventario o en una regla ratificada se
detienen en una línea **ESPERA** hasta que una persona apruebe.
