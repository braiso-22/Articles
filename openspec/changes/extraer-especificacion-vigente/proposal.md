# Proposal

## Why

El proyecto adoptó el montaje SDD el 2026-12-01, pero `openspec/specs/` está
vacío: la especificación vigente no existe. Todo lo que el proyecto sabe de sí
mismo sigue en `docs/superpowers/`, en el formato anterior —specs de diseño sin
identificador ni escenarios— y en planes de ejecución que invocan una skill de un
plugin ya desinstalado. Mientras eso siga así, el principio 8 de la constitución
(«la especificación ratificada manda sobre el código») no tiene sobre qué
aplicarse.

Origen: [INT-004](../../../intentions/INT-004.md) y, para la retirada del
playground, [INT-005](../../../intentions/INT-005.md).

## What Changes

Se propone la **primera especificación vigente** de la capacidad `contenido`, que
ya existe y funciona, y se **retira el playground**.

Lo que entra es **reingeniería de especificación**, no diseño nuevo. Por eso
cada requisito llega con una etiqueta que dice de dónde sale:

- **[hecho]** — lo comprueba una prueba que existe hoy y pasa.
- **[inferencia]** — se deduce leyendo el código, sin prueba que lo fije.
- **[anomalía]** — parece un defecto; no se corrige aquí.

Esta propuesta **describe lo que el programa hace hoy. No son reglas
ratificadas.** La advertencia es de `docs/sdd/orden-de-ratificacion.md` y del
libro del que sale el montaje: una spec escrita a posteriori da la sensación de
que el sistema recuerda por qué es como es, cuando solo describe lo que hace.

Quien ratifique decide **requisito a requisito** qué acepta como norma. Las
inferencias que no se acepten se quedan fuera o pasan por `aclarar`; las
anomalías no se arreglan aquí: salen a `corregir-fallo` con intención propia.

### La retirada del playground

El delta de `playground` llegó a esta propuesta con 17 requisitos extraídos del
módulo `:server`. Al ratificarlo, el 2026-12-02, se decidió **no aceptar ninguno
y retirar la capacidad entera**: el único componente que aceptaba y ejecutaba
código de un desconocido no lo usaba nadie —ningún widget en `app/webApp`, ni una
mención en los artículos, y un solo ejercicio de andamio—, y concentraba todo el
riesgo del despliegue. El motivo completo está en `INT-005`.

Por eso este cambio **sí toca código**, al contrario de lo que decía su primera
versión: borra `server/`, `content/articles/playground-demo/` y
`docker-compose.yml`, que solo levantaba el `kotlin-compiler-server`.

## Capabilities

### New Capabilities

- `contenido`: el sitio estático de artículos — series bilingües ES/EN,
  navegación entre páginas e índice.

### Removed Capabilities

- `playground`: retirado antes de llegar a `openspec/specs/`. Nunca fue norma, y
  no lo será. El delta que lo describía se puede recuperar del historial de git.

### Modified Capabilities

Ninguna: `openspec/specs/` está vacío.

La capacidad `despliegue` **no entra aquí**. No está implementada, así que no hay
nada que extraer: vive como intención en [INT-001](../../../intentions/INT-001.md).

## Impact

- **Código:** se borran `server/`, `content/articles/playground-demo/` y
  `docker-compose.yml`, y se descuelgan de `settings.gradle.kts` y
  `build.gradle.kts`. Todo sigue en el historial de git. El comportamiento del
  sitio no cambia: nada en `app/webApp` llamaba al servidor.
- **Especificación:** crea `openspec/specs/contenido/` al incorporarse, no antes.
- **Constitución:** el principio 4 (los tests ocultos nunca se filtran) se retira
  por quedarse sin sujeto. El principio 5 se generaliza a cualquier endpoint
  público, para que siga sirviendo con el backend de pruebas que `INT-005`
  anuncia.
- **`dientes.yaml`:** sigue vacío. Las cuatro candidatas que tenía anotadas en
  comentario apuntaban las cuatro a pruebas del servidor y se van con él.
- **Documentación:** al incorporar, `docs/superpowers/` desaparece. Los planes de
  ejecución ya se borraron en este cambio: estaban ejecutados, con los 97
  checkboxes sin marcar, y siguen en el historial de git.
- **Riesgo:** ratificar a ciegas. Si se acepta el bloque entero sin leerlo,
  quedan como norma decisiones que nadie tomó —las marcadas [inferencia]— y el
  proyecto se queda con el *qué* creyendo que tiene el *porqué*.
