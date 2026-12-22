# Screw Sort 3D (Android)

A premium **3D Screw & Bolt Sorting Puzzle Game** built natively with **Kotlin** and **Jetpack Compose**, featuring **1,000 unique solvable levels** across 6 difficulty tiers, metallic threaded bolts & bevelled hex nuts, spinning arc transfer animations, Dual Bolt Mode, Daily Challenges, Free Practice, local Room + DataStore persistence, procedural metallic audio & background music, and **Unity Ads** integration.

## Difficulty Progression (1,000 Levels)
- **Easy:** Levels 1–50
- **Normal:** Levels 51–150
- **Medium:** Levels 151–300
- **Hard:** Levels 301–500
- **Expert:** Levels 501–750
- **Master:** Levels 751–1000

## Unity Ads Configuration

The project is pre-configured with your Unity Ads IDs in `.env.example` and `app/build.gradle.kts` (with automatic fallback between `BP_` and standard placement names):
- **Game / App ID:** `800549560`
- **Banner Placement:** `BP_Banner_Android` (Home, Levels, and Settings screens — never during active gameplay)
- **Interstitial Placement:** `BP_Interstitial_Android` (every 4 completed levels)
- **Rewarded Placement:** `BP_Rewarded_Android` (`+Bolt`, extra hints, bonus coins)
- **Test Mode:** `false` (real ads; override to `true` only while testing)

To override these IDs in **`.env`** (local) or **GitHub Settings → Secrets and variables → Actions**, set:
- `UNITY_GAME_ID`
- `UNITY_BANNER_ID`
- `UNITY_INTERSTITIAL_ID`
- `UNITY_REWARDED_ID`
- `UNITY_TEST_MODE`

## Building an APK on GitHub

1. Push or upload this repository to GitHub.
2. Open the **Actions** tab and wait for **Build Android APK** to complete (or trigger **Run workflow**).
3. Download **ScrewSort3D-debug-apk** from the run's **Artifacts** section.
