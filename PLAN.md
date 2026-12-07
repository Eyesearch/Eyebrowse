# Eyebrowse — the plan

A browser of our own: Kotlin, Compose, Android's WebView underneath, no borrowed application code.
This file is the truth about where the work stands. It is updated with every step, and the section
called **Next** is always the single next thing to do.

## Rules that do not change

1. One step at a time, and a step is finished only when the build is green on `eyebrowse-app`.
2. Folder path is the package. File name says the job: `Screen`, `ViewModel`, `Repository`, `Store`,
   `Worker`, `State`, `Record`.
3. A screen never touches a `Store`. Screen to ViewModel, ViewModel to Repository, Repository to Store.
4. Nothing borrowed is drawn: every word and every picture is ours.
5. No feature is called done until it has been opened on a phone.

## Status

### Done

- [x] Repository and app skeleton, empty history, our name and mark
- [x] Address bar: URL or search, one parser, one place
- [x] Page host: one WebView, one place, our page settings
- [x] Tabs: open, switch, close, count in the strip
- [x] Bookmarks: save, remove, list, open
- [x] The house layout: folders as packages, Compose screens, one job per file
- [x] Menu drawer with its page list, and the shared page shell

### In progress

- [ ] Bookmarks and history written through the repository, not from the screen

### Not started

- [ ] History: record a visit, list it, clear it
- [ ] Downloads: start, track, list
- [ ] Private mode: no history, no cookies kept
- [ ] Settings pages filled: search engine, theme, language, homepage, clear data
- [ ] Menu pages filled: favorites, history, downloads, privacy, security, data, about, contact, legal
- [ ] Tab switcher as a grid, instead of the plain list
- [ ] Indo Account: sign in, sign out, session store wired
- [ ] Sync: bookmarks, then history, switched on separately
- [ ] Search suggestions in the bar
- [ ] Home screen: quick links and our mark
- [ ] Release build: shrink, sign, version
- [ ] Release checklist: icons, splash, about, licences, store text

## Next

Fill history, end to end: record a visit when a page finishes, list it under menu/history, clear it
from menu/data. One step, green, then the phone.

## How this file is kept

Every finished step ticks a box and moves **Next** to the following line. A step that turns out to be
wrong is written down as wrong, not quietly deleted.
