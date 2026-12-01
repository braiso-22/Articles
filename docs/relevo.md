# Relevo

Estado del trabajo entre sesiones. **Léelo al empezar.** Lo escribe el agente al
terminar cada tarea, salvo la última sección, que la regenera un hook.

## Estado

Cambio activo: `extraer-especificacion-vigente`
Lo lleva: brais
Tarea activa: ratificar (tarea 1 del expediente)
Último commit con las pruebas en verde: — (este cambio no toca código)
Siguiente paso: abrir **sesión nueva** y rellenar
`openspec/changes/extraer-especificacion-vigente/ratificacion.md`, que lleva el
acta preparada sobre la revisión `453bb16`

## Pendiente de ratificar

- **Las cuatro intenciones.** `INT-001` (desplegar en Azure), `INT-002` (artículo
  del mod de Minecraft), `INT-003` (artículo de NTT Data) e `INT-004` (retirar
  superpowers). Cada una termina en ESPERA: confirmar que el texto dice lo que se
  quería pedir.
- **Los dos deltas de `extraer-especificacion-vigente`**, requisito a requisito.
  17 en `playground` y 8 en `contenido`. Los marcados **[inferencia]** —FR-009 y
  la mitad de FR-010— no los sostiene ninguna prueba: aceptarlos obliga a
  escribirla.
- **Seis preguntas abiertas**, en `design.md` del cambio. La primera toca el
  principio 4 de la constitución y conviene no dejarla abierta.

El acta está en `ratificacion.md` del cambio: índice de las cuatro intenciones,
los 25 requisitos con su etiqueta y las seis preguntas, con el hueco de quién,
cuándo y qué revisión se ratifica. **No la rellene la sesión que escribió los
deltas**, y quien la rellene que lea el diff, no el acta.

## Trampas conocidas

- `npm` está aliasado a `pnpm` en esta máquina, también en shells no
  interactivas. Usa `pnpm` explícitamente.
- El push a `origin` necesita la cuenta `braiso-22`; la URL del remoto ya la
  lleva y el token está en el llavero. No cambies la cuenta activa de `gh`.
- Las pruebas de integración contra `kotlin-compiler-server` necesitan el
  contenedor levantado (`docker compose up`). Van *gated* por eso.

## Para proponer al cerrar la tarea

Tres anomalías encontradas al extraer, descritas en `design.md` del cambio. No se
tocan aquí: cada una necesita su intención y su camino por `corregir-fallo`.

- **A-1** — el límite de tamaño del cuerpo mezcla bytes y caracteres, así que el
  tope real depende de si el lector escribe acentos.
- **A-2** — las respuestas de error van en texto plano donde el widget espera JSON.
- **A-3** — una serie sin páginas en un idioma desaparece del índice sin avisar,
  que es lo contrario de lo que dice el principio 2 de la constitución.

## Entradas

### 2026-12-01 · Montaje del proyecto para SDD
Decidido: adoptar el montaje del libro entero como experimento, no recortado,
para poder evaluar qué piezas sirven. La ratificación se separa en el tiempo,
no en el papel (ver `docs/constitucion.md`).
Entorno: Claude Code, Opus 5, sin subagentes.

### 2026-12-01 · Retirada de superpowers y extracción de la especificación vigente
Comprobado que el montaje SDD **no depende** de superpowers: la única mención en
todo el repo está en `docs/sdd/2026-12-01-lectura-del-libro-sdd.md:129` y es
descriptiva, en un documento fechado, así que se queda.

Hecho: borrados los tres planes de `docs/superpowers/plans/` (ejecutados, con los
97 checkboxes sin marcar, y siguen en git). Registradas `INT-001` a `INT-004`.
Abierto `openspec/changes/extraer-especificacion-vigente` con los deltas de
`playground` y `contenido`, cada requisito etiquetado **[hecho]**,
**[inferencia]** o **[anomalía]**. Pasa `openspec validate --strict`.

No hecho, y es deliberado: `openspec/specs/` sigue vacío, las cuatro specs de
`docs/superpowers/specs/` siguen ahí, y no se ha escrito ningún ADR. El borrado
va **después** de rescatar el porqué (tarea 2 del expediente); si se invierte el
orden, el proyecto se queda con el *qué* y pierde el *porqué*.

