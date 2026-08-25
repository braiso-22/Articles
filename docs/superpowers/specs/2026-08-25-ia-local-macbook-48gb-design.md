# Fábrica nocturna de PRs — modelo local + runner Windows

**Fecha:** 2026-08-25 · **Reescrito:** 2026-08-26
**Estado:** diseño cerrado, pendiente de plan de implementación

> **Nota de la reescritura.** La primera versión de este documento estaba organizada al
> revés: dedicaba el 70 % a resolver *cómo hacer que Claude Code hable con un modelo local*
> y dejaba lo que de verdad se quiere ("tareas nocturnas") como decisión abierta. Esta
> versión pone el producto delante y la infraestructura detrás. Lo que se elimina y por qué
> está en la §11.

---

## 1. Objetivo

De día se conversa con un modelo inteligente y se produce un lote de **tareas acotadas**.
De noche, una máquina las ejecuta en serie contra un modelo local. Por la mañana hay
**PRs pequeños y revisables** en Azure DevOps, y un informe de qué salió y qué no.

El caso motivador es un refactor mecánico real de WinOps: migrar todo el uso de `Date` a
`Temporal.Instant` en el frontend React. Sesenta ficheros que nadie quiere tocar a mano y
que ningún modelo pequeño puede planificar solo.

La cuenta sale porque **la lentitud del modelo local es gratis mientras duermes** y el
coste marginal de la noche es cero.

---

## 2. Decisiones tomadas

| Decisión | Elección | Motivo |
|---|---|---|
| Reparto cerebro/músculo | **Híbrido**: nube planifica, local ejecuta | Planificar un refactor son pocos tokens y mucha inteligencia; ejecutarlo son muchos tokens y poca |
| Puerta de entrada | **Sin bot de chat en v1** | El riesgo está en si el modelo local completa una tarea sin supervisión, no en el transporte. Un Telegram delante es una fase 2 de un fin de semana |
| Repo objetivo | **WinOps** (Azure DevOps) | Es donde está el valor |
| Harness nocturno | **Claude Code headless** | Único harness que ya sabe leer `CLAUDE.md`, `.claude/rules/`, skills y subagentes de WinOps |
| Runner | **PC Windows secundario** | Es la única máquina que puede compilar el backend .NET Framework |
| Servidor de inferencia | **Mac M4 Max 48 GB, 24/7** | Sólo inferencia. No compila ni clona nada |
| Runtime | **llama.cpp** | Implementa `/v1/messages` **y** `count_tokens`; Ollama tiene un bug abierto que rompe justo esto |
| Modelo | **Qwen3-Coder-30B-A3B, uno solo** | MoE de 3B activos: la velocidad es lo que hace usable un bucle agentic |
| Cola | **Rama `night/queue` en WinOps** | Mismo repo (sin fricción de día), sin tocar `dev`, con historial auditable |
| Aislamiento | **Ramas desde `dev`, sin worktrees** | El runner es una máquina aparte: el aislamiento ya lo da el hardware |
| Ejecución | **En serie** | Un modelo en RAM. Dos modelos cargados = swap |
| Contrato de tarea | **Receta explícita** (`kind: recipe`), objetivo abierto como excepción | Con 64 K de ventana y 25-30 K gastados en el system prompt, la receta no es sólo más fiable: es lo único que cabe |
| Publicación | **El modelo nunca empuja ni crea PRs** | El peor caso de una noche es un commit malo en una rama local |

---

## 3. Topología

```
MacBook (portátil)      DE DÍA
  Claude Code + modelo de nube
  Conversación → resolver el caso canónico → escribir N ficheros de tarea
  worktree ~/winops-queue  ──push──►  rama night/queue
        │
        │  Tailscale (WireGuard, cero puertos abiertos)
        ▼
Mac M4 Max 48 GB        24/7 — SÓLO INFERENCIA
  LiteLLM :4000  →  llama.cpp :8080  →  Qwen3-Coder-30B-A3B
  No compila. No clona. No tiene el repo.
        ▲
        │  Anthropic Messages API
        │
PC Windows              DE NOCHE
  Programador de tareas → runner.ps1
  C:\w\queue    (clon superficial de night/queue)
  C:\w\winops   (clon de trabajo — compila aquí)
  Claude Code headless · msbuild · npm run build · API REST de ADO
```

