# Plan A: Sitio de contenido Astro (series ES/EN, home, porfolio)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Web navegable de artículos organizados en series multipágina bilingües (ES/EN), con home que indexa las series y página de porfolio — sin playground todavía (Planes B y C).

**Architecture:** Contenido git-based en `content/articles/<serie>/{es,en}/*.md` en la raíz del repo (compartido en el futuro con el server Ktor). Astro content collections (content layer, loader `glob`) con schema validado. i18n manual: ES sin prefijo (`/articles/...`), EN bajo `/en/`. Utilidades puras en `src/lib/` testeadas con vitest.

**Tech Stack:** Astro 7 (puro, sin frameworks UI), TypeScript, vitest, pnpm workspaces.

**Plan siguiente:** B (backend de ejecución Ktor + kotlin-compiler-server) y C (playground + Room 3) se planifican al terminar este.

## Global Constraints

- **pnpm siempre** — en esta máquina `npm` es alias de `pnpm`; los scripts usan `pnpm --filter webApp ...`.
- **Astro puro** — sin islas React/Vue; interactividad con `<script>` TypeScript en componentes `.astro`.
- **TypeScript en todo** — configs y scripts.
- **Convención de nombres de página**: el mismo nombre de fichero en `es/` y `en/` (p.ej. `01-intro.md` en ambos); así el conmutador de idioma funciona por ruta. Los títulos van en el frontmatter.
- **Rutas**: ES = `/articles/<serie>/<slug>`, EN = `/en/articles/<serie>/<slug>`; home `/` y `/en/`; porfolio `/about` y `/en/about`.
- **Contenido en `content/articles/` (raíz del repo)** — nunca dentro de `app/webApp/src/`.
- Comandos se ejecutan desde la raíz del repo salvo que se indique lo contrario.

---

### Task 1: Colecciones de contenido con schema y contenido de ejemplo

**Files:**
- Create: `app/webApp/src/content.config.ts`
- Create: `content/articles/kotlin-flows/series.json`
- Create: `content/articles/kotlin-flows/es/01-intro.md`
- Create: `content/articles/kotlin-flows/es/02-operators.md`
- Create: `content/articles/kotlin-flows/en/01-intro.md`
- Create: `content/articles/kotlin-flows/en/02-operators.md`

**Interfaces:**
- Produces: colección `articles` (entradas con `id` = `<serie>/<locale>/<fichero-sin-ext>`, `data: { title, description?, date, tags, order }`) y colección `series` (`id` = `<serie>/series`, `data: { es: {title, description}, en: {title, description}, tags, date }`). Las consumen las Tasks 2, 4 y 5 vía `getCollection('articles')` / `getCollection('series')`.

- [ ] **Step 1: Crear el schema de colecciones**

`app/webApp/src/content.config.ts`:

```ts
import { defineCollection, z } from 'astro:content';
import { glob } from 'astro/loaders';

const articles = defineCollection({
  loader: glob({ pattern: '*/{es,en}/*.md', base: '../../content/articles' }),
  schema: z.object({
    title: z.string(),
    description: z.string().optional(),
    date: z.coerce.date(),
    tags: z.array(z.string()).default([]),
    order: z.number().int().positive(),
  }),
});

const series = defineCollection({
  loader: glob({ pattern: '*/series.json', base: '../../content/articles' }),
  schema: z.object({
    es: z.object({ title: z.string(), description: z.string() }),
    en: z.object({ title: z.string(), description: z.string() }),
    tags: z.array(z.string()).default([]),
    date: z.coerce.date(),
  }),
});

export const collections = { articles, series };
```

- [ ] **Step 2: Crear la serie de ejemplo**

`content/articles/kotlin-flows/series.json`:

```json
{
  "es": {
    "title": "Kotlin Flows desde cero",
    "description": "Una introducción práctica a los flujos reactivos en Kotlin."
  },
  "en": {
    "title": "Kotlin Flows from scratch",
    "description": "A practical introduction to reactive streams in Kotlin."
  },
  "tags": ["kotlin", "coroutines"],
  "date": "2026-08-07"
}
```

`content/articles/kotlin-flows/es/01-intro.md`:

````markdown
---
title: "Qué es un Flow"
description: "El modelo mental de los flujos fríos."
date: 2026-08-07
tags: ["kotlin", "coroutines"]
order: 1
---

