# FitFuel — Calorie Counter & Gym Workout Logger (Android)

Native **Kotlin + Jetpack Compose + SQLite** Android app using metric units (`kg`, `kcal`). Built to compile in the cloud via **GitHub Actions** so you don't need the Android SDK installed on your phone.

## Features
- **Nutrition Tracker**
  - Daily calorie ring (consumed / remaining vs. daily goal)
  - Protein, Carbs, and Fat macro progress bars
  - Date switcher (view/log previous days)
  - Grouped meal logging: Breakfast, Lunch, Dinner, Snacks
  - Quantity scaling in grams (`g`) or servings
  - Built-in food database + custom food creation & deletion
  - Editable daily calorie & macro goals
- **Gym Workout Logger**
  - Starter routines included (**Push Day**, **Pull Day**, **Leg Day**)
  - Create & delete custom routines
  - Live workout session logger with sets, reps, weight (`kg`), completion checkboxes, and previous best hint
  - Built-in **Rest Timer** floating bar (persists across tabs, with pause/resume, `+15s`, reset, dismiss)
  - Workout history with total sets & volume (`kg`)
- **Progress Tracking**
  - Body weight logging with interactive line trend chart
  - 7-day calorie intake bar chart with daily goal line
  - Exercise Personal Records (best weight & estimated 1RM via Epley formula)
  - Per-exercise weight/volume progression chart
- **Library**
  - Searchable Foods & Exercises databases with muscle group / category filters
  - Add or delete custom foods and custom exercises

## Build APK in the Cloud (GitHub Actions)
1. Create a new GitHub repository (public or private).
2. Push this `fitfuel/` folder as the repository root:
   ```bash
   cd /data/user/0/ai.antigem/files/home/projects/fitfuel
   git init -b main
   git add .
   git commit -m "Initial FitFuel Android app"
   git remote add origin https://github.com/<your-username>/<your-repo>.git
   git push -u origin main
   ```
3. Open the **Actions** tab on GitHub. The **Build FitFuel Android APK** workflow runs automatically (and can also be triggered manually via *Run workflow*).
4. Once it finishes, click the completed run and download **`FitFuel-debug-apk`** under **Artifacts**.
5. Unzip and install `app-debug.apk` on your Android phone.

## Tech Stack
- Kotlin `2.0.21` + Jetpack Compose (`compose-bom:2024.09.00`) + Material 3
- Local SQLite persistence (`SQLiteOpenHelper`) — works 100% offline
- AGP `8.7.3` · Gradle `8.9` · JDK `17` · `minSdk 26` · `targetSdk 35`
