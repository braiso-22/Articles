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

Me quedé con las ganas de usar KMP en la empresa, pero estuve haciendo proyectos personales para probarlo y ver como
avanzaba.

KMP siempre fue muy confuso para mi y casi todos los proyectos que empecé los dejé a medias porque la arquitectura y las
dependencias siempre quedaban obsoletas en poco tiempo.

## Primer experimento funcional

Aunque aún me veía verde usando KMP y la tecnología aun no era lo estable que quería, me propuse hacer una herramienta
que ayudase en el workflow de la empresa.

A finales de 2024 yo estaba metido en la parte de CI/CD, despliegues, Docker y Azure DevOps + Azure Portal.

Propuse seguir una metodología Gitflow con despliegues constantes.

Con esto teníamos siempre la ultima versión funcional en nuestro entorno de pruebas.

### Problemas con Gitflow

- Usábamos la rama dev para generar los despliegues de versiones de desarrollo, pero con esto las pipelines de
  despliegue se nos llenaban de "Basura".

- El git del proyecto principal siempre se llenaba de ramas temporales para las feature branches y muchas veces la gente
  se olvidaba de borrarlas al aprobar las PRs (Pull Requests)

Como admins de Azure DevOps mi compañero Angel y yo estábamos saturados y necesitaba una solución

### Helper hecho con Compose Desktop


🚨🚨🚨🚨🚨 sin terminar


Hablar sobre ventajas de solo desktop como que se puede usar cualquier librería de jvm

hablar de primero selenium y luego api de azure con ktor client

🚨🚨🚨🚨🚨 sin terminar

## Actualidad y planes a futuro

Ahora en 2026 parece que estamos llegando a versiones estables en todos los targets; el único que sigue en beta es web
con Wasm, y las APIs están mejorando un montón. Tengo muchas ganas de que las tags HTML en Wasm lleguen a CMP web y que
hacer web con Kotlin sea válido para SEO y accesibilidad.