Un `Flow<T>` representa una secuencia asíncrona de valores. A diferencia de una
lista, los valores se producen bajo demanda cuando alguien colecciona el flujo.

```kotlin
val numbers = flow {
    emit(1)
    emit(2)
}
```
````

`content/articles/kotlin-flows/es/02-operators.md`:

````markdown
---
title: "Operadores intermedios"
description: "map, filter y transform sobre flujos."
date: 2026-08-07
tags: ["kotlin", "coroutines"]
order: 2
---

Los operadores intermedios devuelven un nuevo `Flow` sin ejecutar nada todavía.

```kotlin
numbers.map { it * 2 }.filter { it > 2 }
```
````

`content/articles/kotlin-flows/en/01-intro.md`:

````markdown
---
title: "What is a Flow"
description: "The mental model behind cold streams."
date: 2026-08-07
tags: ["kotlin", "coroutines"]
order: 1
---

A `Flow<T>` represents an asynchronous sequence of values. Unlike a list,
values are produced on demand when someone collects the flow.

```kotlin
val numbers = flow {
    emit(1)
    emit(2)
}
```
````

`content/articles/kotlin-flows/en/02-operators.md`:

````markdown
---
title: "Intermediate operators"
description: "map, filter and transform over flows."
date: 2026-08-07
tags: ["kotlin", "coroutines"]
order: 2
---

Intermediate operators return a new `Flow` without executing anything yet.

```kotlin
numbers.map { it * 2 }.filter { it > 2 }
```
````

- [ ] **Step 3: Verificar que el build valida el contenido**

Run: `pnpm run build:shared && pnpm install && pnpm --filter webApp build`
Expected: PASS (build completa; las colecciones se sincronizan sin errores).

- [ ] **Step 4: Verificar que el schema rechaza frontmatter inválido**

Editar temporalmente `content/articles/kotlin-flows/es/01-intro.md` eliminando la línea `order: 1`.

Run: `pnpm --filter webApp build`
Expected: FAIL con error de zod sobre `order` (required).

Restaurar la línea `order: 1` y volver a ejecutar el build.
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/webApp/src/content.config.ts content/articles/
git commit -m "feat(webApp): content collections for bilingual article series with sample content"
```

---

### Task 2: Utilidades puras de artículos con vitest

**Files:**
- Create: `app/webApp/src/lib/articles.ts`
- Create: `app/webApp/src/lib/articles.test.ts`
- Modify: `app/webApp/package.json` (devDependency `vitest`, script `test`)

**Interfaces:**
- Consumes: la forma de las entradas de Task 1 (solo `{ id, data }`, sin importar `astro:content` — las utilidades son puras).
- Produces (usado por Tasks 4 y 5):
  - `type Locale = 'es' | 'en'`
  - `parsePageId(id: string): { series: string; locale: Locale; slug: string }`
  - `pageUrl(id: string): string`
  - `pagesOfSeries<T extends PageRef>(pages: T[], series: string, locale: Locale): T[]` (ordenadas por `data.order`)
  - `prevNext<T extends PageRef>(sorted: T[], currentId: string): { prev: T | null; next: T | null }`
  - `seriesIndex(seriesEntries: SeriesRef[], pages: PageRef[], locale: Locale): SeriesCard[]` con `SeriesCard = { name, title, description, tags, date, firstPageUrl, pageCount }`, ordenadas por fecha descendente.

- [ ] **Step 1: Añadir vitest**

Run: `pnpm --filter webApp add -D vitest`

En `app/webApp/package.json`, añadir el script:

```json
"test": "vitest run"
```

- [ ] **Step 2: Escribir los tests (fallan)**

`app/webApp/src/lib/articles.test.ts`:

```ts
import { describe, expect, it } from 'vitest';
import {
  parsePageId,
  pageUrl,
  pagesOfSeries,
  prevNext,
  seriesIndex,
  type PageRef,
  type SeriesRef,
} from './articles';

const page = (id: string, order: number): PageRef => ({
  id,
  data: { title: `t-${id}`, date: new Date('2026-08-07'), tags: [], order },
});

const pages: PageRef[] = [
  page('kotlin-flows/es/02-operators', 2),
  page('kotlin-flows/es/01-intro', 1),
  page('kotlin-flows/en/01-intro', 1),
  page('otra-serie/es/01-solo', 1),
];

