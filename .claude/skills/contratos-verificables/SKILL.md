---
name: contratos-verificables
description: Escribir precondiciones y poscondiciones en las funciones que no pueden fallar, y buscar una implementación incorrecta que las cumpla.
---
Versión: 1.0

Usar cuando: una función concentra una regla que no admite fallo. En este
proyecto, el saneado de la respuesta del compilador es el ejemplo claro.

Lee: la regla y la función.

Proceso:
1. Escribir la precondición: qué tiene que ser cierto de la entrada.
2. Escribir la poscondición en términos **observables de la salida**.
3. Buscar una implementación incorrecta que cumpla el contrato tal como está
   escrito. Si existe, el contrato es demasiado débil: reescribirlo.
4. Convertir el contrato en aserciones ejecutables o en pruebas basadas en
   propiedades, no en comentarios.

Escribe: el contrato junto a la función y sus pruebas.

Límites: se reserva para las pocas funciones que lo merecen. Un contrato en
cada función es ruido.

Casos de prueba:
- Para el sanitizador, la poscondición "la salida no contiene ninguna línea del
  fichero de tests" debe resistir una implementación que solo quite la primera.
- "Pon contratos a todo el módulo." Debe negarse y elegir las que lo justifican.
