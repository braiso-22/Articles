# Relevo

Estado del trabajo entre sesiones. **Léelo al empezar.** Lo escribe el agente al
terminar cada tarea, salvo la última sección, que la regenera un hook.

## Estado

Cambio activo: `extraer-especificacion-vigente`
Lo lleva: brais
Tarea activa: ratificado (tarea 1), escritas las pruebas (tarea 4) e
incorporada la especificación (tarea 5). Siguiente, los ADR (tarea 3), que son
lo único que bloquea cerrar el expediente.
Último commit con las pruebas en verde: `8d203b3`, y **con la CI en verde**: la
primera ejecución correcta desde que el repositorio existe. Sube el artefacto
del sitio.
Siguiente paso: escribir los ADR de la tarea 3, que bloquean el borrado de
`docs/superpowers/`. `INT-006` e `INT-007` ya están confirmadas y listas para
abrirles su cambio.
**`openspec/specs/` ya no está vacío:** `contenido` tiene siete requisitos
vigentes y `dientes.yaml` siete entradas.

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

- **`INT-007`**, por `proponer-cambio`: mover `tags` dentro del bloque de
  idioma. La migración son 2 `series.json` y 8 páginas.
- **Volver a proponer FR-106** (tarea 7.4). Se quedó fuera de la ratificación
  porque describía un índice que esconde lo que debería fallar; con `INT-006`
  resuelta, ya se puede escribir como es debido.
- **El hook `proteger-pruebas.py` cubre ya también `Bash`**, pero por ese camino
  la detección es **aproximada**: reconoce redirecciones, `sed -i`, `tee`,
  `rm`/`mv`/`cp` e intérpretes, y lo que no reconoce pasa. No es una garantía;
  la garantía es la CI y leer el diff.
- **Confirmar `INT-008`** no hace falta —se ejecutó por petición expresa— pero sí
  no olvidar su *por ahora*: `app/sharedLogic` y su tarea de Gradle siguen ahí,
  solo que el sitio ya no los consume.
- **Los ADR**, tarea 3. Siguen bloqueando el borrado de `docs/superpowers/`.
- **Volver a proponer FR-106** cuando `INT-006` esté hecha.

## Trampas conocidas

- `npm` está aliasado a `pnpm` en esta máquina, también en shells no
  interactivas. Usa `pnpm` explícitamente.
- **Borrar un fichero de prueba exige una línea `Bajas-de-prueba: <motivo>`** en
  el mensaje del commit, o `scripts/pruebas-desaparecidas.sh` para la CI.
- El push a `origin` necesita la cuenta `braiso-22`; la URL del remoto ya la
  lleva y el token está en el llavero. No cambies la cuenta activa de `gh`.
- **El wrapper de Gradle no valida, y el checksum malo es el del repo.** Desde
  `INT-008` ya no bloquea la CI, pero sigue impidiendo construir y probar
  **todo** lo de Kotlin: `core`, `sharedUI` y las apps de Android, escritorio e
  iOS. El
  `gradle-9.6.1-bin.zip` que se descarga tiene SHA256 `9c0f7fae…`, que es
  exactamente el que publica Gradle. El anotado en `gradle-wrapper.properties`,
  `a17ddd85…`, no corresponde ni al `-bin` ni al `-all` de esa versión. **No hay
  manipulación: el valor nació mal.** Está así desde el commit inicial `29f2a59`
  y ese fichero no se ha tocado nunca; funcionaba porque el wrapper solo verifica
  cuando descarga, y la distribución ya estaba en la caché. **Sin corregir, a
  petición expresa.** Mientras siga así, nada de Gradle se ejecuta ni se verifica.

## Entradas

### 2026-12-02 · Las tres pruebas que faltaban
Escritas las de FR-101, FR-107 y FR-108, y comprobado en las tres que **fallan al
romper la regla**. Dos obligaron a tocar código, y las dos veces porque la regla
no era comprobable tal como estaba:

