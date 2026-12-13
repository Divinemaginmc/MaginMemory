# MAGINMEMORY — TIMELESS Design System

**Tagline:** *Some moments deserve forever.*  
**Platform:** Native Android (Kotlin + Jetpack Compose + Room)  
**Design language:** TIMELESS  
**Date:** 2026-12-13

This document is the source of truth for the MaginMemory visual and interaction language. It guides the implementation in this repository and should evolve with the product.

---

## 1. Product feeling

MaginMemory is not a notes app with photos attached. It is a **personal memory preservation experience** — a quiet, luxurious place where ordinary moments feel worth keeping.

The interface should feel:

- **Warm** — afternoon light on paper, not cold screen light.
- **Nostalgic** — like opening a kept box, not scrolling a feed.
- **Sophisticated** — editorial typography, deliberate spacing, restrained motion.
- **Intimate** — private by default, gentle in tone.
- **Expensive** — material depth, careful detail, no visual noise.

Design test: hide the logo and app name, open a journal with twenty ordinary memories. The typography, golden thread, photography, materials, colour, and motion should still make it unmistakably MaginMemory.

---

## 2. Brand object: The Keepsake

**The Keepsake** is the core brand symbol: a sculptural golden hourglass suspended inside a translucent amber crystal capsule.

- The opposing chambers subtly suggest folded photographic paper, forming an understated **M** silhouette.
- A single golden grain represents one preserved moment.
- Materials: amber glass, champagne-gold metal, warm inner glow.
- Lighting: soft upper-left key light, delicate rim light, gentle ambient occlusion, subtle refraction.

### Logo usage

| Context | Treatment |
|---|---|
| Launcher icon | Adaptive icon with amber/crystal Keepsake on warm porcelain field; monochrome layer for themed icons |
| In-app brand mark | Compose/Vector Keepsake used in onboarding, empty states, and About |
| Small UI accents | Simplified hourglass/golden-grain glyph, never noisy |
| Splash / onboarding | Full Keepsake with generous breathing room and tagline |

### Asset rules

- Original artwork only. No stock icons disguised as brand art.
- Prefer vector drawables and optimized WebP/PNG raster assets.
- No expensive real-time 3D rendering. The “3D” feel comes from lighting, gradients, shadows, and composition.
- All decorative art must have `contentDescription = null` when purely decorative.

---

## 3. Colour system

The palette is built around warm materials, not generic Material purple/green defaults.

### Light mode — Warm Porcelain

| Token | Hex | Use |
|---|---|---|
| Background | `#FAF6EF` | App canvas |
| Surface | `#FFFCF8` | Cards, sheets |
| Surface elevated | `#F3EADF` | Elevated containers |
| Primary text | `#2F231C` | Main reading text |
| Secondary text | `#756354` | Metadata, supporting text |
| Accent / primary | `#894510` | Actions, active states, links |
| Champagne gold | `#D9A55B` | Golden thread, markers, highlights |
| Gold soft | `#E9C894` | Soft highlights, selected backgrounds |
| Divider | `#E5DBCB` | Quiet separators |
| Outline | `#CDBAA6` | Borders/strokes |
| Error | `#B84A3C` | Destructive / error |

### Dark mode — Midnight Espresso

| Token | Hex | Use |
|---|---|---|
| Background | `#15110F` | App canvas |
| Surface | `#211B17` | Cards, sheets |
| Elevated surface | `#2D2520` | Elevated containers |
| Primary text | `#FFF5E6` | Main reading text |
| Secondary text | `#CCBAA8` | Metadata |
| Amber | `#F5BA71` | Actions, active states |
| Champagne | `#E9C894` | Highlights, thread |
| Divider | `#40342B` | Quiet separators |
| Outline | `#5A4A3D` | Borders/strokes |
| Error | `#F2A9A0` | Destructive / error |

### Colour rules

- Gold is a highlight, not a flood. Use it for the thread, markers, key actions, and small moments of emphasis.
- No neon, no harsh pure black/white blocks, no rainbow accents.
- Surfaces should feel like porcelain/paper (light) and espresso/leather (dark).
- Maintain accessible contrast for body text and controls.

---

## 4. Typography

Two type roles define the voice:

- **Newsreader** — elegant editorial serif for major headings, dates, emotional messages, memory titles.
- **Manrope** — clean humanist sans for body, UI labels, settings, metadata, controls.

### Type scale

| Role | Font | Size / weight | Usage |
|---|---|---|---|
| Display | Newsreader | 38sp / SemiBold | Onboarding hero, big emotional moments |
| Headline | Newsreader | 30sp / SemiBold | Screen titles, month headers |
| Title | Newsreader | 24sp / Medium | Memory titles / section titles |
| Card title | Newsreader | 22sp / Medium | Memory card emphasis |
| Body | Manrope | 17sp / Regular | Memory reading text |
| Body medium | Manrope | 15sp / Regular | Secondary content |
| Label | Manrope | 13sp / Medium | Metadata, chips, buttons |
| Caption | Manrope | 12sp / Regular | Timestamps, helper text |

### Typography rules

- Line height is generous: 1.55–1.7 for reading content.
- Major headings may use tighter tracking; body text keeps normal tracking.
- Never use all-caps for long labels. Small caps/uppercase only for tiny section markers.
- Dates are part of the visual identity — render them with editorial care.

---

## 5. Layout & spacing

- Screen horizontal padding: 20dp (compact), 24dp (comfortable).
- Card corner radius: 20dp for primary cards, 14dp for secondary surfaces.
- Bottom sheet radius: 28dp top corners.
- Vertical rhythm: 8dp base grid.
- White space is a feature. The layout should breathe.

