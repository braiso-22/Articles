import { describe, expect, it } from 'vitest';
import config from '../../astro.config';

/**
 * FR-101 — El sitio se sirve estático.
 *
 * Hasta el 2026-12-02 esto no lo vigilaba nadie: era cierto solo porque Astro
 * construye estático **por defecto**, y bastaba con añadir `output: 'server'`
 * o un adaptador para romperlo sin que saltara nada. Es el principio 3 de la
 * constitución, así que lo mira una prueba.
 */
describe('FR-101 · el sitio se puede servir estático', () => {
  it('no declara salida de servidor', () => {
    expect(config.output ?? 'static').toBe('static');
  });

  it('no declara adaptador, que es lo que activa el renderizado en servidor', () => {
    expect(config.adapter).toBeUndefined();
  });
});
