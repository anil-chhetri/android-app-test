package com.example.data.datasource

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.util.Constants

data class DeviceInfoData(
  val model: String,
  val manufacturer: String,
  val brand: String,
  val product: String,
  val androidVersion: String,
  val apiLevel: String,
  val buildId: String,
  val serial: String,
)

interface DeviceDataSource {
  fun getDeviceInfo(): DeviceInfoData
}

class DeviceDataSourceImpl(
  private val context: Context,
) : DeviceDataSource {

  override fun getDeviceInfo(): DeviceInfoData =
    DeviceInfoData(
      model = sanitize(Build.MODEL),
      manufacturer = sanitize(Build.MANUFACTURER),
      brand = sanitize(Build.BRAND),
      product = sanitize(Build.PRODUCT),
      androidVersion = sanitize(Build.VERSION.RELEASE),
      apiLevel = Build.VERSION.SDK_INT.toString(),
      buildId = sanitize(Build.ID),
      serial = readSerialSafely(),
    )

  @SuppressLint("HardwareIds")
  private fun readSerialSafely(): String {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
      @Suppress("DEPRECATION")
      val legacySerial = Build.SERIAL
      return sanitize(legacySerial)
    }
    val hasPhoneStatePermission =
      ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) ==
        PackageManager.PERMISSION_GRANTED
    if (!hasPhoneStatePermission) {
      return Constants.UNKNOWN_VALUE
    }
    return try {
      sanitize(Build.getSerial())
    } catch (_: SecurityException) {
      Constants.UNKNOWN_VALUE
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
