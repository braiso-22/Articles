# Spec Delta

## Purpose

Ejecutar de forma acotada el código Kotlin que escribe un lector anónimo,
validarlo contra una suite de tests que nunca ve, y devolverle el resultado sin
que la suite se filtre por ninguna vía.

## ADDED Requirements

### Requirement: FR-001 — Inyección de la suite oculta
Cuando llega una solución para un ejercicio conocido, el sistema SHALL añadir el
fichero de tests del ejercicio al conjunto de ficheros antes de reenviarlo al
servicio de ejecución. **Origen: [hecho]** — `PlaygroundRoutesTest`.

#### Scenario: La suite se añade al reenviar
- **WHEN** se envía una solución para un ejercicio que existe
- **THEN** la petición que recibe el servicio de ejecución incluye el fichero de
  tests del ejercicio además de los ficheros del lector

### Requirement: FR-002 — La suite oculta no sale en la respuesta
El sistema SHALL eliminar de la respuesta cualquier entrada atribuida al fichero
de tests antes de devolverla al navegador. **Origen: [hecho]** — `SanitizerTest`,
`PlaygroundRoutesTest`. Es la invariante del principio 4 de la constitución.

#### Scenario: Los errores del fichero oculto se retiran
- **WHEN** el servicio de ejecución devuelve errores atribuidos al fichero de tests
- **THEN** la respuesta al navegador no contiene ninguna entrada de ese fichero

#### Scenario: Los avisos del fichero oculto se descartan en silencio
- **WHEN** el fichero de tests produce avisos pero ningún error
- **THEN** la respuesta no menciona el fichero y no se añade ningún mensaje

#### Scenario: Los errores del lector se conservan
- **WHEN** hay errores en los ficheros del lector y en el fichero de tests
- **THEN** los del lector llegan intactos y solo desaparecen los del fichero de tests

### Requirement: FR-003 — Mensaje sustituto cuando la firma no encaja
Cuando el fichero de tests no compila contra el código del lector, el sistema
SHALL añadir a un fichero del lector un error que explique que la firma no encaja,
sin revelar qué espera el test. **Origen: [hecho]** — `SanitizerTest`.

#### Scenario: Firma equivocada
- **WHEN** el lector define una función con otro nombre o firma y el fichero de
  tests falla al compilar
- **THEN** recibe un error situado en su propio fichero que le dice que revise el
  nombre y la firma que pide el enunciado

### Requirement: FR-004 — Ejercicio desconocido
Cuando la petición nombra un ejercicio que no está en el registro, el sistema
SHALL responder 404 sin llamar al servicio de ejecución. **Origen: [hecho]**.

#### Scenario: Identificador inventado
- **WHEN** se envía una solución para un identificador que no existe
- **THEN** la respuesta es 404 y el servicio de ejecución no recibe ninguna llamada

### Requirement: FR-005 — Tamaño máximo del cuerpo
El sistema SHALL rechazar con 413 toda petición cuyo cuerpo supere el máximo
configurado, antes de compilar nada. **Origen: [hecho]** — `PlaygroundRoutesTest`.
Uno de los cuatro límites que exige el principio 5 de la constitución.

#### Scenario: Cuerpo demasiado grande
- **WHEN** se envía un cuerpo mayor que el máximo configurado
- **THEN** la respuesta es 413 y el servicio de ejecución no recibe ninguna llamada

### Requirement: FR-006 — Cuerpo que no es un objeto JSON
Cuando el cuerpo de la petición no es un objeto JSON válido, el sistema SHALL
responder 400. **Origen: [hecho]**.

#### Scenario: Cuerpo mal formado
- **WHEN** se envía un cuerpo que no se puede leer como objeto JSON
- **THEN** la respuesta es 400

### Requirement: FR-007 — Límite de peticiones por origen
El sistema SHALL limitar el número de peticiones por minuto y por dirección de
origen, y responder 429 al superarlo. **Origen: [hecho]** — `ApplicationTest`.
Segundo de los cuatro límites del principio 5.

#### Scenario: Se supera el límite
- **WHEN** una misma dirección supera el número de peticiones permitidas en un minuto
- **THEN** las siguientes reciben 429

### Requirement: FR-008 — Concurrencia acotada con espera limitada
El sistema SHALL ejecutar como mucho N soluciones a la vez y SHALL responder 503
a quien no consiga turno dentro del tiempo de espera configurado. **Origen:
[hecho]**. Tercero de los cuatro límites del principio 5.

