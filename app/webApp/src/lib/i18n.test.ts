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
