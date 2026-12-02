# Aprendizajes

Hallazgos del proyecto, con su fuente y sus condiciones. Cada entrada queda en
estado **pendiente** hasta que `aplicar-aprendizaje` la lleva a su destino (una
regla, un hook, un paso de CI, una skill o una prueba).

## Ficha del proyecto

Blog y porfolio bilingüe, estático, sin backend. Lo que puede servir en otro
proyecto: el procedimiento de ratificar una especificación extraída de código ya
escrito, requisito a requisito y contrastando cada etiqueta de origen contra las
pruebas que de verdad existen.

El playground de Kotlin —inyectar en servidor una suite de tests para evaluar
código de un tercero sin que se filtre— se retiró el 2026-12-02 (`INT-005`).
El patrón sigue siendo interesante; lo que lo tumbó no fue el diseño, sino que
no lo usaba nadie y concentraba todo el riesgo del despliegue.

## Entradas

### 2026-12-01 · Dos cuentas de GitHub en la misma máquina — aplicado
Un repo personal cuyo remoto pertenece a otra cuenta que la activa en `gh`
falla al pushear con un 403 que parece de permisos del repo. El helper
`gh auth git-credential` **solo sirve la cuenta activa** e ignora el `username`
solicitado (gh 2.102.0), así que no vale como solución por repo.
**Qué lo resuelve:** `braiso-22@` en la URL del remoto y el token de esa cuenta
en el llavero. **Destino:** anotado en `CLAUDE.md` no; es de entorno, no de
proyecto. Queda aquí.

### 2026-12-01 · El proyecto estuvo parado de agosto a diciembre — pendiente
Retomarlo costó reconstruir de memoria dónde estaba todo. **Destino propuesto:**
`docs/relevo.md` y los hooks de sesión, ya montados. Falta comprobar si de
verdad sirve tras el primer parón.

### 2026-12-02 · Una verja que nunca se ha ejecutado no es una verja — aplicado
La CI de este repo existe desde el montaje y **no ha corrido ni una vez**,
porque no se ha empujado nada. Al pasarle las comprobaciones a mano, dos de sus
pasos no podían pasar nunca: uno apuntaba a un módulo retirado y el otro,
`openspec validate --strict` sin selector, **sale con código 1 siempre** —el
comando exige `--all`, `--changes` o `--specs`—. Llevaba escrito desde el primer
día sin validar nada.
**Qué lo resuelve:** ejecutar los pasos de la CI en local antes de darlos por
buenos, y empujar pronto aunque el trabajo no esté cerrado. Un paso verde que
nadie ha visto verde es una suposición.
**Destino:** corregidos los dos pasos. Queda la costumbre.

### 2026-12-02 · El nombre de una prueba no es la prueba — pendiente
Al ratificar, tres etiquetas `[hecho]` no se sostuvieron. La peor: una prueba
llamada `cae a ES si falta la clave en EN` que comprobaba que pedir el texto
**en español** devuelve español. La etiqueta se había apoyado en el nombre.
Y la regla que decía vigilar era además **inalcanzable**: las dos tablas de
traducción exigían las mismas claves, así que la reserva no se ejecutaba nunca.
Una regla que el código no puede ni cumplir ni incumplir pasa por cumplida.
**Qué lo resuelve:** contrastar la etiqueta contra el **cuerpo** de la prueba, y
comprobar por mutación que falla al romper la regla. Es lo que pide el principio
9, aplicado también a lo que ya estaba escrito.
**Destino propuesto:** un paso de CI que ejecute mutaciones sobre los dientes,
en vez de fiarse de que alguien lo comprobó una vez.

### 2026-12-02 · Un guardián sin salida legítima acaba esquivado — aplicado
`scripts/pruebas-desaparecidas.sh` fallaba ante cualquier fichero de prueba
borrado, sin forma de justificar una baja legítima. Al retirar el `:server` con
sus siete pruebas —ratificado y anotado— la CI quedaba en rojo para siempre, y
la única salida práctica habría sido debilitar o saltarse la verja.
**Qué lo resuelve:** darle la misma exigencia que ya tenía la desactivación de
una prueba, motivo escrito: una línea `Bajas-de-prueba: <motivo>` en el commit.
Sigue siendo caro borrar una prueba; deja de ser imposible.
**Destino:** aplicado en el script.

