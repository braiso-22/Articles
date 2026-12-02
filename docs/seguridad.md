# Seguridad

Catálogo de riesgos que sigue el proyecto y política de excepciones.

## Política

- **Vulnerabilidades de gravedad alta o crítica: sin excepciones.** La CI falla.
- Ningún secreto en el repositorio. Las claves llegan por variable de entorno.
- Toda excepción se anota aquí con fecha, motivo y hasta cuándo vale.

## Riesgos del proyecto

| Id | Riesgo | Caso de abuso | Cómo se contiene |
|---|---|---|---|
| R-05 | **Entornos de PR públicos** | Una URL de preview indexada o encontrada queda expuesta y consume cuota | Pendiente: Easy Auth y límite de gasto con alerta. Ver `INT-001` |
| R-06 | **Secretos en el repo** | Un token de Azure o de GitHub commiteado por descuido | Escáner de secretos en la CI |

Retirados el 2026-12-02 al retirarse el playground (`INT-005`): **R-01** (fuga de
los tests ocultos), **R-02** (abuso del endpoint de ejecución), **R-03** (petición
enorme) y **R-04** (ejecución de código arbitrario). Los cuatro describían
riesgos del `:server`, que ya no existe. Los identificadores no se reutilizan.

Si vuelve a haber un endpoint público —el banco de pruebas que anuncia
`INT-005`—, R-02 y R-03 vuelven con él: es lo que exige el principio 5 de la
constitución, ya generalizado a cualquier endpoint.

## Excepciones vigentes

Ninguna.
