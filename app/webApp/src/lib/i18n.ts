import type { Locale } from './articles';

export const defaultLocale: Locale = 'es';
export const locales: Locale[] = ['es', 'en'];

/** El español está completo por definición: es la reserva de FR-108. */
const es = {
  'nav.articles': 'Artículos',
  'nav.about': 'Sobre mí',
  'nav.switchLocale': 'English',
  'home.title': 'Artículos',
  'home.intro': 'Series de artículos técnicos, con ejercicios para probarte.',
  'series.pages': 'páginas',
  'series.toc': 'En esta serie',
  'page.prev': '← Anterior',
  'page.next': 'Siguiente →',
  'page.allArticles': 'Todos los artículos',
  'about.title': 'Sobre mí',
} as const;

export type UiKey = keyof typeof es;

/**
 * El inglés puede estar incompleto: lo que falte cae al español (FR-108).
 * Que el tipo lo permita es parte de la regla — si exigiera todas las claves,
 * la reserva sería inalcanzable y no habría nada que probar.
 */
const en: Partial<Record<UiKey, string>> = {
  'nav.articles': 'Articles',
  'nav.about': 'About',
  'nav.switchLocale': 'Español',
  'home.title': 'Articles',
  'home.intro': 'Series of technical articles, with exercises to test yourself.',
  'series.pages': 'pages',
  'series.toc': 'In this series',
  'page.prev': '← Previous',
  'page.next': 'Next →',
  'page.allArticles': 'All articles',
  'about.title': 'About me',
};

export type UiTables = {
  es: Record<UiKey, string>;
  en: Partial<Record<UiKey, string>>;
};

export const ui: UiTables = { es, en };

/**
 * FR-108 — Textos de interfaz con reserva en español.
 * Las tablas entran por parámetro para poder probar la reserva sin depender
 * de que a la interfaz real le falte una traducción.
 */
export function translate(locale: Locale, key: UiKey, tables: UiTables = ui): string {
  if (locale === defaultLocale) return tables.es[key];
  return tables.en[key] ?? tables.es[key];
}

export function t(locale: Locale): (key: UiKey) => string {
  return (key) => translate(locale, key);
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
