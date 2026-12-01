---
name: requisitos
description: Redactar los requisitos de un cambio con identificador, plantilla EARS y los términos del glosario, sin elegir tecnología.
---
Versión: 1.0

No usar cuando: los requisitos ya están escritos y lo que falta son ejemplos
(va `escenarios`) o casos frontera (va `casos-limite`).

Lee: la intención en `intentions/` y `docs/glosario.md`.

Proceso:
1. Enumerar los actores: lector, autor, el propio servidor, servicios externos.
2. Redactar cada requisito con `docs/plantillas/requisito.md`, identificador
   `FR-NNN` y patrón EARS (`CUANDO <disparador>, el sistema DEBERÁ <respuesta
   observable>`; o el patrón que corresponda si no depende de un evento).
3. Usar **solo** los términos del glosario. Si falta uno, proponerlo allí.
4. No elegir tecnología: el requisito dice qué se observa, no cómo se construye.
5. Marcar lo que no se pueda decidir con `[NECESITA ACLARACIÓN]`.
6. Antes de pedir la ratificación de un conjunto largo, ofrecer una **proyección
   breve** (una tabla de transiciones o de fronteras) para que se valide el
   comportamiento sin aprobar páginas de prosa sin leer.

Escribe: los requisitos dentro del cambio en `openspec/changes/`.

Límites: no escribe en `openspec/specs/` ni da nada por ratificado.

Casos de prueba:
- "El playground debe limitar las ejecuciones." Debe producir un `FR-NNN`
  observable, no "usar un token bucket".
- Un término fuera del glosario. Debe proponerlo en vez de usarlo a su aire.