const series: SeriesRef[] = [
  {
    id: 'kotlin-flows/series',
    data: {
      es: { title: 'Flows ES', description: 'desc es' },
      en: { title: 'Flows EN', description: 'desc en' },
      tags: ['kotlin'],
      date: new Date('2026-08-07'),
    },
  },
  {
    id: 'otra-serie/series',
    data: {
      es: { title: 'Otra ES', description: 'd' },
      en: { title: 'Other EN', description: 'd' },
      tags: [],
      date: new Date('2026-01-01'),
    },
  },
];

describe('parsePageId', () => {
  it('extrae serie, locale y slug', () => {
    expect(parsePageId('kotlin-flows/es/01-intro')).toEqual({
      series: 'kotlin-flows',
      locale: 'es',
      slug: '01-intro',
    });
  });
});

describe('pageUrl', () => {
  it('ES sin prefijo', () => {
    expect(pageUrl('kotlin-flows/es/01-intro')).toBe('/articles/kotlin-flows/01-intro');
  });
  it('EN con prefijo /en', () => {
    expect(pageUrl('kotlin-flows/en/01-intro')).toBe('/en/articles/kotlin-flows/01-intro');
  });
});

describe('pagesOfSeries', () => {
  it('filtra por serie y locale y ordena por order', () => {
    const result = pagesOfSeries(pages, 'kotlin-flows', 'es');
    expect(result.map((p) => p.id)).toEqual([
      'kotlin-flows/es/01-intro',
      'kotlin-flows/es/02-operators',
    ]);
  });
});

describe('prevNext', () => {
  const sorted = pagesOfSeries(pages, 'kotlin-flows', 'es');
  it('primera página: sin prev', () => {
    const { prev, next } = prevNext(sorted, 'kotlin-flows/es/01-intro');
    expect(prev).toBeNull();
    expect(next?.id).toBe('kotlin-flows/es/02-operators');
  });
  it('última página: sin next', () => {
    const { prev, next } = prevNext(sorted, 'kotlin-flows/es/02-operators');
    expect(prev?.id).toBe('kotlin-flows/es/01-intro');
    expect(next).toBeNull();
  });
});

describe('seriesIndex', () => {
  it('devuelve tarjetas del locale ordenadas por fecha desc', () => {
    const cards = seriesIndex(series, pages, 'es');
    expect(cards.map((c) => c.name)).toEqual(['kotlin-flows', 'otra-serie']);
    expect(cards[0]).toMatchObject({
      title: 'Flows ES',
      description: 'desc es',
      tags: ['kotlin'],
      firstPageUrl: '/articles/kotlin-flows/01-intro',
      pageCount: 2,
    });
  });
  it('omite series sin páginas en ese locale', () => {
    const cards = seriesIndex(series, pages, 'en');
    expect(cards.map((c) => c.name)).toEqual(['kotlin-flows']);
  });
});
```

- [ ] **Step 3: Ejecutar los tests y verificar que fallan**

Run: `pnpm --filter webApp test`
Expected: FAIL — `Cannot find module './articles'` (o equivalente).

- [ ] **Step 4: Implementar las utilidades**

`app/webApp/src/lib/articles.ts`:

```ts
export type Locale = 'es' | 'en';

export interface PageData {
  title: string;
  description?: string;
  date: Date;
  tags: string[];
  order: number;
}

export interface PageRef {
  id: string;
  data: PageData;
}

export interface SeriesRef {
  id: string;
  data: {
    es: { title: string; description: string };
    en: { title: string; description: string };
    tags: string[];
    date: Date;
  };
}

export interface SeriesCard {
  name: string;
  title: string;
  description: string;
  tags: string[];
  date: Date;
  firstPageUrl: string;
  pageCount: number;
}

export function parsePageId(id: string): { series: string; locale: Locale; slug: string } {
  const [series, locale, slug] = id.split('/');
  return { series, locale: locale as Locale, slug };
}

export function pageUrl(id: string): string {
  const { series, locale, slug } = parsePageId(id);
  const prefix = locale === 'en' ? '/en' : '';
  return `${prefix}/articles/${series}/${slug}`;
}

