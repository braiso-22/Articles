---
name: calidad
description: Revisar los requisitos de calidad de una funcionalidad (rendimiento, accesibilidad, mantenibilidad, observabilidad) y marcar los que no apliquen. El repaso de riesgos lo hace la skill seguridad.
---
Versión: 1.0

Lee: los requisitos del cambio.

Proceso:
1. Recorrer las categorías y, para cada una, escribir un requisito medible o
   marcarla explícitamente como no aplicable:
   - **Rendimiento**: ¿hay un presupuesto? (tiempo de respuesta del playground,
     peso de la página, Lighthouse del sitio estático).
   - **Accesibilidad**: contraste, foco, texto alternativo, idioma declarado.
     Aplica a todo lo que toque `app/webApp`.
   - **Internacionalización**: ¿el cambio deja ES y EN coherentes?
   - **Mantenibilidad**: límites de tamaño y complejidad.
   - **Observabilidad**: ¿se puede saber desde fuera que esto falló?
2. Para las operaciones que puedan fallar de cara al lector, proponer un
   identificador de operación que ligue la respuesta, la traza de negocio y la
   traza técnica, para que un informe de fallo no empiece por hipótesis.
3. Marcar lo no aplicable con su motivo, no borrarlo.

Escribe: los requisitos de calidad dentro del cambio.

Límites: no mide nada; propone cómo se mediría. No sustituye a `seguridad`.

Casos de prueba:
- Un artículo nuevo con imágenes. Debe exigir texto alternativo y pareja EN.
- Un cambio interno de refactor. Debe marcar accesibilidad como no aplicable
  con su motivo, no omitirla.
