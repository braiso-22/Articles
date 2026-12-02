import { z } from 'astro/zod';

/**
 * FR-107 — La construcción valida lo que publica.
 *
 * Los esquemas viven aquí, y no dentro de `content.config.ts`, para que se
 * puedan probar: aquel fichero importa `astro:content`, que solo existe dentro
 * de Astro. La regla ratificada es que una portada que no los cumpla **rompe
 * la construcción**, no que se publique a medias.
 */

/** La portada de una página: el frontmatter de su `.md`. */
export const pageSchema = z.object({
  title: z.string(),
  description: z.string().optional(),
  date: z.coerce.date(),
  tags: z.array(z.string()).default([]),
  order: z.number().int().positive(),
});

/**
 * La portada de una serie: su `series.json`.
 * Exige los dos idiomas, que es la mitad de la paridad ES/EN que hoy sí se
 * hace cumplir. La otra mitad —que existan las páginas— es `INT-006`.
 */
export const seriesSchema = z.object({
  es: z.object({ title: z.string(), description: z.string() }),
  en: z.object({ title: z.string(), description: z.string() }),
  tags: z.array(z.string()).default([]),
  date: z.coerce.date(),
});
