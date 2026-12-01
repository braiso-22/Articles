# Relevo

Estado del trabajo entre sesiones. **Léelo al empezar.** Lo escribe el agente al
terminar cada tarea, salvo la última sección, que la regenera un hook.

## Estado

Cambio activo: ninguno
Lo lleva: brais
Tarea activa: —
Último commit con las pruebas en verde: —
Siguiente paso: decidir el primer cambio que recorra el flujo entero

## Pendiente de ratificar

- Nada todavía.

## Trampas conocidas

- `npm` está aliasado a `pnpm` en esta máquina, también en shells no
  interactivas. Usa `pnpm` explícitamente.
- El push a `origin` necesita la cuenta `braiso-22`; la URL del remoto ya la
  lleva y el token está en el llavero. No cambies la cuenta activa de `gh`.
- Las pruebas de integración contra `kotlin-compiler-server` necesitan el
  contenedor levantado (`docker compose up`). Van *gated* por eso.

## Para proponer al cerrar la tarea

- Nada todavía.

## Entradas

### 2026-12-01 · Montaje del proyecto para SDD
Decidido: adoptar el montaje del libro entero como experimento, no recortado,
para poder evaluar qué piezas sirven. La ratificación se separa en el tiempo,
no en el papel (ver `docs/constitucion.md`).
Entorno: Claude Code, Opus 5, sin subagentes.

## Punto de trabajo

(esta sección la regenera `.claude/hooks/anotar-relevo.sh`)