---

## 6. Motion

Motion should feel physical and calm — never flashy.

| Interaction | Motion | Duration |
|---|---|---|
| Screen transitions | Fade + subtle slide | 220–280ms |
| Card/photo opening | Shared-bounds-like expand / fade | 260–300ms |
| Golden bookmark / pin | Soft scale + tint | 180ms |
| Time capsule seal | Scale down + fade + glow settle | 300ms |
| Bottom sheet | Standard Material easing | 260ms |
| Button press | Subtle scale/tonal feedback | 120ms |

Rules:
- Respect reduced motion / accessibility settings where possible.
- No continuous expensive animations.
- No artificial loading delays.
- Scrolling performance wins over decorative motion.

---

## 7. Iconography

- Use rounded, lightweight icons with consistent stroke weight.
- Active icons may use warm amber/gold tint; inactive icons use secondary text colour.
- Decorative icons in content should be sparse and meaningful.
- Avoid mixing icon styles.

---

## 8. Core components

### Golden Thread (Timeline)

The signature home motif:
- A delicate vertical champagne-gold line anchors the timeline.
- Each memory/date node uses an amber pearl marker.
- Month/year headings are editorial (Newsreader) with generous spacing.
- Pinned memories receive a small golden bookmark accent.
- The thread is visual structure, not clutter — it fades gracefully in dense areas.

### Memory Card

- Warm surface, soft border/shadow, rounded corners.
- Date and metadata sit above/near content in quiet Manrope.
- Content preview uses comfortable reading typography.
- Photos use adaptive layouts (1 hero, 2 balanced, 3 hero+supporting, 4+ editorial grid with +N indicator).
- Text-only memories remain beautiful without a photo placeholder.
- Pinned/capsule/private states are shown with subtle icons/badges, never loud banners.

### INK Editor

- Feels like a premium blank journal page.
- Minimal chrome; the writing area is the hero.
- Top bar: back/close, quiet status, save action.
- Bottom toolbar: formatting, photo/camera/attachment, tags, visibility, location, time capsule.
- Autosave is reliable and visible only as a subtle state, not noisy toasts.
- Keyboard-aware layout with no hidden actions.

### Memory Calendar

- Month grid with warm amber dots/markers for days containing memories.
- Year overview gives a sense of density without becoming a heatmap clone.
- Selecting a day reveals actual memories for that day.
- Time Dial allows jumping to month/year quickly.

### Search / Rediscover

- Search is offline-first and fast.
- Filters: tags, date range, photos, attachments, favourites/pinned, location, archived/capsules.
- Empty state is calm and helpful.

### Time Capsule (Sealed)

- A memory can be sealed until a future opening date.
- Sealed state is visible (countdown/lock) but content is protected from previews, search snippets, widgets, and notifications.
- Opening is a small celebratory reveal, not confetti chaos.
- Date-based concealment is **not** represented as cryptographic encryption.

### Private Journal

- App lock uses system biometric/device credential.
- Sensitive previews are hidden in widgets/notifications where possible.
- Lock state is calm and respectful.

---

## 9. Signature screens

| Screen | Purpose | Key elements |
|---|---|---|
| Onboarding | Welcome without friction | Keepsake, tagline, “Write my first memory”, optional sign-in |
| Timeline | Living chronological journal | Golden thread, month groups, memory cards, quick capture FAB |
| Editor (INK) | Distraction-free writing | Paper-like canvas, toolbar, attachments, autosave |
| Memory detail | Immersive reading | Full date, photos, body, actions, connected memories |
| Calendar | Browse by time | Month grid, markers, day detail, Time Dial |
| Library | Organised keepsakes | Photos, favourites, tags, chapters, capsules, archives, books |
| Search | Rediscover | Query, filters, results, empty states |
| Settings | Calm control centre | Appearance, Writing, Accounts, Privacy, Rediscover, Storage, Intelligence, About |

---

## 10. Accessibility & trust

- Dynamic text/layout should remain readable at larger font sizes.
- Touch targets >= 48dp.
- Contrast meets WCAG AA for text and key controls.
- No essential information conveyed by colour alone.
- Private/sealed content is excluded from previews by default.
- Destructive actions require confirmation.

---

## 11. Performance principles

- Designed for 4GB RAM phones.
- Lazy lists, stable keys, efficient image decoding/thumbnails.
- No heavy real-time 3D rendering.
- No unnecessary background processing.
- Offline-first: core create/edit/view/search works without network.

---

## 12. Implementation notes (this codebase)

- Keep the `me.mudkip.moememos` package/application IDs stable to preserve installs and data.
- Rebrand user-facing name to **MaginMemory**.
- Preserve Room data, local-first storage, attachments, sync, accounts, and drafts.
- Schema changes require safe Room migrations.
- New features must be real or hidden; no fake buttons.
- Prefer additive UI/state changes over risky rewrites of sync/data internals.

### Phase map

1. **TIMELESS** — branding, colours, typography, icon, design system.
2. **GOLDEN THREAD** — timeline home, memory cards, adaptive photography.
3. **INK** — editor polish, detail reading, media viewer consistency.
4. **REDISCOVER** — calendar, search, library, widgets.
5. **ECHOES** — linked reflections / chapters / on-this-day.
6. **SEALED** — time capsules and future letters.
7. **REFLECTION** — optional AI with explicit consent.
8. **LEGACY** — books, export, retrospectives, backup polish.
9. **REFINEMENT** — performance, accessibility, QA, APK.
