---
title: "KMP for the company"
description: "CMP at work and at home"
date: 2026-08-08
tags: [ "Kotlin", "historia", "lenguajes", "programación", "KMP", "CMP" ]
order: 3
---

## First attempt

During my first year at Cwellt I was only doing Android, and stable versions of KMP and CMP for desktop started to be
published, with iOS in beta.

Although I proposed it at the company, they didn't want to try it: iOS apps at this company moved much faster than the
Android ones, and they didn't want to go back to a multiplatform approach either, because they had already been burned
working with Xamarin.

In the end, since I wasn't the person in charge, the final decision wasn't mine, and to this day we keep working with
two native apps.

## Personal experience with KMP/CMP

I was left wanting to use KMP at the company, but I kept doing personal projects to try it out and see how it was
progressing.

KMP was always very confusing to me, and I left almost every project I started half-finished because the architecture
and the dependencies always became obsolete in no time.

## First working experiment

Although I still felt green with KMP and the technology was not yet as stable as I wanted, I decided to build a tool
that would help with the company's workflow.

By the end of 2024 I was involved in CI/CD, deployments, Docker and Azure DevOps + Azure Portal.

I proposed following a Gitflow methodology with constant deployments.

With this we always had the latest working version in our test environment.

### Problems with Gitflow

- We used the dev branch to generate the development deployments, but this filled our deployment pipelines with
  "garbage" — that is, dev versions we had to skip in order to deploy the production version.
  ![Azure DevOps release pipelines full of dev versions](../pipelines-example.png)

- The main project's git always filled up with temporary branches for the feature branches, and people often forgot to
  delete them when their PRs (Pull Requests) got approved.
  ![Stale branches piling up in the repository](../example-branches.png)

As Azure DevOps admins, my colleague Ángel and I were overwhelmed and I needed a solution.

### The helper: first version with Selenium

I started with a desktop project that used Selenium to automate what until then we did by hand in Azure DevOps:
skipping the dev releases one by one in order to deploy the production version.

The advantage of being desktop-only is that I could use any JVM library, and Selenium is one of them.

I built a log panel that showed the task's progress, with buttons to stop, retry or cancel it. The stop button works
with a `Pauser`: a class injected through the constructor that, using coroutines, can halt a running process exactly
at the points where its `wait` is called.

- Helper initial menu.
  ![Helper initial menu](../helper-menu.png)

I did the same with the branches: a Selenium script that deleted the ones with 0 changes that had been alive for more
than 2 months.

- Example of the log panel with a finished task.
  ![Example of the helper's log panel](../log-panel-example.png)

It worked quite well and took a lot of work off our plate, although sometimes I had to cancel and restart the
processes because Selenium was not always stable.

### The helper: second version with the Azure DevOps API

Months later I replaced the Selenium implementation with a Ktor client that used the Azure DevOps API to do the same
tasks. I could reuse the UI, the log panel and the `Pauser`, and everything became much more stable and fast.

## Present and future plans

Now in 2026 it looks like we are reaching stable versions on every target; the only one still in beta is web with
Wasm, and the APIs are improving a lot. I'm really looking forward to HTML tags in Wasm landing in CMP for web, so that
building websites with Kotlin becomes viable for SEO and accessibility.

These days the company lets us look for new clients and spend spare time on projects that might be useful, and for
those tasks I'm using KMP.

Several of the articles (and exercises) I'll be publishing here will come out of those projects.
