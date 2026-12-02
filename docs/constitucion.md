# Constitución del proyecto

Principios que todo plan debe respetar. Si una propuesta los contradice, se
discute el principio antes de implementarla.

## Sobre el producto

1. **El contenido manda sobre la plataforma.** Esto es un blog. Ninguna mejora
   técnica justifica romper o retrasar la publicación de artículos.
2. **Todo artículo existe en ES y EN.** Un artículo en un solo idioma está
   incompleto, no publicado a medias.
3. **El sitio tiene que poder servirse estático.** Hoy no hay backend: el
   playground se retiró el 2026-12-02 (`INT-005`). Si algún día vuelve a
   haberlo, será un extra, y el blog tiene que seguir leyéndose sin él.

## Sobre el código

4. ~~**Los tests ocultos nunca se filtran.**~~ **Retirado el 2026-12-02**, al
   retirarse el playground (`INT-005`): no queda en el proyecto ningún test
   oculto que pueda filtrarse. El número no se reutiliza, para que las
   referencias escritas antes de esa fecha sigan apuntando a donde apuntaban.
5. **Ningún endpoint público va sin límites.** Rate limit, tamaño máximo de
   petición, concurrencia acotada y timeout. Un endpoint que no tenga estas
   cuatro cosas no se despliega. *Generalizado el 2026-12-02*: antes decía «nada
   que acepte código ajeno», y se escribió para el ejecutador de Kotlin. Se
   mantiene, ampliado a cualquier endpoint, porque el sitio va a ser banco de
   pruebas de back y de front (`INT-005`).
6. **Ninguna dependencia nueva sin ADR.**
7. **El azar y el tiempo se inyectan**, no se leen del sistema dentro de la
   lógica. Si no, no hay prueba repetible.

## Sobre el proceso

8. **La especificación ratificada manda sobre el código.** Si discrepan, se
   decide expresamente cuál cambia. Poner una prueba en verde no justifica
   tocar el acuerdo.
9. **Una regla ratificada gana una prueba que la vigila**, anotada en
   `dientes.yaml`. Cambiarla solo se puede por la skill `cambiar-regla`.
10. **Lo que no admite fallo no vive en un documento.** Vive en un hook, en el
    linter o en la CI, que dan el mismo veredicto con las mismas entradas.
11. **Quien ratifica lee el diff, no su propia intención.** Ver más abajo.

## La ratificación en un proyecto de una persona

El libro del que sale este montaje asume que quien ratifica una regla no es
quien la implementa. Aquí somos la misma persona, así que la separación la
ponemos **en el tiempo, no en el papel**:

- La ratificación de la intención se hace **en sesión distinta** de la que
  redactó el delta, o al día siguiente.
- La ratificación de la construcción se hace **mirando el diff** en la pull
  request, no las notas propias.
- Toda ratificación anota **fecha y revisión exacta** ratificada. Si el delta
  cambia después, la ratificación anterior deja de valer.

Esto es un experimento declarado: ver `docs/sdd/` para qué estamos midiendo.
