package com.example.presentation

import com.example.domain.model.InfoCategory
import com.example.domain.model.InfoFieldKey
import com.example.domain.model.SystemInfo
import com.example.domain.model.SystemInfoItem
import com.example.domain.model.SystemInfoSection
import com.example.domain.model.TelemetrySummary
import com.example.domain.repository.SystemInfoRepository
import com.example.domain.usecase.GetSystemInfoUseCase
import com.example.domain.usecase.RefreshSystemInfoUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun givenFakeRepository_whenRefreshClicked_thenUpdatesStateAndEmitsToastEvent() = runTest {
    var batteryValue = 80
    val fakeRepo =
      object : SystemInfoRepository {
        override suspend fun getSystemInfo(): SystemInfo =
          SystemInfo(
            summary =
              TelemetrySummary(
                deviceModel = "TestDevice",
                androidVersion = "14",
                ramFreeFormatted = "4.00 GB",
                ramUsageFraction = 0.5f,
                storageFreeFormatted = "50.00 GB",
                storageUsageFraction = 0.4f,
                batteryPercent = batteryValue,
                isCharging = false,
                networkType = "Wi-Fi",
                isOnline = true,
              ),
            sections =
              listOf(
                SystemInfoSection(
                  InfoCategory.DEVICE,
                  listOf(SystemInfoItem(InfoFieldKey.DEVICE_MODEL, "TestDevice", InfoCategory.DEVICE)),
                ),
                SystemInfoSection(
                  InfoCategory.HARDWARE,
                  listOf(
                    SystemInfoItem(
                      InfoFieldKey.BATTERY_LEVEL,
                      "$batteryValue%",
                      InfoCategory.HARDWARE,
                    )
                  ),
                ),
              ),
          )
      }

    val viewModel =
      MainViewModel(
        getSystemInfoUseCase = GetSystemInfoUseCase(fakeRepo),
        refreshSystemInfoUseCase = RefreshSystemInfoUseCase(fakeRepo),
        minRefreshDurationMs = 0L,
      )
    val emittedEvents = mutableListOf<MainUiEvent>()
    val collectJob = launch { viewModel.events.collect { emittedEvents.add(it) } }

    advanceUntilIdle()
    assertFalse(viewModel.uiState.value.isLoading)
    assertEquals(80, viewModel.uiState.value.summary?.batteryPercent)

    batteryValue = 82
    viewModel.onRefreshClicked()
    advanceUntilIdle()

    assertEquals(82, viewModel.uiState.value.summary?.batteryPercent)
    assertFalse(viewModel.uiState.value.isRefreshing)
    assertEquals(listOf(MainUiEvent.ShowRefreshedToast), emittedEvents)

    viewModel.onCategorySelected(InfoCategory.DEVICE)
    assertEquals(1, viewModel.uiState.value.visibleSections.size)
    assertEquals(InfoCategory.DEVICE, viewModel.uiState.value.visibleSections.first().category)

    collectJob.cancel()
  }
}
