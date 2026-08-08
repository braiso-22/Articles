---
title: "Operadores intermedios"
description: "map, filter y transform sobre flujos."
date: 2026-08-07
tags: ["kotlin", "coroutines"]
order: 2
---

Los operadores intermedios devuelven un nuevo `Flow` sin ejecutar nada todavía.

```kotlin
numbers.map { it * 2 }.filter { it > 2 }
```