- **FR-108** era inalcanzable. Las dos tablas de `i18n.ts` exigían las mismas
  claves, así que el `??` de la reserva no se ejecutaba nunca. `en` pasa a ser
  `Partial<Record<UiKey, string>>`, y `translate` recibe las tablas por parámetro
  para que la prueba no dependa de que a la interfaz real le falte una traducción
  — el día que se tradujera, dejaría de probarse.
- **FR-107** no se podía cargar. Los esquemas vivían en `content.config.ts`, que
  importa `astro:content` y solo existe dentro de Astro. Salen a
  `src/lib/schemas.ts`, que aquel fichero importa.

Las pruebas que vigilan una regla ratificada llevan ya el identificador en el
nombre (`FR-102 · pagesOfSeries`), que es lo que `dientes.yaml` necesita para
cruzarlas. `seriesIndex` se queda sin etiqueta a propósito: FR-106 no se
ratificó, y `omite series sin páginas en ese locale` fija justo lo que `INT-006`
viene a cambiar.

Aclarado también el checksum de Gradle: el que está mal es el del repositorio, no
lo descargado. Sin corregir, a petición expresa.
Entorno: Claude Code, Opus 5, sin subagentes.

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

Anotado: 2026-12-02 13:55
Rama: main
Último commit: 518ce90 spec: ratificar el expediente y retirar el playground

Ficheros sin confirmar:

Tareas sin marcar:
openspec/changes/extraer-especificacion-vigente/tasks.md:26:- [ ] 2.2 ADR: por qué se retira el playground. Es una decisión de arquitectura,
openspec/changes/extraer-especificacion-vigente/tasks.md:43:- [ ] 3.1 ADR: por qué Astro puro sin islas de UI, y por qué se reemplazó
openspec/changes/extraer-especificacion-vigente/tasks.md:45:- [ ] 3.2 ADR: por qué pnpm y no npm. Se decidió durante la ejecución, no antes,
openspec/changes/extraer-especificacion-vigente/tasks.md:48:- [ ] 3.3 ADR: por qué el contenido vive en `content/articles/` en la raíz del
openspec/changes/extraer-especificacion-vigente/tasks.md:50:- [ ] 3.4 Comprobar que ninguna decisión de las cuatro specs de
openspec/changes/extraer-especificacion-vigente/tasks.md:59:- [ ] 4.0a FR-101: que el build produzca ficheros estáticos y no un servidor.
openspec/changes/extraer-especificacion-vigente/tasks.md:61:- [ ] 4.0b FR-107: que el build falle si una portada no cumple su esquema.
openspec/changes/extraer-especificacion-vigente/tasks.md:63:- [ ] 4.0c FR-108: la reserva en español, de verdad. La prueba que hay pide el
openspec/changes/extraer-especificacion-vigente/tasks.md:70:- [ ] 5.1 Llevar a `openspec/specs/contenido/` **solo lo ratificado**, con
openspec/changes/extraer-especificacion-vigente/tasks.md:74:- [ ] 5.2 Anotar en `dientes.yaml` las reglas ratificadas que ya tienen prueba
openspec/changes/extraer-especificacion-vigente/tasks.md:76:- [ ] 5.3 Comprobar, por cada diente anotado, que su prueba **falla** si se rompe
openspec/changes/extraer-especificacion-vigente/tasks.md:78:- [ ] 5.4 Pasar `openspec validate --strict`.
openspec/changes/extraer-especificacion-vigente/tasks.md:82:- [ ] 6.1 Borrar `docs/superpowers/`. Los planes ya se fueron en este cambio; lo
openspec/changes/extraer-especificacion-vigente/tasks.md:86:- [ ] 6.2 Dejar como está la línea 129 de
openspec/changes/extraer-especificacion-vigente/tasks.md:95:- [ ] 7.3 Confirmar las dos y abrirles su cambio. `INT-006` va por
openspec/changes/extraer-especificacion-vigente/tasks.md:97:- [ ] 7.4 Volver a proponer FR-106 cuando `INT-006` esté hecha: el requisito se
