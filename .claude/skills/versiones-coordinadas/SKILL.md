---
name: versiones-coordinadas
description: Mantener coordinadas las versiones del programa, del esquema de datos y de los servicios, con sus migraciones y su vuelta atrás.
---
Versión: 1.0

Usar cuando: un cambio toque un contrato entre piezas (el del `:server` con
`kotlin-compiler-server`, o el del front con el `:server`) o un formato
persistido (`series.json`, el progreso guardado en el navegador).

Lee: el esquema y los contratos.

Proceso:
1. Decidir el número de versión: mayor si rompe compatibilidad, menor si añade
   algo compatible, parche si no cambia el comportamiento.
2. **Añadir sin quitar.** Aplicar primero lo que añade y comprobar que la
   versión anterior del código sigue funcionando con el formato ampliado,
   porque es a la que volveríamos.
3. Lo antiguo se retira en una versión posterior, cuando se demuestre que nadie
   lo usa, durante cuánto tiempo y en qué entornos se observó.
4. Si el cambio es incompatible, publicar versión nueva y dejar la anterior en
   marcha, marcada como obsoleta.
5. Antes de desplegar, escribir los pasos para volver atrás **y ensayarlos**.
6. ESPERA: si una migración destruye información y no se puede deshacer, parar
   y pedir decisión expresa.

Escribe: los números de versión y las notas de migración y vuelta atrás.

Límites: no aplica una migración destructiva sin confirmación.

Casos de prueba:
- Un campo nuevo en `series.json`. Debe comprobar que el build anterior sigue
  funcionando con el campo presente.
- Un cambio incompatible en la respuesta del `:server`. Debe exigir versión
  nueva y plan de vuelta atrás ensayado.
