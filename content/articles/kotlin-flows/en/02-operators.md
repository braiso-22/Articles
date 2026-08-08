---
title: "Intermediate operators"
description: "map, filter and transform over flows."
date: 2026-08-07
tags: ["kotlin", "coroutines"]
order: 2
---

Intermediate operators return a new `Flow` without executing anything yet.

```kotlin
numbers.map { it * 2 }.filter { it > 2 }
```