export function pagesOfSeries<T extends PageRef>(
  pages: T[],
  series: string,
  locale: Locale,
): T[] {
  return pages
    .filter((p) => {
      const meta = parsePageId(p.id);
      return meta.series === series && meta.locale === locale;
    })
    .sort((a, b) => a.data.order - b.data.order);
}

export function prevNext<T extends PageRef>(
  sorted: T[],
  currentId: string,
): { prev: T | null; next: T | null } {
  const index = sorted.findIndex((p) => p.id === currentId);
  return {
    prev: index > 0 ? sorted[index - 1] : null,
    next: index >= 0 && index < sorted.length - 1 ? sorted[index + 1] : null,
  };
}

export function seriesIndex(
  seriesEntries: SeriesRef[],
  pages: PageRef[],
  locale: Locale,
): SeriesCard[] {
  return seriesEntries
    .map((entry) => {
      const name = entry.id.split('/')[0];
      const seriesPages = pagesOfSeries(pages, name, locale);
      if (seriesPages.length === 0) return null;
      const localized = entry.data[locale];
      return {
        name,
        title: localized.title,
        description: localized.description,
        tags: entry.data.tags,
        date: entry.data.date,
        firstPageUrl: pageUrl(seriesPages[0].id),
        pageCount: seriesPages.length,
      };
    })
    .filter((card): card is SeriesCard => card !== null)
    .sort((a, b) => b.date.getTime() - a.date.getTime());
}
```

- [ ] **Step 5: Ejecutar los tests y verificar que pasan**

Run: `pnpm --filter webApp test`
Expected: PASS (8 tests).

- [ ] **Step 6: Commit**

```bash
git add app/webApp/src/lib/ app/webApp/package.json pnpm-lock.yaml
git commit -m "feat(webApp): pure article utilities (ids, urls, ordering, series index) with vitest"
```

---

### Task 3: i18n (diccionario UI + rutas de idioma) y BaseLayout

**Files:**
- Create: `app/webApp/src/lib/i18n.ts`
- Create: `app/webApp/src/lib/i18n.test.ts`
- Create: `app/webApp/src/layouts/BaseLayout.astro`

**Interfaces:**
- Consumes: `type Locale` de `./articles`.
- Produces (usado por Tasks 4, 5 y 6):
  - `ui` — diccionario de literales; `t(locale: Locale): (key: UiKey) => string` con fallback a ES.
  - `localePath(locale: Locale, path: string): string` — `/about` + `en` → `/en/about`.
  - `switchLocalePath(locale: Locale, pathname: string): string` — alterna el prefijo `/en` de una ruta.
  - `BaseLayout.astro` — props `{ locale: Locale; title: string; description?: string }`, cabecera con nav (Artículos, Sobre mí), conmutador de idioma y `<slot />`.

- [ ] **Step 1: Escribir los tests de i18n (fallan)**

`app/webApp/src/lib/i18n.test.ts`:

```ts
import { describe, expect, it } from 'vitest';
import { localePath, switchLocalePath, t } from './i18n';

describe('localePath', () => {
  it('es: sin prefijo', () => {
    expect(localePath('es', '/about')).toBe('/about');
    expect(localePath('es', '/')).toBe('/');
  });
  it('en: con prefijo', () => {
    expect(localePath('en', '/about')).toBe('/en/about');
    expect(localePath('en', '/')).toBe('/en/');
  });
});

describe('switchLocalePath', () => {
  it('de es a en añade prefijo', () => {
    expect(switchLocalePath('es', '/articles/kotlin-flows/01-intro')).toBe(
      '/en/articles/kotlin-flows/01-intro',
    );
    expect(switchLocalePath('es', '/')).toBe('/en/');
  });
  it('de en a es quita prefijo', () => {
    expect(switchLocalePath('en', '/en/articles/kotlin-flows/01-intro')).toBe(
      '/articles/kotlin-flows/01-intro',
    );
    expect(switchLocalePath('en', '/en/')).toBe('/');
  });
});

describe('t', () => {
  it('devuelve la traducción del locale', () => {
    expect(t('en')('nav.articles')).toBe('Articles');
  });
  it('cae a ES si falta la clave en EN', () => {
    expect(t('es')('nav.articles')).toBe('Artículos');
  });
});
```

- [ ] **Step 2: Ejecutar y verificar que fallan**

Run: `pnpm --filter webApp test`
Expected: FAIL — `Cannot find module './i18n'`.

- [ ] **Step 3: Implementar i18n**

`app/webApp/src/lib/i18n.ts`:

```ts
import type { Locale } from './articles';

