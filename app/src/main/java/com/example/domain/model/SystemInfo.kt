package com.example.domain.model

data class SystemInfoSection(
  val category: InfoCategory,
  val items: List<SystemInfoItem>,
)

data class TelemetrySummary(
  val deviceModel: String,
  val androidVersion: String,
  val ramFreeFormatted: String,
  val ramUsageFraction: Float,
  val storageFreeFormatted: String,
  val storageUsageFraction: Float,
  val batteryPercent: Int?,
  val isCharging: Boolean,
  val networkType: String,
  val isOnline: Boolean,
)

data class SystemInfo(
  val summary: TelemetrySummary,
  val sections: List<SystemInfoSection>,
)
