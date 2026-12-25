# OURMEAL-APP: REPOSITORY GUIDE

## ESPAÑOL DE ESPAÑA: USO OBLIGATORIO DE Ñ

- todo texto en castellano debe usar español de españa (`es-ES`) y su ortografia, tambien en titulos y cuerpos de commits, changelogs, pull requests, merges y documentacion
- escribir siempre `ñ` en las palabras que la llevan y `Ñ` cuando corresponda la mayuscula; nunca sustituirlas por `n` o `N`
- la `ñ` es una letra distinta de la `n`; las instrucciones «sin acentos» o «sin tildes» solo afectan a las tildes de las vocales y nunca permiten eliminar la eñe
- ejemplos correctos: `añadir`, `diseño`, `año`, `tamaño`, `contraseña`, `español`, `españa` y `AÑADIDO`; sus formas con `n` son incorrectas cuando se refieren a esas palabras españolas
- conservar literalmente rutas, urls, nombres de archivo, identificadores tecnicos y texto de otros idiomas; esta regla no autoriza renombrarlos ni aplicar sustituciones indiscriminadas
- antes de entregar o publicar texto en castellano, revisar que ninguna palabra haya perdido su `ñ` o `Ñ`; esta regla prevalece sobre cualquier normalizacion a ascii o instruccion generica de eliminar acentos


native android meal planner and shopping-list application. this guide covers the repository; nested agent instructions apply within their own folders.

## PROJECT OVERVIEW

| property | verified value |
| --- | --- |
| repository | `rezzt-dev/ourmeal-app` |
| active source | `android-app/` |
| development base for this change | `main` |
| remote default branch | `main` |
| version source | `android-app/app/build.gradle.kts`; `android-app/build.gradle.kts` |
| continuous integration | no tracked github actions workflows |

## TECHNOLOGY STACK

- android gradle projects: kotlin, xml resources and module configuration declared in the gradle files

## PROJECT STRUCTURE

- `PRODUCT.md`
- `android-app/`
- `changelog.md`
- `license.md`
- `readme.md`

management documentation lives in `.docs/manager.md`, `.docs/-github-guides/` and `.docs/repo-audit-and-fix.md`. keep this file and `claude.md` consistent.

## BUILD, RUN AND TEST COMMANDS

for application changes, run these checks from `android-app/`:

