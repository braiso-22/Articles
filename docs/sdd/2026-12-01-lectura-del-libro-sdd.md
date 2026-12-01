# Qué sacar del libro de SDD para este proyecto

**Fecha:** 2026-12-01
**Estado:** Análisis terminado — propuesta de adopción pendiente de decidir

## De qué libro hablamos y cómo lo he leído

**“Desarrollo agéntico de software basado en especificaciones”**, de Roberto
Canales Mora. Versión 1.0, PDF de **524 páginas** generado el 25-11-2026.

El PDF no traía texto accesible con las herramientas del sistema (no hay
`pdftotext` ni librerías de PDF instaladas), así que monté un entorno Python
aislado con `pypdf` y extraje el libro a Markdown: un fichero completo con
marcas de página y 53 ficheros por capítulo, más el índice. Son **1,09 millones
de caracteres**.

**Ese material está en el directorio temporal de la sesión, no en el
repositorio, y no lo voy a commitear**: es un libro con derechos de autor. Lo
que sigue es síntesis y adaptación propias, con las páginas anotadas para que
puedas ir al original.

> Aviso sobre las citas: los marcadores del PDF apuntan entre 3 y 5 páginas
> antes del contenido real. Las páginas que cito aquí son **las del contenido**,
> comprobadas una a una, no las del índice.

## La tesis, en corto

El libro ataca el *vibe coding* con un argumento que no es moral sino operativo:
si la intención solo vive en la conversación, el agente decide en silencio lo
que nadie acordó, y meses después nadie sabe por qué el sistema hace lo que
hace.

La propuesta es un espectro de tres posiciones (cap. 7, desde p172), y lo que
define en cuál estás **no es quién teclea el código, sino qué artefacto manda
cuando hay conflicto** (Tabla 10, p176-177):

- **spec-first:** se escribe la spec, se genera, y a partir de ahí manda el
  código. La spec envejece sola.
- **spec-anchored:** la spec ratificada manda; la discrepancia se resuelve de
  forma expresa. Cuesta mantener dos artefactos sincronizados.
- **spec-as-source:** la spec es la fuente y el código se regenera.

La posición que defiende el autor es **“spec-anchored con núcleo determinista”**
(p176-177): el proyecto entero en spec-anchored, y los módulos cuyas reglas
deban poder justificarse generados por reglas con un generador propio. Dice
explícitamente que una herramienta de SDD **debe empezar en spec-anchored** y
decidir módulo a módulo.

Y es honesto sobre lo que promete: trabajar con especificaciones **“obliga en
los medios pero no puede garantizar el resultado”** (p346).

## Las seis piezas del montaje

El criterio de reparto (p347) es lo más reutilizable de todo el libro, porque
decide **dónde va cada cosa**:

| Lo que tienes | Dónde va |
|---|---|
| Reglas que valen siempre | `CLAUDE.md` |
| Procedimientos que se repiten | skills |
| Lo que no admite fallo | un permiso o un hook |
| Encargos con contexto propio | un subagente |
| Estado entre sesiones | un fichero de relevo |
| La decisión de integrar | la CI |

La idea de fondo, repetida por todo el apéndice C: **un `CLAUDE.md` y una skill
son texto, y funcionan mientras el agente los lea**. Lo que tiene que bloquear
de verdad se comprueba en un hook o en la CI, que dan el mismo veredicto con las
mismas entradas.

El detalle de cada pieza: árbol de carpetas (p446-447), `CLAUDE.md` como mapa
con ejemplo completo (p448-450), las 30 skills con lo que lee y escribe cada una
(p451-457), plantillas compartidas (p458), permisos y hooks (p464), calibrado de
permisos para evitar la fatiga de aprobación (p468), subagente revisor de
pruebas (p469-470), relevo entre sesiones (p472-476) y CI con rama protegida
(p476-479).

Dos conceptos propios que merecen nombre:

- **El diente y el trinquete** (cap. 8): una regla ratificada gana una prueba que
  la vigila, anotada en un inventario (`tests/dientes.yaml`). Cambiar esa regla
  solo se puede por un procedimiento que exige ratificación antes de tocar su
  prueba. Es un trinquete: lo ganado no se pierde por descuido.
- **La fatiga de aprobación** (p468): si todo pide confirmación acabas pulsando
  aceptar sin leer; si nada la pide, entregas las llaves. Su regla de partida es
  `allow` para lecturas y pruebas locales, `ask` para specs, pruebas protegidas,
  dependencias nuevas y envíos al remoto, y `deny` para secretos y producción.

## OpenSpec: qué aporta y qué no

Capítulo 13 (desde p282). Es la herramienta que te decía el libro que instalaras.

**Lo que aporta.** Separa en carpetas distintas **lo que el sistema ya debe
hacer** (`openspec/specs/`, organizado por capacidades) de **lo que estás
proponiendo cambiar** (`openspec/changes/`). Cada propuesta se escribe como
*delta* —solo la diferencia, etiquetada `ADDED` / `MODIFIED` / `REMOVED` /
`RENAMED`— igual que un diff describe la diferencia con el código. Trae un
validador de estructura (`openspec validate --strict`) que es un programa, da el
mismo resultado siempre y **puede ser un paso de CI**. Al archivar un cambio, los
deltas se incorporan a la spec vigente y la propuesta queda en el histórico.

