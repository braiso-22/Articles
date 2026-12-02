import { describe, expect, it } from 'vitest';
import {
  parsePageId,
  pageUrl,
  pagesOfSeries,
  prevNext,
  seriesIndex,
  missingCounterparts,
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

describe('FR-103 · pageUrl', () => {
  it('ES sin prefijo', () => {
    expect(pageUrl('kotlin-flows/es/01-intro')).toBe('/articles/kotlin-flows/01-intro');
  });
  it('EN con prefijo /en', () => {
    expect(pageUrl('kotlin-flows/en/01-intro')).toBe('/en/articles/kotlin-flows/01-intro');
  });
});

describe('FR-102 · pagesOfSeries', () => {
  it('filtra por serie y locale y ordena por order', () => {
    const result = pagesOfSeries(pages, 'kotlin-flows', 'es');
    expect(result.map((p) => p.id)).toEqual([
      'kotlin-flows/es/01-intro',
      'kotlin-flows/es/02-operators',
    ]);
  });
});

describe('FR-105 · prevNext', () => {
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
  // Sin etiqueta FR a propósito: FR-106 quedó FUERA de la ratificación.
  //
  // Hasta el 2026-12-02 esta prueba fijaba el comportamiento como si fuera la
  // regla: una serie sin páginas en un idioma se esconde. Ya no lo es. Desde
  // `INT-006`, `assertLocaleParity` rompe la construcción antes de que esa
  // situación llegue aquí, así que esta rama es una defensa que no debería
  // alcanzarse nunca — no el comportamiento acordado.
  it('defensa: si llegara una serie sin páginas en ese locale, no la lista', () => {
    const cards = seriesIndex(series, pages, 'en');
    expect(cards.map((c) => c.name)).toEqual(['kotlin-flows']);
  });
});

describe('FR-104 · paridad de páginas entre idiomas', () => {
  it('con todas las páginas emparejadas, no falta ninguna', () => {
    const emparejadas: PageRef[] = [
      page('serie/es/01-uno', 1),
      page('serie/en/01-uno', 1),
    ];
    expect(missingCounterparts(emparejadas)).toEqual([]);
  });

  it('una página solo en español: falta su homónima en inglés', () => {
    const soloEs: PageRef[] = [page('serie/es/01-uno', 1)];
    expect(missingCounterparts(soloEs)).toEqual(['serie/en/01-uno']);
  });

  it('una página solo en inglés: falta su homónima en español', () => {
    const soloEn: PageRef[] = [page('serie/en/01-uno', 1)];
    expect(missingCounterparts(soloEn)).toEqual(['serie/es/01-uno']);
  });

  it('una serie traducida a medias: falta solo la página sin pareja', () => {
    const aMedias: PageRef[] = [
      page('serie/es/01-uno', 1),
      page('serie/en/01-uno', 1),
      page('serie/es/02-dos', 2),
    ];
    expect(missingCounterparts(aMedias)).toEqual(['serie/en/02-dos']);
  });

  it('el mismo nombre en otra serie no cuenta como pareja', () => {
    const otraSerie: PageRef[] = [
      page('serie-a/es/01-uno', 1),
      page('serie-b/en/01-uno', 1),
    ];
    expect(missingCounterparts(otraSerie)).toEqual([
      'serie-a/en/01-uno',
      'serie-b/es/01-uno',
    ]);
  });
});
