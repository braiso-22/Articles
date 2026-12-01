# ¿Ratificar antes o después de implementar?

**Fecha:** 2026-12-01
**Estado:** Decisión pendiente. El montaje funciona con cualquiera de las dos.

## Lo que dice el libro, literalmente

El libro define **dos ratificaciones distintas** (p53), y esto es lo que
resuelve casi toda la duda:

- **Ratificación de la intención.** Llega **antes de construir** y decide qué
  significa la petición.
- **Ratificación de la construcción.** Llega **después de verificar y antes de
  integrar**, cuando alguien que ha leído el cambio acepta que el código y las
  pruebas corresponden a lo que se ratificó.

Y añade: *cuando el libro dice solo "ratificar", se refiere a la primera*.

Así que su respuesta es clara: **la ratificación normativa va antes de
implementar**. La especificación no se toca hasta que el cambio está ratificado
y comprobado, y `openspec/specs/` solo cambia al integrar.

Lo refuerza en dos sitios más:

- Cuando el comportamiento observado demuestra que la intención inicial no
  servía, no se arregla la spec a posteriori: **se abre un cambio**, una persona
  ratifica la norma nueva y *después* se actualizan comprobaciones y código (p344).
- *Poner la prueba en verde no justifica tocar el acuerdo* (p344).

## Dónde sí encaja tu intuición

El libro **no** exige recorrer el camino entero para todo. Tiene dos válvulas:

**1. El cambio que no toca comportamiento acordado.** Un color, un texto, una
errata: se entrega en un solo commit con sus pruebas y una línea
`Sin-especificación: <motivo>` en el mensaje. Pasa por la CI **sin deltas y sin
ratificación** (p489-490). Lo que no permite es que el agente rebaje por su
cuenta el tipo de un cambio: el tipo lo lleva escrito el requisito.

**2. La reingeniería de especificaciones.** Se puede extraer una especificación
de un código que ya existe. Pero exige marcarla como *descripción del
comportamiento actual, no reglas ratificadas*, y clasificar cada punto en hecho,
inferencia o anomalía. El libro nombra la trampa (p42-44): una spec escrita a
posteriori **da la sensación de que el sistema recuerda por qué es como es,
cuando solo describe lo que hace**.

Eso es exactamente lo que se pierde con tu variante. No el *qué* — ese lo
recuperas mirando el código. El *por qué*. Dentro de seis meses, leyendo un
requisito escrito después de implementarlo, no podrás distinguir qué decisiones
fueron deliberadas y cuáles fueron lo que salió.

## La pregunta que de verdad decide la posición

No es cuándo firmas. Es: **cuando la spec y el código discreparon, ¿cuál cambió?**

- Si ajustaste la spec para que coincidiera con lo construido → eso es
  **spec-first**: manda el código, y la especificación envejecerá.
- Si decidiste por los méritos y a veces cambiaste el código → sigues en
  **spec-anchored**, aunque firmes después.

Lo que define la posición es el cuarto criterio de la tabla del espectro (p176):
qué artefacto manda en el conflicto, no quién teclea ni en qué orden.

## Lo que el libro sí propone para esta tensión: graduar el rigor

Aquí me corrijo. En la primera versión de este documento propuse una opción
"mixta" (intención breve antes, especificación completa después) **que es mía, no
del libro**. El libro tiene su propia respuesta a la misma tensión, y es mejor
razonada, así que la que manda es la suya.

El libro discute a Piskala, que deja los cambios pequeños **fuera** del SDD. No
está de acuerdo: dejarlos fuera *abre un coladero por donde el código empieza a
divergir*. Su alternativa es **graduar el rigor en lugar de apagarlo**: una regla
en `CLAUDE.md` ajusta cuántas comprobaciones se pasan según el **alcance del
cambio**, y deja claro quién decide esa clasificación.

Su ejemplo es directo: corregir el texto de un menú se entrega sin ronda de
revisión; subir el tope de bolas modifica un requisito, y eso **lo revisa una
persona antes de tocar el código**.

Y al analizar Kiro admite algo muy cercano a tu intuición (p270): *un cambio
pequeño y bien entendido puede ir por Quick Spec y revisarse de una vez al
final; uno que exija discutir el comportamiento o el diseño pide las pausas*.
Con la coletilla de que las comprobaciones que se exijan después **dependen del
riesgo del cambio**, sea cual sea la modalidad.

### La diferencia que importa

Mi "mixta" movía **cuándo** se ratifica, para todos los cambios por igual. La
graduación del libro cambia **cuánto** se ratifica, según el cambio, y mantiene
el orden para lo que toca comportamiento acordado. No es lo mismo, y la segunda
no abre el coladero.

## Las opciones, corregidas

| | Qué propone | De quién es |
|---|---|---|
| **A. Orden estricto** | La intención se ratifica antes de construir, siempre | Del libro |
| **B. Ratificar después** | Implementar y ratificar la spec corregida al final | Tuya |
| **C. Graduar por alcance** | Sin revisión para lo que no toca comportamiento; ratificación antes para lo que sí | **Del libro**, y es su recomendación |

**C es la que adopta este proyecto**, y está escrita en
`docs/definicion-de-listo.md` como tabla de graduación. Cumple tu instinto ágil
en todo lo que no toca comportamiento acordado —que en un blog es la mayoría del
trabajo— sin perder el ancla donde importa: los límites del servidor y el
saneado de los tests ocultos.

Si aun así quieres probar **B** para evaluarla, el sitio honesto es un cambio
concreto y anotado como experimento, no la política por defecto.

## Nota

En entornos regulados el orden suele venir impuesto. Anotado que en WinOps se
trabaja ratificando sobre lo implementado: es un dato de que B es viable en la
práctica, no solo una comodidad.
