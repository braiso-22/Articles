# Migración de webApp: React → Astro puro

**Fecha:** 2026-08-07
**Estado:** Aprobado (pendiente de plan de implementación)

## Objetivo

Reemplazar la aplicación web React + Vite de `app/webApp` por un proyecto Astro puro
(sin frameworks de UI) que consuma la librería Kotlin/JS generada por el módulo
`app/sharedLogic`, manteniendo intactos los workspaces de npm y los scripts raíz.

## Contexto

- `app/sharedLogic` compila a una librería Kotlin/JS (`binaries.library()`) con
  definiciones TypeScript, publicada como paquete npm `sharedLogic` en
  `app/sharedLogic/build/dist/js/developmentLibrary` y enlazada por workspaces
  desde el `package.json` raíz.
- `app/webApp` actual: React 18 + Vite 7, con un demo interactivo (botón que
  muestra/oculta el saludo de la clase Kotlin `Greeting` con animación fadeOut).
- La implementación JS de `Platform` usa `navigator.userAgent`, por lo que la
  librería Kotlin debe ejecutarse en el navegador (cliente), no en build-time.

## Decisiones

1. **Astro puro** — sin islas React/Vue/etc. La interactividad se implementa con
   `<script>` vanilla dentro de los componentes `.astro`.
2. **Reemplazo in situ** — se transforma `app/webApp` en vez de crear un módulo nuevo.
3. **TypeScript en todo** — `astro.config.ts` (no `.mjs`), `tsconfig.json` extendiendo
   `astro/tsconfigs/base`, y los `<script>` de componentes escritos en TypeScript.
4. **pnpm en vez de npm** (decidido durante la ejecución) — la máquina del usuario
   tiene `alias npm='pnpm'` y pnpm no soporta el campo `workspaces` de npm. El
   proyecto migra a pnpm workspaces: `pnpm-workspace.yaml` en la raíz, scripts raíz
   con `pnpm --filter webApp`, dependencia `sharedLogic` como `workspace:*`,
   `package-lock.json` se elimina y se committea `pnpm-lock.yaml`.

## Cambios en `app/webApp`

### Se elimina
- `react`, `react-dom`, `@vitejs/plugin-react`, `@types/react`, `@types/react-dom`,
  `typescript` y `vite` como dependencias directas (Astro trae Vite y TypeScript integrados).
- `vite.config.ts`, `index.html`, `tsconfig.node.json`.
- `src/index.tsx`, `src/components/Greeting/Greeting.tsx`, `src/components/JSLogo/JSLogo.tsx`
  y sus CSS sueltos.

### Se crea
- `astro.config.ts` — configuración mínima con `server: { port: 8080 }`.
- `tsconfig.json` — extiende `astro/tsconfigs/base`.
- `src/pages/index.astro` — página principal.
- `src/components/Greeting.astro` — botón + contenido del saludo; CSS scoped portado
  de `Greeting.css`; `<script>` TypeScript que importa `Greeting` desde `sharedLogic`,
  gestiona clic, visibilidad y el ciclo de animación fadeOut. El texto pasa de
  "React: ..." a "Astro: ...".
- `src/components/JSLogo.astro` — logo con su CSS scoped portado de `JSLogo.css`.

### `package.json` de webApp
- Dependencias: `astro` y `sharedLogic@workspace:*`.
- Scripts: `start` → `astro dev`, `build` → `astro build` (el puerto lo fija `astro.config.ts`).

## Cambios fuera de `app/webApp`

- `pnpm-workspace.yaml` nuevo en la raíz con `app/webApp` y
  `app/sharedLogic/build/dist/js/developmentLibrary`.
- `package.json` raíz: se elimina el campo `workspaces`; los scripts `build` y
  `start` pasan a usar `pnpm --filter webApp`. `build:shared` no cambia.
- `package-lock.json` se elimina; `pnpm-lock.yaml` pasa a ser el lockfile tracked.
- `README.md`: actualizar la descripción de `/app/webApp` (React → Astro) y las
  instrucciones de la web app (pnpm en vez de npm).

## Verificación

1. `pnpm run build:shared && pnpm install && pnpm run build` compila sin errores.
2. `pnpm run start` sirve la app en `http://localhost:8080`.
3. Al hacer clic en el botón aparece el logo y el saludo generado por la clase
   Kotlin `Greeting` (p. ej. "Astro: Hello, Chrome!"); un segundo clic lanza la
   animación fadeOut y oculta el contenido.

## Fuera de alcance

- Renderizado estático/build-time con la librería Kotlin (bloqueado por el uso de
  `navigator` en `Platform.js`).
- Cambios en `sharedLogic`, `core`, `server` o el resto de targets KMP.
