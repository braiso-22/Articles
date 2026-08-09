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
    'page.allArticles': 'Todos los artículos',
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
    'page.allArticles': 'All articles',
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
