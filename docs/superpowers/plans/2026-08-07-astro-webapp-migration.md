# Migración webApp React → Astro — Plan de Implementación

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Reemplazar la app React + Vite de `app/webApp` por un proyecto Astro puro que consuma la librería Kotlin/JS `sharedLogic`, sin tocar el resto del proyecto KMP.

**Architecture:** `app/webApp` pasa a ser un proyecto Astro estático. La página `index.astro` compone dos componentes `.astro`; la interactividad va en un `<script>` TypeScript dentro de `Greeting.astro` que importa la clase Kotlin `Greeting` del paquete npm `sharedLogic` (resuelto por npm workspaces desde `app/sharedLogic/build/dist/js/developmentLibrary`). No hay frameworks de UI.

**Tech Stack:** Astro ^7.2.0 (trae Vite y soporte TypeScript integrados), TypeScript, Kotlin/JS (Gradle `:app:sharedLogic:jsBrowserDevelopmentLibraryDistribution`), npm workspaces.

**Spec:** `docs/superpowers/specs/2026-08-07-astro-webapp-design.md`

## Global Constraints

- TypeScript en todo: la config es `astro.config.ts` — NO crear ningún `.mjs`.
- El dev server sirve en el puerto **8080**, fijado en `astro.config.ts` (no via flag).
- **Gestor de paquetes: pnpm** (decidido durante la ejecución: la máquina del usuario aliasea `npm` a pnpm y pnpm no soporta npm workspaces). El proyecto migra a pnpm workspaces: `pnpm-workspace.yaml` en la raíz, scripts raíz con `pnpm --filter webApp`, dependencia `sharedLogic` como `workspace:*`, `package-lock.json` eliminado y `pnpm-lock.yaml` tracked.
- Textos de UI exactos: botón `¡Haz clic aquí!`; saludo `Astro: ` + resultado de `greeting.greet()` (p. ej. `Astro: Hello, Chrome!`).
- La librería Kotlin solo se usa en el navegador (usa `navigator.userAgent`), nunca en el frontmatter de Astro (que se ejecuta en build).
- Todos los comandos pnpm se ejecutan desde la raíz del repo (`/…/Articles`), usando `--filter webApp` para el workspace.
- webApp no tiene infraestructura de tests (la app React tampoco la tenía — YAGNI); la verificación de cada tarea es build + smoke-check por CLI, más una verificación manual en navegador al final.

---

### Task 1: Esqueleto Astro en `app/webApp`

Sustituye la configuración React+Vite por un proyecto Astro mínimo que ya compila, sin componentes todavía.

**Files:**
- Delete: `app/webApp/vite.config.ts`, `app/webApp/tsconfig.node.json`, `app/webApp/index.html`, `app/webApp/src/` (todo el directorio), `package-lock.json` (raíz)
- Modify: `app/webApp/package.json`, `app/webApp/tsconfig.json`, `.gitignore` (raíz), `package.json` (raíz)
- Create: `app/webApp/astro.config.ts`, `app/webApp/src/pages/index.astro`, `pnpm-workspace.yaml` (raíz)

**Interfaces:**
- Consumes: paquete `sharedLogic` como workspace de pnpm (lo genera `pnpm run build:shared` en `app/sharedLogic/build/dist/js/developmentLibrary`).
- Produces: proyecto Astro compilable en `app/webApp`; `src/pages/index.astro` con estilos globales de body, que la Task 2 modificará para montar `<Greeting />`.

- [ ] **Step 1: Borrar los ficheros de React/Vite**

```bash
git rm -r app/webApp/src app/webApp/index.html app/webApp/vite.config.ts app/webApp/tsconfig.node.json
```

- [ ] **Step 2: Reescribir `app/webApp/package.json`**

Contenido completo del fichero:

