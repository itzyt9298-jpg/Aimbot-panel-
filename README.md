# Capa Automático

**Developer:** XTS FxTatico  
**Tagline:** *AUTOMATE YOUR GAMEPLAY.*

Premium dark esports-inspired Android gaming macro controller built with Kotlin, Jetpack Compose, Material 3, Room, DataStore Preferences, and live Shizuku API verification (`13.1.5`).

## Build Configuration

- **AGP:** `9.1.1` (`gradle/libs.versions.toml`)
- **Gradle Wrapper:** `9.3.1`
- **Kotlin:** `2.4.21`
- **Compile / Target SDK:** `37` (`minSdk 24`)
- **Application ID:** `com.aistudio.capaautomatico.xtfkqz`

## Automatic Debug APK & GitHub Releases

The workflow at `.github/workflows/build-debug-apk.yml` automatically:

1. Confirms `gradle/libs.versions.toml` contains `agp = "9.1.1"`.
2. Sets up **JDK 21** and the **Android SDK** with license acceptance.
3. Restores `debug.keystore` from `debug.keystore.base64` (or generates a fallback debug keystore via `keytool` if missing).
4. Runs `./gradlew :app:assembleDebug`.
5. Uploads the renamed APK + SHA-256 checksum as a 30-day **Actions artifact**.
6. Publishes a **GitHub Release** with both files attached and generated release notes.

### Triggers

- **Push to `main`:** Publishes a prerelease tagged `v<versionName>-debug.<run_number>`.
- **Push a `v*` tag** (e.g., `git tag v1.0.0 && git push origin v1.0.0`): Publishes a full GitHub Release marked **Latest**.
- **Manual run:** Open **Actions → Build Debug APK & Publish Release → Run workflow** to specify an optional tag and prerelease flag.

### Required Repository Setting

In your GitHub repository, verify:

- **Settings → Actions → General → Workflow permissions** is set to **Read and write permissions** (the workflow also declares `permissions: contents: write`).

## Local Build

```bash
# Decode the debug keystore first (if debug.keystore is not present)
tr -d '\r\n' < debug.keystore.base64 | base64 -d > debug.keystore

# Build the debug APK
./gradlew :app:assembleDebug
```

Output APK location: `app/build/outputs/apk/debug/app-debug.apk`
