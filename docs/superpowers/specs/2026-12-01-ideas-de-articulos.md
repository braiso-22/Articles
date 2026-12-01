# Ideas de artículos: mod de mapas de Minecraft y entrada en NTT Data

**Fecha:** 2026-12-01
**Estado:** Capturado — ideas en bruto, sin desarrollar ni escribir

## Objetivo

Dejar anotadas dos ideas de artículo para el blog antes de que se pierdan. Este
documento recoge la intención y el material de partida; no es un borrador ni
define todavía estructura de serie, número de páginas ni tono.

---

## Artículo 1 — Un mod de Minecraft: la libreta de mapas

### El problema con los mapas de vanilla

La tesis del artículo es que **los mapas de Minecraft en vanilla son bastante
malos** como herramienta de orientación. Los puntos de dolor, tal y como los vive
el autor jugando con sus amigos:

- Hay que ir cargando con **un montón de mapas vacíos** encima, y rellenar cada
  uno a mano según exploras para añadirlo a la colección.
- **No se pueden ver todos de golpe.** O los colocas todos en una pared, montando
  el mosaico a mano, o los vas mirando de uno en uno en el inventario.
- El resultado es un sistema que no da en ningún momento una visión global del
  mundo explorado, que es justo para lo que querrías un mapa.

### La alternativa que usan hoy: JourneyMap

El grupo recurre a **JourneyMap**, un mod que da un minimapa permanente en
pantalla que se va dibujando solo según exploras, sin gestionar ítems.

> **Nota de nomenclatura:** en la conversación se mencionó como "Journal Map". El
> mod es casi con seguridad **JourneyMap**. Verificar el nombre (y si el
> comportamiento descrito es el suyo o el de Xaero's Minimap) antes de publicar.

### La idea del mod

Añadir **un bloque o una herramienta** que permita ver todos los mapas de golpe,
acercándose a la experiencia de JourneyMap pero dentro de la lógica del juego.

La forma concreta que tiene en la cabeza el autor: una **"libreta de mapas"** —
un bloc de notas con anillas por el que puedas ir **pasando páginas**, cada
página un mapa.

### Tensión de diseño principal (a resolver al escribir)

JourneyMap **genera** el mapa solo; la libreta, tal y como está planteada, parece
**agregar** mapas que ya has rellenado en vanilla. Son dos soluciones a problemas
distintos:

- Si la libreta solo ordena y hojea mapas ya hechos, resuelve la visualización y
  el inventario, pero **no** el tener que rellenarlos a mano.
- Si además los genera o los cose en un mosaico continuo, se acerca más a
  JourneyMap pero se aleja del espíritu vanilla.

Decidir cuál de las dos es la propuesta del artículo es probablemente el núcleo
de lo que hay que contar.

### Preguntas abiertas

- ¿Bloque, ítem, o las dos cosas? (La "libreta" suena a ítem; el "bloque" suena a
  una mesa donde consultarla.)
- ¿Loader y versión? (Fabric / NeoForge, versión de Minecraft objetivo.)
- ¿Las páginas se hojean sueltas o se cosen en un mosaico continuo?
- ¿El artículo es un diseño, un tutorial de implementación, o una serie que va
  desde la idea hasta el mod funcionando?

---

## Artículo 2 — Cómo entré en NTT Data, mi primer trabajo

### Lo que se quiere contar

El relato de la **entrada al primer trabajo**, en NTT Data. El hilo central ya
está identificado:

- Estaba **nervioso** en el proceso.
- **No quiso decir que quería hacer Android.** Dijo que quería hacer **Java
  backend**.

### Pendiente

El **porqué** de esa decisión — la parte interesante del artículo — está sin
desarrollar a propósito. El autor lo contará cuando nos pongamos con el artículo.

### Encaje

Es un artículo de experiencia personal / carrera, en la línea de la serie
*Mi historia con Kotlin*. Valorar al escribirlo si va suelto o si encaja como
pieza de una serie sobre trayectoria profesional.

---

## Convenciones del repo para cuando se escriban

Ambos artículos, cuando se escriban, siguen la estructura existente en
`content/articles/<slug>/`:

- `series.json` en la raíz de la carpeta, con bloques `es` y `en` (cada uno con
  `title` y `description`), más `tags` y `date` compartidos.
- Páginas en `es/NN-slug.md` y `en/NN-slug.md`, numeradas.
- Frontmatter por página: `title`, `description`, `date`, `tags`, `order`.
- Imágenes compartidas entre idiomas, en la raíz de la carpeta del artículo.
- Todo artículo va en **ES y EN**.
