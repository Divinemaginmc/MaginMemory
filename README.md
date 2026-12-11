# MaginMemory

**MaginMemory** is an open-source Android memory app built around moments, not camera-roll clutter—tuned for phones with **4 GB of RAM**. A gallery starts with folders of raw files and forces you to dig. MaginMemory starts with what actually happened: a short note, an optional photo, a date, tags, and a reason to bring it back later.

Instead of rebuilding local timelines, search, and Markdown notes from scratch, MaginMemory stands on **Moe Memos** in local-only mode. No mandatory server, no subscription wall, and no background scanner chewing through storage just to tell you what last year felt like.

## What Makes It Different

- **Moments before folders:** Write a quick line, attach a photo when it matters, and find it again by tag, date, or keyword without reorganizing albums.
- **Built for tight memory:** Skip heavy on-device vision models and full-folder indexing so scrolling and writing stay quick on a 4 GB phone.
- **Text-only AI recall:** Send a handful of matching notes—never whole photo folders—to your own custom endpoint for a recap, thread connection, or reflection prompt.
- **Time capsules and throwbacks:** Lock an entry until an `unlock_at` date, or surface pinned reminders and same-date memories with one daily `WorkManager` check.
- **Cloud-compiled APKs:** Debug builds run through GitHub Actions (`.github/workflows/debug-apk.yml`, JDK 17) with zero local compilation.

## How It Fits the Magin Set

MaginMemory holds personal context without bloating the other apps. Short session notes ("beat chapter 2") can arrive from **MaginPlay** through Android's normal Share sheet, and 3–5 brief entries can be copied into **MaginX** when you want a deeper recap.

## Project Status

MaginMemory is in early setup: locking down a green debug APK baseline first, then adding `unlock_at` time capsules, a daily `WorkManager` recall check, and text-only endpoint recaps one small commit at a time.

## License & Attribution

MaginMemory builds on **Moe Memos** and follows **GPL-3.0** requirements. Keep `LICENSE`, copyright notices, and source availability intact.
