---
name: portabilidad
description: Reconstruir el entorno desde el repositorio y repetir un cambio ya cerrado con otro modelo y los mismos verificadores.
---
Versión: 1.0

Usar cuando: se quiera comprobar que el proyecto no depende de un modelo
concreto, o antes de cambiar de modelo o de herramienta.

Lee: el repositorio, sin acceso a la conversación original.

Proceso:
1. Elegir un cambio ya cerrado y archivado.
2. Reconstruir el entorno **solo desde el repositorio**: dependencias,
   versiones, variables documentadas.
3. Partir del commit anterior al cambio y repetirlo con otro modelo, con los
   mismos verificadores (pruebas, `openspec validate`, linter).
4. Anotar qué ayuda necesitó cada entorno y qué información faltaba en el
   repositorio.
5. Si hizo falta algo que solo estaba en la conversación, eso es un hueco:
   llevarlo a `docs/` y anotarlo como aprendizaje.

Escribe: `docs/ensayos.md` con el resultado de cada prueba de portabilidad.

Límites: no modifica el cambio original. Mide, no arregla.

Casos de prueba:
- Un cambio que no se puede repetir sin preguntar. Debe anotar qué faltaba.
- Un cambio repetible con las mismas pruebas en verde. Debe anotarlo con las
  diferencias de ayuda necesaria.
