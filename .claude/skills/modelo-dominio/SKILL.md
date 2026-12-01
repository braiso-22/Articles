---
name: modelo-dominio
description: Proponer el modelo de dominio o las reglas de cálculo de las partes que deben dar siempre el mismo resultado, y separar lo que cabe en ellas del comportamiento que se escribe aparte.
---
Versión: 1.0

Lee: los requisitos del cambio y `docs/glosario.md`.

Proceso:
1. Identificar qué parte del cambio es **determinista**: dadas las mismas
   entradas, siempre el mismo resultado.
2. Proponer entidades, objetos valor y agregados con los nombres del glosario.
3. Separar lo que cabe en el modelo de lo que es efecto (red, ficheros, reloj).
4. Señalar qué decisiones no caben en el modelo y necesitan un ADR.
5. Antes de pedir ratificación, ofrecer una proyección breve: una tabla de
   transiciones o un diagrama, no páginas de prosa.

Escribe: el modelo en texto, dentro del cambio.

Límites: no elige tecnología de persistencia ni escribe código.

Casos de prueba:
- El registro de ejercicios. Debe modelar Ejercicio, Starter y Tests ocultos
  como objetos valor y dejar la lectura de disco fuera del modelo.
- Un cambio puramente de CSS. Debe decir que no hay modelo que proponer.
