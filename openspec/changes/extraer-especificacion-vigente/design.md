# Design

## Por qué dos capacidades y no una ni cuatro

`docs/sdd/2026-12-01-lectura-del-libro-sdd.md` propone tres capacidades
naturales: `playground`, `contenido` y `despliegue`. Aquí entran solo las dos
primeras, porque la tercera no existe todavía en el código y de lo que no está
implementado no se extrae nada: vive como intención en `INT-001`.

El corte entre las dos es el del principio 3 de la constitución: `contenido` es
lo que se sirve estático y tiene que seguir leyéndose aunque todo lo demás se
caiga; `playground` es el extra que acepta código ajeno. Son dos cosas con
riesgos distintos, y mezclarlas en una sola capacidad borraría justo esa
frontera.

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

Sin la etiqueta, FR-009 (el tiempo máximo de ejecución) y FR-005 (el tamaño
máximo) se leen igual, y no lo son: el segundo lo vigila una prueba y el primero
no lo comprueba nadie. Ratificar los dos de una vez convertiría en norma algo que
ninguna prueba sostiene, que es exactamente lo que el montaje quiere evitar.

Por eso la ratificación es **requisito a requisito**, no en bloque.

## Dónde va el porqué que no cabe en un requisito

Las specs de `docs/superpowers/` llevan decisiones con sus alternativas
descartadas —el event storming del playground, los hotspots resueltos, por qué
pnpm y no npm—. Eso no es un requisito: es un ADR. Si se borran sin trasladarlo,
el proyecto se queda con el *qué* y pierde el *porqué*, que es justo lo que
ningún código recupera.

Por eso el borrado de `docs/superpowers/` va **después** de escribir los ADR, no
antes, y las tareas están en ese orden.

## Qué no hace este cambio

- No toca `server/` ni `app/`. Ni para arreglar las anomalías: cada una necesita
  su intención y su camino por `corregir-fallo`.
- No escribe en `openspec/specs/`. Eso ocurre al incorporar, con
  `incorporar-cambio`, y solo sobre lo ratificado.
- No decide las preguntas abiertas de los dos deltas. Van por `aclarar`, y hasta
  entonces los requisitos que dependen de ellas se ratifican o no, pero no se
  rellenan por conveniencia.

## Anomalías encontradas

No se corrigen en este cambio. Cada una necesita su propia intención y pasa por
`corregir-fallo`. Están aquí y no en los deltas porque al archivar un cambio solo
se llevan los requisitos a la especificación vigente: un defecto descrito dentro
del delta se perdería por el camino.

### A-1 — El límite de tamaño mezcla bytes y caracteres (`playground`)
El límite del cuerpo se aplica dos veces: una en bytes y otra comparando el
número de caracteres del texto contra el mismo número. Con acentos o emojis las
dos cuentas no coinciden, así que el tope real depende de qué escriba el lector.
En un blog en español esto no es teórico. Afecta a FR-005.

### A-2 — Las respuestas de error son texto plano (`playground`)
Los rechazos (404, 413, 400, 503, 504) se devuelven como texto suelto, mientras
que el camino bueno devuelve JSON. Está sin comprobar qué pinta el widget cuando
recibe texto donde espera un objeto. Afecta a FR-004, FR-005, FR-006 y FR-010.

### A-3 — Una serie a medio traducir desaparece en silencio (`contenido`)
El índice omite las series que no tienen ninguna página en el idioma que se está
construyendo. Es la única forma que tiene hoy el proyecto de reaccionar a un
artículo publicado en un solo idioma: ocultarlo, sin avisar a nadie.

El principio 2 de la constitución dice que un artículo en un solo idioma está
**incompleto, no publicado a medias**, y `CLAUDE.md` lo repite. Si eso es una
regla, su comprobación es un build que falla, no un índice más corto: hoy el
error solo se nota mirando la web en inglés y echando en falta algo.

Falta decidir también qué pasa con una serie traducida **a medias** —algunas
páginas sí y otras no—, que sí aparece en el índice, con menos páginas y con los
enlaces de anterior y siguiente saltándose las que faltan. Afecta a FR-106.

## Preguntas abiertas

Van a `aclarar` antes de ratificar los requisitos que tocan.

### Sobre `playground`

1. **¿Qué sale en los resultados de los tests?** El saneado actúa sobre el mapa
   de errores por fichero, no sobre los resultados por test, que pasan tal cual.
   Si un mensaje de aserción o una traza citara nombres o líneas del fichero
   oculto, saldría. El principio 4 de la constitución dice «ni en un mensaje de
   error»: hay que decidir si eso incluye las trazas, y si FR-002 debe cubrirlas.
2. **¿De dónde salen los valores de los límites?** 10 peticiones por minuto,
   65536 bytes, 2 ejecuciones simultáneas y 10 segundos de espera. El código no
   dice por qué esos y no otros. Hasta que alguien lo decida son números, no
   reglas. Afecta a FR-005, FR-007, FR-008 y FR-009.
3. **¿Fallar al arrancar es lo que se quiere?** Un ejercicio mal montado tumba
   todo el servicio, incluido el blog si acaban en el mismo contenedor (ver
   INT-001). Puede ser deliberado; no está escrito en ningún sitio. Afecta a
   FR-016 y FR-017.

### Sobre `contenido`

4. **¿La paridad ES/EN es una regla con diente o una costumbre?** De la respuesta
   depende A-3 y si FR-106 se queda como está o se convierte en «el build falla».
5. **¿La reserva en español de FR-108 vale también para las portadas de serie?**
   Hoy no: el esquema exige título y descripción en los dos idiomas, así que una
   serie sin textos en inglés no construye. Son dos políticas distintas para el
   mismo problema conviviendo en el mismo sitio.
6. **¿Qué pasa con las etiquetas?** Se declaran por página y por serie, se
   muestran, y no hay nada que fije si son comunes a los dos idiomas o se
   traducen. Hoy son comunes porque viven fuera del bloque de idioma.

## Una nota sobre las etiquetas de origen al incorporar

Las marcas `**Origen: [hecho]**` viven en los deltas y son para quien ratifica.
Al llevar lo ratificado a `openspec/specs/` dejan de tener sentido: allí todo es
norma, por definición. Se retiran en la tarea 3.1, y la trazabilidad de dónde
salió cada requisito se queda aquí, en el expediente archivado.