#### Scenario: Cola saturada
- **WHEN** hay más soluciones simultáneas que turnos y una espera más del tiempo
  configurado
- **THEN** esa petición recibe 503 y un mensaje de reintentar

### Requirement: FR-009 — Tiempo máximo de ejecución
Cuando el servicio de ejecución tarda más del tiempo máximo, el sistema SHALL
responder 504. **Origen: [inferencia]** — está en el código, ninguna prueba lo
fija. Cuarto de los cuatro límites del principio 5, y el único sin diente.

#### Scenario: Ejecución que no termina a tiempo
- **WHEN** el servicio de ejecución supera el tiempo máximo
- **THEN** la respuesta es 504

### Requirement: FR-010 — Servicio de ejecución no disponible
Cuando el servicio de ejecución no responde o falla, el sistema SHALL responder
503 sin propagar el detalle del fallo. **Origen: [hecho]** en `/versions`,
**[inferencia]** en el envío de soluciones.

#### Scenario: El servicio está caído
- **WHEN** el servicio de ejecución no responde
- **THEN** la respuesta es 503 con un mensaje de servicio no disponible

### Requirement: FR-011 — Consulta de versiones
El sistema SHALL exponer la consulta de versiones que el widget necesita,
devolviendo el cuerpo y el estado que da el servicio de ejecución. **Origen:
[hecho]**.

#### Scenario: Versiones disponibles
- **WHEN** el navegador pide las versiones
- **THEN** recibe el cuerpo y el estado que devolvió el servicio de ejecución

### Requirement: FR-012 — El estado del servicio de ejecución se reenvía
Cuando el servicio de ejecución responde con un estado de error, el sistema SHALL
reenviar ese estado en lugar de tratarlo como fallo propio. **Origen: [hecho]**.

#### Scenario: Error del servicio de ejecución
- **WHEN** el servicio de ejecución responde con un estado de error
- **THEN** el navegador recibe ese mismo estado

### Requirement: FR-013 — Origen permitido
El sistema SHALL aceptar peticiones de navegador solo desde los orígenes
configurados. **Origen: [hecho]** — `ApplicationTest`.

#### Scenario: Origen configurado
- **WHEN** llega una comprobación previa desde un origen de la lista configurada
- **THEN** se acepta

### Requirement: FR-014 — Comprobación de vida
El sistema SHALL exponer una comprobación de vida que responde sin depender del
servicio de ejecución y sin consumir el límite de peticiones. **Origen: [hecho]**.

#### Scenario: El servicio está vivo
- **WHEN** se consulta la comprobación de vida
- **THEN** responde conforme, esté o no disponible el servicio de ejecución

### Requirement: FR-015 — Configuración solo por entorno
El sistema SHALL tomar puerto, dirección del servicio de ejecución, carpeta de
contenido, orígenes permitidos y los cuatro límites de variables de entorno, con
un valor por defecto para cada una. **Origen: [hecho]** — `AppConfigTest`.

#### Scenario: Sin variables de entorno
- **WHEN** no hay ninguna variable definida
- **THEN** se usan los valores por defecto

#### Scenario: Con variables definidas
- **WHEN** una variable está definida
- **THEN** su valor sustituye al de por defecto

### Requirement: FR-016 — Registro de ejercicios al arrancar
El sistema SHALL cargar al arrancar los ejercicios de la carpeta de contenido,
identificados por un nombre único en todo el proyecto. **Origen: [hecho]** —
`ExerciseRegistryTest`.

#### Scenario: Identificador repetido
- **WHEN** dos series declaran un ejercicio con el mismo identificador
- **THEN** el arranque falla indicando cuál está repetido

#### Scenario: Carpeta de contenido ausente
- **WHEN** la carpeta de contenido no existe
- **THEN** el registro queda vacío y el servicio arranca igual

### Requirement: FR-017 — Ejercicio incompleto
Cuando un ejercicio no trae su código de partida o su fichero de tests, el
sistema SHALL impedir el arranque indicando cuál falta. **Origen: [hecho]**.

#### Scenario: Falta el fichero de tests
- **WHEN** una carpeta de ejercicio no contiene el fichero de tests
- **THEN** el arranque falla nombrando el ejercicio