export const defaultLocale: Locale = 'es';
export const locales: Locale[] = ['es', 'en'];

export const ui = {
  es: {
    'nav.articles': 'Artículos',
    'nav.about': 'Sobre mí',
    'nav.switchLocale': 'English',
    'home.title': 'Artículos',
    'home.intro': 'Series de artículos técnicos, con ejercicios para probarte.',
    'series.pages': 'páginas',
    'series.toc': 'En esta serie',
    'page.prev': '← Anterior',
    'page.next': 'Siguiente →',
    'about.title': 'Sobre mí',
  },
  en: {
    'nav.articles': 'Articles',
    'nav.about': 'About',
    'nav.switchLocale': 'Español',
    'home.title': 'Articles',
    'home.intro': 'Series of technical articles, with exercises to test yourself.',
    'series.pages': 'pages',
    'series.toc': 'In this series',
    'page.prev': '← Previous',
    'page.next': 'Next →',
    'about.title': 'About me',
  },
} as const;

export type UiKey = keyof (typeof ui)['es'];

export function t(locale: Locale): (key: UiKey) => string {
  return (key) => ui[locale][key] ?? ui[defaultLocale][key];
}

export function localePath(locale: Locale, path: string): string {
  if (locale === defaultLocale) return path;
  return path === '/' ? '/en/' : `/en${path}`;
}

export function switchLocalePath(locale: Locale, pathname: string): string {
  if (locale === defaultLocale) {
    return pathname === '/' ? '/en/' : `/en${pathname}`;
  }
  const stripped = pathname.replace(/^\/en/, '');
  return stripped === '' || stripped === '/' ? '/' : stripped;
}
```

- [ ] **Step 4: Ejecutar y verificar que pasan**

Run: `pnpm --filter webApp test`
Expected: PASS (los 8 anteriores + 6 nuevos).

- [ ] **Step 5: Crear BaseLayout**

`app/webApp/src/layouts/BaseLayout.astro`:

```astro
---
import type { Locale } from '../lib/articles';
import { localePath, switchLocalePath, t } from '../lib/i18n';

interface Props {
  locale: Locale;
  title: string;
  description?: string;
}

const { locale, title, description } = Astro.props;
const tr = t(locale);
const currentPath = Astro.url.pathname;
---

<!doctype html>
<html lang={locale}>
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    {description && <meta name="description" content={description} />}
    <title>{title} · Articles</title>
  </head>
  <body>
    <header>
      <nav>
        <a href={localePath(locale, '/')}>{tr('nav.articles')}</a>
        <a href={localePath(locale, '/about')}>{tr('nav.about')}</a>
        <a class="locale-switch" href={switchLocalePath(locale, currentPath)}>
          {tr('nav.switchLocale')}
        </a>
      </nav>
    </header>
    <main>
      <slot />
    </main>
  </body>
</html>

<style is:global>
  body {
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
    margin: 0;
    background-color: #f5f5f5;
    color: #1c1c1e;
    line-height: 1.6;
  }
  main {
    max-width: 720px;
    margin: 0 auto;
    padding: 24px 16px 64px;
  }
  header {
    background: white;
    border-bottom: 1px solid #e5e5ea;
  }
  header nav {
    max-width: 720px;
    margin: 0 auto;
    padding: 12px 16px;
    display: flex;
    gap: 16px;
  }
  header a {
    color: #007aff;
    text-decoration: none;
    font-weight: 500;
  }
  .locale-switch {
    margin-left: auto;
  }
  pre {
    background: #1c1c1e;
    color: #f5f5f5;
    padding: 12px;
    border-radius: 8px;
    overflow-x: auto;
  }