Cada máquina tiene **una** responsabilidad. El Mac es un electrodoméstico de tokens; el
Windows es el que sabe compilar; el portátil es donde piensas.

---

## 4. El ciclo de una tarea

**De día (portátil, modelo de nube).**
La conversación no produce una lista de deseos: produce un **caso canónico resuelto**.
Se elige un fichero representativo, se hace el cambio completo, se valida con
`npm run build`, y ese diff se convierte en la **receta** que replicarán las demás tareas.
Después, el slash command `/night-queue` escribe N ficheros de tarea en el worktree de la
cola y los empuja.

Esto cambia el trabajo de día: no es "charlar y aprobar", es *resolver el caso canónico y
luego decirle a la máquina que lo replique 59 veces*. Que es en lo que consiste un refactor
mecánico de todas formas.

**De noche (Windows, modelo local).**
El runner recorre la cola en serie. Por cada tarea: rama limpia desde `origin/dev`, una
sesión **nueva** de Claude Code, la puerta de verificación, y si pasa, PR.

**Por la mañana.**
PRs pequeños en Azure DevOps firmados por el bot, y un informe en `night/queue` con lo que
pasó.

---

## 5. La cola

### Dónde vive

Rama **`night/queue`** del propio WinOps, de larga vida, que **nunca se mergea a `dev`**.
`dev` está protegido por política de rama en ADO, así que encolar una tarea no puede
requerir un PR. Y estar en el mismo repo elimina la fricción de tener que cambiar de
proyecto durante la conversación de día.

- **Portátil:** `git worktree add ~/winops-queue night/queue`. Se configura una vez; a
  partir de ahí es un directorio normal y el working tree principal no se entera.
- **Windows:** clon aparte, superficial y de una sola rama, en `C:\w\queue`. El clon donde
  se compila (`C:\w\winops`) queda intacto.

Las tareas viven en `TODOs/night/`. No aparecen en los diffs de los PRs nocturnos, porque
las ramas salen de `origin/dev` y `TODOs/night/` no cambia dentro de ellas.

### El contrato de tarea

