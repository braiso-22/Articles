# Acta de ratificación — extraer-especificacion-vigente

**Este fichero se rellena en una sesión distinta de la que escribió los deltas.**
Lo escribió una sesión del 2026-12-01 que no puede ratificar su propio trabajo
(constitución, «La ratificación en un proyecto de una persona»).

Revisión que se somete a ratificación: `453bb16`
Quien ratifica: —
Fecha: —

Lo que se ratifica son **los deltas y las intenciones**, y están completos en esa
revisión. Esta acta y el ajuste de `tasks.md` que la enlaza llegaron en el commit
siguiente, sin tocar ni un requisito: comprobable con

```
git diff 453bb16 HEAD -- \
  openspec/changes/extraer-especificacion-vigente/specs/ intentions/
```

que no devuelve nada. Si **un delta o una intención** cambia después de `453bb16`,
esta acta deja de valer y hay que repetirla sobre la revisión nueva.

## Cómo leer esto

El principio 11 de la constitución dice que **quien ratifica lee el diff, no sus
propias notas**. Esta acta es un índice para no perderse, no un sustituto de los
ficheros. Antes de marcar nada:

```
git show 453bb16 --stat
```

Lo que hay que mirar de verdad son los dos deltas, en
`specs/playground/spec.md` y `specs/contenido/spec.md`, y el `design.md`, que
lleva las anomalías y las preguntas abiertas.

Las etiquetas dicen de dónde sale cada requisito:

- **[hecho]** — lo comprueba una prueba que existe y pasa hoy.
- **[inferencia]** — se deduce leyendo el código. **Nadie lo comprueba.**
  Aceptarlo como norma obliga a escribir la prueba que lo vigile.

Para cada uno: **acepto**, **corrijo** (y cómo) o **fuera** (no entra en la
especificación vigente). En caso de duda, **fuera**: un requisito que no entra
hoy puede entrar en el próximo cambio; uno que entra sin convencer pasa a mandar
sobre el código desde ese momento.

## 1. Las cuatro intenciones

No son normativas. Lo único que se confirma es que el texto **dice lo que se
quería pedir**, con las palabras de quien lo pidió.

| | Qué recoge | Confirmada |
|---|---|---|
| [INT-001](../../../intentions/INT-001.md) | Desplegar en Azure, con un entorno por PR | ☐ |
| [INT-002](../../../intentions/INT-002.md) | Artículo del mod de Minecraft, la libreta de mapas | ☐ |
| [INT-003](../../../intentions/INT-003.md) | Artículo de la entrada en NTT Data | ☐ |
| [INT-004](../../../intentions/INT-004.md) | Retirar superpowers y pasar sus specs al modelo nuevo | ☐ |

## 2. Capacidad `playground` — 17 requisitos

| Id | Qué fija | Origen | Decisión |
|---|---|---|---|
| FR-001 | La suite oculta se inyecta antes de reenviar | hecho | ☐ |
| FR-002 | La suite oculta no sale en la respuesta | hecho | ☐ |
| FR-003 | Mensaje sustituto cuando la firma no encaja | hecho | ☐ |
| FR-004 | Ejercicio desconocido → 404, sin llamar al servicio | hecho | ☐ |
| FR-005 | Tamaño máximo del cuerpo → 413 | hecho | ☐ |
| FR-006 | Cuerpo que no es objeto JSON → 400 | hecho | ☐ |
| FR-007 | Límite de peticiones por origen → 429 | hecho | ☐ |
| FR-008 | Concurrencia acotada con espera limitada → 503 | hecho | ☐ |
| FR-009 | Tiempo máximo de ejecución → 504 | **inferencia** | ☐ |
| FR-010 | Servicio de ejecución no disponible → 503 | hecho / **inferencia** | ☐ |
| FR-011 | Consulta de versiones | hecho | ☐ |
| FR-012 | El estado del servicio de ejecución se reenvía | hecho | ☐ |
| FR-013 | Solo se aceptan los orígenes configurados | hecho | ☐ |
| FR-014 | Comprobación de vida, sin consumir el límite | hecho | ☐ |
| FR-015 | Configuración solo por entorno, con defectos | hecho | ☐ |
| FR-016 | Registro de ejercicios al arrancar, ids únicos | hecho | ☐ |
| FR-017 | Ejercicio incompleto impide arrancar | hecho | ☐ |

**Los dos que piden atención.** FR-009 es el cuarto límite del principio 5 de la
constitución —el que dice que nada que acepte código ajeno va sin rate limit,
tamaño máximo, concurrencia acotada y timeout— y es el único de los cuatro que
**no tiene prueba**. FR-010 solo está comprobado en la consulta de versiones, no
en el envío de soluciones.

## 3. Capacidad `contenido` — 8 requisitos

| Id | Qué fija | Origen | Decisión |
|---|---|---|---|
| FR-101 | El sitio se sirve estático, sin servicio detrás | hecho | ☐ |
| FR-102 | Una serie es una carpeta de páginas ordenadas | hecho | ☐ |
| FR-103 | ES sin prefijo, EN bajo `/en` | hecho | ☐ |
| FR-104 | Conmutador de idioma calculado por ruta | hecho | ☐ |
| FR-105 | Navegación anterior / siguiente dentro de la serie | hecho | ☐ |
| FR-106 | Índice de series por fecha descendente | hecho | ☐ |
| FR-107 | La construcción valida lo que publica | hecho | ☐ |
| FR-108 | Textos de interfaz con reserva en español | hecho | ☐ |

**El que pide atención.** FR-106 describe el índice tal como funciona, y tal como
funciona **esconde** las series que no tienen páginas en ese idioma (anomalía A-3
en `design.md`). Ratificarlo tal cual convierte en norma lo contrario del
principio 2 de la constitución. Decidir antes la pregunta 4.

## 4. Las seis preguntas abiertas

Están desarrolladas en `design.md`. Cada una se responde, o se deja marcada
`[NECESITA ACLARACIÓN]` con la pregunta concreta.

| | Pregunta | Afecta a | Respuesta |
|---|---|---|---|
| 1 | ¿Qué sale en los resultados por test? El saneado no los toca | FR-002 | |
| 2 | ¿De dónde salen los valores de los cuatro límites? | FR-005, 007, 008, 009 | |
| 3 | ¿Fallar al arrancar con un ejercicio mal montado es deliberado? | FR-016, FR-017 | |
| 4 | ¿La paridad ES/EN es regla con diente o costumbre? | FR-106, A-3 | |
| 5 | ¿La reserva en español vale para las portadas de serie? | FR-108 | |
| 6 | ¿Las etiquetas son comunes a los dos idiomas o se traducen? | FR-102, FR-106 | |

La 1 es la que no conviene dejar abierta: toca el principio 4, que la
constitución llama la invariante más importante del `:server`.

La 2 decide si los cuatro límites entran en `dientes.yaml` con sus valores
actuales —10 por minuto, 65536 bytes, 2 simultáneas, 10 segundos— o si esos
números son provisionales. Un diente congela el valor: cambiarlo después solo se
puede por la skill `cambiar-regla`.

## 5. Lo que se desbloquea al firmar

Con esta acta rellena, el expediente sigue por su `tasks.md`: primero los ADR que
rescatan el porqué (tarea 2), después la incorporación a `openspec/specs/` y los
dientes (tarea 3), y solo entonces el borrado de `docs/superpowers/` (tarea 4).

Las tres anomalías (A-1, A-2, A-3) no se tocan en este cambio. Salen como
intenciones propias, tarea 5.
