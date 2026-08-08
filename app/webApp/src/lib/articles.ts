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
