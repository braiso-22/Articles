# Glosario

Términos del dominio. Se usan estos nombres en código, requisitos y prosa.

| Término | Qué es |
|---|---|
| **Artículo** | Una serie de una o varias páginas, con carpeta propia en `content/articles/`, su `series.json` y versiones `es/` y `en/`. |
| **Página** | Un fichero `NN-slug.md` dentro de `es/` o `en/`. Lleva `order` en el frontmatter. |
| **Serie** | El conjunto ordenado de páginas de un artículo. |
| **Ejercicio** | Carpeta bajo `content/articles/<slug>/exercises/<id>/` con `starter.kt` y `Tests.kt`. |
| **Starter** | El código que ve el lector al cargar el playground. Es público. |
| **Tests ocultos** | El `Tests.kt` de un ejercicio. **Nunca sale del servidor.** |
| **Playground** | El widget del editor en la página más el backend que lo evalúa. |
| **Proxy de ejecución** | El `:server` Ktor: recibe el código del lector, inyecta los tests ocultos y reenvía a `kotlin-compiler-server`. |
| **Diente** | Prueba que vigila una regla ratificada. Anotada en `dientes.yaml`. |
| **Delta** | La diferencia propuesta sobre la especificación vigente. |
| **Ratificar** | Que una persona acepte el significado de una revisión exacta. |
