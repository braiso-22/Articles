---
name: cierre
description: Dejar la nota de cierre de un cambio con el registro de las pruebas, la parte para quien revisa y los aprendizajes. Usar cuando contrastar no encuentre huecos y documentar haya terminado.
---
Versión: 1.0

No usar cuando: quedan tareas abiertas o pruebas en rojo.

Lee: el diff, el plan, las tareas, la salida de las pruebas, la documentación y
`docs/aprendizajes.md`.

Proceso:
1. Comparar el diff con el plan y decir qué se hizo que no estaba y qué quedó
   sin hacer.
2. Rellenar `cierre.md` con `docs/plantillas/cierre.md`: lo que se leyó, se tocó
   y se ejecutó, con **el enlace al registro de las pruebas** (orden, commit y
   líneas que importan), sin secretos.
3. Enumerar lo que el cambio afecta y **ninguna prueba comprueba** (el aspecto
   de una página, la sensación de uso) y adjuntar captura o grabación.
4. Escribir la parte para quien revisa: qué comportamiento cambió, en qué
   requisito, en qué parte del código, qué decidió el agente sin estar
   ratificado, y dos o tres preguntas que esa persona deba saber responder.
5. Separar lo verificado **en real** (con versión) de lo comprobado solo con
   dobles. Una integración simulada nunca consta como probada en real.
6. Apuntar cada hallazgo en `docs/aprendizajes.md`, en estado **pendiente**,
   con su fuente, su versión y sus condiciones.
7. ESPERA: quien revisa contesta las preguntas. Hasta entonces el cambio no se
   da por cerrado.

Escribe: `cierre.md` en la carpeta del cambio y `docs/aprendizajes.md`.

Límites: no resume el resultado de las pruebas en una frase sin enlazar su
registro. No escribe la documentación; eso lo hace `documentar`.

Casos de prueba:
- "Cierra el cambio." Debe enlazar la salida real de las pruebas con su commit.
- "Ya está revisado, ciérralo", sin respuestas. Debe decir qué preguntas faltan.
