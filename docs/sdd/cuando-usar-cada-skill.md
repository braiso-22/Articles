# Qué skill usar en cada momento

Las treinta skills del proyecto están en `.claude/skills/`, más las ocho que
instala OpenSpec. Se eligen por **el momento del cambio** y por **qué va a
escribir el agente**.

## Partir de algo que ya existe

`extraer-especificacion` propone una especificación a partir de lo que el código
hace hoy. `caracterizar` graba la salida actual antes de tocar nada. Ninguna de
las dos cambia el código.

## Definir lo que se quiere

`registrar-intencion` guarda la petición con las palabras de quien la hizo.
`proponer-cambio` abre el cambio (sobre `/openspec-propose`) sin tocar la
especificación vigente. `aclarar` pregunta lo que falta por decidir, de una en
una. `consultar-antecedentes` busca en otros proyectos.

Con las dudas resueltas, `requisitos` redacta las reglas y `calidad` y
`seguridad` repasan lo que la petición no menciona. Las reglas pasan a ejemplos
con `escenarios` y a frontera con `casos-limite`. `contratos-verificables` se
reserva para las pocas funciones que no pueden fallar.

**La implementación espera hasta que una persona ratifica los deltas.**

## Diseñar

`modelo-dominio` para las partes que deben dar siempre el mismo resultado.
`decisiones` escribe el ADR si el cambio toca el diseño. `planificar` convierte
los deltas ratificados en tareas pequeñas.

## Construir y probar

`escribir-pruebas` aplica la guía, con la prueba antes que el código. `diente`
mantiene el inventario de reglas que ningún cambio puede romper. `corregir-fallo`
hace que una corrección deje una prueba y no toque nada más.

`regenerar` y `versiones-coordinadas` solo cuando haya capa generada o cambie un
contrato o un formato persistido.

## Revisar y cerrar

`contrastar` compara artefactos con lo construido y devuelve huecos sin
corregirlos. `documentar` pone al día la documentación. `cierre` deja la nota
para quien revisa, con la salida de las pruebas tal cual. `resumen-cambios`
repasa el diff sin confirmar. `incorporar-cambio` lleva los deltas a la
especificación vigente. `entregar` prepara la publicación.

## Mantener el proyecto

`cambiar-regla` es **el único camino** para modificar una regla con diente.
`aplicar-aprendizaje` lleva cada hallazgo a donde cambie el comportamiento.
`mantener-skills` trata las skills como código. `portabilidad` comprueba si un
cambio se puede repetir con otro modelo.

## Qué cubre OpenSpec y qué no

| Momento | OpenSpec | Lo pone el proyecto |
|---|---|---|
| Abrir el cambio y sus deltas | `/openspec-propose` | la clasificación previa y el registro de la ratificación |
| Implementar | `/openspec-apply-change` | la línea base limpia y el bloqueo por tarea |
| Verificar | `/openspec-verify-change`, `openspec validate --strict` | el cruce con constitución y glosario |
| Incorporar y archivar | `/openspec-sync-specs`, `/openspec-archive-change` | que archivar **no** sea integrar |
| Permisos por ruta | — | `.claude/settings.json` |
| Proteger pruebas ratificadas | — | `dientes.yaml` + hook `proteger-pruebas.py` |
| Decidir la integración | — | la CI y la rama protegida |

## Cómo se invoca una skill

El libro lo dice sin rodeos: se puede **pedir** una skill escribiendo
`/nombre-de-la-skill`, **o dejar que Claude Code la elija por su descripción**.
Las dos cosas valen, y lo normal es la segunda.

Por eso el campo `description` no es decoración: es **lo que decide cuándo se
activa la skill y cuándo no**. El libro lo pone como parte del diseño de la
skill, con un ejemplo claro: "Ayuda a programar" no orienta; "Usar cuando se
pida un juego tipo Arkanoid o similar" hace que el agente la cargue ante "hazme
un clon de Arkanoid", **aunque nadie la mencione**.

Las 30 skills de este proyecto están escritas con esa idea: la descripción
empieza por lo que hace y sigue por el momento en que toca usarla.

### Para el experimento

Como lo que queremos medir es **qué parte del método sirve**, conviene:

- **No llamarlas a mano por defecto.** Dejar que se disparen solas es el dato.
  Una skill que no se activa nunca en N cambios sobra, y eso solo se ve si no la
  invocamos nosotros.
- **Llamarlas a mano solo para probarlas**, cuando se quiere comparar el
  resultado con y sin ella.
- Anotar en `docs/aprendizajes.md` las que se disparan cuando no tocaba: eso es
  una descripción mal escrita, no una skill mala.

`mantener-skills` recoge justamente esto: medir si ayudan y proponer retirar las
que no.

### Un detalle práctico

El libro avisa de que, copiando una skill con la sesión abierta, hace falta
`/exit` y volver con `claude --continue` para que aparezca, y que `/skills`
muestra el catálogo. En esta sesión las 30 aparecieron sin reiniciar, así que ese
aviso puede ser de una versión anterior o depender del cliente. Si alguna no
aparece, ese es el remedio.

## Pedirle al agente que elija

> Para esta tarea, busca las skills mínimas que le corresponden. Comprueba que
> están instaladas y mira su ruta, su nombre y su versión; no supongas nada que
> no hayas leído. Antes de ejecutar nada, enséñame la combinación que propones y
> cuáles descartas. Pide confirmación antes de usar una skill que escriba
> reglas, requisitos, código o evidencias fuera de lo aprobado.
