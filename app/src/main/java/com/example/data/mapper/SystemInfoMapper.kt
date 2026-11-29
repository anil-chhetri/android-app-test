package com.example.data.mapper

import com.example.data.datasource.BatteryInfoData
import com.example.data.datasource.DeviceInfoData
import com.example.data.datasource.DisplayInfoData
import com.example.data.datasource.HardwareInfoData
import com.example.data.datasource.NetworkInfoData
import com.example.data.datasource.SensorInfoData
import com.example.data.datasource.StorageInfoData
import com.example.data.datasource.SystemOsInfoData
import com.example.domain.model.InfoCategory
import com.example.domain.model.InfoFieldKey
import com.example.domain.model.SystemInfo
import com.example.domain.model.SystemInfoItem
import com.example.domain.model.SystemInfoSection
import com.example.domain.model.TelemetrySummary
import com.example.util.Constants
import java.util.Locale

class SystemInfoMapper {

  fun map(
    device: DeviceInfoData,
    hardware: HardwareInfoData,
    storage: StorageInfoData,
    display: DisplayInfoData,
    battery: BatteryInfoData,
    systemOs: SystemOsInfoData,
    network: NetworkInfoData,
    sensor: SensorInfoData,
  ): SystemInfo {
    val sections =
      listOf(
        SystemInfoSection(InfoCategory.DEVICE, mapDeviceItems(device)),
        SystemInfoSection(
          InfoCategory.HARDWARE,
          mapHardwareItems(hardware, storage, display, battery),
        ),
        SystemInfoSection(InfoCategory.SYSTEM, mapSystemItems(systemOs, network)),
        SystemInfoSection(InfoCategory.SENSORS, mapSensorItems(sensor)),
        SystemInfoSection(InfoCategory.NETWORK, mapNetworkItems(network)),
      )
    val summary = buildSummary(device, hardware, storage, battery, network)
    return SystemInfo(summary = summary, sections = sections)
  }

  private fun buildSummary(
    device: DeviceInfoData,
    hardware: HardwareInfoData,
    storage: StorageInfoData,
    battery: BatteryInfoData,
    network: NetworkInfoData,
  ): TelemetrySummary =
    TelemetrySummary(
      deviceModel = device.model,
      androidVersion = device.androidVersion,
      ramFreeFormatted = formatBytes(hardware.availableRamBytes),
      ramUsageFraction = computeUsageFraction(hardware.totalRamBytes, hardware.availableRamBytes),
      storageFreeFormatted = formatBytes(storage.internalFreeBytes),
      storageUsageFraction =
        computeUsageFraction(storage.internalTotalBytes, storage.internalFreeBytes),
      batteryPercent = battery.levelPercent,
      isCharging = battery.isCharging,
      networkType = network.networkType,
      isOnline = network.isOnline,
    )

  private fun mapDeviceItems(d: DeviceInfoData): List<SystemInfoItem> =
    listOf(
      item(InfoFieldKey.DEVICE_MODEL, d.model, InfoCategory.DEVICE),
      item(InfoFieldKey.MANUFACTURER, d.manufacturer, InfoCategory.DEVICE),
      item(InfoFieldKey.BRAND, d.brand, InfoCategory.DEVICE),
      item(InfoFieldKey.PRODUCT_NAME, d.product, InfoCategory.DEVICE),
      item(InfoFieldKey.ANDROID_VERSION, d.androidVersion, InfoCategory.DEVICE),
      item(InfoFieldKey.API_LEVEL, d.apiLevel, InfoCategory.DEVICE),
      item(InfoFieldKey.BUILD_ID, d.buildId, InfoCategory.DEVICE),
      item(InfoFieldKey.DEVICE_SERIAL, d.serial, InfoCategory.DEVICE),
    )

