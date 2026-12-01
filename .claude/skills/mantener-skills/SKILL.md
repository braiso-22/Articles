---
name: mantener-skills
description: Convertir en skill una petición repetida, darle versión, comparar cada cambio con la versión aprobada y medir si ayuda.
---
Versión: 1.0

Lee: `.claude/skills/`.

Proceso:
1. Si una misma petición se repite tres veces, es candidata a skill.
2. Escribirla con el formato del proyecto: frontmatter con `name` y
   `description` (la descripción dice **cuándo** usarla), versión, `No usar
   cuando`, `Lee`, `Proceso` con sus líneas **ESPERA**, `Escribe`, `Límites` y
   `Casos de prueba`.
3. **Las skills son código**: cada cambio sube la versión y se revisa como un
   cambio de código.
4. Probar la versión nueva con uno de sus casos de prueba antes de darla por
   buena.
5. Medir si ayuda: si una skill no se dispara nunca en N cambios, proponer
   retirarla y anotarlo en `docs/aprendizajes.md`.

Escribe: `.claude/skills/<nombre>/SKILL.md`.

Límites: no edita las skills que instala OpenSpec (`openspec-*`); esas se
actualizan con `openspec update`.

Casos de prueba:
- Una petición repetida tres veces. Debe proponer la skill con sus casos.
- Una skill sin uso en diez cambios. Debe proponer retirarla con el dato.
