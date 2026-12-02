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

/**
 * FR-104 — el conmutador de idioma se calcula de la ruta, «por eso el nombre de
 * fichero debe coincidir en `es/` y en `en/`». Si no coincide, el salto lleva a
 * una ruta que no existe.
 *
 * Devuelve los identificadores de las páginas que **faltan** para que cada
 * artículo exista en los dos idiomas.
 */
export function missingCounterparts(pages: PageRef[]): string[] {
  const existentes = new Set(pages.map((p) => p.id));
  const faltan = new Set<string>();
  for (const p of pages) {
    const { series, locale, slug } = parsePageId(p.id);
    const otro: Locale = locale === 'es' ? 'en' : 'es';
    const pareja = `${series}/${otro}/${slug}`;
    if (!existentes.has(pareja)) faltan.add(pareja);
  }
  return [...faltan].sort();
}

/**
 * Rompe la construcción si algún artículo no existe en los dos idiomas.
 *
 * Es el principio 2 de la constitución —un artículo en un solo idioma está
 * incompleto, no publicado a medias— y lo que FR-104 necesita para que el
 * conmutador no lleve a una ruta inexistente. Hasta el 2026-12-02 el sitio
 * construía igual y escondía la serie del índice sin avisar (`INT-006`).
 */
export function assertLocaleParity(pages: PageRef[]): void {
  const faltan = missingCounterparts(pages);
  if (faltan.length === 0) return;
  throw new Error(
    `Hay ${faltan.length} página(s) sin su pareja en el otro idioma:\n` +
      faltan.map((id) => `  falta  content/articles/${id}.md`).join('\n') +
      '\n\nTodo artículo existe en ES y EN (principio 2 de la constitución), y ' +
      'el nombre de fichero debe coincidir en es/ y en en/ (FR-104), o el ' +
      'conmutador de idioma lleva a una ruta que no existe.',
  );
}
