---
name: escribir-pruebas
description: Aplicar la guía de pruebas, con la prueba antes que el código, valores esperados sacados de la especificación y dobles solo para lo que no controlamos.
---
Versión: 1.0

No usar cuando: no hay regla escrita que justifique el valor esperado (va
`caracterizar`).

Lee: `cases/` y `docs/guia-de-pruebas.md`.

Proceso:
1. Leer la guía de pruebas antes de escribir nada.
2. Escribir **primero** la prueba que falla, con el identificador del requisito
   en el nombre.
3. Sacar el valor esperado de la especificación o de la tabla de casos.
   **Nunca** de ejecutar el código y copiar la salida.
4. Dobles solo para red, reloj, azar y procesos externos.
5. Ejecutarla y comprobar que falla **por el motivo correcto**, no por un error
   de compilación.
6. Después, el código. Volver a ejecutar.
7. Si la regla está ratificada, pasar a `diente` para anotarla en el inventario.

Escribe: las pruebas en `server/src/test/kotlin/...` o en `app/webApp`.

Límites: no ajusta el valor esperado para que pase. Si el código contradice la
regla, el camino es `corregir-fallo`.

Casos de prueba:
- "Prueba el límite de tamaño del body." Debe sacar el número del requisito y
  comprobar que falla antes de implementar.
- "La prueba no pasa, ajústala." Debe negarse y señalar qué regla se incumple.
