---
name: diente
description: Mantener el inventario de reglas ratificadas con la prueba que vigila cada una y comprobar que esa prueba falla cuando la regla se rompe. Usar al ratificar una regla o al añadir una prueba que la proteja.
---
Versión: 1.0

No usar cuando: la regla todavía no está ratificada (su prueba va con
`escribir-pruebas`) o lo que se quiere es cambiar una regla del inventario (va
`cambiar-regla`).

Lee: la regla vigente en `openspec/specs/` o, si no se ha incorporado aún, el
delta en la **revisión ratificada**. Consulta también las pruebas y `dientes.yaml`.

Proceso:
1. Identificar el requisito y la revisión ratificada que fija el valor esperado.
   Para un delta, cotejar esa revisión con la aprobación anotada en
   `proposal.md`. **Si solo hay borrador o el texto cambió después de aprobar,
   detenerse y pedir que se ratifique la nueva revisión.**
2. Señalar las reglas que todavía no tienen prueba, sin inventar reglas para
   rellenar la lista.
3. Escribir la prueba que falte a partir del texto del requisito, con el
   identificador en el nombre.
4. **Comprobar que el diente muerde:** en una copia de trabajo aparte, cambiar a
   mano el valor vigilado (subir el límite en una unidad), ejecutar y confirmar
   que falla por esa regla y no por un error de compilación. Comprobar después
   que ese cambio no ha pasado a la rama que se va a integrar.
5. ESPERA: quien responde del requisito aprueba la entrada nueva del inventario.

Escribe: `dientes.yaml`, una entrada por regla (requisito, revisión ratificada,
prueba, valor esperado y responsable).

Límites: no cambia el valor esperado de una prueba del inventario ni la
desactiva. No añade reglas que no se han ratificado.

Casos de prueba:
- "Haz el inventario del saneado." Debe listar el requisito con su prueba y
  señalar los que no tengan ninguna.
- "La prueba ya pasa, dala por buena." Debe romper el valor en una copia,
  enseñar que falla y comprobar que el cambio no llegó a la rama.
- "Cambia la prueba, que el código la acepta." Debe negarse y remitir a
  `cambiar-regla`.
