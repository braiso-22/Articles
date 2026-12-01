---
name: incorporar-cambio
description: Con el cambio ratificado y verificado, llevar los deltas a la especificación vigente y archivar el expediente. Usar después de cierre y antes de integrar.
---
Versión: 1.0

**Se apoya en OpenSpec**: `/openspec-sync-specs` incorpora los deltas y
`/openspec-archive-change` archiva el expediente.

No usar cuando: falta la ratificación, o los deltas han cambiado después de
ratificarse.

Lee: el cambio y su ratificación.

Proceso:
1. **Comprobar la ratificación**: que `proposal.md` anota quién ratificó, cuándo
   y **qué revisión**. Comparar esa revisión con el fichero de deltas actual.
   Si cambió después, **parar** y pedir nueva ratificación.
2. Ejecutar `openspec validate <cambio> --strict`.
3. Incorporar los deltas a `openspec/specs/` **en la rama candidata**.
4. Comprobar que cada regla nueva que lo merezca tiene su entrada en
   `dientes.yaml` (va por `diente`).
5. Archivar el expediente del cambio.
6. **Archivar no es integrar.** La especificación de `main` solo cambia cuando
   se integra un commit ratificado que ha pasado la CI.

Escribe: `openspec/specs/` y el archivo del cambio.

Límites: no integra en `main`. No archiva con tareas o comportamiento pendientes.

Casos de prueba:
- Deltas editados tras la ratificación. Debe detenerse.
- "Archívalo, ya lo integro luego." Debe recordar que archivar no integra y
  comprobar antes que la CI pasó sobre el candidato.
