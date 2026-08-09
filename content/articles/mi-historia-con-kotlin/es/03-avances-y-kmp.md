---
title: "KMP para la empresa"
description: "CMP en el trabajo y en casa"
date: 2026-08-08
tags: [ "Kotlin", "historia", "lenguajes", "programación", "KMP", "CMP" ]
order: 3
---

## Primera intentona

El primer año en Cwellt estuve solo con Android y se empezaron a publicar versiones estables de KMP y CMP para
escritorio y beta para iOS.

Aunque lo propuse en la empresa no quisieron probarlo ya que las apps de iOS en esta empresa avanzaban mucho más rápido
que las de Android, además no querían volver a una versión multiplataforma porque ya estaban escaldados de trabajar con
Xamarin.

Al final como yo no era el responsable pues no tuve la decisión final y hasta la actualidad seguimos trabajando con
doble nativo.

## Experiencia personal con KMP/CMP

Me quedé con las ganas de usar KMP en la empresa, pero estuve haciendo proyectos personales para probarlo y ver cómo
avanzaba.

KMP siempre fue muy confuso para mí y casi todos los proyectos que empecé los dejé a medias porque la arquitectura y las
dependencias siempre quedaban obsoletas en poco tiempo.

## Primer experimento funcional

Aunque aún me veía verde usando KMP y la tecnología aún no era lo estable que quería, me propuse hacer una herramienta
que ayudase en el workflow de la empresa.

A finales de 2024 yo estaba metido en la parte de CI/CD, despliegues, Docker y Azure DevOps + Azure Portal.

Propuse seguir una metodología Gitflow con despliegues constantes.

Con esto teníamos siempre la última versión funcional en nuestro entorno de pruebas.

### Problemas con Gitflow

- Usábamos la rama dev para generar los despliegues de versiones de desarrollo, pero con esto las pipelines de
  despliegue se nos llenaban de "basura", es decir, versiones de dev que teníamos que saltar para poder desplegar la
  versión de producción.
  ![Pipelines de releases de Azure DevOps llenas de versiones de dev](../pipelines-example.png)

- El git del proyecto principal siempre se llenaba de ramas temporales para las feature branches y muchas veces la gente
  se olvidaba de borrarlas al aprobar las PRs (Pull Requests).
  ![Ramas obsoletas acumuladas en el repositorio](../example-branches.png)

Como admins de Azure DevOps mi compañero Ángel y yo estábamos saturados y necesitaba una solución.

### El helper: primera versión con Selenium

Empecé haciendo un proyecto desktop que usaba Selenium para automatizar lo que hasta entonces hacíamos a mano en Azure
DevOps: saltar una a una las releases de dev para poder desplegar la versión de producción.

La ventaja de ser solo desktop es que podía usar cualquier librería de la JVM, y Selenium es una de ellas.

Creé un panel de logs que mostraba el progreso de la tarea, con botones para pararla, reintentarla o cancelarla. El
botón de parar funciona con un `Pauser`: una clase que se inyecta por constructor y que, usando corrutinas, permite
detener un proceso en marcha justo en los puntos donde se llama a su `wait`.

- Menú inicial del helper.
  ![Menú inicial del helper](../helper-menu.png)

Con las ramas hice lo mismo: un script de Selenium que borraba las que tenían 0 cambios y llevaban vivas más de 2 meses.

- Ejemplo del panel de logs con una tarea finalizada.
  ![Ejemplo del panel de logs del helper](../log-panel-example.png)

Funcionaba bastante bien y nos quitó mucho trabajo de encima, aunque a veces tenía que cancelar y reiniciar los procesos
porque Selenium no siempre era estable.

### El helper: segunda versión con la API de Azure DevOps

Meses después cambié la implementación de Selenium por un cliente de Ktor que usaba la API de Azure DevOps para hacer
las mismas tareas. Pude reutilizar la UI, el panel de logs y el `Pauser`, y todo pasó a ser mucho más estable y rápido.

## Actualidad y planes a futuro

Ahora en 2026 parece que estamos llegando a versiones estables en todos los targets; el único que sigue en beta es web
con Wasm, y las APIs están mejorando un montón. Tengo muchas ganas de que las tags HTML en Wasm lleguen a CMP web y que
hacer web con Kotlin sea válido para SEO y accesibilidad.

Actualmente, en la empresa nos permiten buscar nuevos clientes y dedicar tiempo libre a proyectos que puedan ser útiles,
y para estas tareas estoy usando KMP.

De esos proyectos saldrán varios de los artículos (y ejercicios) que iré publicando por aquí.
