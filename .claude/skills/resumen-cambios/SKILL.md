---
name: resumen-cambios
description: Resumir los cambios sin confirmar y señalar riesgos. Usar al revisar el diff antes de un commit o de abrir una PR.
---
Versión: 1.0

Proceso:
1. Ejecutar `git diff HEAD`.
2. Resumir qué cambió, por áreas.
3. Señalar pruebas ausentes, manejo de errores insuficiente y cualquier
   decisión que no estuviera en el plan.
4. Aclarar que **los ficheros sin seguir no salen en ese diff**; si hace falta,
   consultar `git status --short`.

Escribe: nada. El resumen va en la conversación.

Límites: es una lectura, no una verja. Lo que tiene que detener un cambio lo
comprueba la CI.

Casos de prueba:
- Un diff con un fichero nuevo sin añadir. Debe avisar de que no aparece.
- Un cambio en `server/` sin cambio en pruebas. Debe señalarlo.
