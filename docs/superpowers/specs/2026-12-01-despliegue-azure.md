# Despliegue en Azure del blog/porfolio, con entornos efímeros por PR

**Fecha:** 2026-12-01
**Estado:** Capturado — idea definida, pendiente de plan de implementación

## Motivación

La chispa vino hoy del trabajo. **Miguel, el junior del equipo**, enseñó su
proyecto personal: muy bien montado y **desplegado en Azure**. No se quedó ahí —
ya lo ha **compartido con amigos**, lo ha **validado** con ellos, cree que tiene
un buen producto entre manos y el siguiente paso que se plantea es **meterle
Google Ads**.

El contraste es el que empuja esta spec: yo llevo **casi 2 años trabajando con
pipelines y Azure**, y **5 años de experiencia en total**, y **todavía no he
desplegado nada a producción real**. Un junior del equipo sí. Eso es lo que me
ha motivado a dejar de tener el blog en local y lanzarlo de una vez.

Conviene que esto quede escrito porque explica por qué la prioridad de este
trabajo no es técnica sino **llegar a producción y que exista una URL pública**.

### El matiz: desplegado no es lo mismo que bien desplegado

Lo que admiro es que **llegó a producción**, no la calidad de su despliegue. De
hecho **no digo que el suyo sea el mejor despliegue**, porque hay cosas que no
sabe:

- Lo **vibe codeó todo**. Cuando le pregunté por detalles técnicos del proyecto,
  **no sabía cómo estaban implementadas** varias partes.
- Le pregunté en concreto si tenía **rate limits** y si tenía **bloqueo por
  países**, y me dijo que **no tiene nada de eso**.

Y eso me da miedo por él: va a **compartir su web en Reddit, en internet y en
foros**, que es exactamente el escenario en el que una web sin protecciones se
lleva un **DDoS** o un abuso del primero que pase por ahí.

**Yo intentaré no caer en esto.** Esa es la otra mitad de la motivación: llegar a
producción como él, pero sin ese hueco.

## Objetivo

Convertir este proyecto —hoy **sin desplegar**— en mi **página personal:
porfolio y cajón de sastre**, publicada en Azure, con un flujo de trabajo en el
que cada PR levanta su propio entorno para poder verla antes de mergear.

## Arquitectura de producción

Dos piezas separadas:

- **Front → Azure Static Web Apps.** El sitio Astro (`app/webApp`, build estático
  a `dist/`) es el despliegue principal.
- **Back → Azure Container Apps.** El servidor Ktor (módulo `:server`), que es el
  proxy del playground de Kotlin.

## Entornos efímeros por PR

Las PRs se gestionan en **GitHub**. Por cada PR:

1. **Al abrirla:** se crea un **Container App** que lleva **front y back
   incrustados juntos** en el mismo contenedor — no SWA + Container App por
   separado como en producción, sino todo en uno.
2. **Al pushear:** el entorno se **actualiza al último commit** de esa PR.
3. **Al cerrarla:** el entorno se **borra**.

El objetivo es tener una URL navegable por PR, con el blog completo funcionando,
que desaparece sola al cerrar.

### Nada a mano: todo por IaC y triggers de GitHub

Requisito duro, no preferencia. **No quiero crear estos contenedores a mano**, ni
uno. Todo el ciclo de vida del entorno —crear, actualizar, borrar— va
**desencadenado por triggers de GitHub** sobre los eventos de la PR (abrir,
pushear, cerrar).

La infraestructura se **declara**, no se clica:

- **Bicep** llamado desde el workflow, o lo que haga falta declarar para Azure.
- O, si es más simple, declarado **dentro del propio YAML** de la pipeline.

El criterio para elegir entre las dos opciones es cuál deja menos trabajo manual;
la decisión concreta se toma al implementar.

**Este criterio aplica a todo lo demás de la spec**, protecciones incluidas: si
una pieza solo se puede activar a mano en el portal de Azure, no sirve para un
entorno por PR y hay que buscar otra vía.

## Protecciones: requisito explícito, no "ya lo veremos"

Sale directamente del matiz de la motivación. El despliegue **no se considera
terminado** sin esto.

**Lo que ya está hecho en la aplicación.** El módulo `:server` ya trae, de las
tandas de trabajo anteriores:

- **Rate limit por IP**
- **Gate de concurrencia** (cola con máximo de ejecuciones simultáneas)
- **Tamaño máximo del body** de la petición
- **Timeout de ejecución** y CORS

Es decir, el agujero que tiene el proyecto de Miguel **en mi caso ya está tapado
a nivel de aplicación**. Lo que falta es llevarlo también **al borde**, antes de
que el tráfico llegue al contenedor.

**Lo que falta decidir y montar:**

