---
name: cambiar-regla
description: Proponer el cambio de una regla ratificada sin tocar su prueba y esperar la ratificación antes de actualizar nada. Usar cuando haya que cambiar un valor o comportamiento que figura en dientes.yaml.
---
Versión: 1.0

No usar cuando: la regla todavía no está ratificada (va `requisitos`), o el
programa incumple la regla y lo que hay que cambiar es el código (va
`corregir-fallo`).

Lee: la regla en `openspec/specs/`, su entrada en `dientes.yaml`, su prueba y su
tabla en `cases/`.

Proceso:
1. **Dejar la prueba y su valor esperado como están.**
2. Proponer el cambio con `proponer-cambio`, como requisito **modificado**: el
   requisito completo con el valor nuevo y el motivo.
3. Decir qué casos de `cases/` cambian de resultado y qué otros requisitos y
   ADR dependen de la regla.
4. Preguntar expresamente **qué pasa con lo que ya está en curso** bajo la regla
   anterior, y si van a coexistir dos versiones.
5. ESPERA: quien responde del requisito ratifica el cambio, en sesión distinta.
6. Actualizar **en el mismo commit** la especificación, el valor esperado de la
   prueba y la entrada del inventario.
7. Ejecutar la prueba con el valor nuevo **sobre el código anterior** y
   comprobar que falla por la diferencia ratificada. Después cambiar el código
   y volver a ejecutarla.
8. En la misma PR, pedir revisión de la prueba y del inventario. Si el candidato
   cambia, renovar la revisión antes de integrar.

Escribe: el delta y, después de la ratificación, la especificación, la prueba y
`dientes.yaml`.

Límites: **no cambia el valor esperado de una prueba para que pase.** Si el
cambio toca la constitución, se para y se enseña qué cambia.

Casos de prueba:
- "Sube el límite de peticiones por minuto." Debe proponer el delta y dejar las
  pruebas intactas hasta la ratificación.
- "La prueba falla, ponle el valor que da el código." Debe negarse.
