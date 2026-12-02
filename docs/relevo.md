# Relevo

Estado del trabajo entre sesiones. **Léelo al empezar.** Lo escribe el agente al
terminar cada tarea, salvo la última sección, que la regenera un hook.

## Estado

Cambio activo: `extraer-especificacion-vigente`
Lo lleva: brais
Tarea activa: ratificado (tarea 1 cerrada). Siguiente, los ADR y las tres pruebas
que faltan.
Último commit con las pruebas en verde: este. 14 pruebas del front en verde,
`openspec validate --changes --strict` en verde.
Siguiente paso: confirmar `INT-006` e `INT-007`, que están en ESPERA, y escribir
los ADR de la tarea 3.

## Lo ratificado el 2026-12-02

El acta está en `ratificacion.md` del cambio. En corto:

- **Las cuatro intenciones, confirmadas.** `INT-001` se corrigió en el acto: su
  no negociable decía que lo que solo se puede clicar en el portal «no sirve», y
  lo que se quería pedir era pipeline primero, `az` y `gh` después, portal nunca.
- **El `playground` se retira entero.** Ninguno de sus 17 requisitos entra. Se
  borró `server/`, `content/articles/playground-demo/` y `docker-compose.yml`.
  El motivo, en `INT-005`.
- **De `contenido` entran siete de ocho.** FR-106 queda fuera: describía un
  índice que esconde las series sin traducir, y eso es lo contrario del
  principio 2.
- **Tres requisitos entran sin prueba que los vigile**, a sabiendas: FR-101,
  FR-107 y FR-108. Sus etiquetas `[hecho]` no se sostuvieron al contrastarlas.
- **La constitución cambió**: principio 4 retirado, principio 5 generalizado a
  cualquier endpoint público.

## Pendiente

- **Confirmar `INT-006` e `INT-007`**, las dos en ESPERA. La primera convierte
  la paridad ES/EN en un build que falla; la segunda traduce las etiquetas.
- **Las tres pruebas que faltan**, tarea 4 del expediente. Sin ellas no hay
  dientes que anotar: `dientes.yaml` sigue vacío y ya no tiene candidatas.
- **Los ADR**, tarea 3. Siguen bloqueando el borrado de `docs/superpowers/`.
- **Volver a proponer FR-106** cuando `INT-006` esté hecha.

## Trampas conocidas

- `npm` está aliasado a `pnpm` en esta máquina, también en shells no
  interactivas. Usa `pnpm` explícitamente.
- El push a `origin` necesita la cuenta `braiso-22`; la URL del remoto ya la
  lleva y el token está en el llavero. No cambies la cuenta activa de `gh`.
- **El wrapper de Gradle no valida.** `./gradlew` se baja
  `gradle-9.6.1-bin.zip` y el SHA256 no coincide con el de
  `gradle-wrapper.properties`. Sin resolver: no se ha tocado ni se ha saltado la
  comprobación. Mientras siga así, **nada de Gradle se puede ejecutar ni
  verificar**, incluidos los módulos KMP.

## Entradas

### 2026-12-02 · Ratificación del expediente, y la retirada del playground
La ratificación requisito a requisito hizo lo que tenía que hacer: al cuarto
requisito dejó de ser una revisión y pasó a ser una decisión de alcance. En
bloque, el playground habría entrado entero.

Contrastar cada etiqueta de origen contra las pruebas reales encontró cuatro que
no se sostenían. La peor, en `FR-108`: la prueba se llama `cae a ES si falta la
clave en EN` y lo que comprueba es que pedir el texto en español devuelve
español. El nombre decía una cosa y el cuerpo hacía otra, y la etiqueta `[hecho]`
se apoyaba en el nombre.

También salió, ya tarde, que `sanitizeCompilerResponse` podía no estar haciendo
nada: solo actuaba si la respuesta era un mapa plano de errores por fichero, y la
única prueba que lo habría detectado estaba *gated*. Quedó anotado en `design.md`
antes de borrar el código, por si el playground vuelve.
Entorno: Claude Code, Opus 5, sin subagentes.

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

Anotado: 2026-12-02 11:08
Rama: main
Último commit: 2783d7e spec: preparar el acta de ratificación del expediente

Ficheros sin confirmar:
 M .claude/hooks/tras-editar.sh
 M CLAUDE.md
 M README.md
 M build.gradle.kts
D  content/articles/playground-demo/exercises/sum/Tests.kt
D  content/articles/playground-demo/exercises/sum/starter.kt
 M dientes.yaml
