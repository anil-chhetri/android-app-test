# System Info

Android native system diagnostics application built with Kotlin, Jetpack Compose, and Clean Architecture + MVVM.

## Architecture

- **`domain/`**: Pure Kotlin models (`SystemInfo`, `SystemInfoItem`, `InfoCategory`), `SystemInfoRepository` interface, and use cases (`GetSystemInfoUseCase`, `RefreshSystemInfoUseCase`). Zero Android framework imports.
- **`data/`**: System API data sources (`DeviceDataSource`, `HardwareDataSource`, `StorageDataSource`, `DisplayDataSource`, `BatteryDataSource`, `SystemOsDataSource`, `NetworkDataSource`, `SensorDataSource`), `SystemInfoMapper`, and `SystemInfoRepositoryImpl`.
- **`presentation/`**: `MainActivity`, `MainViewModel` (`StateFlow`), `MainUiState`, and Jetpack Compose `SystemInfoScreen`.
- **`di/`**: `AppModule` constructor-injection container and `MainViewModelFactory`.

## Features

- **Device**: Model, Manufacturer, Brand, Product, Android Version, API Level, Build ID, Device ID / Serial (`N/A` if restricted).
- **Hardware**: CPU/SoC, Core Count, Architecture, Total/Available RAM, Internal & External Storage, Screen Resolution/Density/Size, Battery Level/Health/Temperature/Charging Status.
- **System**: Kernel Version, Bootloader, Uptime, Timezone, Locale, IPv4 Address, Wi-Fi MAC (`N/A` if restricted), Bluetooth Status.
- **Sensors**: Accelerometer, Gyroscope, Proximity, Light Sensor, Magnetometer, Barometer, Step Counter (`Yes` / `No`).
- **Network**: Network Type (`Wi-Fi` / `Mobile` / `No Connection`), Carrier Name, SIM Status.
- **Actions**: `Refresh` (1-second spinner + `"Refreshed"` toast + pull-to-refresh) and `Close` (immediate `finishAffinity()`).

## Build & Test

Ensure `debug.keystore` exists (decode from `debug.keystore.base64` or generate one with `keytool` if absent):

```bash
base64 -d debug.keystore.base64 > debug.keystore
# Or if debug.keystore.base64 is absent:
keytool -genkey -v -keystore debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
```

Run unit and Robolectric tests:

```bash
gradle :app:testDebugUnitTest
```

Build the APK:

```bash
gradle :app:assembleDebug
```

The generated APK is located at `app/build/outputs/apk/debug/app-debug.apk`. Every push to GitHub automatically runs the unit tests and produces `SystemInfo-v1.0.apk` via `.github/workflows/build-apk.yml`.

## Install APK

1. Download `SystemInfo-v1.0.apk` from the GitHub Actions workflow artifacts (or copy `app/build/outputs/apk/debug/app-debug.apk`).
2. Transfer the APK to an Android 7.0+ (API 24+) device and open it to install (or run `adb install -r SystemInfo-v1.0.apk`).

## Things to Remember When Creating an APK

When building or setting up CI/CD for an Android project generated in this environment, keep these pitfalls and solutions in mind:

1. **Use JDK 21 in Local & CI Environments**
   - *Issue encountered:* `:app:testDebugUnitTest` failed in GitHub Actions with `java.lang.UnsupportedOperationException at DefaultSdkProvider.java:170` when running under JDK 17.
   - *Why & Fix:* The project uses AGP 9.1 / Gradle 9.3.1 and Robolectric tests configured at `sdk = [36]` (Android 16), which requires **JDK 21** (even though app bytecode still targets Java 11 compatibility). Always configure CI (`actions/setup-java`) with `java-version: "21"`.

2. **Ensure `debug.keystore` Exists Before `assembleDebug`**
   - *Issue encountered:* `:app:validateSigningDebug` failed in CI because `debug.keystore` is listed in `.gitignore` and `debug.keystore.base64` may not be present in the pushed repository.
   - *Why & Fix:* `app/build.gradle.kts` signs debug builds using `${rootDir}/debug.keystore` (`alias = androiddebugkey`, `storePassword/keyPassword = android`). Decode `debug.keystore.base64` when present, or generate a matching `debug.keystore` via `keytool` in CI before running `assembleDebug`.

3. **Use `gradle` (Version 9.3.1) Instead of `./gradlew`**
   - This repository includes `gradle/wrapper/gradle-wrapper.properties` (`gradle-9.3.1-bin.zip`) without a checked-in `gradlew` script, so local builds and CI workflows should invoke `gradle` directly (e.g., via `gradle/actions/setup-gradle` with `gradle-version: "9.3.1"`).

4. **Debug Sideloading vs. Play Store Release Signing**
   - `assembleDebug` creates a universal APK (`minSdk = 24`, Android 7.0+) suitable for testing and sideloading across ARM64, ARM32, and x86/x86_64 devices.
   - If a temporary `debug.keystore` is generated per CI run, its signing certificate changes between builds—meaning you may need to uninstall the older APK before installing a newer CI artifact on the same device. For consistent upgrades or Google Play distribution, provide a persistent release keystore via `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` and build with `assembleRelease` or `bundleRelease`.

5. **Guard Restricted System APIs for Cross-Device Compatibility**
   - Identifiers such as `Build.getSerial()` and Wi-Fi MAC addresses are restricted on modern Android versions, and sensors vary by device. Always check permissions/OS versions and wrap queries safely with `"N/A"` fallbacks so the APK runs reliably without crashing across Android 7.0–16.

