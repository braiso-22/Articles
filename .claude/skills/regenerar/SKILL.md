---
name: regenerar
description: Regenerar la salida desde el modelo y el generador versionados, compararla con la del repositorio y decir qué ficheros difieren.
---
Versión: 1.0

Usar cuando: el proyecto tenga una capa generada por reglas. **Hoy no la tiene**;
la skill queda instalada para el día que exista (por ejemplo, índices o
metadatos del blog derivados de `series.json`).

Lee: el artefacto fuente y el generador, ambos versionados.

Proceso:
1. Reconstruir la salida en un directorio limpio, desde las fuentes y con la
   versión exacta del generador.
2. Comparar con lo que hay en el repositorio. La comparación **no tiene término
   medio**: o es igual o hay divergencia.
3. Si difiere, listar los ficheros y parar. No elegir cuál vale.
4. Revisar las causas posibles: fuentes, versión del generador, entorno,
   entradas externas o una edición manual. La diferencia de bytes no dice cuál.

Escribe: la lista de diferencias. Nada más.

Límites: no sobrescribe la salida versionada ni edita las fuentes.

Casos de prueba:
- Sin capa generada. Debe decir que no aplica en este proyecto.
- Una divergencia. Debe listar ficheros y causas candidatas, sin resolver.