D  docker-compose.yml
 M docs/constitucion.md
 M docs/glosario.md
 M docs/guia-de-pruebas.md
 M docs/relevo.md
 M docs/seguridad.md
 M intentions/INT-001.md
 M openspec/changes/extraer-especificacion-vigente/design.md
 M openspec/changes/extraer-especificacion-vigente/proposal.md
D  openspec/changes/extraer-especificacion-vigente/specs/playground/spec.md
 M openspec/changes/extraer-especificacion-vigente/tasks.md
D  server/build.gradle.kts
D  server/src/main/kotlin/com/github/braiso_22/AppConfig.kt
D  server/src/main/kotlin/com/github/braiso_22/Application.kt
D  server/src/main/kotlin/com/github/braiso_22/exercises/ExerciseRegistry.kt
D  server/src/main/kotlin/com/github/braiso_22/playground/CompilerClient.kt
D  server/src/main/kotlin/com/github/braiso_22/playground/ConcurrencyGate.kt
D  server/src/main/kotlin/com/github/braiso_22/playground/PlaygroundRoutes.kt
D  server/src/main/kotlin/com/github/braiso_22/playground/Sanitizer.kt
D  server/src/main/resources/logback.xml
D  server/src/test/kotlin/com/github/braiso_22/AppConfigTest.kt
D  server/src/test/kotlin/com/github/braiso_22/ApplicationTest.kt
D  server/src/test/kotlin/com/github/braiso_22/CompilerIntegrationTest.kt
D  server/src/test/kotlin/com/github/braiso_22/exercises/ExerciseRegistryTest.kt
D  server/src/test/kotlin/com/github/braiso_22/playground/CompilerClientTest.kt
D  server/src/test/kotlin/com/github/braiso_22/playground/PlaygroundRoutesTest.kt
D  server/src/test/kotlin/com/github/braiso_22/playground/SanitizerTest.kt
 M settings.gradle.kts
?? intentions/INT-005.md

Tareas sin marcar:
openspec/changes/extraer-especificacion-vigente/tasks.md:15:- [ ] 1.3 Decidir FR-101 a FR-108, uno a uno.
openspec/changes/extraer-especificacion-vigente/tasks.md:16:- [ ] 1.4 Responder las preguntas abiertas que quedan —4, 5 y 6, las de
openspec/changes/extraer-especificacion-vigente/tasks.md:19:- [ ] 1.5 Anotar en `ratificacion.md` quién ratifica, la fecha y el commit
openspec/changes/extraer-especificacion-vigente/tasks.md:27:- [ ] 2.2 ADR: por qué se retira el playground. Es una decisión de arquitectura,
openspec/changes/extraer-especificacion-vigente/tasks.md:33:- [ ] 2.3 Repasar `docs/seguridad.md`, `docs/glosario.md`,
openspec/changes/extraer-especificacion-vigente/tasks.md:36:- [ ] 2.4 Limpiar lo inerte que queda: las entradas de Ktor en
openspec/changes/extraer-especificacion-vigente/tasks.md:42:- [ ] 3.1 ADR: por qué Astro puro sin islas de UI, y por qué se reemplazó
openspec/changes/extraer-especificacion-vigente/tasks.md:44:- [ ] 3.2 ADR: por qué pnpm y no npm. Se decidió durante la ejecución, no antes,
openspec/changes/extraer-especificacion-vigente/tasks.md:47:- [ ] 3.3 ADR: por qué el contenido vive en `content/articles/` en la raíz del
openspec/changes/extraer-especificacion-vigente/tasks.md:49:- [ ] 3.4 Comprobar que ninguna decisión de las cuatro specs de
openspec/changes/extraer-especificacion-vigente/tasks.md:55:- [ ] 4.1 Llevar a `openspec/specs/contenido/` **solo lo ratificado**, con
openspec/changes/extraer-especificacion-vigente/tasks.md:59:- [ ] 4.2 Anotar en `dientes.yaml` las reglas ratificadas que ya tienen prueba
openspec/changes/extraer-especificacion-vigente/tasks.md:61:- [ ] 4.3 Comprobar, por cada diente anotado, que su prueba **falla** si se rompe
openspec/changes/extraer-especificacion-vigente/tasks.md:63:- [ ] 4.4 Pasar `openspec validate --strict`.
openspec/changes/extraer-especificacion-vigente/tasks.md:67:- [ ] 5.1 Borrar `docs/superpowers/`. Los planes ya se fueron en este cambio; lo
openspec/changes/extraer-especificacion-vigente/tasks.md:71:- [ ] 5.2 Dejar como está la línea 129 de
openspec/changes/extraer-especificacion-vigente/tasks.md:77:- [ ] 6.1 Intención para A-3, la serie a medio traducir que desaparece del
