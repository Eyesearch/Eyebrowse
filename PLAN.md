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
- [x] History: a visit is recorded, listed under menu/history, and cleared from menu/data

### In progress

- [ ] Bookmarks written through the repository, the way history now is

### Startup flow — must not be missed

The order a person meets the app, in full. Each line is its own step, and each is checked on a phone.

- [ ] 1. Splash: our mark and our name, centred, inside the circle Android 12 masks. Nothing else.
- [ ] 2. First launch only, page 1 of 4: the default search engine. DuckDuckGo chosen, others offered.
- [ ] 3. First launch only, page 2 of 4: sign in with Indo Account, with a clear "skip for now".
- [ ] 4. First launch only, page 3 of 4: what this browser does not do — no tracking, no telemetry, what stays on the phone.
- [ ] 5. First launch only, page 4 of 4: the pinned apps, explained, with the option to change them later.
- [ ] 6. Every launch after that: splash, then straight to the home screen. No onboarding again.
- [ ] 7. The four pages carry our own artwork and our own words. No borrowed picture, no borrowed logo.
      The words are already taken across from the fork's screens, word for word, and adapted to us.
      The fork's own onboarding images are four small strips, three of them identical and one 826x6,
      so they are not artwork worth keeping: ours will be drawn.
- [ ] 8. Skipping sign-in never blocks the browser. The account is an offer, not a gate.

### Home screen — must not be missed

- [ ] The mark and the name, as one lockup, top left
- [ ] The address bar, ready to type, above the pinned apps
- [ ] Pinned apps: a grid of tiles, our own defaults, each one an icon and a name
- [ ] Long press a tile to change or remove it
- [ ] Add a tile: from the current page, or from a list of suggestions
- [ ] Recently visited, under the tiles, from history
- [ ] The drawer, opening from the left, listing every page
- [ ] Empty states written as sentences, never a blank area

### Not started

- [ ] Downloads: start, track, list
- [ ] Private mode: no history, no cookies kept
- [ ] Settings pages filled: search engine, theme, language, homepage, clear data
- [ ] Menu pages filled: favorites, history, downloads, privacy, security, data, about, contact, legal
- [ ] Tab switcher as a grid, instead of the plain list
- [ ] Onboarding: the four first-launch pages
- [ ] Home screen: pinned tiles, recent, the lockup
- [ ] Indo Account: sign in, sign out, session store wired
- [ ] Sync: bookmarks, then history, switched on separately
- [ ] Search suggestions in the bar
- [ ] Home screen: quick links and our mark
- [ ] Release build: shrink, sign, version
- [ ] Release checklist: icons, splash, about, licences, store text

## Next

Move bookmarks onto a repository, the way history now is, so no screen touches a store. One step,
green, then downloads. The startup flow and the home screen come after downloads, in the order they
are written above, because a person meets them in that order.

## How this file is kept

Every finished step ticks a box and moves **Next** to the following line. A step that turns out to be
wrong is written down as wrong, not quietly deleted.
