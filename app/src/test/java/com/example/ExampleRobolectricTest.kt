package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.domain.model.InfoCategory
import com.example.domain.model.InfoFieldKey
import com.example.domain.model.SystemInfoItem
import com.example.domain.model.SystemInfoSection
import com.example.domain.model.TelemetrySummary
import com.example.presentation.MainUiState
import com.example.presentation.SystemInfoScreen
import com.example.ui.theme.SystemInfoTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun givenAppContext_whenReadingAppName_thenReturnsSystemInfo() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("System Info", appName)
  }

  @Test
  fun givenLoadedState_whenRefreshAndCloseClicked_thenCallbacksTrigger() {
    var refreshCount = 0
    var closeCalled = false

    val sampleState =
      MainUiState(
        isLoading = false,
        summary =
          TelemetrySummary(
            deviceModel = "Pixel Test",
            androidVersion = "14",
            ramFreeFormatted = "4.00 GB",
            ramUsageFraction = 0.5f,
            storageFreeFormatted = "64.00 GB",
            storageUsageFraction = 0.4f,
            batteryPercent = 88,
            isCharging = true,
            networkType = "Wi-Fi",
            isOnline = true,
          ),
        sections =
          listOf(
            SystemInfoSection(
              category = InfoCategory.DEVICE,
              items = listOf(SystemInfoItem(InfoFieldKey.DEVICE_MODEL, "Pixel Test", InfoCategory.DEVICE)),
            ),
            SystemInfoSection(
              category = InfoCategory.NETWORK,
              items = listOf(SystemInfoItem(InfoFieldKey.NETWORK_TYPE, "Wi-Fi", InfoCategory.NETWORK)),
            ),
          ),
        lastUpdatedTime = "12:00:00",
      )

    composeTestRule.setContent {
      SystemInfoTheme {
        SystemInfoScreen(
          uiState = sampleState,
          onCategorySelected = {},
          onRefreshClick = { refreshCount++ },
          onCloseClick = { closeCalled = true },
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("System Info").assertIsDisplayed()
    composeTestRule.onNodeWithTag("refresh_button").performClick()
    composeTestRule.onNodeWithTag("close_button").performClick()

    assertEquals(1, refreshCount)
    assertTrue(closeCalled)
  }
}