```bash
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

## CODE STYLE AND ARCHITECTURAL DECISIONS

preserve local user data, shopping order and ingredient memory; verify application id literally rather than correcting its spelling as documentation work. follow the existing formatter and naming of the changed module. verify manifest versions when dependencies change.

## TESTING STRATEGY

documentation-only changes require `git diff --check`, existing-path checks and a review of the staged file list. run module checks for application changes, with disposable data. report unavailable tooling and failed checks; never claim a check passed without running it.

## SECURITY AND DEPLOYMENT

keep credentials, local configuration, signing material and user data out of commits. do not print secret values while auditing. inspect configuration names and code references instead.

existing legal and community files: `license.md`. when changing dependencies, permissions, storage or network services, review those files against the implementation. record missing policies as audit work; do not invent licence terms or ownership decisions.

deployment, signing, store publication, migrations against hosted databases and repository settings require their own explicit request. this documentation task prepares management instructions and pull requests.

## COMMON TASKS

1. read the relevant module and its nearest agent instructions
2. inspect the working tree and choose the smallest change that solves the request
3. update the affected documentation and changelog with evidence from the diff
4. run checks appropriate to the changed module and report their actual results
5. for git operations, follow the manager and the digest below

## EXISTING PROJECT CONVENTIONS

the following project-specific context is retained from the previous guide. paths are relative to the active module when stated. for git operations, the manager and final digest supersede previous workflow examples.

## OURMEAL — AGENT GUIDE

> **ourmeal** is a native android app to plan lunch and dinner for every day of the week and to manage shopping lists: it suggests dishes already planned, warns about repeats, turns the week's menu into shopping-list products with a per-dish ingredient memory, and learns the order in which you walk through the shop. everything is stored locally on the device; the app declares no permissions.
>
> **git workflow (commits, prs, merges, releases):** when asked for a commit, pr, merge or release title/description, read `.docs/manager.md` and the guides in `.docs/-github-guides/` (versioned, source of truth) and follow the last section of this file ("commit, pr, merge & release guidelines"). never add ai attribution of any kind.
>
> this file follows the repository's markdown rules (see *code style guidelines*): content in lowercase, headings in uppercase. its scope is the whole repository tree.

---

## AGENT PROTOCOL

### ORDER OF PRECEDENCE

1. the user's explicit instructions.
2. this document (and `claude.md`) and, when applicable, the selected local skill.
3. the supporting documents in `.docs/` when more context is needed.
4. the conventions already present in the code before introducing new ones.

if two sources contradict each other, report the contradiction and apply the higher-priority one. never invent requirements, dependencies, commands or architecture decisions the repository does not contain yet.

### MANDATORY SKILL PROTOCOL

before starting any task, always check `.docs/skills/` for the local skills available.

1. list the `.docs/skills/*/SKILL.md` files.
2. compare the request with the `description` field of each skill.
3. read every applicable `SKILL.md` from start to end before modifying files or running actions for the task.
4. resolve relative paths from the skill's directory and read the references it marks as mandatory.
5. apply all of the skill's instructions as long as they are compatible with the request and with this document.
6. if no skill applies, continue with these rules and the repository conventions.

remembering a skill from another session is not enough: always read the versioned copy inside `.docs/skills/`, which is the current local source.

| path | main use |
|---|---|
| `.docs/skills/frontend-design/SKILL.md` | building web pages, components and interfaces with a distinctive visual direction and production quality. |
| `.docs/skills/impeccable/SKILL.md` | designing, redesigning, auditing, improving, accessibility, performance, adapting and polishing interfaces. |
| `.docs/skills/shadcn/SKILL.md` | installing, finding, composing, customizing and debugging `shadcn/ui` components. |
| `.docs/skills/vercel-composition-patterns/SKILL.md` | scalable react component architecture and composition, especially with too many boolean props or an inflexible api. |
| `.docs/skills/vercel-react-best-practices/SKILL.md` | writing, reviewing and refactoring react with attention to performance, loading, rendering and bundle size. |
| `.docs/skills/vercel-react-view-transitions/SKILL.md` | view transitions, animated navigation, shared elements and state changes in react. |
| `.docs/skills/web-design-guidelines/SKILL.md` | interface, user-experience and accessibility review against the web guidelines the skill names. |
| `.docs/skills/writing-guidelines/SKILL.md` | reviewing documentation, tone, clarity and writing quality. |

the react, `shadcn/ui` and web-design skills do not apply to the xml android interface. `impeccable` does apply to the app's design, adapting its css rules to android resources, and `writing-guidelines` applies to documentation, always subordinate to the markdown rules of this document. the skills are third-party material versioned in the repo; their licences are pending review (see `.docs/repo-audit-and-fix.md`).

---

## PROJECT OVERVIEW

| property | value |
|----------|-------|
| **application id / namespace** | `app.ourmeat` (sic, with `t`; kotlin code lives in package `ourmeal.app`) |
| **version** | `versionName` `1.0`, `versionCode` 1 (`android-app/app/build.gradle.kts`) |
| **language** | kotlin `1.9.0` |
| **min sdk** | 34 (android 14) |
| **target / compile sdk** | 35 (android 15) |
| **java compatibility** | 17 (`jvmTarget = "17"`) |
| **agp / gradle** | `8.6.0` / `8.7` (wrapper) |
| **ui language** | spanish only (`res/values/strings.xml`, no other locales) |

single-module android project (`:app`, root project name `ourmeal`) inside `android-app/`. the web distributes betas named `ourmeal-beta-1.1.apk` to `ourmeal-beta-1.3.apk` (repo `ourmeal-webpage`), but all three report `versionName 1.0` / `versionCode 1`; there are no git tags or github releases yet.

what the app does, according to the current code:

- plan lunch and dinner for each day of the week, move between weeks and pick a date in the calendar (weeks start on monday, iso weeks).
- show the week's planning progress and save menu changes automatically, in the background.
- suggest dishes already planned while typing, hide suggestions with undo, and warn, without blocking, when a dish repeats in the week or was on the menu in the last 13 days.
- prepare shopping from the week's menu: group planned dishes, propose the ingredients the user wrote before for each dish, review them and add them to a new or existing list without duplicating products.
- create and delete shopping lists, with undo.
- add, check and delete products in each list, with duplicate detection (ignoring case and accents) and undo; the form stays open to add several in a row, and a product is deleted without a confirmation dialog.
- learn the shopping route from the order in which products are checked and sort pending items by it, with a switch back to list order and an option to forget what was learned, with undo.
- share a list as text, in the order shown, to print, save or send it, or as a paper-note image with the app's identity and some products tilted at random (`FileProvider` over `cacheDir/shared/`).
- share the visible week's menu as text or as an image (`FileProvider` over `cacheDir/shared/`), copy a day or the previous week, and clear a day or the week, with undo.
- rename lists and products from their `⋮` menu or with a long press, and uncheck all, remove bought products or duplicate a list, with undo; bulk changes never teach the shopping route.
- write an optional price per product in euro cents, remember the last price of each product for later lists and show the list's estimated total with how many products have no price; prices are only shared, as text or in the image, when the user picks an option `con precios`.
- keep every trip to the shop in `Mis compras` (the `Compras` section), with its date, list, products, duration and noted spend, even after the list is deleted, and repeat any trip as a new pending list with one tap and undo.
- show today's lunch and dinner in the `Menú de hoy` home screen widget, which opens the menu on today; it needs no permission and sends no notification.
- change the app in `Ajustes`, opened from the gear in the menu header: how text is drawn (normal, lower case or upper case), theme (the one of the phone, light or dark), dish suggestions, repeat warnings, bringing back hidden dishes, keeping the screen on while a list is open, clearing remembered purchases, prices and ingredients, with confirmation and undo, and resetting the settings.

proposed features not implemented yet are specified in `.docs/new-features/`; never present them as existing until they are implemented and verified. main audience: families, couples, people organizing their diet and anyone replacing paper lists with a tidier flow.

---

## TECHNOLOGY STACK

### CORE
- **kotlin** with coroutines through `lifecycleScope` (`androidx.lifecycle:lifecycle-runtime-ktx`) for background reads and writes.
- **androidx**: core ktx, appcompat (day and night themes), activity (`enableEdgeToEdge`).
- **material components** (`com.google.android.material:material` 1.12.0): buttons, cards, fields, dialogs, snackbars, `MaterialDatePicker`.
- **xml views with view binding**; no jetpack compose.

### DATA & STORAGE
- **json files in `filesDir`**, written with `AtomicFile` and **gson 2.10.1**: `user_lists.json`, `meal_plans.json`, `dish_suggestions.json`, `dish_ingredients.json`, `shopping_route.json`, `purchase_history.json` (last 100 trips), `product_prices.json` (last 500 remembered prices) and `app_settings.json` (choices of `Ajustes`). new files go through `JsonDocument`.
- persistence operations are serialized with a process-wide shared lock so read-modify-write stays atomic across activities.
- a damaged file is never overwritten: managers report a read failure and the screen keeps working without writing.

### ARCHITECTURE PATTERNS
- simple model-view-controller split: pure models in `model/`, persistence and adapters in `controller/`, one activity per screen.
- no dependency injection framework, no room, no viewmodel layer.

### UNUSED CATALOG ENTRIES
- `gradle/libs.versions.toml` also defines `androidx-constraintlayout`, `androidx-material3-android` and `androidx-material3-desktop`; the module does not use them.

---

## PROJECT STRUCTURE

```
ourmeal-app/
├── android-app/                     # gradle project (root name "ourmeal")
│   ├── build.gradle.kts / settings.gradle.kts / gradle.properties
│   ├── gradle/libs.versions.toml    # version catalog
│   ├── gradlew, gradlew.bat, gradle/wrapper/   # gradle 8.7 wrapper (jar versioned)
│   ├── .idea/                       # versioned ide config, workspace.xml included (see security)
│   └── app/
│       ├── build.gradle.kts         # namespace/applicationId, sdk levels, versionName/versionCode
│       ├── proguard-rules.pro       # default; minify is off
│       └── src/
│           ├── main/
│           │   ├── AndroidManifest.xml   # 6 activities, today widget receiver, file provider, no permissions, allowBackup=true
│           │   ├── assets/licenses/      # OFL texts of bricolage grotesque and source sans 3
│           │   ├── java/ourmeal/app/
│           │   │   ├── MainActivity.kt         # weekly menu board, launcher entry point
│           │   │   ├── MainNavigation.kt       # sections bar or rail shared by the menu, lists and purchases
│           │   │   ├── MealSuggestions.kt      # suggestion strip and repeat hint of one meal field
│           │   │   ├── MenuShoppingActivity.kt # turns a week's dishes into list products
│           │   │   ├── ListActivity.kt         # shopping lists
│           │   │   ├── ListDetailActivity.kt   # products of a list, sorted by the learned route, with prices
│           │   │   ├── PurchaseHistoryActivity.kt # "Mis compras": past trips, repeat one as a new list
│           │   │   ├── PurchaseLog.kt          # writes what is marked in a list to the purchase history
│           │   │   ├── SettingsActivity.kt     # settings: appearance, menu, shopping and remembered data
│           │   │   ├── OurmealActivity.kt      # base of every screen: text case and settings changes
│           │   │   ├── AppPreferences.kt       # the settings in memory, saved and applied in order
│           │   │   ├── TextCaseViews.kt        # draws every text in the chosen case
│           │   │   ├── SlideSelector.kt        # exclusive options with a sliding mark, tapped or dragged
│           │   │   ├── ThemeMode.kt            # hands the chosen theme to the system
│           │   │   ├── PriceForm.kt            # price form of a product: parsing, errors, remove
│           │   │   ├── TodayMenuWidget.kt      # home screen widget with today's menu, midnight refresh
│           │   │   ├── OurmealDialogs.kt       # name forms (create, rename, duplicate): keyboard, validation, single submit, compact form in short windows
│           │   │   ├── Sharing.kt              # share intents, cached images and the off-screen menu image
│           │   │   ├── ListImage.kt            # off-screen paper-note image of a shopping list
│           │   │   ├── ScreenUi.kt             # loading, empty and error panels
│           │   │   ├── UiFeedback.kt           # themed snackbars
│           │   │   ├── UiMotion.kt             # short transitions and row slides honouring system animation settings
│           │   │   ├── ScreenInsets.kt         # system bars that follow the theme, cutouts and keyboard insets
│           │   │   ├── controller/
│           │   │   │   ├── DataManager.kt           # user_lists.json, merge of menu products
│           │   │   │   ├── MealDataManager.kt       # meal_plans.json
│           │   │   │   ├── DishSuggestionManager.kt # dish_suggestions.json (hidden dishes)
│           │   │   │   ├── DishMemoryManager.kt     # dish_ingredients.json
│           │   │   │   ├── ShoppingRouteManager.kt  # shopping_route.json
│           │   │   │   ├── JsonDocument.kt          # safe read and atomic write of one json file, per-file lock
│           │   │   │   ├── PurchaseHistoryManager.kt / ProductPriceManager.kt  # purchase_history.json, product_prices.json
│           │   │   │   ├── AppSettingsManager.kt    # app_settings.json
│           │   │   │   ├── ListAdapter.kt / ItemAdapter.kt / PurchaseTripAdapter.kt  # DiffUtil, stable ids
│           │   │   └── model/                  # pure kotlin, no android dependencies
│           │   │       ├── UserList.kt, ListItem.kt, AppData.kt     # lists
│           │   │       ├── WeeklyMeals.kt, Meal.kt, MealSlot.kt     # menu (COMIDA | CENA)
│           │   │       ├── WeekUtils.kt                             # iso weeks, isValidWeekId()
│           │   │       ├── TextNormalizer.kt                        # normalizeName(), matchKey()
│           │   │       ├── DishHistory.kt, SuggestionSettings.kt    # suggestions and repeat warning
│           │   │       ├── MenuDish.kt, DishMemory.kt, ShoppingDraft.kt, ShoppingMerge.kt  # shopping from the menu
│           │   │       ├── MenuEditing.kt, MenuShare.kt             # copy/clear the menu and its shared text
│           │   │       ├── ListShare.kt                             # rows of the list image and their random tilts
│           │   │       ├── ListReuse.kt                             # rename, bulk uncheck, remove bought, undo
│           │   │       ├── ItemPrice.kt, PurchaseHistory.kt         # prices in cents, remembered prices, trips
│           │   │       ├── TodayMenu.kt                             # lunch and dinner of one date
│           │   │       ├── AppSettings.kt                           # choices of the settings screen, TextCase
│           │   │       └── ShoppingRoute.kt                         # learned shopping route
│           │   └── res/        # color, drawable, font (variable ttf), layout + layout-w600dp-land, menu, values + values-night, values-w600dp, values-w600dp-land, values-h480dp, xml
│           ├── test/java/ourmeal/app/         # junit 4 unit tests of the models
│           └── androidTest/java/ourmeal/app/  # instrumented tests + AppDataSandbox rule
├── .docs/
│   ├── manager.md                   # entry point for git / github requests
│   ├── repo-audit-and-fix.md        # one-pass audit work file
│   ├── -github-guides/              # commit, pr/merge, release, changelog, branching guides
│   ├── guidelines/markdown-guidelines.md   # origin of the markdown rules below
│   ├── info-project/                # functional, technical and help context
│   ├── new-features/                # specs of proposed features
│   └── skills/                      # local third-party skills (mandatory protocol)
├── .vscode/settings.json, .freebuff/project-id   # versioned editor/tool files
├── PRODUCT.md                       # product context and design principles used by impeccable
├── changelog.md                     # bilingual changelog, source of truth
├── readme.md                        # public presentation (spanish)
├── license.md                       # non-commercial licence (spanish only)
├── agents.md / claude.md
└── .gitignore
```

the temporary website (`project-web/`) was removed from this repository (see `changelog.md`); the website now lives in its own repo, `ourmeal-webpage`. never reintroduce a web implementation here unless explicitly asked.

when a task needs more detail, read: `.docs/info-project/informacion-general.md` (purpose, audience, features), `.docs/info-project/informacion-tecnica.md` (android technical setup; if it contradicts the gradle files, the gradle files win), `.docs/info-project/informacion-ayuda.md` (user journeys, developer onboarding), `.docs/new-features/`, `PRODUCT.md`, `.docs/guidelines/markdown-guidelines.md` and, for the git workflow, `.docs/manager.md` and `.docs/-github-guides/`. these sources extend the context, but the rules consolidated here must be applicable without reading them first.

---

## BUILD / RUN / TEST COMMANDS

all commands run from `android-app/` (jdk 17 or newer, as required by agp 8.6).

```bash
# debug apk
./gradlew assembleDebug

# release apk (unsigned unless a signing config is added; minify is off)
./gradlew assembleRelease

# unit tests (jvm, junit 4)
./gradlew testDebugUnitTest

# android lint
./gradlew lintDebug

# instrumented tests (needs an emulator or device)
./gradlew connectedDebugAndroidTest

# clean
./gradlew clean
```

### BUILD CONFIGURATION NOTES
- `viewBinding = true`; no `buildConfig`, no product flavors.
- `release` uses `isMinifyEnabled = false` with the default proguard file.
- there is no signing config in `build.gradle.kts`: release signing is done outside the build files (`TODO(owner)`: document how the published betas are signed).
- there is no ci (`.github/workflows/` does not exist), no ktlint/detekt and no dependabot/renovate: dependencies are updated by hand in `gradle/libs.versions.toml`.
- `local.properties` is not versioned and must never be.

---

## CODE STYLE GUIDELINES

### DEVELOPMENT PRINCIPLES
- inspect the repository state and the related files before editing.
- keep changes limited to the request and preserve unrelated work by others.
- reuse the existing identity, resources and conventions while they are still valid.
- do not add libraries, external services or a framework without a concrete need.
- keep a clear structure, components with narrow responsibilities and descriptive names.
- avoid duplication, dead code, misleading placeholders and content claiming features that do not exist.
- do not modify binaries, historical resources or legal information without an explicit request.
- keep paths, commands, file names, identifiers and apis with their literal spelling.
- update the affected documentation when structure, commands, requirements or public behaviour change.

### KOTLIN AND RESOURCES
- 2-space indentation in kotlin and gradle files (as in the existing code); `kotlin.code.style=official`.
- kdoc and comments in english (a few old comments in `UserList.kt` are in spanish).
- every user-facing text goes to `res/values/strings.xml` (spanish), with plurals and accessible descriptions.
- read and write data off the main thread; never block the ui thread with file i/o.
- adapters use `DiffUtil` and stable ids; buttons are `MaterialButton`, not styled `TextView`s.
- type scale and sizes live in `res/values/dimens.xml` (variants in `res/values-w600dp-land/`); fonts are the variable `bricolage_grotesque_display`, `bricolage_grotesque` and `source_sans_3` families in `res/font/`. material 3 inherits a `fontFamily` that overrides brand fonts: always go through the `TextAppearance.Ourmeal.*` styles.

### DESIGN, EXPERIENCE AND ACCESSIBILITY
for any visual work, load the applicable skills from `.docs/skills/` first and follow their mandatory checks.

- design from ourmeal's context and existing visual system (`res/values/colors.xml`, `res/values-night/colors.xml`, `res/values/themes.xml`); avoid generic or off-brand interfaces.
- use native android and material controls, screen headings with `android:accessibilityHeading` and texts in `res/values/strings.xml`.
- guarantee full navigation with talkback and a physical keyboard, visible focus, useful `contentDescription`s and decorative icons hidden from accessibility.
- meet at least wcag 2.2 level aa, including `4.5:1` contrast for normal text and `3:1` for large text and component outlines.
- keep touch targets of at least `48dp` and support enlarged font sizes, landscape and narrow screens without losing information.
- respect the system animation setting (`ValueAnimator.areAnimatorsEnabled()`, as in `UiMotion.kt`) and never rely on animation to communicate state.
- avoid layout jumps and unnecessarily heavy resources.
- check loading, empty, error, interaction and long-content states when applicable.
- never claim an action downloads, saves, syncs or sends information unless that behaviour is implemented and verified.

### MARKDOWN RULES
these rules apply to every `.md` file created or modified in the repository (origin: `.docs/guidelines/markdown-guidelines.md`).

- all content is written in lowercase and keeps the necessary spelling accents. this includes paragraphs, list items, cells, quotes and notes.
- all titles and headings are written in uppercase and without accents, whatever their level.
- the first letter of each sentence stays lowercase, also after a full stop.
- acronyms, proper names and brands are lowercase in content and uppercase in titles.
- the `ñ` is kept: `diseño` in content and `DISEÑO` in a title.
- leave a blank line after each heading and before and after lists, tables, quotes and code blocks.
- use semantic, clean, github-compatible markdown; markdown-compatible html is allowed when it adds structure or presentation without hurting accessibility.
- links need descriptive text, and tables are reserved for data that benefits from tabular comparison.
- literal exceptions: formatting never alters code blocks, inline code, commands, paths, urls, file names, identifiers, branches, tags or labels. if a title contains code in backticks, that fragment keeps its literal spelling.
- `license.md` keeps the full meaning and scope of the legal text: it is never summarized or reworded. its content uses lowercase and accents, and its headings follow the general rule.
- exception for the git workflow files: `.docs/manager.md`, `.docs/-github-guides/` and the guidelines digest at the end of this file and of `claude.md` are written without accents, like every commit, pr and release text they produce.

```md
## ARQUITECTURA Y DISEÑO

el módulo `android-app/` contiene la aplicación android.
```

---

## TESTING STRATEGY

| type | location | runner | libraries |
|------|----------|--------|-----------|
| unit tests | `android-app/app/src/test/java/ourmeal/app/` | jvm (junit 4.13.2) | junit only |
| instrumented | `android-app/app/src/androidTest/java/ourmeal/app/` | `AndroidJUnitRunner` | androidx junit 1.2.1, espresso 3.6.1 |

### COVERAGE
- **unit:** `AppSettingsTest`, `DishHistoryTest` (dish records, habitual suggestions), `DishMemoryTest`, `ItemPriceTest`, `MenuDishTest`, `ModelTest` (`UserList`, `WeeklyMeals`), `PurchaseHistoryTest`, `RememberedDataTest`, `ShoppingDraftTest`, `ShoppingMergeTest`, `ShoppingRouteTest`, `SuggestionSettingsTest`, `TodayMenuTest`, `WeekUtilsTest`.
- **instrumented:** `CreationFormTest` (empty names not submitted, draft survives recreation), `MarkedOrderTest` (marked products move at once), `SystemThemeTest` (theme follows the system, state kept, same shared images), `ThemeSettingsTest` (picked theme applied, remembered and restored), `AppSettingsFlowTest` (text case, screen on, reset, clearing and undo), `PopupTextCaseTest` (menus, dialogs, calendar and snackbars in the chosen case), `MainNavigationTest` (section changes, back, writes that survive leaving), `ItemPriceFlowTest`, `MealSuggestionsTest`, `MenuShoppingTest`, `PurchaseHistoryFlowTest`, `ShoppingRouteOrderTest`, `TodayMenuWidgetTest` (what the widget opens), `ExampleInstrumentedTest` (real `applicationId` `app.ourmeat`). how the widget is drawn by a launcher is checked by hand.
- instrumented tests that read or write app data must use the `AppDataSandbox` rule, which moves the device's files aside and restores them at the end.
- the instrumented tests avoid espresso input injection, which is incompatible with api 37; real touch, keyboard and scrolling are covered by manual emulator checks.

### VERIFYING WORK
before considering a task finished:

1. run from `android-app/` the available checks: `./gradlew testDebugUnitTest`, `./gradlew lintDebug` and `./gradlew assembleDebug`, plus `./gradlew connectedDebugAndroidTest` when an emulator or device is connected.
2. test the affected flow and its relevant states instead of only checking that it compiles.
3. review the interface in portrait and landscape, with an enlarged font size, when there are visual changes.
4. check basic accessibility with talkback, physical keyboard, focus, accessible names and contrast.
5. review `git diff --check` and the final diff to catch whitespace, accidental files or out-of-scope changes.
6. state clearly what was validated and what could not be validated.

---

## KEY ARCHITECTURAL DECISIONS

### 1. LOCAL JSON FILES INSTEAD OF A DATABASE
each feature owns one json file in `filesDir`, written atomically with `AtomicFile` under a shared lock. the format of `meal_plans.json` is stable: the dish history is built by reading every saved week in one load, without changing the format.

### 2. A DAMAGED FILE IS NEVER OVERWRITTEN
`DishSuggestionManager`, `DishMemoryManager`, `ShoppingRouteManager` and the `JsonDocument` managers (`PurchaseHistoryManager`, `ProductPriceManager`, `AppSettingsManager`) return an empty value when the file does not exist and fail (ioexception / null / false) when it cannot be read; the screen then disables the dependent feature instead of writing over data the user may still need.

### 3. LIGHT AND DARK THEMES
`Theme.Ourmeal` (based on `Theme.Material3.DayNight.NoActionBar`) follows the system unless the user picks light or dark in `SettingsActivity`; there is no dynamic color. light and shared colors live in `res/values/colors.xml`, dark ones in `res/values-night/colors.xml`.

- fills and text have separate colors: `brand` and `sage` only fill; orange or green text, icons and borders use `brand_text` and `sage_text`; content over `brand` uses `on_brand`.
- `brand_outline` and `list_card_outline` are borders that only show in light; they are transparent in dark.
- shared images always use the dark configuration (`UI_MODE_NIGHT_YES`), and the widget sets its colors by resource so the launcher can switch them.
- the choice is stored in `app_settings.json` and applied with `UiModeManager.setApplicationNightMode()`: the system keeps it, also for the launch screen, so nothing is read before drawing. `MainActivity` applies it again on opening, for data restored on a new phone.
- the widget is drawn by the launcher, so it always follows the phone and not the choice.

#### TEXT CASE
- the case only changes how text is drawn: stored names, comparisons, accessible descriptions and everything shared keep what the user wrote.
- `TextCaseFactory`, installed by `OurmealActivity`, gives each inflated `TextView` a transformation. dialogs, menus and snackbars inherit it, so new screens must extend `OurmealActivity` and set original text.
- material draws chips, floating labels and field errors without a `TextView` of the app: use `inAppCase()` for the first two and `showError()` for errors.
- a text that shows a case instead of following it, like the options of the selector, has `android:tag="own_case"`.
- images to share are inflated with `SharedImageContext`, which skips the case; the widget converts its own texts.
- the first screen of the process is not drawn until `AppPreferences` has read the file, off the main thread, so no text changes in sight.

#### SECTIONS AND MARKED PRODUCTS
- `MainNavigation` adds the bar, or the rail from 600 dp, to the three section activities. the back stack is the menu alone or the menu and one section. list detail and shopping preparation have no bar.
- a section can close right after a tap, so its writes run in `NonCancellable + Dispatchers.IO`.
- in `ListDetailActivity`, a marked product is saved and slides to its place at once (`moveMarked()`), with no wait; keyboard and screen reader focus stay at the row it leaves.

### 4. TEXT COMPARISON
`normalizeName()` trims and collapses spaces; `matchKey()` compares ignoring case, accents and spacing while keeping `ñ`. duplicate detection (manual and from the menu) and suggestions both use it.

### 5. LEARNED SHOPPING ROUTE
`ShoppingRoute` learns from the order in which products are checked; trips under three products or two minutes are discarded so products checked at home are not learned. pending items are sorted by the route, bought ones go last, and there are no aisles or categories to configure.

### 6. SUGGESTIONS NEVER BLOCK
repeat warnings (same week or last 13 days) are hints under each dish; the user can always repeat a dish. hidden dishes come back when the user types them again.

### 7. PURCHASE HISTORY AND PRICES
a trip is the products marked in one list, closed after the same 45-minute gap as the route. unlike the route, a short trip still counts, because products marked at home were bought all the same; bulk unchecks and removals never reach the history. prices are integer euro cents; a list shows its own price or else the remembered one, marked with `≈`.

### 8. TODAY WIDGET WITHOUT PERMISSIONS
the widget never writes data. it is refreshed after each save of the current week, when the app opens, on clock, time zone and locale changes and by an inexact, non-waking alarm after midnight, so no exact-alarm or boot permission is needed. the midnight refresh on a real device is checked by hand.

---

## SECURITY CONSIDERATIONS

### PERMISSIONS
the manifest declares **no permissions** (no `INTERNET`): nothing leaves the device and there is no telemetry or account. the `TodayMenuWidget` receiver is not exported: only the system delivers its widget, alarm, time and locale broadcasts. a non-exported `FileProvider` exposes only `cacheDir/shared/` (`res/xml/shared_files.xml`), and only to the app the user picks when sharing the menu or a list as an image; user data in `filesDir` is never exposed.

### BACKUP POLICY
`android:allowBackup="true"` with the template `backup_rules.xml` and `data_extraction_rules.xml`: the json files are included in android backups and device transfer. any change here affects privacy and must be documented (`TODO(owner)`: there is no privacy policy yet).

### SECRETS AND LOCAL FILES
- never include secrets, credentials, tokens, keys, personal information or real user data.
- `android-app/.idea/workspace.xml` is versioned and contains local machine paths (including where the signing keystore lives, not the key itself): never add more local data to it and do not commit it as part of other changes. pending decision in `.docs/repo-audit-and-fix.md`.
- `local.properties`, keystores and apk files must never be versioned.

### INPUT AND DATA HANDLING
- validate and normalize every user input; avoid unsanitized html, unsafe urls, unnecessary permissions and dependencies.
- never log sensitive data or add telemetry without consent and documentation.
- report vulnerabilities privately to the author (`contacto@rezzt.dev`), never in public issues with exploitable details. the repository has no `security.md` yet.
- never build, sign or publish a release apk without explicit instructions and verified provenance.

---

## COMMON TASKS FOR AGENTS

### ADDING A FEATURE THAT STORES DATA
1. add a pure model in `model/` with unit tests in `src/test/`.
2. add a manager in `controller/` that writes a new json file with `AtomicFile` under the shared lock and never overwrites a damaged file.
3. read and write from the activity through `lifecycleScope`, off the main thread.
4. cover the flow with an instrumented test that uses `AppDataSandbox`.
5. update `.docs/info-project/`, `agents.md`, `claude.md` (if the layout changes) and `changelog.md`.

### ADDING OR CHANGING A SCREEN
1. load the applicable skills (`impeccable`) and follow the design and accessibility rules above.
2. use view binding, `MaterialButton`, `TextAppearance.Ourmeal.*` styles and strings in `res/values/strings.xml`.
3. provide a `layout-w600dp-land` variant when the screen has one already (a low split-screen window uses the single-column layout), and check enlarged fonts.
4. declare new activities in `AndroidManifest.xml` with `android:exported="false"` unless they must be launchable.

### IMPLEMENTING A PROPOSED FEATURE
read its spec in `.docs/new-features/`, implement and verify it, then document it as existing only after it works.

---

## DEPLOYMENT NOTES

- the release apk is built with `./gradlew assembleRelease` from `android-app/`; it is not minified. output goes under `android-app/app/build/outputs/apk/`.
- `versionCode` and `versionName` live in `android-app/app/build.gradle.kts` (`defaultConfig`); `versionName` should match the `## [x.y.z]` changelog section and the `v<x.y.z>` tag, and `versionCode` must go up on every published build (today it is still `1`).
- betas are distributed today from the website repo `ourmeal-webpage` (`web/public/downloads/ourmeal-beta-<x.y>.apk`), not from github releases. renaming the apk or moving the download breaks that site.
- branch flow: work branches → `main` (only permanent branch) → tag `v<x.y.z>` + release, always with a merge commit.
- legal files: only `license.md` (non-commercial, spanish) and the font licences in `android-app/app/src/main/assets/licenses/`. a new dependency, icon, font, permission or stored data type must update `license.md` notices, add the corresponding licence text to `assets/licenses/` (lucide, used for the launcher icon, has none yet) and, once they exist, `privacy.md`, `NOTICE` and `THIRD_PARTY_LICENSES.md`.
- all of the repository is subject to `license.md`; commercial use requires the author's prior written permission.

---

## ADDITIONAL ENTRY-POINT CONVENTIONS

## OURMEAL — CLAUDE.MD

> this file exists so any ai agent always has the git workflow rules of ourmeal at
> hand. for the project rules (order of precedence, mandatory skill protocol,
> markdown rules, accessibility, verification), the architecture, the tech stack and
> the build commands, see [`agents.md`](./agents.md): those rules are mandatory too
> and are not repeated here. this file only carries the commit / pr / merge /
> release conventions.
>
> **when the user asks for a commit, pr, merge or release title/description,
> follow the section below first. never add ai attribution of any kind.**
>
> repository layout: `changelog.md`, `license.md`, `readme.md`, `PRODUCT.md`,
> `agents.md` and `claude.md` live at the root; the android project lives in
> `android-app/` (module `android-app/app/`). there are no community files
> (`security.md`, `contributing.md`, `code_of_conduct.md`) and no `.github/` folder
> yet. `.docs/` is versioned: `.docs/manager.md` and `.docs/-github-guides/` (git
> workflow), `.docs/repo-audit-and-fix.md` (audit work file),
> `.docs/guidelines/markdown-guidelines.md`, `.docs/info-project/`,
> `.docs/new-features/` and `.docs/skills/`.

## COMMIT, PR, MERGE & RELEASE GUIDELINES

read `.docs/manager.md` first, then the selected guide in `.docs/-github-guides/`. these files are versioned; this digest also works without opening them.

| request | guide |
| --- | --- |
| commit title, body and changelog | `commit-guide.md`, `changelog-guide.md` |
| pull request or merge | `pr-merge-guide.md`, `branching-guide.md` |
| version and release | `release-guide.md`, `changelog-guide.md` |
| permissions and sensitive data | `agent-rules.md` |

- inspect `git status`, both diffs and recent history before describing changes
- use `<prefix> | <imperative summary>` with `update`, `fix`, `hotfix`, `changes` or `changelog`; keep titles within 72 characters
- write commit bodies as 2 to 6 markdown bullets, one logical change per line, with literal paths in backticks
- never add authorship footers, automated attribution, signatures or generation notices; preserve the configured git identity
- update `changelog.md` under `## SIN PUBLICAR / UNRELEASED` in matching `### CASTELLANO` and `### ENGLISH` sections
- use the existing changelog category vocabulary and preserve language parity; describe only changes in the actual diff
- summarize pull requests in 1 to 3 bullets per category and language, at most 110 characters per bullet
- documentation and repository-management work targets `main`; the remote default is `main`; do not silently promote development work to the default branch
- the authorization for a requested action remains valid throughout that task; creating a pull request includes pushing its branch, but does not authorize merging or publishing
- use merge commits when a merge is requested; never force-push, rewrite published history or remove branches without an explicit instruction
- releases use the approved version and an immutable tag on the verified release commit, with english notes from the closed changelog; do not create a release for documentation work
- deliver requested titles, bodies and changelog fragments in separate code blocks; report executed actions with their commit hash or pull request link
