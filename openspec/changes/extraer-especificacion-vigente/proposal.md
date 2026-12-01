# Proposal

## Why

El proyecto adoptó el montaje SDD el 2026-12-01, pero `openspec/specs/` está
vacío: la especificación vigente no existe. Todo lo que el proyecto sabe de sí
mismo sigue en `docs/superpowers/`, en el formato anterior —specs de diseño sin
identificador ni escenarios— y en planes de ejecución que invocan una skill de un
plugin ya desinstalado. Mientras eso siga así, el principio 8 de la constitución
(«la especificación ratificada manda sobre el código») no tiene sobre qué
aplicarse, y las invariantes reales del `:server` dependen de que nadie borre sus
pruebas por descuido.

Origen: [INT-004](../../../intentions/INT-004.md).

## What Changes

Se propone la **primera especificación vigente** de dos capacidades que ya
existen y funcionan: `playground` y `contenido`. No se toca una línea de
`server/` ni de `app/`.

Lo que entra es **reingeniería de especificación**, no diseño nuevo. Por eso
cada requisito llega con una etiqueta que dice de dónde sale:

- **[hecho]** — lo comprueba una prueba que existe hoy y pasa.
- **[inferencia]** — se deduce leyendo el código, sin prueba que lo fije.
- **[anomalía]** — parece un defecto; no se corrige aquí.

Esta propuesta **describe lo que el programa hace hoy. No son reglas
ratificadas.** La advertencia es de `docs/sdd/orden-de-ratificacion.md` y del
libro del que sale el montaje: una spec escrita a posteriori da la sensación de
que el sistema recuerda por qué es como es, cuando solo describe lo que hace. El
*porqué* de estas decisiones está en `docs/superpowers/specs/` y se traslada a
`adr/` como parte de este cambio, antes de borrar nada.

Quien ratifique decide **requisito a requisito** qué acepta como norma. Las
inferencias que no se acepten se quedan fuera o pasan por `aclarar`; las
anomalías no se arreglan aquí: salen a `corregir-fallo` con intención propia.

## Capabilities

### New Capabilities

- `playground`: el servicio que recibe el código del lector, le inyecta la suite
  de tests oculta, lo ejecuta acotado y devuelve el resultado sin filtrar los
  tests.
- `contenido`: el sitio estático de artículos — series bilingües ES/EN,
  navegación entre páginas e índice.

### Modified Capabilities

Ninguna: `openspec/specs/` está vacío.

La capacidad `despliegue` **no entra aquí**. No está implementada, así que no hay
nada que extraer: vive como intención en [INT-001](../../../intentions/INT-001.md).

## Impact

- **Código:** ninguno. Este cambio no modifica el comportamiento del programa.
- **Especificación:** crea `openspec/specs/playground/` y `openspec/specs/contenido/`
  al incorporarse, no antes.
- **`dientes.yaml`:** hoy está vacío. Las reglas que se ratifiquen aquí y ya
  tengan prueba que las vigile se anotan como dientes al incorporar el cambio —
  en particular el no-filtrado de los tests ocultos y los cuatro límites del
  endpoint de ejecución, que la constitución ya nombra en los principios 4 y 5.
- **Documentación:** al incorporar, `docs/superpowers/` desaparece. Los planes de
  ejecución ya se borraron en este cambio: estaban ejecutados, con los 97
  checkboxes sin marcar, y siguen en el historial de git.
- **Riesgo:** ratificar a ciegas. Si se acepta el bloque entero sin leerlo,
  quedan como norma decisiones que nadie tomó —las marcadas [inferencia]— y el
  proyecto se queda con el *qué* creyendo que tiene el *porqué*.
