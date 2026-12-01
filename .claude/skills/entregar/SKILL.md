---
name: entregar
description: Preparar la publicación de una versión, con el commit, los cambios que lleva, el artefacto y la forma de volver a la anterior.
---
Versión: 1.0

Lee: `main`, los cambios archivados y el resultado de la CI.

Proceso:
1. Identificar el commit exacto que se publica y comprobar que la CI pasó
   **sobre ese commit**.
2. Listar los cambios que entran, con su requisito y su enlace.
3. Recuperar el artefacto construido por la CI; **no volver a construirlo**.
4. Escribir cómo volver a la versión anterior, y haberlo ensayado si hay datos
   persistidos de por medio.
5. ESPERA: confirmación antes de publicar. Publicar es una acción hacia fuera.
6. Etiquetar la versión sobre el commit publicado.

Escribe: la nota de entrega y la etiqueta de versión.

Límites: no publica sin confirmación. No etiqueta un commit que la CI no haya
comprobado.

Casos de prueba:
- CI en rojo. Debe negarse a entregar.
- "Publica y ya." Debe pedir confirmación explícita y enseñar qué entra.