</style>
```

- [ ] **Step 6: Verificar que el build sigue pasando**

Run: `pnpm --filter webApp build`
Expected: PASS (el layout aún no lo usa ninguna página; compila sin errores).

- [ ] **Step 7: Commit**

```bash
git add app/webApp/src/lib/i18n.ts app/webApp/src/lib/i18n.test.ts app/webApp/src/layouts/
git commit -m "feat(webApp): i18n helpers with tests and shared BaseLayout"
```

---

### Task 4: Rutas de páginas de artículo con navegación de serie

**Files:**
- Create: `app/webApp/src/components/ArticlePage.astro`
- Create: `app/webApp/src/pages/articles/[...slug].astro`
- Create: `app/webApp/src/pages/en/articles/[...slug].astro`

**Interfaces:**
- Consumes: colecciones de Task 1; `parsePageId`, `pagesOfSeries`, `prevNext`, `pageUrl` de Task 2; `t` y `BaseLayout` de Task 3.
- Produces: URLs estáticas `/articles/<serie>/<slug>` y `/en/articles/<serie>/<slug>` (las enlazan Tasks 5 y el Plan C).

- [ ] **Step 1: Crear el componente compartido de página de artículo**

`app/webApp/src/components/ArticlePage.astro`:

```astro
---
import { getCollection, render } from 'astro:content';
import type { CollectionEntry } from 'astro:content';
import BaseLayout from '../layouts/BaseLayout.astro';
import { pageUrl, pagesOfSeries, parsePageId, prevNext } from '../lib/articles';
import { t } from '../lib/i18n';

interface Props {
  page: CollectionEntry<'articles'>;
}

const { page } = Astro.props;
const { series, locale } = parsePageId(page.id);
const tr = t(locale);

const allPages = await getCollection('articles');
const seriesPages = pagesOfSeries(allPages, series, locale);
const { prev, next } = prevNext(seriesPages, page.id);

const seriesEntry = (await getCollection('series')).find((s) => s.id === `${series}/series`);
const seriesTitle = seriesEntry?.data[locale].title ?? series;

const { Content } = await render(page);
---

<BaseLayout locale={locale} title={page.data.title} description={page.data.description}>
  <p class="series-title">{seriesTitle}</p>
  <h1>{page.data.title}</h1>

  <nav class="series-toc" aria-label={tr('series.toc')}>
    <p>{tr('series.toc')}</p>
    <ol>
      {seriesPages.map((p) => (
        <li>
          {p.id === page.id ? (
            <span aria-current="page">{p.data.title}</span>
          ) : (
            <a href={pageUrl(p.id)}>{p.data.title}</a>
          )}
        </li>
      ))}
    </ol>
  </nav>

  <article>
    <Content />
  </article>

  <nav class="pager">
    {prev ? <a rel="prev" href={pageUrl(prev.id)}>{tr('page.prev')}</a> : <span />}
    {next ? <a rel="next" href={pageUrl(next.id)}>{tr('page.next')}</a> : <span />}
  </nav>
</BaseLayout>

<style>
  .series-title {
    color: #6e6e73;
    text-transform: uppercase;
    font-size: 13px;
    letter-spacing: 0.5px;
    margin-bottom: 0;
  }
  h1 {
    margin-top: 4px;
  }
  .series-toc {
    background: white;
    border: 1px solid #e5e5ea;
    border-radius: 8px;
    padding: 12px 16px;
    font-size: 14px;
  }
  .series-toc p {
    margin: 0 0 4px;
    font-weight: 600;
  }
  .series-toc ol {
    margin: 0;
    padding-left: 20px;
  }
  .pager {
    display: flex;
    justify-content: space-between;
    margin-top: 32px;
  }
  .pager a {
    color: #007aff;
    text-decoration: none;
    font-weight: 500;
  }
</style>
```

- [ ] **Step 2: Crear la ruta ES**

`app/webApp/src/pages/articles/[...slug].astro`:

```astro
---
import { getCollection } from 'astro:content';
import ArticlePage from '../../components/ArticlePage.astro';
import { parsePageId } from '../../lib/articles';

export async function getStaticPaths() {
  const pages = await getCollection('articles');
  return pages
    .filter((p) => parsePageId(p.id).locale === 'es')
    .map((p) => {
      const { series, slug } = parsePageId(p.id);
      return { params: { slug: `${series}/${slug}` }, props: { page: p } };
    });
}

const { page } = Astro.props;
---

<ArticlePage page={page} />
```

- [ ] **Step 3: Crear la ruta EN**

`app/webApp/src/pages/en/articles/[...slug].astro`:

```astro
---
import { getCollection } from 'astro:content';
import ArticlePage from '../../../components/ArticlePage.astro';
import { parsePageId } from '../../../lib/articles';

