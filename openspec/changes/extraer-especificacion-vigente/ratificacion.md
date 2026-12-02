# Acta de ratificación — extraer-especificacion-vigente

**Quien ratifica:** brais
**Fecha:** 2026-12-02
**Revisión sometida a ratificación:** `453bb16` — la revisión en la que estaban
escritos los 25 requisitos y las cuatro intenciones. Es lo que se leyó y lo que
se decidió.

Escrita en sesión distinta de la que redactó los deltas, como pide la
constitución, y al día siguiente.

## Cómo se hizo

Requisito a requisito, con el texto literal delante y contrastando cada etiqueta
de origen contra las pruebas que existen de verdad en el repositorio. **Cuatro
etiquetas no se sostuvieron** y eso cambió la decisión en tres de ellas: están
anotadas abajo, cada una en su sitio.

Las etiquetas decían de dónde sale cada requisito: **[hecho]**, lo comprueba una
prueba que existe y pasa; **[inferencia]**, se deduce leyendo el código y nadie
lo comprueba. Aceptar una inferencia obliga a escribir después la prueba.

## 1. Las cuatro intenciones

| | Qué recoge | Decisión |
|---|---|---|
| [INT-001](../../../intentions/INT-001.md) | Desplegar en Azure, con un entorno por PR | ☑ **corregida y confirmada** |
| [INT-002](../../../intentions/INT-002.md) | Artículo del mod de Minecraft, la libreta de mapas | ☑ confirmada |
| [INT-003](../../../intentions/INT-003.md) | Artículo de la entrada en NTT Data | ☑ confirmada |
| [INT-004](../../../intentions/INT-004.md) | Retirar superpowers y pasar sus specs al modelo nuevo | ☑ confirmada |

**INT-001 se corrigió durante la ratificación.** Su no negociable decía que si
una pieza solo se puede activar clicando en el portal, «no sirve y hay que buscar
otra vía». Lo que se quería pedir era otra cosa: **pipeline primero, terminal con
`az` y `gh` después, portal nunca**. El texto se ajustó antes de confirmarlo, así
que lo ratificado es la versión corregida, no la de `453bb16`.

Las protecciones de INT-001 —rate limiting, geo-filtering y límite de gasto con
alerta— **siguen siendo no negociables** aunque desaparezca el playground, porque
el sitio va a ser banco de pruebas de back y de front.

## 2. Capacidad `playground` — retirada entera

**Ninguno de los 17 requisitos entra.** Al llegar al cuarto, la decisión dejó de
ser requisito a requisito: se retira la capacidad y el código con ella. El motivo
está en [INT-005](../../../intentions/INT-005.md).

En corto: era la única pieza que aceptaba y ejecutaba código de un desconocido,
concentraba todo el riesgo del despliegue, y **no lo usaba nadie** — ningún widget
en `app/webApp`, ninguna mención en los artículos, un solo ejercicio de andamio.

Que se cayera al cuarto requisito y no en bloque es el argumento a favor del
procedimiento: ratificando en bloque habría entrado entera.

Lo que se encontró al ratificarla, y que se pierde con el código, queda anotado
en `design.md`. Lo más serio: **`sanitizeCompilerResponse` podía no estar
haciendo nada**, y la única prueba que lo habría detectado estaba *gated* y nunca
se ejecutó.

## 3. Capacidad `contenido` — 8 requisitos

| Id | Qué fija | Etiqueta que traía | Decisión |
|---|---|---|---|
| FR-101 | El sitio se sirve estático, sin servicio detrás | hecho → **inferencia** | ☑ acepto, **con prueba pendiente** |
| FR-102 | Una serie es una carpeta de páginas ordenadas | hecho | ☑ acepto |
| FR-103 | ES sin prefijo, EN bajo `/en` | hecho | ☑ acepto |
| FR-104 | Conmutador de idioma calculado por ruta | hecho | ☑ acepto |
| FR-105 | Navegación anterior / siguiente dentro de la serie | hecho | ☑ acepto |
| FR-106 | Índice de series por fecha descendente | hecho | ✗ **fuera** |
| FR-107 | La construcción valida lo que publica | hecho → **esquema** | ☑ acepto, **con prueba pendiente** |
| FR-108 | Textos de interfaz con reserva en español | hecho → **inferencia** | ☑ acepto, **con prueba pendiente** |

