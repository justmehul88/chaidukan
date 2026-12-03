# Chai Dukan Inventory App: project context

Paste this file (or the "Continue prompt" at the bottom) into a new Claude chat along with the project zip.

## 1. Original request

Build a simple, clean Android inventory app for my personal Chai Dukan use, following the attached UI design (a "My items" list screen: "Today : 01 dec 2026" header, item rows with image placeholder, name, rounded `-` / `+` buttons with a number between, a gray X at top right of each row, a fixed green "create whatsapp message" button above a bottom nav with Create / All Items / History / Setting).

Technical requirements:
- Native Android, Kotlin + Jetpack Compose
- Room database for local storage
- Offline, no login or registration, everything stored on the phone
- WhatsApp integration

Design: minimal white interface, green action buttons, simple item list with +/- controls, clean typography and spacing, fixed WhatsApp button above the bottom navigation.

## 2. My later clarifications (these override the original menu list)

Four menus: **Home, All Items, History, Setting**

- **Home**: today's date and the list of all items with + and - icons (plus the fixed "create whatsapp message" button).
- **All Items**: add items with photo, name and description (photo and description optional); edit and delete.
- **History**: all dates' WhatsApp messages. View only (no editing), can delete.
- **Setting**: WhatsApp message style, app language, message language.

Decisions:
- No wholesaler number. The button copies the message to the clipboard, then I open WhatsApp and paste it manually.
- Languages: English and Gujarati (for both the app and the message).
- Message style: product name, dash, quantity, as a numbered list. Example:
  ```
  1. panmasala - 02
  2. ginger - 01
  ```

## 3. Build stages

1. Project setup and 4-tab bottom bar (DONE)
2. Room database and Home menu (DONE, not yet compiled)
3. All Items menu (add / edit / delete: photo, name, optional description) (DONE, not yet compiled)
4. Copy message and Setting menu (message style, app language, message language) (DONE, not yet compiled)
5. History menu (view and delete only) (DONE, not yet compiled)
6. Polish, build check and handover (DONE, see section 6)

## 4. Current state

All 6 stages are done. Nothing has been compiled yet (no Android SDK was available while writing), so the first Android Studio sync may show small errors to fix.

Stack: AGP 8.6.1, Kotlin 2.0.20 (Compose compiler plugin), KSP 2.0.20-1.0.25, Compose BOM 2024.09.03, Room 2.6.1, lifecycle 2.8.6, minSdk 24, compileSdk 35, package `com.chaidukan.stock`.

`gradle/wrapper/gradle-wrapper.properties` was intentionally skipped. Android Studio will choose a Gradle version, or add it with Gradle 8.9.

Stage 5 added: `history/` (HistoryScreen, HistoryViewModel), `data/HistoryEntry.kt`, `data/HistoryDao.kt`. Room DB is now version 2 with a real 1 to 2 migration (items are kept). Pressing "create whatsapp message" now copies the text, saves it to History (timestamp + exact text) and resets all quantities to 0. History is newest first, view only, delete with confirm.

Stage 4 added: `setting/SettingScreen.kt` (message style: numbered / bullets / plain with live preview; app language and message language: English or Gujarati). Settings live in SharedPreferences (`data/Settings.kt`, class `SettingsRepository`). `data/MessageBuilder.kt` builds the text ("1. name - 02"); message language Gujarati uses Gujarati digits (item names are written as typed). All UI text is in `ui/Strings.kt` (English + Gujarati, provided via `LocalStrings`); new screens must add their text there. The Home button copies the message to the clipboard and shows a toast; (Stage 5 changed this: it now also saves to History and resets quantities.) 

Stage 3 added: `allitems/` (AllItemsScreen, AllItemsViewModel). List with photo, name, description, Edit and Delete (with confirm). "Add item" button opens a form dialog (photo via system photo picker, name required, description optional). Photos are copied to app storage `files/photos/` and deleted with the item. Coil 2.7.0 shows photos on Home and All Items (`ui/ItemPhoto.kt`). The temporary sample items were removed, so a fresh install starts empty.

