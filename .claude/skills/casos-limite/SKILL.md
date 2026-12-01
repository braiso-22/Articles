---
name: casos-limite
description: Preparar la tabla de casos límite de una regla antes de escribir sus pruebas. Usar cuando se pida probar un requisito o cuando cambie un valor que fija el comportamiento, como un máximo o un límite.
---
Versión: 1.0

No usar cuando: la regla todavía no existe (va `requisitos`).

Lee: la regla y `cases/`.

Proceso:
1. Identificar el valor que fija el comportamiento (un máximo, un umbral, una
   ventana de tiempo, un tamaño).
2. Construir la tabla con `docs/plantillas/casos.md`: para cada entrada, el
   resultado esperado y qué decisión fija ese caso.
3. Incluir siempre los tres de alrededor del límite: justo debajo, justo encima
   y el valor exacto. Y los degenerados: cero, vacío, nulo, uno.
4. Marcar como **dudoso** todo caso cuyo resultado no se deduzca de la regla.
5. ESPERA: la persona revisa la tabla y decide los casos dudosos.
6. Anotar quién ratificó, la fecha y la revisión.

Escribe: `cases/FR-NNN.md`.

Límites: no escribe las pruebas; eso lo hace `escribir-pruebas`. No decide los
casos dudosos por su cuenta.

Casos de prueba:
- Un rate limit de N por minuto. Debe incluir N-1, N, N+1 y la petición que
  llega justo al cambiar la ventana.
- Un caso sin resultado deducible. Debe marcarlo dudoso y esperar.
