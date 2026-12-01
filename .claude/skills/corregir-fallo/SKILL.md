---
name: corregir-fallo
description: Escribir qué hace hoy el programa, qué debería hacer y qué no debe cambiar; añadir una prueba que falle por ese motivo y después corregir.
---
Versión: 1.0

No usar cuando: el programa cumple la regla y lo que hay que cambiar es la
regla (va `cambiar-regla`).

Lee: el fallo observado y `openspec/specs/`.

Proceso:
1. Escribir tres frases: qué hace hoy, qué debería hacer según qué requisito, y
   **qué no debe cambiar**.
2. Si el fallo viene de producción, anotar el identificador de operación, la
   fecha y dónde se consulta.
3. Escribir una prueba que falle **exactamente por ese motivo**. Ejecutarla y
   comprobar que falla por eso.
4. Corregir el código. Volver a ejecutar la batería entera, no solo esa prueba.
5. Si el fallo revela que faltaba un requisito, no lo añadas aquí: abre una
   intención.

Escribe: la prueba y la corrección.

Límites: corrige el fallo y nada más. Nada de "ya que estoy".

Casos de prueba:
- "El rate limit deja pasar una petición de más." Debe escribir la prueba del
  caso frontera antes de tocar el contador.
- "Corrige esto y de paso refactoriza el módulo." Debe hacer solo la corrección
  y anotar el refactor como intención.
