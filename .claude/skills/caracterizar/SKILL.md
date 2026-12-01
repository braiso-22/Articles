---
name: caracterizar
description: Escribir pruebas de caracterización de un módulo sin pruebas antes de cambiarlo. Usar cuando haya que tocar código cuyo comportamiento actual no está fijado.
---
Versión: 1.0

No usar cuando: la regla ya está ratificada (va `escribir-pruebas`, con el valor
esperado de la especificación).

Lee: el módulo que se va a cambiar y las pruebas que ya existan.

Proceso:
1. Elegir entradas repetibles: datos fijos, semillas y entradas grabadas.
2. Ejecutar el módulo con esas entradas y guardar la salida que produce hoy.
3. Anotar la versión del código y el entorno de cada salida. Si dos ejecuciones
   con la misma entrada difieren, anotar la diferencia en vez de elegir una.
4. Escribir pruebas que comparen cada ejecución nueva con la salida guardada.
5. **Marcarlas como descripción del comportamiento actual, no como reglas.**
6. Si una salida parece un defecto, apuntarla como pregunta sin corregirla.
7. ESPERA: una persona da por buena la salida guardada o señala el defecto.

Escribe: `server/src/test/kotlin/.../caracterizacion/`, con entradas, salida
guardada y pruebas.

Límites: no cambia el código. La salida guardada dice lo que el sistema hace,
todavía no si coincide con lo que debería hacer.

Casos de prueba:
- "Vamos a tocar el sanitizador." Debe grabar la salida actual para un conjunto
  fijo de respuestas del compilador antes de cambiar nada.
- "Esta salida está mal, arréglala." Debe apuntarla como pregunta.