- **Rate limiting y geo-filtering en el borde**, no solo en el Ktor. En Azure esto
  suele implicar poner un **WAF** delante (Front Door), que es también donde vive
  el bloqueo por países. *(Verificar servicios, planes y coste actuales.)*
- **Qué se protege.** El playground es el endpoint caro —compila y ejecuta código
  ajeno—, así que es el objetivo obvio. El sitio estático es mucho más barato de
  servir y aguanta más.
- **Límite de gasto.** Un presupuesto con alerta en Azure, para que un abuso se
  note en el correo antes que en la factura.

## Punto de partida en el repo

Lo que hay hoy, para dimensionar el trabajo:

- **No hay `.github/`**: no existe ninguna pipeline todavía. Todo el CI/CD está
  por construir.
- **No hay ningún `Dockerfile`** en el repo.
- El único `docker-compose.yml` levanta `kotlin-compiler-server` en local
  (imagen `prendota/kotlin-compiler-server`, 4 GB de RAM y 2 CPUs).
- Front: `app/webApp`, Astro 7, pnpm workspace, build estático.
- Back: `:server`, módulo Gradle, Ktor, ya con las protecciones de aplicación
  listadas arriba.

## Preguntas abiertas

Ninguna de estas bloquea la idea; hay que decidirlas al hacer el plan.

1. **Nombre del producto.** El servicio de Azure para el front es **Azure Static
   Web Apps**; en la conversación salió como "static web pages". Fijar la
   nomenclatura para no confundirlo al escribir las pipelines.
2. **SWA ya trae preview environments por PR de forma nativa.** Cubriría el front
   gratis y sin montar nada, pero no el back. Decidir si se usa eso para el front
   y Container Apps solo para el back, o si se mantiene el contenedor único.
   *(Verificar el estado actual de la feature y de qué plan depende.)*
3. **La topología de PR no es la de producción.** Un contenedor único con front y
   back embebidos valida la aplicación, pero no valida la integración real
   SWA ↔ Container Apps. Asumirlo conscientemente o buscar paridad.
4. **Cómo se sirve el estático dentro del contenedor de PR.** La opción natural
   es que **Ktor sirva los ficheros de `dist/`**, evitando meter un nginx.
   Requiere un `Dockerfile` multi-stage (build de Astro + build de Gradle).
5. **`kotlin-compiler-server`.** El playground no funciona sin él: el Ktor es solo
   un proxy. Hay que decidir si se despliega también (en producción y/o en cada
   PR) y asumir su coste — son 4 GB y 2 CPUs por instancia. Es probablemente la
   decisión más cara de toda la spec.
6. **Protecciones en los entornos de PR → dirección: Easy Auth.** Tienen URL
   pública, así que si no se protegen el agujero se reabre por la puerta de
   atrás. La idea que me ronda es dejarlos **detrás de Easy Auth** (la
   autenticación integrada de Azure, disponible en Container Apps), de forma que
   **solo entren yo —mi correo— o gente de mi organización** de Azure o de
   GitHub. No son entornos para el público: son para revisar una PR.

   **Esto está sin investigar todavía**, es solo la intuición de por dónde ir, y
   **se mirará en el momento de implementarlo**, no antes. Lo que habrá que
   aclarar entonces, sin darlo por hecho hasta comprobarlo:

   - Easy Auth resuelve bien el **autenticar** (¿quién eres?). El **autorizar**
     (¿puedes entrar *tú* en concreto?) es la parte que normalmente hay que
     montar aparte: con Entra ID suele hacerse exigiendo asignación de la app y
     asignando usuarios o roles.
   - Si el proveedor es **GitHub**, restringir por **pertenencia a una
     organización** creo recordar que no sale de serie y hay que validarlo a
     mano. Verificarlo antes de apostar por esa vía.
   - Decidir el proveedor: **Entra ID** (encaja si la "organización" es la de
     Azure) frente a **GitHub** (encaja mejor con el flujo de PRs).
   - Easy Auth tiene que quedar **declarado en el Bicep o en la pipeline**, como
     todo lo demás (ver «Nada a mano»). Si resultara que solo se puede activar a
     mano en el portal, esa vía queda descartada por definición.

   Alternativa más barata si esto se complica: dejar los entornos de PR **sin
   playground**, que es el endpoint caro, y vivir con que el resto sea público.

7. **Coste y límites.** Cuántos entornos de PR simultáneos se toleran, y si hay
   que poner scale-to-zero o un límite duro.
8. **Autenticación de GitHub Actions contra Azure.** OIDC federado frente a
   service principal con secreto.
9. **PRs desde forks.** No tienen acceso a los secrets, así que no podrían
   desplegar. Decidir si importa (repo personal) o se ignora.
10. **Registro de imágenes.** Azure Container Registry, y política de limpieza de
    las imágenes de PRs ya cerradas.
11. **Dominio propio y DNS**, y si el blog se publica bilingüe (ES/EN) desde el
    primer despliegue.
