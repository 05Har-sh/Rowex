---
name: "Rowex"
description: "Dark-mode personal gym workout tracker pairing deep charcoal surfaces with electric lime, soft lavender, and mint bento accents."
---

## Overview

Rowex is a high-clarity, dark-mode personal gym workout tracker built for everyday lifters and hypertrophy-focused athletes. The interface pairs a deep, low-glare charcoal canvas with high-contrast pastel-neon bento surfaces—electric lime, soft lavender, mint aqua, and crisp white—so key actions, active sets, and weekly streaks read at a glance under gym lighting without visual clutter.

The design language is **Tactile Neo-Minimalist Dark**: generous pill and squircle geometry, zero drop-shadow clutter on cards, crisp 1px hairline borders on dark containers, and tabular numeric discipline for weights, reps, and rest timers.

## Colors

The palette anchors on a deep charcoal ground (`surface`) and elevated dark card tiers (`surface-container`, `surface-container-high`), punctuated by four signature high-contrast accent fills. Every accent fill carries dark ink (`on-*`) to guarantee effortless legibility. Functional status colors (`success`, `warning`, `error`) are reserved strictly for state feedback.

- **Primary (Electric Lime):** Drives primary CTAs, the "Start Workout" hero trigger, completed set checkmarks, active exercise borders, and the rest timer dock.
- **Secondary (Soft Lavender):** Highlights goal progress, Push templates, drop-set (`D`) badges, and today's calendar marker.
- **Tertiary (Mint Aqua):** Highlights streak metrics, Pull templates, warm-up (`W`) badges, and volume summaries.
- **Apricot:** Reserved for failure (`F`) set badges.
- **Card White:** High-contrast bento surface for suggested plans, Upper Body templates, and working set (`1`) badges.

```yaml
colors:
  primary: "#D8FC8D"
  on-primary: "#141F00"
  secondary: "#F5D5FF"
  on-secondary: "#281332"
  tertiary: "#D2FAEB"
  on-tertiary: "#002019"
  card-white: "#FFFFFF"
  on-card-white: "#1A1C1A"
  apricot: "#FFC699"
  on-apricot: "#2D1600"
  surface: "#0E0F0E"
  surface-container: "#1A1C1A"
  surface-container-high: "#262826"
  on-surface: "#F1F1ED"
  on-surface-variant: "#ABABA8"
  outline: "#454745"
  outline-variant: "#2F312F"
  success: "#4ADE80"
  on-success: "#052E16"
  warning: "#FBBF24"
  on-warning: "#451A03"
  error: "#FF5449"
  on-error: "#410002"
```

## Typography

Rowex uses **Mulish** for bold, geometric headlines and metric callouts, **Radio Canada Big** for clean, legible labels and body copy, and **Spline Sans Mono** for live timers and numeric inputs. All workout weights, reps, durations, and calendar dates use `tabular-nums`.

```yaml
typography:
  display-lg:
    fontFamily: "Mulish"
    fontSize: 44px
    fontWeight: 800
    lineHeight: 50px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Mulish"
    fontSize: 32px
    fontWeight: 800
    lineHeight: 38px
    letterSpacing: -0.4px
  headline-lg:
    fontFamily: "Mulish"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 42px
    letterSpacing: -0.4px
  headline-lg-mobile:
    fontFamily: "Mulish"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.3px
  headline-md:
    fontFamily: "Mulish"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.2px
  title-lg:
    fontFamily: "Mulish"
    fontSize: 18px
    fontWeight: 700
    lineHeight: 24px
    letterSpacing: -0.1px
  title-md:
    fontFamily: "Radio Canada Big"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Radio Canada Big"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Radio Canada Big"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Radio Canada Big"
    fontSize: 15px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
  label-md:
    fontFamily: "Radio Canada Big"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
    letterSpacing: 0.1px
  label-sm:
    fontFamily: "Radio Canada Big"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 14px
    letterSpacing: 0.2px
  mono-lg:
    fontFamily: "Spline Sans Mono"
    fontSize: 26px
    fontWeight: 700
    lineHeight: 30px
    letterSpacing: -0.5px
  mono-md:
    fontFamily: "Spline Sans Mono"
    fontSize: 15px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
```

## Layout & Spacing

Mobile-first single-column fluid layout designed for 390px Android viewports, with 20px horizontal page padding and a 4px/8px spacing grid. Two-column bento grids (`gap-3` / 12px) organize goal tiles, starter templates, and workout summary stats without crowding.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 28px
  page-margin: 20px
```

## Elevation & Depth

Hierarchy relies on tonal stepping (`surface` → `surface-container` → `surface-container-high`) and crisp 1px `outline-variant` borders rather than heavy drop shadows. Only the primary lime CTA and the circular "Start Workout" hero button carry a subtle ambient lime glow (`0 0 28px rgba(216, 252, 141, 0.25)`). Active workout exercise cards highlight with a 1px `primary` border.

## Shapes

Generous pill and squircle geometry creates a friendly, tactile feel suited to one-handed gym logging. Primary CTAs, segmented controls, set badges, and calendar day markers use full pill radii (`9999px`), while bento cards and exercise containers use `20px`–`24px` corners.

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 16px
  lg: 20px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Transitions are snappy and physical so logging sets between heavy lifts feels instantaneous. Interactive taps settle in `100ms`, while bottom sheets and rest timer docks enter with a smooth deceleration curve.

```yaml
motion:
  state-change:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 240ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone of voice:** Direct, encouraging, and gym-literate—never preachy or verbose.
- **Capitalisation:** Sentence case for headings, buttons, and labels (`Start empty workout`, `Build muscle`, `Plate calculator`).
- **Terminology:** Use `Workouts`, `Routines`, `Exercises`, `Sets`, `Reps`, `Volume`, and `Streak`.
- **Numbers & units:** Always format weights with `KG` or `LBS`, durations as `MM:SS` or `52 min`, and thousands with commas (`8,420 kg`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