  private fun mapHardwareItems(
    hw: HardwareInfoData,
    st: StorageInfoData,
    dp: DisplayInfoData,
    bt: BatteryInfoData,
  ): List<SystemInfoItem> =
    listOf(
      item(InfoFieldKey.CPU_PROCESSOR, hw.cpuProcessor, InfoCategory.HARDWARE),
      item(InfoFieldKey.CPU_CORES, hw.cpuCores.toString(), InfoCategory.HARDWARE),
      item(InfoFieldKey.CPU_ARCHITECTURE, hw.cpuArchitecture, InfoCategory.HARDWARE),
      item(InfoFieldKey.TOTAL_RAM, formatBytes(hw.totalRamBytes), InfoCategory.HARDWARE),
      item(InfoFieldKey.AVAILABLE_RAM, formatBytes(hw.availableRamBytes), InfoCategory.HARDWARE),
      item(
        InfoFieldKey.INTERNAL_STORAGE_TOTAL,
        formatBytes(st.internalTotalBytes),
        InfoCategory.HARDWARE,
      ),
      item(
        InfoFieldKey.INTERNAL_STORAGE_FREE,
        formatBytes(st.internalFreeBytes),
        InfoCategory.HARDWARE,
      ),
      item(InfoFieldKey.EXTERNAL_STORAGE, formatExternalStorage(st), InfoCategory.HARDWARE),
      item(InfoFieldKey.SCREEN_RESOLUTION, formatResolution(dp), InfoCategory.HARDWARE),
      item(InfoFieldKey.SCREEN_DENSITY, formatDensity(dp.densityDpi), InfoCategory.HARDWARE),
      item(InfoFieldKey.SCREEN_SIZE, formatInches(dp.screenSizeInches), InfoCategory.HARDWARE),
      item(InfoFieldKey.BATTERY_LEVEL, formatPercent(bt.levelPercent), InfoCategory.HARDWARE),
      item(InfoFieldKey.BATTERY_HEALTH, bt.healthLabel, InfoCategory.HARDWARE),
      item(
        InfoFieldKey.BATTERY_TEMPERATURE,
        formatTemp(bt.temperatureCelsius),
        InfoCategory.HARDWARE,
      ),
      item(InfoFieldKey.CHARGING_STATUS, bt.chargingStatusLabel, InfoCategory.HARDWARE),
    )

  private fun mapSystemItems(os: SystemOsInfoData, net: NetworkInfoData): List<SystemInfoItem> =
    listOf(
      item(InfoFieldKey.KERNEL_VERSION, os.kernelVersion, InfoCategory.SYSTEM),
      item(InfoFieldKey.BOOTLOADER_VERSION, os.bootloaderVersion, InfoCategory.SYSTEM),
      item(InfoFieldKey.UPTIME, formatDuration(os.uptimeMillis), InfoCategory.SYSTEM),
      item(InfoFieldKey.TIMEZONE, os.timezone, InfoCategory.SYSTEM),
      item(InfoFieldKey.LANGUAGE_LOCALE, os.locale, InfoCategory.SYSTEM),
      item(InfoFieldKey.IP_ADDRESS, net.ipAddress, InfoCategory.SYSTEM),
      item(InfoFieldKey.MAC_ADDRESS, net.macAddress, InfoCategory.SYSTEM),
      item(InfoFieldKey.BLUETOOTH_STATUS, net.bluetoothStatus, InfoCategory.SYSTEM),
    )

  private fun mapSensorItems(s: SensorInfoData): List<SystemInfoItem> =
    listOf(
      sensorItem(InfoFieldKey.SENSOR_ACCELEROMETER, s.hasAccelerometer),
      sensorItem(InfoFieldKey.SENSOR_GYROSCOPE, s.hasGyroscope),
      sensorItem(InfoFieldKey.SENSOR_PROXIMITY, s.hasProximity),
      sensorItem(InfoFieldKey.SENSOR_LIGHT, s.hasLight),
      sensorItem(InfoFieldKey.SENSOR_MAGNETOMETER, s.hasMagnetometer),
      sensorItem(InfoFieldKey.SENSOR_BAROMETER, s.hasBarometer),
      sensorItem(InfoFieldKey.SENSOR_STEP_COUNTER, s.hasStepCounter),
    )

