package com.example.data

import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.datasource.BatteryDataSourceImpl
import com.example.util.Constants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BatteryDataSourceTest {

  @Test
  fun givenNoBatteryStickyBroadcast_whenGetBatteryInfo_thenReturnsNAFallbacks() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val dataSource = BatteryDataSourceImpl(context)

    val info = dataSource.getBatteryInfo()

    assertNull(info.levelPercent)
    assertEquals(Constants.UNKNOWN_VALUE, info.healthLabel)
    assertNull(info.temperatureCelsius)
    assertEquals(Constants.UNKNOWN_VALUE, info.chargingStatusLabel)
    assertFalse(info.isCharging)
  }

  @Test
  fun givenStickyBatteryBroadcast_whenGetBatteryInfo_thenExtractsValues() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val intent =
      Intent(Intent.ACTION_BATTERY_CHANGED).apply {
        putExtra(BatteryManager.EXTRA_LEVEL, 75)
        putExtra(BatteryManager.EXTRA_SCALE, 100)
        putExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
        putExtra(BatteryManager.EXTRA_TEMPERATURE, 312)
        putExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_CHARGING)
        putExtra(BatteryManager.EXTRA_PLUGGED, BatteryManager.BATTERY_PLUGGED_AC)
      }
    @Suppress("DEPRECATION")
    context.sendStickyBroadcast(intent)

    val dataSource = BatteryDataSourceImpl(context)
    val info = dataSource.getBatteryInfo()

    assertEquals(75, info.levelPercent)
    assertEquals("Good", info.healthLabel)
    assertEquals(31.2, info.temperatureCelsius ?: 0.0, 0.01)
    assertEquals("Charging (AC)", info.chargingStatusLabel)
    assertTrue(info.isCharging)
  }
}
