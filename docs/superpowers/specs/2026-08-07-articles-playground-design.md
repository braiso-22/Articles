# Web de artículos con playground de Kotlin verificado por tests

**Fecha:** 2026-08-07
**Estado:** Aprobado (pendiente de plan de implementación)

## Objetivo

Construir sobre `app/webApp` (Astro) una web de artículos/blog/porfolio bilingüe
(ES/EN) donde los artículos son series de varias páginas y pueden embeber un
"playground" de Kotlin: el lector escribe código en el navegador y lo valida
contra una suite de tests oculta que se ejecuta en el backend.

## Resultado del event storming

### Actores y sistemas externos

- **Autor** (el dueño del sitio): publica contenido vía git, sin CMS.
- **Lector**: anónimo, sin cuenta ni login.
- **kotlin-playground** (JetBrains, Apache-2.0): widget de editor embebible, el
  mismo de play.kotlinlang.org. Soporta `data-target-platform="junit"` con UI de
  resultados por test y `data-server` para apuntar a un backend propio.
- **kotlin-compiler-server** (JetBrains, Apache-2.0): servidor REST que compila y
  ejecuta Kotlin; expone `/api/compiler/test` (acepta varios ficheros: código del
  usuario + tests JUnit y devuelve resultados por test). Se despliega como imagen
  Docker propia.

### Flujo 1 — Publicación (Autor)

- `Escribir página` → **PáginaCreada** (fichero `.md` en el repo; `.astro` para
  páginas con layout especial).
- `Definir ejercicio` → **EjercicioDefinido** (carpeta con starter code y tests).
- `git push` → **SitioPublicado**: el build de Astro valida frontmatter con
  schema, genera rutas ES/EN, home y porfolio. Publicar = mergear + desplegar.

### Flujo 2 — Lectura (Lector)

Read models estáticos, sin backend:

- **Home**: índice de series con tags e idioma.
- **Página de serie**: navegación anterior/siguiente entre las páginas ordenadas
  de la serie; checkmarks de ejercicios completados (leídos de Room, ver
  Persistencia).
- **Porfolio / sobre mí**: página estática.

### Flujo 3 — Playground (Lector)

1. Una página con ejercicio monta el widget kotlin-playground con el starter code
   visible y `data-server` apuntando al server Ktor.
2. Comando **EnviarSolución** (código + id de ejercicio) → Ktor.
3. **Políticas anti-abuso** en Ktor (v1, las cuatro): rate limit por IP, tamaño
   máximo de código, cola con concurrencia máxima, timeout de ejecución (además
   de límites CPU/RAM del contenedor).
4. Ktor **inyecta la suite de tests oculta** en servidor y reenvía a
   kotlin-compiler-server `/api/compiler/test`. Los tests nunca llegan al HTML.
5. Eventos de salida: **CompilaciónFallida** (errores con línea/columna) o
   **TestsEjecutados** (pass/fail por test con mensaje de aserción). El widget
   los pinta con su UI nativa de JUnit.
6. **BorradorGuardado** / **EjercicioSuperado**: el código se auto-guarda y el
   progreso se registra en Room (navegador).

### Hotspots resueltos

- *Tests ocultos vs. widget*: el mecanismo `hidden-dependency` del widget embebe
  los tests en el HTML (visibles en DevTools). Solución: Ktor actúa de proxy que
  implementa la misma forma de API que espera el widget e inyecta los tests en
  servidor.
- *Hosting sin decidir*: todo se empaqueta como `docker-compose` autocontenido
  (estáticos + Ktor + compiler-server), desplegable en cualquier VPS.
- *Fugas de los tests ocultos*: Ktor sanitiza la respuesta (stacktraces,
  mensajes de error) para no revelar el código de los tests.

## Decisiones

1. **Lectores anónimos** — sin cuentas, sin datos personales en servidor.
2. **Contenido git-based** — Markdown en content collections de Astro por
   defecto; páginas `.astro` cuando un artículo necesite layout custom.
3. **Serie = carpeta con N páginas ordenadas** — navegación prev/next generada.
4. **Bilingüe ES/EN desde v1** — rutas i18n; los ejercicios son comunes a ambos
   idiomas (el enunciado vive en la página, el código es neutro).
5. **Ejercicios opcionales, por página** — cualquier página puede embeber uno o
   varios playgrounds; las páginas de porfolio/opinión no llevan.