  private fun mapNetworkItems(net: NetworkInfoData): List<SystemInfoItem> =
    listOf(
      item(InfoFieldKey.NETWORK_TYPE, net.networkType, InfoCategory.NETWORK),
      item(InfoFieldKey.CARRIER_NAME, net.carrierName, InfoCategory.NETWORK),
      item(InfoFieldKey.SIM_STATUS, net.simStatus, InfoCategory.NETWORK),
    )

  private fun item(key: InfoFieldKey, value: String, category: InfoCategory): SystemInfoItem =
    SystemInfoItem(key = key, value = value.ifBlank { Constants.UNKNOWN_VALUE }, category = category)

  private fun sensorItem(key: InfoFieldKey, available: Boolean): SystemInfoItem =
    SystemInfoItem(
      key = key,
      value = if (available) Constants.VALUE_YES else Constants.VALUE_NO,
      category = InfoCategory.SENSORS,
      isAvailable = available,
    )

  fun formatBytes(bytes: Long?): String {
    if (bytes == null || bytes < 0L) return Constants.UNKNOWN_VALUE
    return when {
      bytes >= Constants.BYTES_PER_GB ->
        String.format(Locale.US, "%.2f GB", bytes / Constants.BYTES_PER_GB)
      bytes >= Constants.BYTES_PER_MB ->
        String.format(Locale.US, "%.1f MB", bytes / Constants.BYTES_PER_MB)
      bytes >= Constants.BYTES_PER_KB ->
        String.format(Locale.US, "%.0f KB", bytes / Constants.BYTES_PER_KB)
      else -> "$bytes B"
    }
  }

  private fun formatExternalStorage(st: StorageInfoData): String {
    val total = st.externalTotalBytes ?: return Constants.UNKNOWN_VALUE
    val free = st.externalFreeBytes ?: return Constants.UNKNOWN_VALUE
    return "${formatBytes(free)} free / ${formatBytes(total)}"
  }

  private fun formatResolution(dp: DisplayInfoData): String {
    val w = dp.widthPx ?: return Constants.UNKNOWN_VALUE
    val h = dp.heightPx ?: return Constants.UNKNOWN_VALUE
    return "$w × $h px"
  }

  private fun formatDensity(dpi: Int?): String =
    dpi?.let { "$it dpi" } ?: Constants.UNKNOWN_VALUE

  private fun formatInches(inches: Double?): String =
    inches?.let { String.format(Locale.US, "%.1f in", it) } ?: Constants.UNKNOWN_VALUE

  private fun formatPercent(percent: Int?): String =
    percent?.let { "$it%" } ?: Constants.UNKNOWN_VALUE

  private fun formatTemp(celsius: Double?): String =
    celsius?.let { String.format(Locale.US, "%.1f °C", it) } ?: Constants.UNKNOWN_VALUE

  fun formatDuration(millis: Long): String {
    val totalSeconds = (millis / Constants.MILLIS_PER_SECOND).coerceAtLeast(0L)
    val days = totalSeconds / (Constants.HOURS_PER_DAY * Constants.MINUTES_PER_HOUR * Constants.SECONDS_PER_MINUTE)
    val hours = (totalSeconds / (Constants.MINUTES_PER_HOUR * Constants.SECONDS_PER_MINUTE)) % Constants.HOURS_PER_DAY
    val minutes = (totalSeconds / Constants.SECONDS_PER_MINUTE) % Constants.MINUTES_PER_HOUR
    val seconds = totalSeconds % Constants.SECONDS_PER_MINUTE
    return buildString {
      if (days > 0) append("${days}d ")
      if (days > 0 || hours > 0) append("${hours}h ")
      append("${minutes}m ${seconds}s")
    }
  }

  private fun computeUsageFraction(totalBytes: Long?, freeBytes: Long?): Float {
    if (totalBytes == null || totalBytes <= 0L || freeBytes == null) return 0f
    val used = (totalBytes - freeBytes).coerceAtLeast(0L)
    return (used.toDouble() / totalBytes.toDouble()).toFloat().coerceIn(0f, 1f)
  }
}
