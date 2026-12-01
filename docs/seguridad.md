# Seguridad

Catálogo de riesgos que sigue el proyecto y política de excepciones.

## Política

- **Vulnerabilidades de gravedad alta o crítica: sin excepciones.** La CI falla.
- Ningún secreto en el repositorio. Las claves llegan por variable de entorno.
- Toda excepción se anota aquí con fecha, motivo y hasta cuándo vale.

## Riesgos del proyecto

| Id | Riesgo | Caso de abuso | Cómo se contiene |
|---|---|---|---|
| R-01 | **Fuga de los tests ocultos** | El lector pide al compilador que imprima el contenido de los ficheros, o provoca un error que los incluya en la traza | Saneado de la respuesta del compilador. Prueba: `SanitizerTest` |
| R-02 | **Abuso del endpoint de ejecución** | Alguien lanza miles de compilaciones desde un script | Rate limit por IP, gate de concurrencia, timeout |
| R-03 | **Petición enorme** | Un cuerpo de varios MB para agotar memoria | Límite de tamaño del body |
| R-04 | **Ejecución de código arbitrario** | El código del lector intenta salir del contenedor | `kotlin-compiler-server` aislado en contenedor con límites de CPU y RAM |
| R-05 | **Entornos de PR públicos** | Una URL de preview indexada o encontrada se usa como playground gratis | Pendiente: Easy Auth. Ver la spec de despliegue |
| R-06 | **Secretos en el repo** | Un token de Azure o de GitHub commiteado por descuido | Escáner de secretos en la CI |

## Excepciones vigentes

Ninguna.