export async function getStaticPaths() {
  const pages = await getCollection('articles');
  return pages
    .filter((p) => parsePageId(p.id).locale === 'en')
    .map((p) => {
      const { series, slug } = parsePageId(p.id);
      return { params: { slug: `${series}/${slug}` }, props: { page: p } };
    });
}

const { page } = Astro.props;
---

<ArticlePage page={page} />
```

- [ ] **Step 4: Verificar el build y las rutas generadas**

Run: `pnpm --filter webApp build && ls app/webApp/dist/articles/kotlin-flows app/webApp/dist/en/articles/kotlin-flows`
Expected: PASS; ambos directorios contienen `01-intro/` y `02-operators/`.

Run: `grep -o 'rel="next" href="[^"]*"' app/webApp/dist/articles/kotlin-flows/01-intro/index.html`
Expected: `rel="next" href="/articles/kotlin-flows/02-operators"`.

Run: `grep -c 'aria-current="page"' app/webApp/dist/en/articles/kotlin-flows/01-intro/index.html`
Expected: `1`.

- [ ] **Step 5: Commit**

```bash
git add app/webApp/src/components/ArticlePage.astro app/webApp/src/pages/articles/ app/webApp/src/pages/en/
git commit -m "feat(webApp): article page routes with series TOC and prev/next navigation"
```

---

### Task 5: Home con índice de series (y retirada del demo Greeting)

**Files:**
- Create: `app/webApp/src/components/SeriesList.astro`
- Modify: `app/webApp/src/pages/index.astro` (reemplazo completo)
- Create: `app/webApp/src/pages/en/index.astro`
- Delete: `app/webApp/src/components/Greeting.astro`, `app/webApp/src/components/JSLogo.astro`

**Interfaces:**
- Consumes: `seriesIndex` de Task 2; `t` y `BaseLayout` de Task 3.
- Produces: home `/` y `/en/` con tarjetas de serie (título, descripción, tags, nº de páginas) enlazando a la primera página.

- [ ] **Step 1: Crear el componente de listado**

`app/webApp/src/components/SeriesList.astro`:

```astro
---
import { getCollection } from 'astro:content';
import type { Locale } from '../lib/articles';
import { seriesIndex } from '../lib/articles';
import { t } from '../lib/i18n';

interface Props {
  locale: Locale;
}

const { locale } = Astro.props;
const tr = t(locale);
const cards = seriesIndex(await getCollection('series'), await getCollection('articles'), locale);
---

<ul class="series-list">
  {cards.map((card) => (
    <li>
      <a href={card.firstPageUrl}>
        <h2>{card.title}</h2>
        <p>{card.description}</p>
        <p class="meta">
          <span>{card.pageCount} {tr('series.pages')}</span>
          {card.tags.map((tag) => <span class="tag">{tag}</span>)}
        </p>
      </a>
    </li>
  ))}
</ul>

