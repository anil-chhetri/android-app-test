package com.example.data.datasource

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.example.util.Constants

data class BatteryInfoData(
  val levelPercent: Int?,
  val healthLabel: String,
  val temperatureCelsius: Double?,
  val chargingStatusLabel: String,
  val isCharging: Boolean,
)

interface BatteryDataSource {
  fun getBatteryInfo(): BatteryInfoData
}

class BatteryDataSourceImpl(
  private val context: Context,
) : BatteryDataSource {

  override fun getBatteryInfo(): BatteryInfoData {
    val batteryIntent = readBatteryIntent()
      ?: return BatteryInfoData(
        levelPercent = null,
        healthLabel = Constants.UNKNOWN_VALUE,
        temperatureCelsius = null,
        chargingStatusLabel = Constants.UNKNOWN_VALUE,
        isCharging = false,
      )

    val levelPercent = computeLevelPercent(batteryIntent)
    val healthCode = batteryIntent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)
    val tempRaw = batteryIntent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
    val statusCode = batteryIntent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val pluggedCode = batteryIntent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)

    return BatteryInfoData(
      levelPercent = levelPercent,
      healthLabel = mapHealth(healthCode),
      temperatureCelsius = tempRaw.takeIf { it > Int.MIN_VALUE && it > -500 }
        ?.let { it / Constants.BATTERY_TEMP_DIVISOR },
      chargingStatusLabel = mapChargingStatus(statusCode, pluggedCode),
      isCharging = statusCode == BatteryManager.BATTERY_STATUS_CHARGING ||
        statusCode == BatteryManager.BATTERY_STATUS_FULL,
    )
  }

  private fun readBatteryIntent(): Intent? =
    try {
      context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    } catch (_: Exception) {
      null
    }

  private fun computeLevelPercent(intent: Intent): Int? {
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    if (level < 0 || scale <= 0) return null
    return ((level * Constants.PERCENT_MULTIPLIER) / scale).coerceIn(0, Constants.PERCENT_MULTIPLIER)
  }

  private fun mapHealth(health: Int): String =
    when (health) {
      BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
      BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
      BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
      BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
      BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Failure"
      BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
      else -> Constants.UNKNOWN_VALUE
    }

  private fun mapChargingStatus(status: Int, plugged: Int): String {
    val source =
      when (plugged) {
        BatteryManager.BATTERY_PLUGGED_AC -> " (AC)"
        BatteryManager.BATTERY_PLUGGED_USB -> " (USB)"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> " (Wireless)"
        else -> ""
      }
    return when (status) {
      BatteryManager.BATTERY_STATUS_CHARGING -> "Charging$source"
      BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
      BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
      BatteryManager.BATTERY_STATUS_FULL -> "Full$source"
      else -> Constants.UNKNOWN_VALUE
    }
  }
}
