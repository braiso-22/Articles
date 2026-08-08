---
title: "What is a Flow"
description: "The mental model behind cold streams."
date: 2026-08-07
tags: ["kotlin", "coroutines"]
order: 1
---

A `Flow<T>` represents an asynchronous sequence of values. Unlike a list,
values are produced on demand when someone collects the flow.

```kotlin
val numbers = flow {
    emit(1)
    emit(2)
}
```
