import { describe, expect, it } from 'vitest';
import { pageSchema, seriesSchema } from './schemas';

const portadaDePagina = {
  title: 'Introducción a Flows',
  date: '2026-08-07',
  order: 1,
};

const portadaDeSerie = {
  es: { title: 'Flows ES', description: 'desc es' },
  en: { title: 'Flows EN', description: 'desc en' },
  date: '2026-08-07',
};

describe('FR-107 · la construcción valida lo que publica', () => {
  it('una portada de página completa se acepta', () => {
    expect(pageSchema.safeParse(portadaDePagina).success).toBe(true);
  });

  it('sin número de orden, se rechaza', () => {
    const { order, ...sinOrden } = portadaDePagina;
    expect(pageSchema.safeParse(sinOrden).success).toBe(false);
  });

  it('con un orden que no es entero positivo, se rechaza', () => {
    expect(pageSchema.safeParse({ ...portadaDePagina, order: 0 }).success).toBe(false);
    expect(pageSchema.safeParse({ ...portadaDePagina, order: 1.5 }).success).toBe(false);
    expect(pageSchema.safeParse({ ...portadaDePagina, order: -1 }).success).toBe(false);
  });

  it('sin título, se rechaza', () => {
    const { title, ...sinTitulo } = portadaDePagina;
    expect(pageSchema.safeParse(sinTitulo).success).toBe(false);
  });

  it('sin fecha, se rechaza', () => {
    const { date, ...sinFecha } = portadaDePagina;
    expect(pageSchema.safeParse(sinFecha).success).toBe(false);
  });

  it('una portada de serie completa se acepta', () => {
    expect(seriesSchema.safeParse(portadaDeSerie).success).toBe(true);
  });

  it('una serie sin los textos en inglés se rechaza', () => {
    const { en, ...sinIngles } = portadaDeSerie;
    expect(seriesSchema.safeParse(sinIngles).success).toBe(false);
  });

  it('una serie con título en inglés pero sin descripción se rechaza', () => {
    const aMedias = { ...portadaDeSerie, en: { title: 'Flows EN' } };
    expect(seriesSchema.safeParse(aMedias).success).toBe(false);
  });
});
