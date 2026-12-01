# Definición de listo

Condiciones que tiene que cumplir un cambio **antes de empezar a construirlo**.
Si falta alguna, se pregunta en vez de suponer.

1. Existe una intención en `intentions/` con quién lo pide y qué problema
   resuelve.
2. El cambio está clasificado: ¿toca comportamiento acordado o no?
   - **No lo toca** (un color, un texto, una errata, una imagen): va en un solo
     commit con la línea `Sin-especificación: <motivo>`. No necesita delta.
   - **Lo toca**: necesita propuesta, deltas y ratificación.
3. Si necesita delta, cada requisito tiene identificador y **al menos un
   escenario** con GIVEN / WHEN / THEN.
4. Las preguntas abiertas están resueltas o marcadas `[NECESITA ACLARACIÓN]`
   con la pregunta concreta.
5. Se sabe qué prueba va a demostrar que el cambio funciona, y si esa prueba
   entra en `dientes.yaml`.
6. Si toca una regla que ya está en `dientes.yaml`, el camino es
   `cambiar-regla`, no editar la prueba.

## Graduación por alcance

El rigor se **gradúa, no se apaga**: dejar los cambios pequeños fuera del
proceso abre un coladero por donde el código diverge. Lo que cambia es cuántas
comprobaciones se pasan, no si se pasan.

**Quien clasifica es una persona, no el agente.** El agente propone el tramo y
se detiene si no está claro; nunca rebaja el tramo por su cuenta.

| Tramo | Qué entra ahí | Qué se le exige |
|---|---|---|
| **1. No toca comportamiento acordado** | una errata, un texto, un color que respeta el contraste, una imagen, una traducción | commit con sus pruebas y línea `Sin-especificación: <motivo>`. Sin delta, sin ratificación. Pasa por la CI |
| **2. Comportamiento nuevo que no toca ninguna regla con diente** | un artículo nuevo, una página, un ejercicio nuevo del playground | intención + delta + escenarios. Ratificación de la intención antes de construir |
| **3. Toca una regla ratificada o un riesgo del catálogo** | los límites del servidor, el saneado, el contrato con el front, cualquier cosa bajo `dientes.yaml` | el recorrido entero, por `cambiar-regla`. Ratificación antes de tocar el código, revisión de la prueba y del inventario en la PR |

En caso de duda entre dos tramos, se sube al más alto.