Un detalle que te viene bien: **no hace falta especificar todo el sistema para
empezar** (p283). Describes solo la parte que vas a tocar y la spec vigente crece
con cada cambio archivado.

**Lo que no aporta**, y el libro insiste (p291-292): no da permisos por ruta, no
protege las pruebas ratificadas, y **archivar un cambio no lo integra**. Quién
tiene autoridad para cruzar la frontera entre propuesta y spec vigente, y qué
evidencia exige el cierre, lo pones tú fuera de OpenSpec.

**Nota de versión importante** (p283): el libro recorre la v1.16.0 con comandos
`/opsx:*`, pero advierte que **OpenSpec 2.0.0, publicado el 11-11-2026, retira
esos comandos** y los sustituye por skills (`/openspec-propose` en vez de
`/opsx:propose`). Si lo instalamos, instalamos 2.x y leemos el capítulo
traduciendo los nombres. Requiere Node 22.12 o posterior.

## Dónde está Articles hoy

Comprobado en el repo, no supuesto:

| Pieza del libro | Aquí |
|---|---|
| `CLAUDE.md` | **no existe** |
| `.claude/skills/`, `agents/`, `hooks/` | **no existen** (solo un `launch.json`) |
| Permisos en `.claude/settings.json` | **no existe** |
| CI | **no existe `.github/` en absoluto** |
| Rama protegida | no |
| Fichero de relevo | no |
| Specs | `docs/superpowers/specs/` y `plans/` — specs de diseño, no requisitos normativos con identificador |
| Pruebas | sí, y buenas, en `:server` |

Lo que ya tienes a favor: la costumbre de escribir la spec antes del plan, y un
módulo `:server` con invariantes reales y tests que las cubren.

## Qué me llevaría, en tres escalones

El propio libro dice que no hace falta adoptarlo entero, y propone dárselo a tu
IA para extraer lo que aporte valor sin copiarlo todo (p347). Eso es lo que sigue.

### Escalón 1 — barato y con efecto inmediato

1. **`CLAUDE.md` como mapa.** No lo tienes y es la pieza más rentable: dónde está
   cada cosa y las reglas que valen siempre (ES/EN en todo artículo, el
   `series.json`, que los tests ocultos no se tocan, que `npm` aquí es `pnpm`).
2. **`docs/relevo.md`.** Este proyecto estuvo parado **del 26 de agosto al 1 de
   diciembre**. Retomarlo costó reconstruir de memoria dónde estaba todo. El
   relevo es exactamente la pieza para eso, y es un fichero de texto.
3. **Una CI mínima.** Hoy no hay ninguna. Y como vas a escribir workflows de
   GitHub igualmente para el despliegue en Azure, el coste marginal de añadir
   `gradle test` + build de Astro es casi cero. **Sin CI, todo lo demás del libro
   es texto que el agente puede ignorar.**
4. **Proteger `main`.** Hoy pusheas directo (lo hemos hecho dos veces hoy).

### Escalón 2 — cuando arranque el despliegue en Azure

5. **OpenSpec 2.x**, con capacidades que ya existen de forma natural en tu repo:
   `playground`, `contenido`, `despliegue`.
6. **`openspec validate --strict` como paso de CI.** Es determinista: encaja en
   la verja.
7. **Dientes para las invariantes del server.** Esta es la que más me convence:
   ya tienes tests para que los tests ocultos no se filtren, para el rate limit,
   el tamaño del body y el gate de concurrencia. **Son dientes sin saberlo.**
   Anotarlos en un inventario y exigir ratificación para tocarlos convierte en
   trinquete lo que hoy depende de que nadie los borre por descuido.
8. **`settings.json` con `allow`/`ask`/`deny`** según el calibrado de p468.

### Escalón 3 — solo si el escalón 2 ha demostrado valer

9. **Cuatro o cinco skills propias**, no treinta: proponer un cambio, escribir
   pruebas, contrastar artefactos con implementación, y cierre.
10. **`docs/aprendizajes.md`** y el subagente revisor de pruebas.

## Lo que no te recomiendo copiar

- **Las 30 skills y las 127 peticiones.** Están pensadas para un sistema con
  equipo y varios papeles. Para un blog de una persona, mantenerlas cuesta más de
  lo que protegen.
- **La separación de papeles y la ratificación.** Todo el aparato asume que
  **quien ratifica una regla no es quien la implementa**. Aquí eres las dos
  personas. Esa ratificación sigue sirviendo como pausa deliberada, pero no es la
  garantía que el libro describe, y conviene no engañarse con eso.
- **`CODEOWNERS`, las tres tandas, el piloto con métricas de coste.** Es
  instrumental para validar el método, no para usarlo.

## Una observación de coste

El libro mide el recorrido de su ejemplo y encuentra que **la caché leída superó
los 81 millones de tokens en 362 llamadas**, casi doscientas veces lo que el
agente escribió, porque cada llamada relee el contexto entero (p473-474). Su
conclusión práctica: **abrir sesión nueva en cada tarea** en vez de arrastrar la
anterior. Es gratis de aplicar y lo aplicamos desde ya.
