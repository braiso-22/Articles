# Guía de pruebas

## Principios

1. **La prueba antes que el código**, siempre que haya una regla escrita que
   la justifique.
2. **El valor esperado sale de la especificación**, nunca de ejecutar el código
   y copiar lo que salió. La excepción son las pruebas de caracterización, que
   se marcan explícitamente como "comportamiento observado, no regla".
3. **Una prueba sin aserción no es una prueba.** Comprobar que algo no es nulo
   tampoco cuenta.
4. **Dobles solo para lo que no controlamos** (red, reloj, azar, procesos
   externos). Nunca para la lógica que se quiere probar.
5. Si una prueba se desactiva, el motivo va escrito al lado.

## Dónde va cada cosa

- `:server` → `server/src/test/kotlin/...`, con JUnit y `ktor-server-test-host`.
- Pruebas de integración contra `kotlin-compiler-server` real: van *gated*, no
  en la batería por defecto.
- Front Astro → Vitest, en `app/webApp`.
- Pruebas que vigilan una regla del inventario → su nombre lleva el
  identificador del requisito (`FR-003`), para poder cruzarlas con
  `dientes.yaml`.

## Dientes

Una prueba es un **diente** cuando vigila una regla ratificada. Para darla por
buena hay que comprobar que **falla** al romper la regla: se cambia a mano el
valor vigilado en una copia de trabajo, se ejecuta y se confirma que falla por
esa regla y no por un error de compilación. Después se comprueba que ese cambio
no ha llegado a la rama.

Las candidatas evidentes de este proyecto, que ya tienen prueba:

- Los tests ocultos no aparecen en la respuesta del compilador (`SanitizerTest`).
- El rate limit por IP rechaza al superar el umbral.
- El tamaño del body está acotado.
- El gate de concurrencia no deja pasar más de N ejecuciones simultáneas.
