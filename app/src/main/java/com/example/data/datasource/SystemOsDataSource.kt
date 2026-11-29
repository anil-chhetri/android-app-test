package com.example.data.datasource

import android.os.Build
import android.os.SystemClock
import com.example.util.Constants
import java.util.Locale
import java.util.TimeZone

data class SystemOsInfoData(
  val kernelVersion: String,
  val bootloaderVersion: String,
  val uptimeMillis: Long,
  val timezone: String,
  val locale: String,
)

interface SystemOsDataSource {
  fun getSystemOsInfo(): SystemOsInfoData
}

class SystemOsDataSourceImpl : SystemOsDataSource {

  override fun getSystemOsInfo(): SystemOsInfoData =
    SystemOsInfoData(
      kernelVersion = readKernelVersion(),
      bootloaderVersion = sanitize(Build.BOOTLOADER),
      uptimeMillis = SystemClock.elapsedRealtime().coerceAtLeast(0L),
      timezone = readTimezone(),
      locale = readLocale(),
    )

  private fun readKernelVersion(): String =
    System.getProperty("os.version")?.takeIf { it.isNotBlank() } ?: Constants.UNKNOWN_VALUE

  private fun readTimezone(): String {
    val tz = TimeZone.getDefault()
    val id = tz.id?.takeIf { it.isNotBlank() } ?: return Constants.UNKNOWN_VALUE
    val offsetHours = tz.rawOffset / (1000 * 60 * 60)
    val sign = if (offsetHours >= 0) "+" else ""
    return "$id (UTC$sign$offsetHours)"
  }

  private fun readLocale(): String {
    val locale = Locale.getDefault()
    val display = locale.displayName?.takeIf { it.isNotBlank() }
    val tag = locale.toLanguageTag().takeIf { it.isNotBlank() }
    return when {
      display != null && tag != null -> "$display ($tag)"
      display != null -> display
      tag != null -> tag
      else -> Constants.UNKNOWN_VALUE
    }
  }

  private fun sanitize(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    return if (trimmed.isEmpty() || trimmed.equals(Build.UNKNOWN, ignoreCase = true)) {
      Constants.UNKNOWN_VALUE
    } else {
      trimmed
    }
  }
}
