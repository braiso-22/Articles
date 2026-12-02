import { describe, expect, it } from 'vitest';
import { localePath, switchLocalePath, t, translate, ui, type UiTables } from './i18n';

describe('FR-103 · localePath', () => {
  it('es: sin prefijo', () => {
    expect(localePath('es', '/about')).toBe('/about');
    expect(localePath('es', '/')).toBe('/');
  });
  it('en: con prefijo', () => {
    expect(localePath('en', '/about')).toBe('/en/about');
    expect(localePath('en', '/')).toBe('/en/');
  });
});

describe('FR-104 · switchLocalePath', () => {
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

describe('FR-108 · reserva en español', () => {
  // Tablas propias: la reserva no puede depender de que a la interfaz real
  // le falte una traducción, porque el día que se traduzca dejaría de probarse.
  const sinTraducir: UiTables = { es: ui.es, en: {} };
  const traducida: UiTables = { es: ui.es, en: { 'nav.articles': 'Articles' } };

  it('falta la clave en inglés: devuelve el español', () => {
    expect(translate('en', 'nav.articles', sinTraducir)).toBe(ui.es['nav.articles']);
  });

  it('está la clave en inglés: no cae al español', () => {
    expect(translate('en', 'nav.articles', traducida)).toBe('Articles');
    expect(translate('en', 'nav.articles', traducida)).not.toBe(ui.es['nav.articles']);
  });

  it('en español pide el español, falte lo que falte en inglés', () => {
    expect(translate('es', 'nav.about', sinTraducir)).toBe(ui.es['nav.about']);
  });

  it('t usa las tablas reales', () => {
    expect(t('en')('nav.articles')).toBe('Articles');
    expect(t('es')('nav.articles')).toBe(ui.es['nav.articles']);
  });
});
