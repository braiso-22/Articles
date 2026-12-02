import { defineCollection } from 'astro:content';
import { glob } from 'astro/loaders';
import { pageSchema, seriesSchema } from './lib/schemas';

const articles = defineCollection({
  loader: glob({ pattern: '*/{es,en}/*.md', base: '../../content/articles' }),
  schema: pageSchema,
});

const series = defineCollection({
  loader: glob({ pattern: '*/series.json', base: '../../content/articles' }),
  schema: seriesSchema,
});

export const collections = { articles, series };