<style>
  .series-list {
    list-style: none;
    padding: 0;
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  .series-list a {
    display: block;
    background: white;
    border: 1px solid #e5e5ea;
    border-radius: 12px;
    padding: 16px 20px;
    text-decoration: none;
    color: inherit;
  }
  .series-list a:hover {
    border-color: #007aff;
  }
  .series-list h2 {
    margin: 0 0 4px;
    color: #007aff;
    font-size: 20px;
  }
  .series-list p {
    margin: 0;
  }
  .meta {
    margin-top: 8px;
    display: flex;
    gap: 8px;
    font-size: 13px;
    color: #6e6e73;
  }
  .tag {
    background: #eef4ff;
    color: #007aff;
    border-radius: 999px;
    padding: 1px 10px;
  }
</style>
```

- [ ] **Step 2: Reemplazar la home ES y crear la EN**

`app/webApp/src/pages/index.astro` (contenido completo, reemplaza el actual):

```astro
---
import SeriesList from '../components/SeriesList.astro';
import BaseLayout from '../layouts/BaseLayout.astro';
import { t } from '../lib/i18n';

const tr = t('es');
---

<BaseLayout locale="es" title={tr('home.title')} description={tr('home.intro')}>
  <h1>{tr('home.title')}</h1>
  <p>{tr('home.intro')}</p>
  <SeriesList locale="es" />
</BaseLayout>
```

`app/webApp/src/pages/en/index.astro`:

```astro
---
import SeriesList from '../../components/SeriesList.astro';
import BaseLayout from '../../layouts/BaseLayout.astro';
import { t } from '../../lib/i18n';

const tr = t('en');
---

<BaseLayout locale="en" title={tr('home.title')} description={tr('home.intro')}>
  <h1>{tr('home.title')}</h1>
  <p>{tr('home.intro')}</p>
  <SeriesList locale="en" />
</BaseLayout>
```

- [ ] **Step 3: Eliminar el demo Greeting**

```bash
git rm app/webApp/src/components/Greeting.astro app/webApp/src/components/JSLogo.astro
```

(La dependencia `sharedLogic` se queda en `package.json`: el Plan C la usa para Room.)

- [ ] **Step 4: Verificar el build y el contenido de la home**

Run: `pnpm --filter webApp build`
Expected: PASS.

Run: `grep -o 'Kotlin Flows desde cero' app/webApp/dist/index.html && grep -o 'Kotlin Flows from scratch' app/webApp/dist/en/index.html`
Expected: ambas cadenas encontradas.

Run: `pnpm --filter webApp test`
Expected: PASS (sin regresiones).

- [ ] **Step 5: Commit**

```bash
git add -A app/webApp/src/
git commit -m "feat(webApp): home with bilingual series index, remove greeting demo"
```

---

### Task 6: Página de porfolio y documentación

**Files:**
- Create: `app/webApp/src/pages/about.astro`
- Create: `app/webApp/src/pages/en/about.astro`
- Modify: `README.md` (sección del webApp)

**Interfaces:**
- Consumes: `t` y `BaseLayout` de Task 3.
- Produces: rutas `/about` y `/en/about` enlazadas desde la nav del BaseLayout.

- [ ] **Step 1: Crear la página ES**

`app/webApp/src/pages/about.astro`:

```astro
---
import BaseLayout from '../layouts/BaseLayout.astro';
import { t } from '../lib/i18n';

const tr = t('es');
---

<BaseLayout locale="es" title={tr('about.title')}>
  <h1>{tr('about.title')}</h1>
  <p>
    Soy Brais, desarrollador de software. Trabajo sobre todo con Kotlin
    (Multiplatform, backend con Ktor) y me interesa el diseño de APIs y la
    programación asíncrona.
  </p>
  <h2>Proyectos</h2>
  <ul>
    <li>
      <strong>Articles</strong> — esta web: artículos técnicos con ejercicios
      interactivos de Kotlin corregidos contra tests.
    </li>
  </ul>
</BaseLayout>
```

- [ ] **Step 2: Crear la página EN**

`app/webApp/src/pages/en/about.astro`:

```astro
---
import BaseLayout from '../../layouts/BaseLayout.astro';
import { t } from '../../lib/i18n';

const tr = t('en');
---

<BaseLayout locale="en" title={tr('about.title')}>
  <h1>{tr('about.title')}</h1>
  <p>
    I'm Brais, a software developer. I mostly work with Kotlin (Multiplatform,
    backend with Ktor) and I'm interested in API design and asynchronous
    programming.
  </p>
  <h2>Projects</h2>
  <ul>
    <li>
      <strong>Articles</strong> — this site: technical articles with interactive
      Kotlin exercises checked against tests.
    </li>
  </ul>
</BaseLayout>
```

- [ ] **Step 3: Verificar build y rutas**

Run: `pnpm --filter webApp build && ls app/webApp/dist/about app/webApp/dist/en/about`
Expected: PASS; ambos directorios contienen `index.html`.

- [ ] **Step 4: Actualizar el README**

En `README.md`, dentro del bullet de `/app/webApp`, añadir tras la frase existente:

```markdown
  The site is a bilingual (ES/EN) articles blog: content lives in
  [/content/articles](./content/articles) as one folder per series with ordered
  Markdown pages per locale, validated by Astro content collections.
```

- [ ] **Step 5: Ejecutar la suite completa y commit**

Run: `pnpm --filter webApp test && pnpm --filter webApp build`
Expected: PASS ambos.

```bash
git add app/webApp/src/pages/about.astro app/webApp/src/pages/en/ README.md
git commit -m "feat(webApp): bilingual about/portfolio page and README docs"
```