### 2026-12-02 · Una regla escrita en español que el verificador no reconoce — aplicado
`CLAUDE.md` documentaba la línea de escape como `Sin-especificación:`, con tilde.
`scripts/spec-y-codigo.sh` la busca con `^Sin-especificaci[oó]n:`, y con el
locale sin definir —ni `LANG` ni `LC_ALL`, que es como corre esta máquina y el
runner de GitHub— la `ó` ocupa **dos bytes** mientras que una clase de
caracteres casa **uno**. La forma con tilde no ha casado nunca y no podía casar.
Sobrevivió porque esa rama del script no se había ejecutado jamás: hacía falta un
commit que tocara `app/` sin tocar la especificación, y hasta hoy no hubo
ninguno.
**Qué lo resuelve:** el patrón pasa a `^Sin-especificaci(on|ón|Ón):`, con las
formas como **alternativas literales** en vez de una clase de caracteres. Una
clase casa un byte; una alternativa casa la secuencia entera, así que el
acento deja de importar. `Ón` está porque `-i` tampoco pliega mayúsculas
multibyte sin locale.
**Comprobado con siete casos**: las cuatro grafías válidas casan, y no casan la
línea a mitad de frase, la que no lleva dos puntos ni `Sin-especificar:`.
**Destino:** aplicado en el script, y `CLAUDE.md` vuelve a documentar la forma
con tilde, que es la correcta en español.

La lección general, más allá del acento: **un patrón que compara texto en
español no se escribe con clases de caracteres**, porque el locale decide si una
letra acentuada es un carácter o dos. O se evita el acento, o se ponen las
formas como alternativas.

### 2026-12-02 · Comprobar las verjas en local midiendo otro rango — pendiente
Antes de empujar pasé los cinco scripts en local y los cinco dieron verde,
`spec-y-codigo.sh` incluido. En la CI falló. No era intermitencia: yo usaba
`SDD_BASE=origin/main`, un rango que abarcaba los commits del expediente —que sí
tocan `openspec/`— mientras que el push real comparaba **un solo commit**, el
que tocaba `app/` y nada más. Mi comprobación local respondía una pregunta
distinta sin que yo lo notara.
**Qué lo resuelve:** en local, `SDD_BASE` debe ser el commit anterior al primero
que se va a empujar, no `origin/main`, o las dos comprobaciones no son la misma.
**Destino propuesto:** un script que calcule el rango como lo hace el workflow,
en vez de dejarlo a quien escriba la variable a mano.

### 2026-12-02 · Un guardián que solo cubre una de las puertas — aplicado, con límite
`proteger-pruebas.py` pedía confirmación antes de editar una prueba protegida,
pero su matcher era `Edit|Write`. Un `cat >>` desde la shell edita el mismo
fichero sin que salte nada. Lo descubrí **haciéndolo yo**, al añadir pruebas a
`articles.test.ts`, que está en `dientes.yaml`: el guardián no dijo ni mu.
**Qué lo resuelve:** el matcher pasa a `Edit|Write|Bash` y el hook mira también
el texto del comando.
**Lo que NO resuelve, y hay que tenerlo claro:** por el camino de Bash la
detección es **aproximada y lo seguirá siendo**. Un comando de shell puede
escribir de mil maneras y el hook solo reconoce las habituales —redirecciones,
`sed -i`, `tee`, `rm`/`mv`/`cp`, intérpretes—. Lo que no reconoce, pasa. La
garantía de verdad sigue siendo la CI y leer el diff; esto solo sube el coste
de saltárselo por descuido.
**Comprobado con diez casos:** seis que deben preguntar y cuatro que no.

La lección general: **un guardián se escribe contra una puerta concreta, y las
puertas se multiplican.** Al montarlo, preguntar por dónde más se llega al mismo
sitio. Aquí la respuesta era «por la shell», y estuvo meses sin cubrir.

