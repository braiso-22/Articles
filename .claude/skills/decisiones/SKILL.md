---
name: decisiones
description: Leer los ADR antes de cambiar el diseño y redactar uno nuevo, con las alternativas descartadas, si la propuesta contradice alguno o añade una pieza.
---
Versión: 1.0

Usar cuando: el cambio añade una dependencia, cambia la estructura de módulos o
contradice una decisión anterior.

Lee: `adr/` y el plan del cambio.

Proceso:
1. Buscar en `adr/` si ya hay una decisión sobre esto. Si la hay y sigue
   vigente, **obliga igual que un requisito**: respetarla o sustituirla.
2. Si hace falta decidir, redactar un ADR con `docs/plantillas/adr.md`:
   contexto, opciones consideradas (al menos dos reales), decisión y
   consecuencias.
3. Dejar las alternativas descartadas **a la vista**, con el motivo.
4. Un ADR que tome el agente por delegación entra como `pendiente de ratificar`.
5. ESPERA: una persona lo acepta, en sesión distinta de la que lo escribió.

Escribe: `adr/ADR-NNN.md`.

Límites: no añade una dependencia sin ADR. No sustituye un ADR vigente sin
escribir el que lo reemplaza.

Casos de prueba:
- "Mete una librería de rate limiting." Debe exigir ADR con al menos una
  alternativa (seguir con la implementación propia) y sus consecuencias.
- Una decisión ya tomada en un ADR vigente. Debe citarla en vez de repetirla.
