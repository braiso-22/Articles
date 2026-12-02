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

- Front Astro → Vitest, en `app/webApp`.
- Módulos KMP → Gradle, en el `src/commonTest` de cada módulo.
- Pruebas que vigilan una regla del inventario → su nombre lleva el
  identificador del requisito (`FR-003`), para poder cruzarlas con
  `dientes.yaml`.

## Dientes

Una prueba es un **diente** cuando vigila una regla ratificada. Para darla por
buena hay que comprobar que **falla** al romper la regla: se cambia a mano el
valor vigilado en una copia de trabajo, se ejecuta y se confirma que falla por
esa regla y no por un error de compilación. Después se comprueba que ese cambio
no ha llegado a la rama.

Hoy no hay ninguna anotada: `dientes.yaml` está vacío. Las cuatro candidatas que
tenía eran del `:server` y se fueron con él el 2026-12-02 (`INT-005`).

Las siguientes salen de la ratificación de `contenido`, y tres de ellas nacen
**sin prueba que las sostenga**, así que lo primero es escribirla:

- FR-101, que el sitio se construya estático y no como servidor.
- FR-107, que el build rechace una portada que no cumpla su esquema.
- FR-108, la reserva en español — la prueba que hay hoy dice que la vigila y no
  la vigila: pide el texto en español y comprueba que sale en español.
