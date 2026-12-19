# Color Sort Master – Water Puzzle (Android)

An Android Water Sort Puzzle game built with **Kotlin** and **Jetpack Compose**, featuring 550+ verified solvable levels, Dual Pour Mode, Daily Challenges, Free Practice, offline Room + DataStore persistence, procedural sound & music, and Google AdMob integration.

## Building an APK on GitHub (Automatic)

1. Push or upload this project to your GitHub repository.
2. Open the **Actions** tab in your GitHub repository.
3. Wait for the **Build Android APK** workflow to finish (or click **Run workflow**).
4. Download **ColorSortMaster-debug-apk** from the **Artifacts** section at the bottom of the workflow run.

## Configuring Your Own Google AdMob IDs

By default, `.env.example` uses Google's official **Test Ad IDs** so the app builds and shows test ads safely without policy violations.

To enable your own live AdMob ads:
- **Option A (GitHub Actions Secrets — Recommended):**
  In your GitHub repository, go to **Settings → Secrets and variables → Actions** and add:
  - `ADMOB_APP_ID`
  - `ADMOB_BANNER_ID`
  - `ADMOB_INTERSTITIAL_ID`
  - `ADMOB_REWARDED_ID`
- **Option B (Local Android Studio):**
  Copy `.env.example` to `.env` and replace the 4 AdMob IDs with your AdMob console IDs.

## Signed Release APK / Play Store AAB (Optional)

To also generate a signed Release APK and `.aab` bundle on GitHub Actions, add these GitHub Repository Secrets:
- `RELEASE_KEYSTORE_BASE64` (base64-encoded `.jks` file with key alias `upload`)
- `STORE_PASSWORD`
- `KEY_PASSWORD`
