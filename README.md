# Health Buddy

**An offline-first Android wellness companion** for calorie & Indian meal tracking, gym workouts & attendance, daily skincare checklists, supplements, live AI voice & meal coaching, and Health Connect steps — built in native **Kotlin + Jetpack Compose** with the **`HB Ribbon` logo**, **`Buddy` mascot**, **painted 3D icons**, and R8 optimization (**3.9 MB APK**).

[![Latest Release](https://img.shields.io/github/v/release/Zeuta86/health-buddy?label=Download%20APK&color=2571BC)](https://github.com/Zeuta86/health-buddy/releases/latest)
[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026–35)-3DDC84?logo=android&logoColor=white)](https://github.com/Zeuta86/health-buddy/releases/latest)
[![APK Size](https://img.shields.io/badge/APK%20Size-3.9%20MB%20(R8)-FFB703)](https://github.com/Zeuta86/health-buddy/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)

> **Live Website:** [zeuta86.github.io/health-buddy](https://zeuta86.github.io/health-buddy/) · **Download APK:** [Health Buddy v3.3.0](https://github.com/Zeuta86/health-buddy/releases/latest) — *(formerly FitFuel; keeps the same package ID so upgrades preserve all your local data!)*

---

## Navigation & Design

- **Single Floating Pill Bottom Nav** — one clean Instagram-style floating dock across the app with zero clutter or duplicate top bars: **Home**, **Train**, elevated **AI + Camera Orb** (unifying Chat + Meal/Barcode scan), **Wellness** (`Skin | Supps | Bowls`), and **Profile** (live custom photo or preloaded avatar).
- **Custom Profile & Avatars** — choose your own display name and upload a gallery photo (stored locally offline) or pick from **8 preloaded Coastal avatars** (*Wave, Sunny, Panda, Kitty, Lifter, Star, Spark, Initial*).
- **Coastal Sunny Design System** — exact sunlit coastal palette (`#8ECAE6` Light Blue · `#FFB703` Sunny Yellow · `#2571BC` Sky Blue · `#003060` Ocean Blue), handcrafted 3D glossy duotone icons & WebP enamel reward badges, and a tiled icon doodle wallpaper inside **Health Buddy AI**.
- **6 Curated Color Palettes** — *Coastal Sunny* (default), *Matcha Cream*, *Blush Berry*, *Espresso Sage*, *Electric Lime*, and *Ocean Mint* (switch anytime in **Profile → Settings**).

---

## Features

### Today — Nutrition, Macros & Steps
- **Calorie Ring & Macro Bars** — live protein, carbs, and fat progress with macro-split balance and editable daily goals.
- **Indian Homemade Foods & Barcode Scanner** — scan packaged foods via Google Play Services Code Scanner (Open Food Facts + India mirror, automatic `kJ → kcal` handling, Nutri-Score, NOVA group, allergens, and name search fallback) or search USDA FoodData Central and homemade dishes measured per gram and per katori.
- **Free-Text Meal Logging** — describe meals naturally; numbers and macro totals are always computed locally from SQLite.
- **Real Step Sync** — connects to **Google Fit / Samsung Health / Fitbit** via **Android Health Connect** (`connect-client:1.1.0`) with hardware pedometer fallback, daily distance, calorie burn estimate, and streak counter.
- **Meal Board** — Breakfast, Lunch, Dinner, and Snack bento cards with date switching.

### Train — Workouts & Gym Sessions
- **Segmented Sub-Tabs (`Routines | Sessions`)** keeping the top navbar clean at five items.
- **Routines Studio** — starter *Push / Pull / Leg Day* routines, custom routine builder, live set/rep/weight (`kg`) logger with previous-best hints, and a floating **Rest Timer** that persists across sections.
- **Gym Sessions & Attendance Tab** — 1-tap **Check in Gym Visit** button (with undo), **This Month**, **Last 7 Days**, **Gym Streak**, and **Best Streak** stat tiles, plus an **interactive monthly calendar heatmap** distinguishing logged workouts from quick check-ins. Tap any past or current day to toggle attendance.
- **Open Exercise Library** — local import adapters for **RepDB**, **MoveKit** (JSON/CSV), and optional self-hosted **ExerciseDB** schema with zero runtime rate limits.

### Skin — Simple Daily AM / PM Checklist
- **Daily Check-off Routine** — morning/night segmented toggle, circular completion checkboxes, strikethrough styling, and animated progress bars.
- **1-Tap Starter Templates** — *Simple 3-Step*, *Glow & Clarity*, and *Acne Care* for instant setup.
- **Quick-Add Chips** (*Cleanser*, *Vitamin C*, *Niacinamide*, *Retinol*, *Salicylic Acid*, *Glycolic Acid*, *Moisturizer*, *SPF 50*), **Camera Barcode Scan** (Open Beauty Facts), or **Type / Paste** ingredients.
- **Daily Skin Check-in** — quick mood chips (`Calm`, `Dry`, `Oily`, `Breakout`, `Redness`).
- **Active Clash Checks** — 11 curated active-ingredient rules flag harsh layering combinations in plain English, alongside an Ingredient Guide and a calm dermatologist notice.

### Supps — Daily Checklist & Reference Guides
- **Morning / With Meal / Night Checklist** — 1-tap check-offs, daily completion bar, and quick-add presets.
- **8 Built-in Offline Reference Guides** — instant summaries for *Vitamin D*, *Magnesium*, *Creatine*, *Omega-3*, *Vitamin B12*, *Iron*, *Zinc*, and *Calcium*, plus live **NIH ODS Fact Sheet** caching and **DSLD** reference support.
- **Q&A Log** — grounded strictly in cached NIH sources and your logged stack (with 1-tap delete).

### Trends — Progress & Personal Records
- **2×2 KPI Bento Grid** — current weight, 7-day average calories, 7-day steps, and top PR.
- **Interactive Charts** — body weight trend line, 7-day steps & calorie bar charts, and per-exercise weight progression.
- **Personal Records** — automatic best weight and estimated 1RM (Epley formula) across logged workouts.

### Wellness Hub (Hydration, Sleep & Indian Meal Bowls)
- **Daily Wellness Score** combining meals, water, steps, and sleep/supplements.
- **Water Intake Tracker** (`-250 / +250 / +500 ml`) and **Last Night's Sleep** check-in (`±0.5h`).
- **10 Curated 1-Tap Indian Meal Bowls** — *Dal Tadka + Rice + Curd*, *Paneer Bhurji + Phulkas*, *Chicken Tikka Rice Bowl*, *Kanda Poha + Eggs*, *Moong Dal Chillas*, *Soya Chunks*, *Sprouts Chaat*, *Whey Shake*, and more — logged with full macros in one tap.

---

## Privacy & Open Data

- **Offline-first & local storage:** meals, workouts, gym check-ins, steps, water, sleep, skincare routines, supplements, and weight logs stay privately on your device (SQLite + `SharedPreferences`).
- **No public API key UI:** optional developer keys (`GEMINI_API_KEY`, `USDA_FDC_API_KEY`, `EXERCISEDB_BASE_URL`) are injected at build time via `.env` or GitHub Actions Secrets — never exposed to end users.
- **Non-diagnostic notice:** nutrition, skincare, and supplement insights are for general wellness tracking and educational reference only — not medical advice.

### Open Data Attribution
- **USDA FoodData Central** (public domain)
- **Open Food Facts** & **Open Beauty Facts** (zero-key, ODbL)
- **RepDB Free Exercise Dataset** (repdb.app)
- **MoveKit Open Exercise Database**
- **ExerciseDB** self-hosted schema adapter (AGPL-3.0, optional)
- **NIH Office of Dietary Supplements (ODS)** Fact Sheets & **DSLD** (U.S. reference data)

---

## Build in the Cloud (GitHub Actions)

Health Buddy builds completely in the cloud via `.github/workflows/build-apk.yml` — no local Android SDK required.

1. Fork or push to a GitHub repository (`main`, `master`, or `feat/**`).
2. *(Optional)* Add signing secrets (`FITFUEL_KEYSTORE_BASE64`, `FITFUEL_KEYSTORE_PASSWORD`, `FITFUEL_KEY_ALIAS`, `FITFUEL_KEY_PASSWORD`) so updates install seamlessly over previous APKs.
3. *(Optional)* Add build-time API secrets (`GEMINI_API_KEY`, `USDA_FDC_API_KEY`, `EXERCISEDB_BASE_URL`) or copy `.env.example` → `.env` for local builds.
4. Open the **Actions** tab and download **`HealthBuddy-release-apk`** from the completed **Build Optimized Release APK** run.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language & UI | Kotlin `2.0.21` · Jetpack Compose (`compose-bom:2024.09.00`) · Material 3 |
| Storage | Local SQLite (`SQLiteOpenHelper`) + `SharedPreferences` |
| Integrations | Health Connect `1.1.0` · ML Kit Play Services Code Scanner `16.1.0` |
| Build & Optimization | AGP `8.9.1` · Gradle `8.11.1` · JDK `17` · R8 full-mode + resource shrinking |
| SDK Targets | `minSdk 26` · `targetSdk 35` · `compileSdk 36` |

## Versioning Note
Download pre-built signed APKs from the [Releases page](https://github.com/Zeuta86/health-buddy/releases). All releases from `v1.1.0` onward share the same persistent signing key and Android package ID (`com.fitfuel.app`), so upgrading from FitFuel to Health Buddy keeps all your saved data.
