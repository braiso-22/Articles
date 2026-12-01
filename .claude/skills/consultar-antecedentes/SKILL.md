---
name: consultar-antecedentes
description: Buscar decisiones o aprendizajes de otros proyectos para una pregunta concreta y proponer qué se puede aprovechar aquí.
---
Versión: 1.0

Usar cuando: queda una decisión abierta y se piden antecedentes o se señala un
proyecto donde se resolvió algo parecido.

Lee: la pregunta, las reglas vigentes y `docs/catalogo-proyectos.md`.

Proceso:
1. Concretar qué hay que decidir. Consultar las entradas pertinentes del
   catálogo y seguir sus enlaces hasta la fuente. Si falta acceso, decirlo.
2. Para cada antecedente útil, anotar el proyecto, el motivo de la decisión, la
   versión consultada y el enlace. Abrir la prueba citada y explicar qué se
   comprobó. Si falta evidencia, dejarlo dicho.
3. Comparar las condiciones de origen con las de aquí: qué se aprovecha, qué
   hay que adaptar y qué caso permitiría comprobar la adaptación.
4. ESPERA: presentar enlaces y propuesta a la persona responsable.

Escribe: la respuesta con enlaces y, si se acepta, una propuesta en
`openspec/changes/`.

Límites: no copia una decisión sin comprobar que las condiciones se parecen.

Casos de prueba:
- "¿Cómo resolvimos el rate limit en el otro proyecto?" Debe traer la decisión
  con su prueba y decir qué cambia aquí.
- Catálogo vacío. Debe decir que no hay antecedentes en vez de inventarlos.
