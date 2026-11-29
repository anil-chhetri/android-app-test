## 1. Core Principle

**One rule for everyone:** If a new developer joins tomorrow, they should understand any file in under 2 minutes without asking you.

We achieve that with: **MVVM + Clean Architecture + Single Source of Truth**

No logic in Activities. No logic in Adapters. No `Context` leaking into ViewModels.

## 2. Project Architecture

We use 3 layers. Data flows one way: **UI -> ViewModel -> UseCase -> Repository -> DataSource**

```
app/
├── presentation/   // UI only - Activities, Fragments, Adapters, ViewModels, UI State
├── domain/         // Business logic - Models, UseCases, Repository Interfaces
└── data/           // Implementation - Repositories, DataSources, System APIs
```

**Example for this app:**

- `presentation/MainActivity.kt` - Only observes state and handles button clicks
- `presentation/MainViewModel.kt` - Holds UI state, calls UseCase
- `domain/usecase/GetSystemInfoUseCase.kt` - One function: `invoke(): SystemInfo`
- `domain/repository/SystemInfoRepository.kt` - Interface
- `data/repository/SystemInfoRepositoryImpl.kt` - Implementation
- `data/datasource/DeviceInfoDataSource.kt` - Uses `Build`, `BatteryManager`, etc.

**Rule:** `presentation` never imports from `data`. It only knows `domain`.

## 3. Folder Structure - Copy This Exactly

```
com.yourcompany.systeminfo/
├── data/
│   ├── datasource/
│   │   ├── BatteryDataSource.kt
│   │   ├── DeviceDataSource.kt
│   │   ├── NetworkDataSource.kt
│   │   ├── SensorDataSource.kt
│   │   └── StorageDataSource.kt
│   ├── mapper/
│   │   └── SystemInfoMapper.kt
│   └── repository/
│       └── SystemInfoRepositoryImpl.kt
├── domain/
│   ├── model/
│   │   ├── SystemInfo.kt
│   │   └── SystemInfoItem.kt
│   ├── repository/
│   │   └── SystemInfoRepository.kt
│   └── usecase/
│       ├── GetSystemInfoUseCase.kt
│       └── RefreshSystemInfoUseCase.kt
├── presentation/
│   ├── MainActivity.kt
│   ├── MainViewModel.kt
│   ├── MainUiState.kt
│   └── adapter/
│       └── SystemInfoAdapter.kt
├── di/
│   └── AppModule.kt
└── util/
    ├── Constants.kt
    └── Result.kt
```

Each developer owns one DataSource. No merge conflicts.

## 4. Coding Standards - Kotlin

**1. Naming:**
- Classes: `PascalCase` - `BatteryDataSource`
- Functions / Variables: `camelCase` - `getBatteryLevel()`
- Constants: `UPPER_SNAKE_CASE` - `UNKNOWN_VALUE = "N/A"`
- Layouts: `activity_main.xml`, `item_system_info.xml`
- IDs: `btn_refresh`, `rv_system_info`, `tv_value`

**2. Functions:**
- Max 30 lines per function. If longer, split it.
- One function = One job. `getBatteryInfo()` should NOT also get storage.
- No magic numbers. Use constants.

**3. Null Safety:**
- Never use `!!` in production code. Use `?: "N/A"` or `?.let`
- Every system API can return null. Always have a fallback.

Bad:
```kotlin
val model = Build.MODEL!!
```

Good:
```kotlin
val model = Build.MODEL ?: "N/A"
```

**4. No Hardcoded Strings in Code:**
All UI text in `strings.xml`. All dimensions in `dimens.xml`.

**5. No Android Framework in Domain:**
`domain` module must NOT import `android.content.Context`, `android.os.Build`, etc. That is what makes it testable.

## 5. State Management - The Senior Way

Do NOT use multiple `LiveData` for each field. Use ONE sealed UI State.

```kotlin
// MainUiState.kt
data class MainUiState(
    val isLoading: Boolean = false,
    val sections: List<SystemInfoSection> = emptyList(),
    val error: String? = null
)
```

```kotlin
// MainViewModel.kt
class MainViewModel(
    private val getSystemInfoUseCase: GetSystemInfoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun loadInfo() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val info = getSystemInfoUseCase()
            _uiState.value = MainUiState(sections = info.toSections())
        }
    }

    fun onRefreshClicked() = loadInfo()
}
```

Activity only does this:
```kotlin
lifecycleScope.launch {
    viewModel.uiState.collect { state ->
        adapter.submitList(state.sections)
        binding.progressBar.isVisible = state.isLoading
    }
}
```

## 6. How to Handle System APIs

Create a wrapper interface for every Android system service. This is the key to testing.

**Don't do this in ViewModel:**
```kotlin
val batteryManager = context.getSystemService(BatteryManager::class.java)
```

**Do this:**
```kotlin
// In data layer only
interface BatteryDataSource {
    fun getBatteryInfo(): BatteryInfo
}

class BatteryDataSourceImpl @Inject constructor(
    private val batteryManager: BatteryManager
) : BatteryDataSource
```

Why? In tests, you can fake `BatteryDataSource` and return `BatteryInfo(level = 85)` without needing a real phone.

## 7. Dependency Injection

Use **Hilt**. No manual `new Repository()` in Activity.

```kotlin
@HiltViewModel
class MainViewModel @Inject constructor(
    private val getSystemInfoUseCase: GetSystemInfoUseCase
) : ViewModel()
```

If a developer adds a new DataSource, they just add it to `AppModule.kt`. No other file changes.

## 8. Testing Standard - Mandatory

Every PR must have tests for what it touched.

**1. Unit Tests (domain + data):**
- `GetSystemInfoUseCaseTest` - Verify it combines all DataSources
- `BatteryDataSourceTest` - Use fake `BatteryManager`, check fallback to `N/A`

Use JUnit + MockK / Mockito + Turbine for Flow.

**2. UI Tests:**
- Only test: Refresh button triggers reload, Close button calls `finish()`. Don't test every TextView.

**3. Test Naming:**
`given_when_then` format:
`givenBatteryManagerReturnsNull_whenGetBatteryInfo_thenReturnsNA()`

## 9. Git Workflow for Multiple Developers

**Branches:**
- `main` - Always stable, APK can be built from here
- `develop` - Integration branch
- `feature/battery-info`, `feature/network-info`, `feature/ui-list` - One feature per branch

**Commit Messages:**
`feat: add battery info data source`
`fix: handle null storage on Android 14`
`refactor: split DeviceDataSource`

**PR Rules:**
1. Max 300 lines per PR. If bigger, split it.
2. PR must pass: Build + Unit Tests + Lint
3. At least 1 senior approval
4. No commented-out code. Delete it.
5. No `TODO` without a Jira ticket number: `// TODO(APP-12): Add SIM info`

## 10. Code Review Checklist

Before approving any PR, check:
- [ ] No logic in Activity/Fragment?
- [ ] No `!!`, no `Context` in ViewModel?
- [ ] All strings in `strings.xml`?
- [ ] New code has unit test?
- [ ] Handles `N/A` / null / permission denied?
- [ ] Refresh works without memory leak?

## 11. Task Split for Your Team

Give each developer one clean slice:

- **Dev 1 - Core:** Setup Hilt, Base Architecture, MainActivity + ViewModel + UI State
- **Dev 2 - Device + Hardware:** `DeviceDataSource`, `StorageDataSource`, `DisplayDataSource`
- **Dev 3 - Dynamic Info:** `BatteryDataSource`, `NetworkDataSource`, `SensorDataSource`
- **Dev 4 - UI + Polish:** Adapter, Section Headers, Refresh/Close logic, Testing

