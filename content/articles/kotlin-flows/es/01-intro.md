---
title: "Qué es un Flow"
description: "El modelo mental de los flujos fríos."
date: 2026-08-07
tags: ["kotlin", "coroutines"]
order: 1
---

Un `Flow<T>` representa una secuencia asíncrona de valores. A diferencia de una
lista, los valores se producen bajo demanda cuando alguien colecciona el flujo.

```kotlin
val numbers = flow {
    emit(1)
    emit(2)
}
```