6. **Widget kotlin-playground apuntando a Ktor** — cero desarrollo de editor,
   UI de tests resuelta.
7. **Tests ocultos** — el lector ve nombres y resultados de los tests, no su
   código.
8. **Feedback al lector**: resultados por test individual + errores de
   compilación. (Sin stdout en v1.)
9. **kotlin-compiler-server residente** — un contenedor siempre levantado
   (respuesta ~1-3 s), con red interna solo accesible desde Ktor y límites de
   recursos vía Docker.
10. **Backend = módulo `server` existente** (Ktor) ampliado como proxy.
11. **Persistencia cliente con Room 3 (KMP, target JS)** en `app/sharedLogic`,
    no `localStorage`: la capa de persistencia vive en Kotlin y se expone a
    Astro por la librería JS ya existente. Dos entidades:
    - `ExerciseDraft` — último código escrito por ejercicio (auto-guardado).
    - `ExerciseProgress` — ejercicio superado o no, con fecha.
12. **Home + porfolio en v1**; sin CMS, sin base de datos en servidor, sin
    historial de intentos.

## Arquitectura (3 piezas desplegables)

```
[navegador]
  Astro estático + widget kotlin-playground
  sharedLogic (Kotlin/JS): Room → borradores y progreso
        │  POST código + exerciseId
        ▼
[server Ktor]  ← rate limit, tamaño máx, cola, timeout
  carga ejercicios del repo, inyecta Tests.kt, sanitiza respuesta
        │  /api/compiler/test (red interna)
        ▼
[kotlin-compiler-server]  ← Docker, CPU/RAM limitados, sin red externa
```

### Modelo de contenido

```
content/articles/<serie>/
  es/01-intro.md  02-....md      ← páginas ordenadas (ES)
  en/01-intro.md  ...            ← páginas ordenadas (EN)
  exercises/<exercise-id>/
    starter.kt                   ← visible, se pinta en el widget
    Tests.kt                     ← oculto, solo lo lee Ktor
```

- El frontmatter declara título, fecha, tags y orden de página.
- Un playground se embebe en el punto deseado del texto con el componente
  `<KotlinPlayground exercise="<exercise-id>" />`: las páginas Markdown que
  lleven ejercicio usan MDX (integración `@astrojs/mdx`); las páginas `.astro`
  lo usan directamente.
- Astro lee `starter.kt` en build para renderizar el widget; Ktor carga los
  `Tests.kt` al arrancar, indexados por `exercise-id`.

### Componentes

- **`app/webApp`**: content collections `articles` con schema validado; layouts
  de serie con prev/next; componente `<KotlinPlayground exercise="...">`;
  i18n ES/EN; home y porfolio.
- **`app/sharedLogic`**: base de datos Room (SQLite en navegador) con DAOs de
  borradores y progreso, expuesta como API JS a los scripts de Astro.
- **`server`**: endpoint compatible con la API del widget; registro de
  ejercicios; middleware anti-abuso; cliente HTTP hacia compiler-server;
  sanitización de respuestas.
- **Infra**: `docker-compose.yml` con los tres servicios; imagen del
  compiler-server construida desde el repo de JetBrains.

## Manejo de errores

- compiler-server caído → 503, el widget muestra "servicio no disponible".
- Rate limit superado → 429 con `Retry-After`.
- Timeout de ejecución → mensaje de tiempo excedido.
- Código demasiado grande → 413 antes de compilar.
- Room no disponible (navegador antiguo/incógnito) → el playground funciona
  igual, solo se pierde auto-guardado y progreso (degradación silenciosa).

## Testing

- **Unit (server)**: inyección de tests por `exercise-id`, rate limit, cola,
  tamaño máximo, sanitización de stacktraces.
- **Unit (sharedLogic)**: DAOs de Room (borradores y progreso) en target JS.
- **Integración**: proxy Ktor contra kotlin-compiler-server real en Docker
  (soluciones correcta, incorrecta y que no compila).
- **Build**: el build de Astro valida schemas de frontmatter y rutas i18n.

## Fuera de alcance (v1)

- Cuentas de usuario, progreso en servidor, sincronización entre dispositivos.
- stdout/println del usuario en los resultados.
- CMS o panel de administración.
- Historial de intentos.
- Apps Android/iOS/Desktop (los módulos KMP quedan preparados, no se tocan).
