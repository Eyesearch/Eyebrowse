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
- [x] Downloads: a file offered by a page is handed to the phone's download manager and listed

### In progress

- [x] Bookmarks written through the repository, the way history now is

### Startup flow — must not be missed

The order a person meets the app, in full. Each line is its own step, and each is checked on a phone.

- [x] 1. Splash: our mark and our name, centred, inside the circle Android 12 masks. Nothing else.
- [x] 2. First launch only, page 1 of 4: the default search engine. DuckDuckGo chosen, others offered.
- [x] 3. First launch only, page 2 of 4: sign in with Indo Account, with a clear "skip for now".
- [x] 4. First launch only, page 3 of 4: what this browser does not do — no tracking, no telemetry, what stays on the phone.
- [x] 5. First launch only, page 4 of 4: the pinned apps, explained, with the option to change them later.
- [x] 6. Every launch after that: splash, then straight to the home screen. No onboarding again.
- [x] 7. The four pages carry our own artwork and our own words. No borrowed picture, no borrowed logo.
      The words are already taken across from the fork's screens, word for word, and adapted to us.
      The fork's own onboarding images are four small strips, three of them identical and one 826x6,
      so they are not artwork worth keeping: ours will be drawn.
- [x] 8. Skipping sign-in never blocks the browser. The account is an offer, not a gate.

### Home screen — must not be missed

- [x] The mark and the name, as one lockup, top left
- [x] The address bar, ready to type, above the pinned apps
- [x] Pinned apps: a grid of tiles, our own defaults, each one an icon and a name
- [x] Long press a tile to change or remove it
- [x] Add a tile: a name and an address, from the home screen
- [x] Recently visited, under the tiles, from history
- [x] The drawer, opened from the home screen, listing every page
- [x] Empty states written as sentences, never a blank area

### Not started

- [x] Private mode: history is not written while it is on
- [x] Settings: the search engine page, reachable from the drawer, saved when changed
- [x] Settings: the theme page, light, dark or the phone's choice, applied at once
- [x] Settings pages filled: homepage, clear data
- [x] Menu pages filled: favorites, history, downloads, privacy, security, data, about, contact, legal
- [ ] Tab switcher as a grid, instead of the plain list
- [x] Onboarding: the four first-launch pages
- [x] Home screen: pinned tiles, recent, the lockup
- [x] Indo Account: the client, the deep link back, and the token kept encrypted
- [x] Indo Account: the sign-in button opens the account page, and sign out clears the token
- [ ] Sync: bookmarks, then history, switched on separately
- [ ] Search suggestions in the bar
- [ ] Home screen: quick links and our mark
- [x] Release build: shrunk, signed with the dev key, uploaded by CI on every push
- [ ] Release checklist: icons, splash, about, licences, store text

## Next

The homepage page: what opens when the browser starts. Then clear data.

## Decided, not to be reopened

English only. The interface is written in English and stays that way; no language picker, no
translations. The language page and its store were removed rather than left switched off.

## What each screen shows, exactly

This is the list to check against a phone. Nothing here is a placeholder.

Splash: our paper, the loop centred, no text, no tile.

Welcome, page 1 of 4: the words "Your search, your choice", one line under it, five engines with
DuckDuckGo chosen, a Get started button, a Skip button, and "1 of 4".

Welcome, page 2 of 4: "Your account, if you want one", two lines explaining it is optional,
Sign in, Skip for now, "2 of 4".

Welcome, page 3 of 4: "What this browser does not do", one paragraph naming no telemetry, no account
needed, no Mozilla calls, history staying on the phone, Continue, "3 of 4".

Welcome, page 4 of 4: "The apps you open every day", one paragraph about pinned tiles and long press,
Continue, "4 of 4".

Home: the loop and the word Eyebrowse as one lockup top left, the drawer button top right, the
address pill under them, six tiles each with the site's own icon and its name, a plus tile to add
one, then "Recently visited" with the last visits or a sentence when there are none.

Browser: the address bar with the address in it, the page under it, and a strip with Back, the tab
count, the star, Bookmarks, and plus.

Drawer: Profile, Favorites, History, Downloads, Privacy, Security, Data, About, Contact, Legal,
Search engine, Theme, Homepage, Clear data.

## Icon map, so two screens never mix

Launcher: ic_launcher, with ic_launcher_round for launchers that ask for it, both adaptive, paper background.
Splash: ic_splash_mark, transparent, inside the circle Android 12 draws.
Inside the app, beside the name: ic_mark, transparent, no tile.
Private mode: no separate icon. Private is a flag that stops history being written, not a second app,
so it must not wear a second icon.


## Where the branch stands, 19 December

Working: search with main's rule, tabs with their own pages, incognito as a mode, the six Page
actions, Externals download with weekly refresh, tracking protection, https only, delete on quit,
site permissions clearing, tabs kept or not, notifications, bookmarks with folders and search,
home tiles with their logos, theme, search engine, toolbar top or bottom, default browser page,
sync by button for bookmarks and history.

Open: the sync endpoints from the server, a phone test of 74384a39, and the larger text switch
which is stored but not yet applied to the theme.

## How this file is kept

Every finished step ticks a box and moves **Next** to the following line. A step that turns out to be
wrong is written down as wrong, not quietly deleted.
