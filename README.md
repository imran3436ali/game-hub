# Color Sort Master – Water Puzzle (Android)

An Android Water Sort Puzzle game built with **Kotlin** and **Jetpack Compose**, featuring 550+ verified solvable levels, Dual Pour Mode, Daily Challenges, Free Practice, offline Room + DataStore persistence, procedural sound & music, and **Unity Ads** integration.

## Unity Ads Configuration

The project is pre-configured with your Unity Ads IDs in `.env.example` and `app/build.gradle.kts`:
- **Game / App ID:** `800545940`
- **Banner Placement:** `BP_Banner_Android` (Home, Levels, and Settings screens)
- **Interstitial Placement:** `BP_Interstitial_Android` (between completed levels)
- **Rewarded Placement:** `BP_Rewarded_Android` (+Tube, bonus coins)

To override these IDs or enable/disable **Test Mode**:
- In **`.env`** (local builds) or **GitHub Settings → Secrets and variables → Actions**, set:
  - `UNITY_GAME_ID`
  - `UNITY_BANNER_ID`
  - `UNITY_INTERSTITIAL_ID`
  - `UNITY_REWARDED_ID`
  - `UNITY_TEST_MODE` (defaults to `true` so test ads load before Google Play release; set to `false` for live Play Store ads)

## Building an APK on GitHub (Automatic)

1. Push or upload this project to your GitHub repository.
2. Open the **Actions** tab in your GitHub repository.
3. Wait for the **Build Android APK** workflow to finish (or click **Run workflow**).
4. Download **ColorSortMaster-debug-apk** from the **Artifacts** section at the bottom of the workflow run.

## Signed Release APK / Play Store AAB (Optional)

To also generate a signed Release APK and `.aab` bundle on GitHub Actions, add these GitHub Repository Secrets:
- `RELEASE_KEYSTORE_BASE64` (base64-encoded `.jks` file with key alias `upload`)
- `STORE_PASSWORD`
- `KEY_PASSWORD`
