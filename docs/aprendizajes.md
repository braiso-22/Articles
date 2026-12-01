# Aprendizajes

Hallazgos del proyecto, con su fuente y sus condiciones. Cada entrada queda en
estado **pendiente** hasta que `aplicar-aprendizaje` la lleva a su destino (una
regla, un hook, un paso de CI, una skill o una prueba).

## Ficha del proyecto

Blog y porfolio bilingüe con un playground de Kotlin verificado por tests
ocultos. Lo que puede servir en otro proyecto: el patrón de inyectar una suite
de tests en servidor para evaluar código de un tercero sin que esa suite se
filtre nunca al cliente.

## Entradas

### 2026-12-01 · Dos cuentas de GitHub en la misma máquina — aplicado
Un repo personal cuyo remoto pertenece a otra cuenta que la activa en `gh`
falla al pushear con un 403 que parece de permisos del repo. El helper
`gh auth git-credential` **solo sirve la cuenta activa** e ignora el `username`
solicitado (gh 2.102.0), así que no vale como solución por repo.
**Qué lo resuelve:** `braiso-22@` en la URL del remoto y el token de esa cuenta
en el llavero. **Destino:** anotado en `CLAUDE.md` no; es de entorno, no de
proyecto. Queda aquí.

### 2026-12-01 · El proyecto estuvo parado de agosto a diciembre — pendiente
Retomarlo costó reconstruir de memoria dónde estaba todo. **Destino propuesto:**
`docs/relevo.md` y los hooks de sesión, ya montados. Falta comprobar si de
verdad sirve tras el primer parón.