```markdown
---
id: 2026-08-27-003
title: Migrar Date → Temporal.Instant en useFlightFilters
kind: recipe                    # recipe | open
base: origin/dev
branch: night/temporal-useflightfilters
files:
  - CBLWinOps/.../presentation/hooks/useFlightFilters.ts
gate: npm run build
gate_cwd: CBLWinOps/CblWinOpsReactJS/CblWinOpsReactJS/React
max_turns: 25
timeout_min: 45
status: pending                 # pending | running | done | failed
---

## Receta de referencia
<el diff del caso canónico, ya validado de día>

## Reglas que aplican
- Temporal es global. NUNCA `import { Temporal } from "@js-temporal/polyfill"`.
- La conversión string → Temporal ocurre en el parser de infrastructure, no en el hook.

## Criterio de aceptación
- `npm run build` pasa.
- No queda ningún `new Date(` en los ficheros listados.
```

Justificación de los campos que no son obvios:

- **`kind: recipe | open`** — un campo, no dos formatos. `recipe` lleva diff de referencia
  y el modelo hace coincidencia de patrón; `open` se reserva para tareas sueltas sin patrón
  que copiar. Por defecto, `recipe`.
- **`files` es una lista cerrada, no una sugerencia.** El script **rechaza la tarea si el
  diff toca ficheros fuera de la lista**. Es la defensa contra el modelo que se emociona a
  las tres de la mañana.
- **`max_turns` + `timeout_min`** son obligatorios. Sin ellos, una tarea se come la noche.
- **`gate_cwd`** existe porque el `package.json` de React está tres niveles por debajo de
  la raíz del repo. Es también lo que permite que una tarea de backend declare
  `gate: msbuild ...` sin cambiar nada del diseño.

### Regla para el planificador de día

**Los conjuntos de `files` de un mismo lote deben ser disjuntos.** Todas las ramas salen
del mismo `origin/dev`; si dos tareas tocan el mismo fichero, los PRs chocan al mergear.
Es una restricción del planificador, no del runner.

### Estado: se empuja por tarea, no al final de la noche

```
por cada tarea:
  git pull --rebase                          # el portátil puede encolar a las 23:30
  status: running (+ started_at, host) → push
  ...trabajo, puerta, commits en la rama de la tarea, push, crear PR...
  status: done|failed (+ pr_url, attempts, error) → push
```

El motivo es la **reanudabilidad**. Si el runner muere a las tres de la mañana (Windows
Update, corte de luz, cuelgue) con el estado batcheado se pierde el registro entero: la
siguiente ejecución ve tareas en `pending` que ya tienen rama y PR abiertos, y las rehace.
Te levantas con PRs duplicados.

El estado `running` da además **detección de interrupción**: al arrancar, el runner marca
como `failed: interrupted` cualquier tarea que quedara en `running` de una ejecución
anterior, en vez de reintentarla a ciegas.

Cinturón adicional, casi gratis: **antes de empezar una tarea, comprobar si
`origin/<branch>` ya existe**. Si existe, la tarea ya se hizo o se hizo a medias — se salta
y se marca para revisión. Es independiente del fichero de estado, así que cubre incluso si
el estado miente.

---

## 6. El runner nocturno

No es un agente. Es un script. *Fetch, listar pendientes, coger la siguiente* es control de
flujo determinista: si lo hace un modelo, pagas tokens y metes alucinación en la única
parte del sistema que **tiene** que ser fiable. El modelo se usa donde aporta (editar
código), no donde estorba (listar ficheros).

```
Programador de tareas de Windows → 23:00 → runner.ps1  (como cuenta sin privilegios)

  npm ci                              ← una vez, al principio de la noche
  marcar como interrupted las tareas que quedaran en running

  para cada tarea pendiente, en serie:
      git reset --hard && git clean -fd
      git fetch && git checkout -B <branch> origin/dev
      si origin/<branch> ya existe → saltar, marcar para revisión
      status: running → push

      intento 1:  claude -p "<tarea>"    ← SESIÓN NUEVA, contexto limpio
                  <gate> en <gate_cwd>
      si falla:
      intento 2:  claude -p "<tarea + salida del error>"
                  <gate>
      si vuelve a fallar → status: failed, borrar rama local, SIN PR

      verificar que el diff no toca ficheros fuera de `files`
      el SCRIPT hace commit (mensaje = title de la tarea + id)
      push (URL explícita) → crear PR vía API REST
      status: done (+ pr_url) → push

  escribir el informe de la mañana en night/queue
```

**Quién hace commit.** El modelo edita ficheros y nada más: `git commit`, `git add` y
`git push` están denegados (§7). Cuando la sesión de Claude Code termina, el árbol de
trabajo tiene cambios sin confirmar; es el **script** quien verifica, confirma y publica.
El mensaje de commit lo genera el script a partir del `title` y el `id` de la tarea, no el
modelo.

**Dos niveles de verificación.** Dentro de su sesión, el modelo *puede* ejecutar la puerta
(tiene `npm run build` permitido) y corregirse solo — eso consume sus `max_turns` y es lo
deseable. Cuando la sesión termina, el script vuelve a ejecutar la puerta **desde cero**, y
ese resultado es el que manda. El modelo no puede declararse aprobado a sí mismo.

### Reseteo duro entre tareas

No se confía en que la tarea anterior dejara el árbol limpio:
`git reset --hard && git clean -fd`. Sin `-x`, así que `node_modules` sobrevive — que es
justamente el motivo de no usar worktrees: con el `postinstall` que WinOps mete en
`deprecated/`, un `npm install` por worktree se comería un cuarto de la noche.

### La puerta

**Frontend** — ya existe y corre en macOS y en Windows:

```
npm run build   =   npm run lint && npm test && tsc --build --verbose && vite build
```

Lint, vitest, typecheck y build en un comando. Para un refactor Date→Temporal, `tsc` es un
verificador brutal: si el modelo se inventa una API de `Temporal.Instant`, lo caza.

**Backend** — `msbuild` sobre los `.csproj` afectados. Sólo posible en el Windows: son 41
proyectos con `App.config` y ASPX, es .NET Framework y no compila en un Mac. Esa es la
razón real de que el runner sea Windows y no el propio Mac.

**Sin puerta no hay PR.** Es la regla que hace que la mañana sea útil en vez de un montón
de basura que revisar.

### Un reintento, y feedback del error

La salida de `tsc` es exactamente el feedback que un modelo necesita para corregirse, y de
noche el reintento es gratis. Si el segundo intento también falla: `failed`, se borra la
rama local, **no se abre PR**. Nada de PRs en borrador con el log del fallo: te levantarías
con PRs rotos mezclados con los buenos, que es lo contrario del principio de *dark cockpit*
que ya aplicas en WinOps.

Coste: el reintento duplica el peor caso y se come parte del presupuesto de la noche.

### El informe de la mañana

Un único fichero en `night/queue`: cuántas tareas corrieron, cuáles abrieron PR con su URL,
cuáles fallaron y con qué error. Eso es lo que se lee con el café — no una lista de PRs
sueltos en Azure DevOps sin contexto.

---

## 7. Radio de acción del modelo

Tres capas, de la más débil a la más fuerte. Una allowlist de prefijos es la más débil,
porque depende de que el emparejamiento de comandos compuestos
(`git status && git push --force`) sea perfecto.

### Punto de partida: WinOps sólo permite leer

```json
"permissions": { "allow": ["Read", "Glob", "Grep"] }
```

En modo headless no hay nadie para confirmar un `Edit`. Con esta configuración el runner
muere en la primera edición sin un error claro. Hace falta un `settings.json` propio del
runner.

*(Dato: el hook `branch-scope-gate.sh` está **entero comentado** ahora mismo, línea por
línea, así que no hace nada. Si se reactiva, su `permissionDecision: "ask"` tiene el mismo
problema en headless. Y es un script `bash`: en Windows sólo funciona si el bash de Git
está en el PATH.)*

### Capa 1 — Permisos de Claude Code en el runner

**Herramientas permitidas:** `Read`, `Glob`, `Grep`, `Edit`, `Write`, `MultiEdit`.
**Denegadas:** `WebFetch`, `WebSearch` (exfiltración de código de empresa), `Task` (los
subagentes multiplican turnos y hacen impredecible el presupuesto de la noche).

**Bash — sólo estos prefijos:**

| Categoría | Permitido |
|---|---|
| Puerta frontend | `npm run build`, `npm run build:quick`, `npm run lint`, `npm test`, `npx tsc:*`, `npx vitest:*` |
| Puerta backend | `msbuild:*`, `dotnet build:*`, `dotnet test:*` |
| Git de sólo lectura | `git status:*`, `git diff:*`, `git log:*`, `git show:*`, `git ls-files:*` |

Git de lectura sí, porque `git diff` es cómo el modelo se autorevisa antes de darse por
terminado. Git de escritura, ninguno.

**Bash — denegado explícitamente** (la denegación gana sobre el permiso, y falla rápido y
claro en vez de colgarse):

```
git push:*      git remote:*    git config:*    git reset:*
git checkout:*  git switch:*    git branch:*    git commit:*
git add:*       git clean:*     git rebase:*    git merge:*
git cherry-pick:*   git update-ref:*   git filter-branch:*
rm:*   del:*   rmdir:*   Remove-Item:*
curl:*   wget:*   Invoke-WebRequest:*   Invoke-RestMethod:*
npm install:*   npm ci:*   npm publish:*   pnpm:*   yarn:*
az:*   gh:*   ssh:*   scp:*
```

`npm install` está denegado porque ejecuta scripts `postinstall` arbitrarios y toca el
lockfile; el script hace `npm ci` una vez al principio de la noche.

### Capa 2 — Hook `PreToolUse` que deniega en duro

Un hook con `permissionDecision: "deny"` sobre patrones de git peligrosos. Corre **antes**
del sistema de permisos y no depende del emparejamiento de prefijos, así que caza
`git status && git push --force` aunque la capa 1 lo dejara pasar. Determinista, sin modelo
de por medio.

### Capa 3 — Hacer que empujar sea imposible, no sólo prohibido

En el clon de trabajo del runner:

```
git remote set-url --push origin no_push
```

A partir de ahí **cualquier** `git push origin` falla porque no hay a dónde empujar. El
script publica con una URL explícita, no por el remoto:

```
git push https://<PAT>@dev.azure.com/cblelectronics/CBLWinOps/_git/CBL.Winops HEAD:refs/heads/night/<rama>
```

Y encima está la protección que no depende de esta máquina: **`dev` está protegido en
Azure DevOps**. Un force push a `dev` lo rechaza el servidor pase lo que pase en el PC.

Para empujar algo, el modelo tendría que saltarse la allowlist, el hook, la ausencia de URL
de push y encontrar el PAT. Y aun así no podría tocar `dev`.

---

## 8. Acceso a Azure DevOps sin permisos de admin

El PC Windows tiene hoy una sesión de `az login` con permisos de administrador. Denegar
`az:*` en Bash **no basta**: esas credenciales viven en ficheros bajo `~/.azure/` (caché de
tokens MSAL) y el modelo tiene `Read`. La defensa no es "que no ejecute `az`", es **que en
esa máquina no haya una sesión de admin**.

1. **Quitar `az` de la ecuación.** Nada de `az repos pr create`. El script llama a la API
   REST directamente:
   `POST https://dev.azure.com/cblelectronics/CBLWinOps/_apis/git/repositories/CBL.Winops/pullrequests?api-version=7.1`
   con `Authorization: Basic base64(":" + PAT)`. Y en el runner, `az logout`: esa máquina
   no debe tener nunca una sesión de administrador abierta de noche y sin vigilancia.

2. **Una identidad que no seas tú.** Un PAT nunca puede exceder los permisos de su dueño,
   pero sí puede ser **más estrecho**.
   - *Mínimo:* PAT propio con ámbito **sólo `Code (Read & Write)`**, limitado a la
     organización `cblelectronics`, caducidad corta (30 días). Puede empujar ramas y crear
     PRs y nada más — ni administración de organización, ni pipelines, ni identidades,
     aunque tú seas admin.
   - *Mejor:* una **identidad de bot** (service principal o usuario dedicado) con rol
     *Contributor* sólo sobre `CBL.Winops`. Si el token se filtra, no compromete tu cuenta
     de admin, y los PRs aparecen firmados por el bot — de un vistazo distingues lo tuyo de
     lo de la máquina.
   - *Alcance:* con `Code (Read & Write)` un PAT puede empujar a cualquier repo del
     proyecto. Bajar a nivel de repo sólo es posible con la identidad de bot.

3. **El PAT nunca en disco.** Variable de entorno inyectada sólo en el proceso que empuja y
   llama a la API REST. Ni en el Credential Manager, ni en un `.env`, ni en el fichero de
   tarea.

4. **El runner no corre como administrador.** Cuenta local de Windows dedicada, sin
   privilegios, con escritura sólo sobre `C:\w\`. El Programador de tareas lanza el runner
   **como esa cuenta**.

---

## 9. El servidor de inferencia (Mac M4 Max)

### Runtime: llama.cpp

Claude Code llama a `POST /v1/messages` **y** a `POST /v1/messages/count_tokens`.
llama.cpp implementa ambos, con streaming SSE, tool use y visión.

**Por qué no Ollama.** Tiene API de Anthropic nativa desde la v0.14.0, pero
[ollama#13949](https://github.com/ollama/ollama/issues/13949) (abierto el 28 ene 2026, sin
cerrar) rompe justo este caso: Claude Code llama a `count_tokens?beta=true` al arrancar,
Ollama devuelve 404, y a partir de ahí las peticiones legítimas dan 500 con timeouts
crecientes hasta que el servidor deja de responder incluso a un `curl`.

**Lo que se paga:** llama.cpp es Metal/GGUF, no MLX, y MLX saca un 30-50 % más. Se asume:
por encima de 27B ambos convergen porque manda el ancho de banda de memoria (~546 GB/s en
el M4 Max), y de noche la velocidad importa menos que la fiabilidad del tool-calling.

### Un solo modelo, tres alias

```bash
export ANTHROPIC_BASE_URL=https://mac-ai.<tailnet>.ts.net
export ANTHROPIC_AUTH_TOKEN=<virtual-key-de-litellm>
export ANTHROPIC_DEFAULT_OPUS_MODEL=qwen-coder
export ANTHROPIC_DEFAULT_SONNET_MODEL=qwen-coder
export ANTHROPIC_DEFAULT_HAIKU_MODEL=qwen-coder
```

**Los tres apuntan al mismo modelo, y esto no es opcional.** Con `--models-max 1`, cada
llamada a un alias distinto **desaloja los pesos y recarga**. Claude Code usa el modelo
barato constantemente para tareas internas, así que mapear tres modelos distintos convierte
la noche en un festival de carga y descarga de disco. (La primera versión de este documento
tenía exactamente esa contradicción entre su §3 y su §7.)

El modelo es **Qwen3-Coder-30B-A3B** (MoE, 3B activos, ~17 GB en Q4). El denso
Qwen3.8-27B es mejor en calidad pero va a 15-30 tok/s: no entra en un bucle agentic
nocturno.

### Router mode y sus trampas

```bash
llama-server --models-dir ~/models --models-max 1 \
             --sleep-idle-seconds 900 --port 8080 --jinja
```

| Trampa | Consecuencia |
|---|---|
| **`--models-max 1` siempre** | El default es **4** y cuenta *instancias*, no gigas. Con 48 GB, dos modelos cargados se desbordan a swap **en silencio**: los tok/s se hunden mientras la GPU parece ocupada |
| **`--jinja` obligatorio** | Sin él las tool calls salen malformadas, con tokens `<unused24>` / `<unused49>` filtrados |
| **`-c 65536`** | 32 K es el suelo, 64 K el punto dulce. Por debajo la sesión **se trunca a media edición sin avisar** |
| **Race de concurrencia** | Varias peticiones simultáneas pueden cargar más modelos de los permitidos. Mitigación: precargar y `--no-models-autoload` |

### Memoria

```bash
sudo sysctl iogpu.wired_limit_mb=40960   # ~40 GB de 48
```

Efecto inmediato, sin reinicio, pero **se resetea en cada arranque** — hay que persistirlo
con un Launch Daemon. Volver al default: `iogpu.wired_limit_mb=0`. No subir al 100 %: dejar
8-16 GB de margen. No está soportado por Apple; una actualización de macOS puede cambiar el
comportamiento.

### Red y pasarela

**Tailscale** (mesh WireGuard, cero puertos abiertos). Desde 2026 el formato recomendado
son *grants* en vez de las ACL clásicas. Tailscale cifra entre dispositivos autorizados,
pero eso no hace segura una API de inferencia: **la autenticación la pone LiteLLM**.

**LiteLLM** en `:4000` con virtual keys, rate limits y logs. Soporta `/v1/messages` en
formato Anthropic.

> **El fallback a la nube se DESACTIVA para el runner nocturno.** Estaba pensado como red
> de seguridad, pero de madrugada y sin supervisión, un modelo que falla tool-calls en
> bucle contra la nube es una factura sorpresa mientras duermes. La red de seguridad de
> noche es que la tarea falle y salga en el informe.

Aviso relacionado: si `ANTHROPIC_BASE_URL` está definido y el endpoint no responde con la
forma correcta, **Claude Code no hace fallback por su cuenta: se queda colgado.** De ahí el
`timeout_min` por tarea.

### Operación 24/7

```bash
sudo pmset -a sleep 0 displaysleep 0 disksleep 0 womp 1 tcpkeepalive 1 powernap 0
sudo systemsetup -setcomputersleep Never
```

Y en Ajustes del Sistema → Energía: *"Impedir que el Mac se duerma automáticamente cuando
la pantalla está apagada"*.

**El problema de la tapa (sin decidir).** En Apple Silicon, cerrar la tapa dispara una ruta
de sleep por hardware que `caffeinate` no puede evitar. Tres salidas: clamshell con monitor
externo (lo más estable), dummy plug HDMI o `pmset -a disablesleep 1` (no documentado,
global, hay que revertirlo a mano), o dejar la tapa abierta en un rincón.

**launchd, no `caffeinate`** — `caffeinate` es para scripts puntuales. Los LaunchDaemons
van en `/Library/LaunchDaemons/` porque necesitan correr como root antes del login;
`KeepAlive: true` los reinicia si mueren. **launchd, no `cron`** — en macOS cron necesita
Full Disk Access y falla en silencio.

---

## 10. El runner Windows: cuatro trampas

Ninguna bloqueante, todas capaces de arruinar una noche entera en silencio.

1. **Claude Code nativo, NO en WSL.** Desde WSL no puede invocar `msbuild` ni el .NET
   Framework del host, y el gate de C# deja de funcionar.
2. **Rutas largas.** WinOps tiene rutas como
   `CBLWinOps/CblWinOpsReactJS/CblWinOpsReactJS/React/src/...`. Con el límite de 260
   caracteres, `npm ci` o el checkout revientan a media faena. Activar `core.longpaths` en
   git **y** la política de rutas largas de Windows, y poner los clones en algo corto:
   `C:\w\`.
3. **Finales de línea.** Sin `.gitattributes` correcto, un clon en Windows genera PRs con
   miles de líneas cambiadas por CRLF/LF. El PR se vuelve irrevisable **y el gate pasa
   igual** — el peor tipo de fallo: silencioso y plausible.
4. **Suspensión de Windows.** El equivalente al problema de la tapa, pero con Modern
   Standby e Inicio Rápido, que son más traicioneros. Y ahora hay **dos** máquinas que
   deben estar despiertas a la vez.

### Por qué no las rutinas de Claude

Se descartó programar la noche con los mecanismos de Claude:

- **`CronCreate`** (rutinas de sesión) vive **sólo en memoria**: muere al cerrar Claude,
  sólo dispara mientras el REPL está inactivo y caduca a los 7 días.
- **Las *routines* programadas son agentes de nube**: corren en infraestructura de
  Anthropic, no ven el repo local, no ven el modelo local, no pueden lanzar `msbuild`.

El disparador es el **Programador de tareas de Windows**. Lo que sí se conserva de esa idea
es lo importante: **una sesión nueva por tarea** (`claude -p` una vez por tarea), contexto
limpio cada vez, sin arrastrar el ruido de la anterior en una ventana de 64 K.

---

## 11. Qué se descarta, y por qué

| Descartado | Motivo |
|---|---|
| **El carril `mlx-lm`** | Existía para "recuperar la velocidad de MLX donde no haga falta `count_tokens`". El único cliente es Claude Code, y Claude Code siempre lo necesita. Ese carril no tenía consumidor |
| **Toda la búsqueda de orquestadores** (Agent Orchestrator, LAO, DeepSeek Harness, Symphony, T3 Code, Cmux) | Están pensados para **flotas** de agentes en la nube. Aquí hay una caja con un modelo en RAM y ejecución en serie: la orquestación es un bucle `for`. Con ello desaparece también la tarea pendiente de "verificar licencia y repo de AO" — ya no hace falta verificar nada |
| **`gh` como prerrequisito** | El repo está en Azure DevOps, no en GitHub. Y el CLI se sustituye por la API REST (§8) |
| **Worktrees por tarea** | Servían para no tocar tu working tree; al mover el runner a otra máquina, el aislamiento ya lo da el hardware. Además un clon único significa un solo `node_modules` |
| **Bot de chat (Telegram/OpenClaw)** | Es la parte divertida pero es puro transporte. El riesgo está en si el modelo local completa una tarea sin supervisión. Fase 2 |
| **PRs en borrador cuando falla la puerta** | Levantarse con PRs rotos mezclados con los buenos es lo contrario del *dark cockpit* |

---

## 12. Capacidad y expectativa honesta

En serie, con un modelo local a 15-30 tok/s, una tarea de Claude Code con varios turnos más
un `npm run build` completo se va fácil a **30-60 minutos**. Una noche de ocho horas son
**8-12 tareas**, menos los reintentos. Un refactor de 60 ficheros son **tres o cuatro
noches**, no una.

El porcentaje de acierto de un 30B local en tareas acotadas es **modesto**. La cuenta sale
porque el coste es cero y estabas durmiendo.

**Funciona con:** refactors mecánicos con receta, migraciones de componentes deprecados
(`CwModal`→`CwDialog`, `CwCheckbox`→`CwCheck`), quitar `style={{}}` estáticos, generar
tests, actualizar dependencias.
**No funciona con:** features de diseño abierto.

---

## 13. Decisiones pendientes

1. **Tapa del MacBook M4 Max** — clamshell con monitor, dummy plug, `disablesleep`, o tapa
   abierta.
2. **Identidad de Azure** — PAT propio con ámbito reducido (rápido) o identidad de bot
   (correcto). Empezar por lo primero y migrar a lo segundo.
3. **Configuración de suspensión del PC Windows** — Modern Standby / Inicio Rápido.
4. **Revisar Qwen3.8-Flash-Next** (salía el 26 ago 2026): MoE multimodal open-weight sobre
   la arquitectura de Qwen4. Si es MoE y cabe en el presupuesto de ~40 GB, es candidato
   directo a sustituir al coder.

---

## 14. Prerrequisitos

- **Mac:** llama.cpp, LiteLLM, Tailscale, Launch Daemon para `iogpu.wired_limit_mb`.
- **Windows:** Claude Code **nativo**, Node, msbuild / Build Tools, git con
  `core.longpaths`, política de rutas largas activada, cuenta local sin privilegios,
  Programador de tareas.
- **Azure DevOps:** PAT con ámbito `Code (Read & Write)` o identidad de bot; rama
  `night/queue` creada.
- **Portátil:** worktree `~/winops-queue`, slash command `/night-queue`.
- **WinOps:** `.gitattributes` que fije los finales de línea antes del primer PR nocturno.

---

## 15. Fases de implementación previstas

0. Mac: energía, tapa, `iogpu.wired_limit_mb`, llama.cpp con el coder en localhost.
1. Validar Claude Code contra `localhost:8080` — que el tool-calling no se rompe.
2. Tailscale + grants + LiteLLM con virtual keys, sin fallback a nube.
3. Windows: clones, rutas largas, `.gitattributes`, `npm ci`, gate manual verde.
4. `settings.json` del runner: allowlist, denylist, hook de denegación, `no_push`.
5. Azure: PAT con ámbito reducido, push de una rama de prueba y PR vía REST **a mano**.
6. Runner en serie con **una** tarea real de receta. Revisar el PR con lupa.
7. Slash command `/night-queue` + informe de la mañana.
8. Primera noche completa con 3-4 tareas. Medir tiempo real por tarea.
9. Escalar el lote hasta donde aguante la noche.
10. Backend: primera tarea con gate `msbuild`.

---

## 16. Fuentes

**Runtimes y compatibilidad**
- [Anthropic Messages API en llama.cpp](https://huggingface.co/blog/ggml-org/anthropic-messages-api-in-llamacpp)
- [llama.cpp server README](https://github.com/ggml-org/llama.cpp/blob/master/tools/server/README.md)
- [llama.cpp router mode](https://runaihome.com/blog/llama-server-router-mode-multi-model-setup-2026/)
- [ollama#13949 — bug con Claude Code](https://github.com/ollama/ollama/issues/13949)
- [Ollama — Anthropic compatibility](https://docs.ollama.com/api/anthropic-compatibility)
- [MLX vs llama.cpp y por qué Ollama cambió](https://yage.ai/share/mlx-apple-silicon-en-20260331.html)
- [Claude Code con LLMs locales y ANTHROPIC_BASE_URL](https://renezander.com/guides/claude-code-local-llm-anthropic-base-url/)

**Modelos**
- [Qwen3-Coder-30B-A3B-Instruct](https://huggingface.co/Qwen/Qwen3-Coder-30B-A3B-Instruct)
- [Qwen 3.8 27B es excelente, pero se sobrepiensa — Simon Willison](https://simonw.substack.com/p/qwen-38-27b-is-excellent-but-it-defaults)

**Infraestructura**
- [LiteLLM — AI Gateway](https://docs.litellm.ai/docs/simple_proxy)
- [Tailscale — self-host a local AI stack](https://tailscale.com/blog/self-host-a-local-ai-stack)
- [Por qué es fácil encontrar servidores de IA expuestos](https://tailscale.com/blog/AI-endpoints-on-public-web)
- [iogpu.wired_limit_mb](https://modelpiper.com/blog/iogpu-wired-limit-mb-mac)
- [Por qué caffeinate no funciona con la tapa cerrada](https://clamshell.dev/guides/why-caffeinate-does-not-work-lid-closed)

**Azure DevOps**
- [API REST de Pull Requests](https://learn.microsoft.com/en-us/rest/api/azure/devops/git/pull-requests/create)
- [Ámbitos de Personal Access Tokens](https://learn.microsoft.com/en-us/azure/devops/integrate/get-started/authentication/oauth)
- [Service principals y managed identities en Azure DevOps](https://learn.microsoft.com/en-us/azure/devops/integrate/get-started/authentication/service-principal-managed-identity)