```json
{
  "name": "webApp",
  "version": "1.0.0",
  "description": "Astro web application that uses the Kotlin Multiplatform library",
  "type": "module",
  "scripts": {
    "build": "astro build",
    "start": "astro dev"
  },
  "dependencies": {
    "astro": "^7.2.0",
    "sharedLogic": "workspace:*"
  }
}
```

Nota: desaparecen `react`, `react-dom`, `@vitejs/plugin-react`, `@types/react`, `@types/react-dom`, `typescript` y `vite` — Astro trae Vite y TypeScript integrados. `sharedLogic` usa el protocolo `workspace:*` de pnpm para enlazar siempre el paquete local. Los nombres de los scripts (`build`, `start`) se conservan porque el `package.json` raíz los invoca con `--filter webApp`.

- [ ] **Step 2b: Crear `pnpm-workspace.yaml` en la raíz y adaptar el `package.json` raíz**

`pnpm-workspace.yaml`:

```yaml
packages:
  - app/webApp
  - app/sharedLogic/build/dist/js/developmentLibrary
```

`package.json` raíz (contenido completo — desaparece el campo `workspaces`, los scripts usan pnpm):

```json
{
  "name": "Articles",
  "version": "1.0.0",
  "private": true,
  "scripts": {
    "build:shared": "./gradlew :app:sharedLogic:jsBrowserDevelopmentLibraryDistribution",
    "build": "pnpm run build:shared && pnpm --filter webApp build",
    "start": "pnpm run build:shared && pnpm --filter webApp start"
  }
}
```

Y eliminar el lockfile de npm:

```bash
git rm package-lock.json
```

- [ ] **Step 3: Crear `app/webApp/astro.config.ts`**

```ts
import { defineConfig } from 'astro/config';

export default defineConfig({
  server: { port: 8080 },
});
```

- [ ] **Step 4: Reescribir `app/webApp/tsconfig.json`**

Contenido completo del fichero:

```json
{
  "extends": "astro/tsconfigs/base",
  "include": [".astro/types.d.ts", "src/**/*"],
  "exclude": ["dist"]
}
```

- [ ] **Step 5: Crear `app/webApp/src/pages/index.astro`**

Página mínima con los estilos de body portados del antiguo `index.html`. El spinner SVG de carga del `index.html` antiguo no se porta: existía porque React montaba en cliente; Astro sirve HTML ya renderizado.

```astro
<!doctype html>
<html lang="en">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Articles</title>
  </head>
  <body>
  </body>
</html>

<style is:global>
  body {
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: flex-start;
    height: 100vh;
    margin: 0;
    padding: 50px 0 0 0;
    background-color: #f5f5f5;
  }
</style>
```

- [ ] **Step 6: Añadir el directorio generado `.astro/` al `.gitignore` raíz**

En el `.gitignore` de la raíz, sustituir el bloque:

```
# Web app (Vite) build output
app/webApp/dist/
```

por:

```
# Web app (Astro) build output and generated types
app/webApp/dist/
app/webApp/.astro/
```

- [ ] **Step 7: Compilar la librería Kotlin/JS**

Run: `pnpm run build:shared`
Expected: termina con `BUILD SUCCESSFUL` y existe `app/sharedLogic/build/dist/js/developmentLibrary/package.json`.

- [ ] **Step 8: Reinstalar dependencias desde cero**

```bash
rm -rf node_modules app/webApp/node_modules
pnpm install
```

Expected: termina sin errores, genera `pnpm-lock.yaml` con los importers `app/webApp` y el paquete `sharedLogic`. `ls node_modules/.pnpm | grep astro` muestra astro; no queda rastro de react.

- [ ] **Step 9: Verificar que el proyecto Astro compila**

Run: `pnpm --filter webApp build`
Expected: log de Astro terminando en `Complete!` (o similar sin errores), y existe `app/webApp/dist/index.html`.

- [ ] **Step 10: Commit**

