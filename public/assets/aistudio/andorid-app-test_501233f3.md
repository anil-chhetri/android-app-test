### 1. App Overview

**App Name:** System Info
**Platform:** Android (Native)
**Language:** Kotlin
**Min SDK:** 24 (Android 7.0)
**Target SDK:** 34 (Android 14)

**Main Screen - Single Activity:**
Top bar with app name, main list in middle, 2 buttons at bottom.

### 2. What to Show in the List

Group the info like this:

**Device**
- Device Model, Manufacturer, Brand, Product Name
- Android Version, API Level, Build ID
- Device ID / Serial (if permission allows)

**Hardware**
- CPU / Processor, Number of Cores, CPU Architecture (arm64-v8a etc.)
- Total RAM, Available RAM
- Internal Storage Total / Free, External Storage (if available)
- Screen Resolution, Screen Density (dpi), Screen Size (inches)
- Battery Level %, Battery Health, Battery Temperature, Charging Status

**System**
- Kernel Version
- Bootloader Version
- Uptime
- Timezone, Language / Locale
- IP Address, MAC Address (Wi-Fi), Bluetooth Status

**Sensors (List what's available)**
- Accelerometer, Gyroscope, Proximity, Light Sensor, Magnetometer, etc. - Show as Yes / No

**Network**
- Network Type (Wi-Fi / Mobile / No Connection)
- Carrier Name, SIM Status

If a value is not available on a device, show `N/A` - do not crash.

### 3. Buttons - Functionality

**1. Refresh Button**
- On click, re-fetch ALL system info again
- Show a small loading spinner for 1 sec
- Update list with new values (e.g. battery %, RAM, network)
- Show toast: "Refreshed"

**2. Close Button**
- On click, close the app completely
- Must call `finishAffinity()` - not just minimize
- Confirm: No dialog needed, just close immediately

### 4. Developer Tasks - Breakdown

**Day 1: Setup**
- Create new Android Studio project (Empty Activity, Kotlin)
- Setup UI layout: `RecyclerView` for list, Top Bar, Bottom Buttons
- Create data model: `SystemInfoItem(title, value, category)`

**Day 2: Core Logic - Device + Hardware**
- Implement `SystemInfoProvider.kt` class
- Functions: `getDeviceInfo()`, `getHardwareInfo()`, `getDisplayInfo()`, `getBatteryInfo()`, `getStorageInfo()`
- Use `Build`, `ActivityManager`, `DisplayMetrics`, `BatteryManager`

**Day 3: Core Logic - System + Network + Sensors**
- Functions: `getSystemInfo()`, `getNetworkInfo()`, `getSensorInfo()`
- Use `SensorManager`, `ConnectivityManager`, `WifiManager`
- Handle permissions: `READ_PHONE_STATE` (optional), `ACCESS_WIFI_STATE`, `ACCESS_NETWORK_STATE`

**Day 4: UI + Buttons**
- Bind data to RecyclerView with section headers
- Implement Refresh button logic
- Implement Close button logic
- Add pull-to-refresh as bonus (optional)

**Day 5: Testing + Build**
- Test on 2 devices: 1 emulator + 1 real phone
- Test Refresh updates battery/RAM values
- Test Close fully exits app
- Test on Android 10, 13, 14 if possible
- Generate Signed / Debug APK and share

### 5. Acceptance Criteria (Definition of Done)

Developer is done ONLY when:
- [ ] App opens in < 2 seconds, no crash
- [ ] All info categories listed above are visible
- [ ] Refresh button updates values correctly
- [ ] Close button fully closes the app
- [ ] App works in Portrait + Landscape
- [ ] App works offline (except network info shows No Connection)
- [ ] APK installs on Android 7.0+ without error
- [ ] No permissions requested on startup except when needed

### 6. What Developer Must Deliver

1. GitHub repo link / ZIP of source code
2. APK file: `SystemInfo-v1.0.apk`
3. Short README: How to build + how to install APK
4. Screenshot of main screen

