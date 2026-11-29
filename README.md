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