```bash
git add app/webApp .gitignore package.json pnpm-workspace.yaml pnpm-lock.yaml
git commit -m "feat: replace React+Vite scaffold with pure Astro in webApp (pnpm workspaces)"
```

---

### Task 2: Componentes `JSLogo` y `Greeting` consumiendo la librería Kotlin

Porta el demo interactivo: botón que muestra el saludo de la clase Kotlin `Greeting` con animación de entrada, y lo oculta con fadeOut al segundo clic.

**Files:**
- Create: `app/webApp/src/components/JSLogo.astro`, `app/webApp/src/components/Greeting.astro`
- Modify: `app/webApp/src/pages/index.astro`

**Interfaces:**
- Consumes: `import { Greeting } from 'sharedLogic'` — clase exportada con `@JsExport` desde Kotlin; `new Greeting().greet(): string` devuelve `"Hello, <navegador>!"` (usa `navigator.userAgent`, solo funciona en el navegador). El paquete expone tipos en `sharedLogic.d.mts`.
- Produces: componente `Greeting.astro` autocontenido (sin props) montado en `index.astro`.

- [ ] **Step 1: Crear `app/webApp/src/components/JSLogo.astro`**

CSS portado tal cual de `JSLogo.css` (los estilos scoped de Astro no afectan a `::before`):

```astro
<div class="js-logo"></div>

<style>
  .js-logo {
    font-size: 200px;
    margin-bottom: 20px;
    position: relative;
    display: inline-block;
    width: 1em;
    height: 1em;
    background-color: #F7DF1E;
  }

  .js-logo::before {
    content: "JS";
    display: block;
    position: absolute;
    right: 0.1em;
    bottom: 0.1em;
    font-size: 0.6em;
    font-weight: bold;
    color: #000000;
  }
</style>
```

- [ ] **Step 2: Crear `app/webApp/src/components/Greeting.astro`**

Diferencias con el original React: la visibilidad se gestiona con el atributo `hidden` en vez de montaje condicional (al pasar de `display: none` a visible, el navegador relanza la animación `fadeInFromTop`, replicando el comportamiento de montaje de React). El `<script>` es TypeScript, Astro lo procesa y bundlea con Vite. Los `@keyframes` no se renombran en estilos scoped de Astro, así que la comprobación de `event.animationName === 'fadeOut'` funciona.

```astro
---
import JSLogo from './JSLogo.astro';
---

<div class="greeting-container">
  <button id="greeting-button" class="greeting-button">¡Haz clic aquí!</button>

  <div id="greeting-content" class="greeting-content" hidden>
    <JSLogo />
    <div id="greeting-text"></div>
  </div>
</div>

<style>
  .greeting-container {
    text-align: center;
    padding: 20px 0;
  }

  .greeting-button {
    padding: 10px 20px;
    background-color: #007AFF;
    color: white;
    border: none;
    border-radius: 8px;
    cursor: pointer;
    font-size: 16px;
    transition: background-color 0.3s;
  }

  .greeting-button:hover {
    background-color: #0056b3;
  }

  .greeting-content {
    margin-top: 20px;
    animation: fadeInFromTop 0.5s forwards;
    pointer-events: none;
  }

  .greeting-content.fade-out {
    animation: fadeOut 0.5s forwards;
  }

  @keyframes fadeInFromTop {
    from {
      opacity: 0;
      transform: translateY(-100%);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }

  @keyframes fadeOut {
    from {
      opacity: 1;
      transform: translateY(0);
    }
    to {
      opacity: 0;
      transform: translateY(-100%);
    }
  }
</style>

<script>
  import { Greeting } from 'sharedLogic';

  const greeting = new Greeting();
  const button = document.getElementById('greeting-button')!;
  const content = document.getElementById('greeting-content')!;
  const text = document.getElementById('greeting-text')!;

  button.addEventListener('click', () => {
    if (content.hidden) {
      text.textContent = `Astro: ${greeting.greet()}`;
      content.hidden = false;
    } else {
      content.classList.add('fade-out');
    }
  });

  content.addEventListener('animationend', (event) => {
    if (event.animationName === 'fadeOut') {
      content.hidden = true;
      content.classList.remove('fade-out');
    }
  });
</script>
```

