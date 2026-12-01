---
name: aplicar-aprendizaje
description: Llevar cada aprendizaje pendiente a una regla, un hook, una comprobación de la CI, una skill o una prueba, y marcarlo como aplicado o descartado.
---
Versión: 1.0

Lee: `docs/aprendizajes.md` y la configuración del proyecto (`CLAUDE.md`,
`.claude/settings.json`, hooks, CI, skills).

Proceso:
1. Listar las entradas en estado **pendiente**.
2. Para cada una, elegir destino:
   - vale siempre y es texto → `CLAUDE.md`
   - es un procedimiento repetido → una skill
   - **no admite fallo** → un hook, el linter o la CI
   - es un caso concreto → una prueba
3. Aplicarlo y **enlazar desde la entrada** dónde quedó.
4. Si se descarta, anotar por qué. Un aprendizaje descartado no se borra.
5. Si un aviso del revisor se repite, convertirlo en comprobación automática y
   quitarlo de la lista del revisor.

Escribe: el destino de cada aprendizaje y su estado en `docs/aprendizajes.md`.

Límites: no deja un aprendizaje en pendiente indefinidamente sin decir por qué.

Casos de prueba:
- Un aprendizaje sobre un fallo repetido. Debe acabar en la CI, no en una nota.
- Un aprendizaje que ya no aplica. Debe quedar descartado con su motivo.
