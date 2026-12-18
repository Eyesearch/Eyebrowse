# File flow

Main is the example. Each of its files has one home here, under our own name.

## Home
Main: HomeFragment, HomeScreenState, HomeViewModel.
Ours: home/HomeScreen.kt, home/PinnedAppsRepository.kt, home/PinnedApp.kt.
State lives in the screen for now; a HomeViewModel comes when home gains a store of its own.

## Browser
Main: BrowserFragment, BrowserToolbarView, BrowserMenu, TabTrayDialog, SearchDialogController.
Ours: home/browser/BrowserScreen.kt, home/browser/addressbar/AddressBar.kt,
home/browser/tabs/TabsStrip.kt and TabCardsScreen.kt, home/browser/menu/BrowserMenuScreen.kt.
Order: BrowserScreen builds the page host, the toolbar, the strip. The strip opens the cards. The cards open a tab.

## Settings
Main: SettingsFragment plus one fragment per page.
Ours: home/settings/SettingsScreen.kt plus one folder per page, each with its own screen and store.
Order: SettingsScreen lists SETTINGS, each route opens its own folder.

## Menu
Main: BrowserMenu holds actions, not pages.
Ours: home/menu/MenuDrawer.kt lists pages; the actions live under home/browser/menu.

## Rules kept
No borrowed name survives: every class, file and folder is ours.
The word Firefox does not appear in this branch, checked with git grep.