- [ ] **Step 3: Montar el componente en `app/webApp/src/pages/index.astro`**

Contenido completo actualizado (se añade el import en frontmatter y `<Greeting />` en el body):

```astro
---
import Greeting from '../components/Greeting.astro';
---

<!doctype html>
<html lang="en">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Articles</title>
  </head>
  <body>
    <Greeting />
  </body>
</html>

<style is:global>
  body {
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: flex-start;
    height: 100vh;
    margin: 0;
    padding: 50px 0 0 0;
    background-color: #f5f5f5;
  }
</style>
```

- [ ] **Step 4: Compilar y comprobar que el bundle incluye el código Kotlin**

Run: `pnpm --filter webApp build`
Expected: build sin errores.

Run: `grep -l "greeting-button" app/webApp/dist/index.html`
Expected: imprime `app/webApp/dist/index.html`.

Run: `grep -rl "Astro:" app/webApp/dist/_astro/`
Expected: imprime al menos un `.js` (el script del componente con el import de `sharedLogic` bundleado).

- [ ] **Step 5: Smoke test del dev server**

```bash
pnpm --filter webApp start &
sleep 8
curl -s http://localhost:8080 | grep -o "¡Haz clic aquí!"
kill %1
```

Expected: el `curl` imprime `¡Haz clic aquí!`.

- [ ] **Step 6: Verificación manual en navegador**

Arrancar `pnpm run start`, abrir `http://localhost:8080` y comprobar:
1. Se ve el botón azul "¡Haz clic aquí!" centrado, sin contenido debajo.
2. Al hacer clic aparecen el logo JS amarillo y el texto `Astro: Hello, <navegador>!` con animación de entrada desde arriba.
3. Un segundo clic lanza el fadeOut y el contenido desaparece.
4. Un tercer clic vuelve a mostrar el contenido (ciclo repetible).
5. Sin errores en la consola del navegador.

- [ ] **Step 7: Commit**

```bash
git add app/webApp/src
git commit -m "feat: port greeting demo to Astro components using Kotlin sharedLogic"
```

---

### Task 3: README y verificación end-to-end desde la raíz

**Files:**
- Modify: `README.md:19-20`

**Interfaces:**
- Consumes: proyecto webApp completo de las Tasks 1-2.
- Produces: documentación actualizada; flujo raíz `npm run build` verificado.

- [ ] **Step 1: Actualizar la descripción de webApp en `README.md`**

Sustituir:

```markdown
* [/app/webApp](./app/webApp) contains a React web application. It uses the Kotlin/JS library produced
  by the [sharedLogic](./app/sharedLogic) module.
```

por:

```markdown
* [/app/webApp](./app/webApp) contains an Astro web application. It uses the Kotlin/JS library produced
  by the [sharedLogic](./app/sharedLogic) module.
```

Y actualizar las instrucciones de "Running the apps" → Web app, que pasan de npm a pnpm:

```markdown
- Web app:
  1. Install [Node.js](https://nodejs.org/en/download) and [pnpm](https://pnpm.io/installation)
  2. Build and run the web application:
     ```shell
     pnpm run build:shared
     pnpm install
     pnpm run start
     ```
```

- [ ] **Step 2: Verificación end-to-end con los scripts raíz**

```bash
rm -rf app/webApp/dist
pnpm run build
```

Expected: ejecuta `build:shared` (Gradle, `BUILD SUCCESSFUL`) seguido de `astro build` sin errores, y vuelve a existir `app/webApp/dist/index.html`.

- [ ] **Step 3: Commit**

```bash
git add README.md
git commit -m "docs: update README for Astro webApp"
```
