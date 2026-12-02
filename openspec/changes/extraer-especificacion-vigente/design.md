# Design

## Por qué una capacidad y no tres

`docs/sdd/2026-12-01-lectura-del-libro-sdd.md` proponía tres capacidades
naturales: `playground`, `contenido` y `despliegue`. Queda una.

`despliegue` no entró nunca: no existe en el código y de lo que no está
implementado no se extrae nada. Vive como intención en `INT-001`.

`playground` entró como delta de 17 requisitos y **salió al ratificar**, el
2026-12-02. El motivo está en `INT-005`: era la única pieza que aceptaba y
ejecutaba código de un desconocido, concentraba todo el riesgo del despliegue, y
no lo usaba nadie —ningún widget en `app/webApp`, ninguna mención en los
artículos, un solo ejercicio de andamio—. Se retiró el código con ella.

Queda `contenido`: lo que se sirve estático y tiene que seguir leyéndose, que es
el principio 3 de la constitución y, desde la retirada, todo el proyecto.

Los módulos KMP (`core`, `sharedLogic`, `androidApp`, `desktopApp`, `iosApp`) no
reciben capacidad. Hoy solo sostienen el saludo de ejemplo que quedó de la
migración a Astro. La persistencia con Room 3 que preveía la spec de agosto
—borradores y progreso del lector— **no está implementada**: no hay nada que
extraer. Si se retoma, entra como intención nueva.

## Por qué cada requisito lleva etiqueta de origen

Es la salvaguarda que pide `extraer-especificacion` y la trampa que nombra
`docs/sdd/orden-de-ratificacion.md`: una especificación escrita después de
construir parece recordar por qué el sistema es como es, cuando solo describe lo
que hace.

Sin la etiqueta, un requisito que vigila una prueba y otro que nadie comprueba se
leen igual, y no lo son. Ratificarlos de una vez convertiría en norma algo que
ninguna prueba sostiene, que es exactamente lo que el montaje quiere evitar.

Por eso la ratificación es **requisito a requisito**, no en bloque. Que el
playground entero se cayera al tercer requisito es la prueba de que el
procedimiento sirve: en bloque habría entrado.

## Lo que se encontró al ratificar el playground, y se pierde con él

Anotado aquí porque no lo recupera nadie del historial, y porque si el playground
vuelve algún día, vuelve con estos tres agujeros:

- `sanitizeCompilerResponse` **solo actuaba si la respuesta era un mapa plano de
  errores por fichero**. Sus cuatro pruebas fijaban esa forma; otra prueba del
  mismo fichero fijaba una forma distinta —`{"testResults": …, "text": …}`— como
  «pasa intacta». Si la segunda era la que devolvía el servicio real, el saneado
  **no hacía nada** y los tests ocultos se filtraban. Nadie lo comprobó nunca: la
  única prueba que lo habría detectado estaba *gated* tras `COMPILER_INTEGRATION`
  y necesitaba el contenedor levantado.
- Si la respuesta del servicio no se podía parsear como JSON, se devolvía **el
  cuerpo crudo**, sin sanear.
- **A-1**, el límite del cuerpo aplicado dos veces, una en bytes y otra en
  caracteres, así que el tope real dependía de si el lector escribía acentos.
- **A-2**, los rechazos en texto plano donde el camino bueno devolvía JSON.

A-1 y A-2 ya no necesitan intención propia: no hay código al que aplicarlas.

## Dónde va el porqué que no cabe en un requisito

Las specs de `docs/superpowers/` llevan decisiones con sus alternativas
descartadas —el event storming del playground, los hotspots resueltos, por qué
pnpm y no npm—. Eso no es un requisito: es un ADR. Si se borran sin trasladarlo,
el proyecto se queda con el *qué* y pierde el *porqué*, que es justo lo que
ningún código recupera.

Por eso el borrado de `docs/superpowers/` va **después** de escribir los ADR, no
antes, y las tareas están en ese orden. Vale también para el playground, que ya
no está: su ADR (tarea 2.2) es lo único que quedará de por qué se construyó así.

## Qué no hace este cambio

- No toca `app/`. El sitio se comporta igual: nada en `app/webApp` llamaba al
  servidor.
- No arregla A-3. Necesita su intención y su camino por `corregir-fallo`.
- No escribe en `openspec/specs/`. Eso ocurre al incorporar, con
  `incorporar-cambio`, y solo sobre lo ratificado.

## Anomalías encontradas

### A-3 — Una serie a medio traducir desaparece en silencio (`contenido`)
El índice omite las series que no tienen ninguna página en el idioma que se está
construyendo. Es la única forma que tiene hoy el proyecto de reaccionar a un
artículo publicado en un solo idioma: ocultarlo, sin avisar a nadie.

El principio 2 de la constitución dice que un artículo en un solo idioma está
**incompleto, no publicado a medias**, y `CLAUDE.md` lo repite. Si eso es una
regla, su comprobación es un build que falla, no un índice más corto: hoy el
error solo se nota mirando la web en inglés y echando en falta algo.

Y hay una prueba que **fija ese comportamiento**: `omite series sin páginas en
ese locale`, en `app/webApp/src/lib/articles.test.ts:100`. No es un descuido que
se pueda corregir sin tocar nada: está acordado en una prueba.

Falta decidir también qué pasa con una serie traducida **a medias** —algunas
páginas sí y otras no—, que sí aparece en el índice, con menos páginas y con los
enlaces de anterior y siguiente saltándose las que faltan. Afecta a FR-106.

## Preguntas abiertas, y lo que se respondió

Las tres del `playground` se cayeron con él. Las de `contenido` se respondieron
al ratificar, el 2026-12-02.

4. **¿La paridad ES/EN es una regla con diente o una costumbre?**
   → **Regla: el build falla.** Una serie sin su pareja en el otro idioma rompe
   la construcción. A-3 deja de ser anomalía descrita y pasa a ser incumplimiento
   del principio 2, con su intención propia en `INT-006`. Arrastra a FR-106, que
   por eso se queda fuera de la ratificación.

5. **¿La reserva en español de FR-108 vale también para las portadas de serie?**
   → **No, y la diferencia es deliberada.** La interfaz es permisiva: un texto sin
   traducir cae al español. El contenido y las portadas son estrictos: el esquema
   exige los dos idiomas y el build falla. Eran dos políticas conviviendo sin que
   nadie hubiera decidido que debían ser distintas; ahora está decidido y escrito.

6. **¿Qué pasa con las etiquetas?**
   → **Se traducen.** El campo `tags` se mueve dentro del bloque de idioma, en
   `series.json` y en el frontmatter. Hoy son comunes solo porque el campo vive
   fuera, no porque nadie lo decidiera. Intención en `INT-007`.

Se mantiene la numeración original para que las referencias escritas antes del
2026-12-02 sigan apuntando a donde apuntaban.

## Una nota sobre las etiquetas de origen al incorporar

Las marcas `**Origen: [hecho]**` viven en el delta y son para quien ratifica. Al
llevar lo ratificado a `openspec/specs/` dejan de tener sentido: allí todo es
norma, por definición. Se retiran al incorporar, y la trazabilidad de dónde salió
cada requisito se queda aquí, en el expediente archivado.
