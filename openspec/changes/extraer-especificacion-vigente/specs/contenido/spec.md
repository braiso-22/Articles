# Spec Delta

## Purpose

Publicar los artículos del blog como un sitio estático bilingüe: series de varias
páginas ordenadas, navegables en español e inglés, que se leen sin que haya
ningún servicio detrás.

## ADDED Requirements

### Requirement: FR-101 — El sitio se sirve estático
El sitio SHALL poder servirse como ficheros estáticos, sin depender de ningún
servicio en marcha para que los artículos se lean. **Origen: [hecho]** — el
proyecto construye a `dist/`. Es el principio 3 de la constitución.

#### Scenario: El servicio de ejecución está caído
- **WHEN** el servicio del playground no está disponible
- **THEN** las páginas de artículos se siguen leyendo

### Requirement: FR-102 — Una serie es una carpeta de páginas ordenadas
El sitio SHALL tomar cada carpeta de `content/articles/` como una serie, cuyas
páginas se ordenan por el número declarado en su portada. **Origen: [hecho]** —
`articles.test.ts`.

#### Scenario: Páginas de una serie
- **WHEN** se pide el contenido de una serie en un idioma
- **THEN** se obtienen solo las páginas de esa serie y ese idioma, ordenadas por
  su número

### Requirement: FR-103 — Rutas por idioma
El sitio SHALL publicar las páginas en español sin prefijo de idioma y las
inglesas bajo `/en`. **Origen: [hecho]** — `i18n.test.ts`, `articles.test.ts`.

#### Scenario: Página en español
- **WHEN** se construye la dirección de una página en español
- **THEN** no lleva prefijo de idioma

#### Scenario: Página en inglés
- **WHEN** se construye la dirección de una página en inglés
- **THEN** va bajo `/en`

### Requirement: FR-104 — Conmutador de idioma por ruta
El sitio SHALL ofrecer en cada página el salto a la misma página en el otro
idioma, calculado a partir de la ruta. **Origen: [hecho]** — `switchLocalePath`.
Por eso el nombre de fichero debe coincidir en `es/` y en `en/`.

#### Scenario: De español a inglés
- **WHEN** se está en una página en español
- **THEN** el conmutador apunta a la misma ruta bajo `/en`

#### Scenario: De inglés a español
- **WHEN** se está en una página en inglés
- **THEN** el conmutador apunta a la misma ruta sin prefijo

### Requirement: FR-105 — Navegación entre páginas de la serie
Dentro de una serie, el sitio SHALL ofrecer el salto a la página anterior y a la
siguiente, y omitirlo en los extremos. **Origen: [hecho]** — `articles.test.ts`.

#### Scenario: Primera página
- **WHEN** se está en la primera página de una serie
- **THEN** no hay enlace a una anterior

#### Scenario: Última página
- **WHEN** se está en la última página de una serie
- **THEN** no hay enlace a una siguiente

### Requirement: FR-106 — Índice de series por fecha
La portada SHALL listar las series del idioma en curso, de la más reciente a la
más antigua, cada una con su título, su descripción, sus etiquetas y el enlace a
su primera página. **Origen: [hecho]** — `articles.test.ts`.

#### Scenario: Orden del índice
- **WHEN** se construye la portada de un idioma
- **THEN** las series aparecen ordenadas por fecha descendente

### Requirement: FR-107 — La portada valida lo que publica
El sitio SHALL rechazar en construcción una página o una serie cuya portada no
traiga los datos que exige su esquema. **Origen: [hecho]** — el esquema de las
colecciones exige título, fecha y número de orden en cada página, y título y
descripción en los dos idiomas en cada serie.

#### Scenario: Página sin número de orden
- **WHEN** una página no declara su número de orden
- **THEN** la construcción falla

### Requirement: FR-108 — Textos de interfaz con reserva en español
Cuando falta la traducción inglesa de un texto de interfaz, el sitio SHALL usar
el español en su lugar. **Origen: [hecho]** — `i18n.test.ts`. Afecta solo a los
textos de la interfaz, no al contenido de los artículos.

#### Scenario: Clave sin traducir
- **WHEN** se pide en inglés un texto de interfaz que solo existe en español
- **THEN** se devuelve el español en vez de fallar