## Punto de trabajo

Anotado: 2026-12-01 21:28
Rama: main
Último commit: 5db09a6 spec: Azure deployment with ephemeral per-PR environments

Ficheros sin confirmar:
D  docs/superpowers/plans/2026-08-07-A-sitio-contenido-astro.md
D  docs/superpowers/plans/2026-08-07-astro-webapp-migration.md
D  docs/superpowers/plans/2026-08-11-B-backend-ejecucion-ktor.md
?? .agents/
?? .claude/agents/
?? .claude/hooks/
?? .claude/settings.json
?? .claude/skills/
?? .github/
?? CLAUDE.md
?? adr/
?? cases/
?? desechables/
?? dientes.yaml
?? docs/aprendizajes.md
?? docs/catalogo-proyectos.md
?? docs/constitucion.md
?? docs/consumo.md
?? docs/definicion-de-listo.md
?? docs/ensayos.md
?? docs/glosario.md
?? docs/guia-de-pruebas.md
?? docs/plantillas/
?? docs/relevo.md
?? docs/sdd/
?? docs/seguridad.md
?? intentions/
?? openspec/
?? scripts/

Tareas sin marcar:
openspec/changes/extraer-especificacion-vigente/tasks.md:8:- [ ] 1.1 Leer `specs/playground/spec.md` y marcar, de FR-001 a FR-017, qué se
openspec/changes/extraer-especificacion-vigente/tasks.md:12:- [ ] 1.2 Lo mismo con `specs/contenido/spec.md`, de FR-101 a FR-108.
openspec/changes/extraer-especificacion-vigente/tasks.md:13:- [ ] 1.3 Responder las seis preguntas abiertas de los dos deltas, o dejarlas
openspec/changes/extraer-especificacion-vigente/tasks.md:17:- [ ] 1.4 Anotar en `proposal.md` quién ratifica, la fecha y el commit exacto
openspec/changes/extraer-especificacion-vigente/tasks.md:23:- [ ] 2.1 ADR: por qué el servidor es un proxy que inyecta los tests, en vez del
openspec/changes/extraer-especificacion-vigente/tasks.md:26:- [ ] 2.2 ADR: por qué Astro puro sin islas de UI, y por qué se reemplazó
openspec/changes/extraer-especificacion-vigente/tasks.md:28:- [ ] 2.3 ADR: por qué pnpm y no npm. Se decidió durante la ejecución, no antes,
openspec/changes/extraer-especificacion-vigente/tasks.md:31:- [ ] 2.4 ADR: por qué el contenido vive en `content/articles/` en la raíz del
openspec/changes/extraer-especificacion-vigente/tasks.md:33:- [ ] 2.5 Comprobar que ninguna decisión de las cuatro specs de
openspec/changes/extraer-especificacion-vigente/tasks.md:39:- [ ] 3.1 Llevar a `openspec/specs/playground/` y `openspec/specs/contenido/`
openspec/changes/extraer-especificacion-vigente/tasks.md:43:- [ ] 3.2 Anotar en `dientes.yaml` las reglas ratificadas que ya tienen prueba
openspec/changes/extraer-especificacion-vigente/tasks.md:46:- [ ] 3.3 Comprobar, por cada diente anotado, que su prueba **falla** si se rompe
openspec/changes/extraer-especificacion-vigente/tasks.md:48:- [ ] 3.4 Pasar `openspec validate --strict`.
openspec/changes/extraer-especificacion-vigente/tasks.md:52:- [ ] 4.1 Borrar `docs/superpowers/`. Los planes ya se fueron en este cambio; lo
openspec/changes/extraer-especificacion-vigente/tasks.md:55:- [ ] 4.2 Dejar como está la línea 129 de
openspec/changes/extraer-especificacion-vigente/tasks.md:61:- [ ] 5.1 Intención para A-1, el límite de tamaño que mezcla bytes y caracteres.
openspec/changes/extraer-especificacion-vigente/tasks.md:62:- [ ] 5.2 Intención para A-2, las respuestas de error en texto plano.
openspec/changes/extraer-especificacion-vigente/tasks.md:63:- [ ] 5.3 Intención para A-3, la serie a medio traducir que desaparece del