**Entran siete. Sale uno.**

### Las etiquetas que no se sostuvieron

- **FR-101.** Decía [hecho] y lo respaldaba «el proyecto construye a `dist/`».
  Eso no es una prueba: `astro.config.ts` no declara `output`, así que el sitio
  es estático **por defecto de Astro**. Si alguien pone `output: 'server'`, no
  falla nada. Aceptado como inferencia.
- **FR-107.** Decía [hecho] y lo respalda el esquema de Zod de
  `content.config.ts`. Es real —el build falla de verdad— pero no hay nada que
  impida relajar el esquema mañana. Aceptado, con prueba pendiente.
- **FR-108.** Decía [hecho] y citaba `i18n.test.ts`. La prueba que lo vigilaba
  **no vigila eso**: se llama `cae a ES si falta la clave en EN` y lo que hace es
  `expect(t('es')('nav.articles')).toBe('Artículos')` — pide el texto en español
  y comprueba que sale en español. Además, el `??` de `i18n.ts:38` solo se
  dispara si a `en` le falta una clave que `es` tiene, y eso hoy **no compila**,
  porque `UiKey` se define a partir de las claves de `es`. Aceptado como
  inferencia, con la prueba de verdad pendiente.
- **FR-013 y FR-014** del playground tenían el mismo problema —la prueba cubría
  solo la mitad de lo que el requisito afirmaba— pero la capacidad se retiró
  antes de llegar a ellos.

### Por qué FR-106 se queda fuera

Describía el índice tal como funciona, y tal como funciona **esconde** las series
sin páginas en el idioma que se construye. Ratificarlo habría convertido en norma
lo contrario del principio 2 de la constitución. Vuelve a proponerse cuando
`INT-006` arregle el comportamiento.

## 4. Las preguntas abiertas

| | Pregunta | Respuesta |
|---|---|---|
| 1 | ¿Qué sale en los resultados por test? | Se cae con el playground |
| 2 | ¿De dónde salen los valores de los cuatro límites? | Se cae con el playground |
| 3 | ¿Fallar al arrancar con un ejercicio mal montado es deliberado? | Se cae con el playground |
| 4 | ¿La paridad ES/EN es regla con diente o costumbre? | **Regla: el build falla.** Ver `INT-006` |
| 5 | ¿La reserva en español vale para las portadas de serie? | **No.** Interfaz permisiva, contenido y portadas estrictos |
| 6 | ¿Las etiquetas son comunes a los dos idiomas o se traducen? | **Se traducen.** Ver `INT-007` |

La numeración se mantiene aunque tres preguntas hayan desaparecido, para que las
referencias escritas antes del 2026-12-02 sigan apuntando a donde apuntaban.

## 5. Lo que queda abierto al firmar

**Tres pruebas que hay que escribir** antes de que FR-101, FR-107 y FR-108 se
puedan anotar como dientes. Las tres reglas entran en la especificación vigente
sin nada que las vigile, y eso está aceptado a sabiendas.

**Tres intenciones nuevas**, todas en ESPERA:

- [INT-005](../../../intentions/INT-005.md) — retirar el playground. **Confirmada
  y ejecutada** en este mismo cambio.
- [INT-006](../../../intentions/INT-006.md) — la paridad ES/EN la hace cumplir la
  construcción. Pendiente de confirmar.
- [INT-007](../../../intentions/INT-007.md) — las etiquetas se traducen.
  Pendiente de confirmar.

**Dos cambios en la constitución**, preguntados y aceptados:

- Principio 4 (los tests ocultos nunca se filtran): **retirado**, sin sujeto.
- Principio 5: **generalizado** de «nada que acepte código ajeno» a «ningún
  endpoint público», para que siga sirviendo con lo que venga.

Ningún número se reutiliza, ni aquí ni en el glosario ni en el catálogo de
riesgos: medio repositorio referencia los principios por su número.