Stage 2 added:
- `data/Item.kt` (id, name, description?, photoPath?, quantity), `data/ItemDao.kt` (observeAll, insert, setQuantity), `data/AppDatabase.kt` (version 1).
- `home/HomeViewModel.kt` and `home/HomeScreen.kt`: date header, item rows (photo placeholder, name, - 00 +, gray X), fixed green "create whatsapp message" button (disabled while every quantity is 0; does nothing yet, wired in Stage 4).
- `quantity` is stored on the item and means today's order quantity. The gray X sets it back to 0 (it does NOT delete the item; deleting belongs to All Items).

Nothing left to build.

## 6. Handover

How to run: open the `ChaiDukan` folder in Android Studio (Ladybug or newer), let Gradle sync (it will offer to create the Gradle wrapper; Gradle 8.9 is fine), then run on a phone or emulator (Android 7.0+).

Stage 6 review (done by reading every file; no Android SDK was available here, so the app has NEVER been compiled): fixed locale-safe number formatting, wider add/edit dialog, picked photo survives rotation, tidied MainActivity, cross-checked that all UI strings exist in English and Gujarati. If sync or build shows errors, paste them into a new chat with this file.

Known small points:
- The add/edit form closes if the phone is rotated while it is open (the photo choice is kept, the form itself is not).
- Gujarati app text was written by Claude; please proofread.
- Item names and descriptions are shown exactly as typed in both languages.
- Gray X on Home resets that item's quantity to 0; it does not delete the item.

Test checklist: add 3 items (one with photo, one without) in All Items; set quantities on Home; create message and paste into WhatsApp; check History shows it and Home quantities are 0; delete a history entry; change message style and languages in Setting; close and reopen the app and confirm everything is still there.

## 7. Continue prompt (paste into the new chat)

> I'm continuing an Android app (Kotlin, Jetpack Compose, Room, offline, no login) called Chai Dukan inventory. The attached zip contains the project and PROJECT_CONTEXT.md with the full requirements, decisions and build stages. All 6 stages are done. Please read PROJECT_CONTEXT.md and help me fix any compile errors or changes I ask for. Keep the design minimal and white with green buttons, as described.

## 9. Categories (added after Stage 6)

Items now have a main category and an optional sub-category. Home and All Items show items grouped by category (Setting order), then sub-category, then name; items with no category go last under "Other". Home rows are compact (32dp photo, 30dp buttons). Setting has a new "Category order" section at the top: add, rename, delete, and move categories and sub-categories up or down. Deleting a category keeps its items (they move to Other). Default data (data/DefaultData.kt, Room DB version 4): the shop's own Gujarati categories (સોપારી, ગળી સોપારી, બીડી, મસાલા, બિસ્કીટ, સિગારેટ with sub-categories મોટી સિગારેટ and નાની સિગારેટ) with all their items, seeded on a fresh install and by migration 3 to 4. Items are listed in the order they were added (by id), NOT alphabetically, so the owner's list order is kept. Room DB is version 3 (migration 2 to 3). The WhatsApp message is still ONE numbered list (no category headings) but is ordered by category. Files: data/Category.kt, data/CategoryDao.kt, data/Grouping.kt, setting/CategorySection.kt, setting/CategorySettingsViewModel.kt. NOT YET COMPILED: build on GitHub Actions to check.

## 8. Build status

The project compiled successfully on GitHub Actions (repo justmehul88/chaidukan, workflow `.github/workflows/build-apk.yml`, about 3 minutes). Each push to `main` builds a debug APK, downloadable from the run's Artifacts section (`chaidukan-apk`). `codemagic.yaml` is also included (free plan uses `mac_mini_m2`, queue can be long), but GitHub Actions is the working route.

## 10. Copy and Share buttons (Home)
Two buttons above the bottom bar: "Copy message" (clipboard) and "Share message" (opens WhatsApp directly via ACTION_SEND with package com.whatsapp, then com.whatsapp.w4b, then the system share sheet). Both save to History and reset quantities.

## 11. Signing
Debug builds use a fixed keystore (app/chaidukan-debug.keystore, password android). Needed because GitHub runners otherwise sign each build with a new random key, and Android refuses to update ("App not installed"). After the first install of a build signed with this key, later builds update in place.

## 12. App name and icon
App name "Kaneya Tea" (res/values/strings.xml). Launcher icon from the user's 1024px bag artwork: legacy PNGs plus an adaptive icon (generated gradient background + bag foreground) in res/mipmap-*.
