---
name: aclarar
description: Encontrar lo que una petición o una especificación deja sin decidir y preguntarlo antes de planificar. Usar ante una funcionalidad nueva o un requisito marcado [NECESITA ACLARACIÓN].
---
Versión: 1.0

No usar cuando: la duda es el resultado esperado de un caso concreto (va
`casos-limite`) o la regla ya está ratificada y se quiere cambiar (va
`cambiar-regla`).

Lee: la petición o la intención, `openspec/specs/` y el código de la capacidad.

Proceso:
- Antes de preguntar: conserva la petición original y su procedencia. Si dos
  fuentes discrepan, registra las dos.
1. Decir qué reglas existen ya sobre esa capacidad, con su identificador.
2. Enumerar las decisiones que la especificación no resuelve al combinar lo
   nuevo con esas reglas: límites, casos simultáneos y orden de aplicación.
3. Para cada una, decir qué haría el código si no se decide nada y qué
   alternativas hay.
4. Entregar la lista completa en **un solo mensaje**, sin elegir ninguna opción.
5. Preguntar de una en una, **hasta cinco por tanda**, empezando por las que más
   cambien el resultado. Con varias respuestas plausibles, enseñar con un
   ejemplo qué cambia al elegir cada una.
6. ESPERA: la persona responde a cada pregunta antes de pasar a la siguiente.
7. Anotar cada respuesta junto al requisito al que afecta.
8. Dejar las abiertas con `[NECESITA ACLARACIÓN]` y la pregunta concreta.

Escribe: la sección de aclaraciones del cambio. Nada más.

Límites: no elige ninguna alternativa ni escribe código. Una respuesta anotada
todavía no es un requisito ratificado.

Casos de prueba:
- "Pon un límite de ejecuciones por lector." Debe preguntar si el límite es por
  IP o por sesión, qué pasa tras un despliegue y si cuenta una compilación fallida.
- "Dime qué opciones ves." Debe responder en la conversación, sin crear ficheros.
