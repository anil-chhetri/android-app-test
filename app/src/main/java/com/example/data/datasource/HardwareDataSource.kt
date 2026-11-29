package com.example.data.datasource

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import com.example.util.Constants
import java.io.File

data class HardwareInfoData(
  val cpuProcessor: String,
  val cpuCores: Int,
  val cpuArchitecture: String,
  val totalRamBytes: Long?,
  val availableRamBytes: Long?,
)

interface HardwareDataSource {
  fun getHardwareInfo(): HardwareInfoData
}

class HardwareDataSourceImpl(
  private val context: Context,
) : HardwareDataSource {

  override fun getHardwareInfo(): HardwareInfoData {
    val memoryInfo = readMemoryInfo()
    return HardwareInfoData(
      cpuProcessor = readCpuProcessor(),
      cpuCores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1),
      cpuArchitecture = readCpuArchitecture(),
      totalRamBytes = memoryInfo?.totalMem?.takeIf { it > 0L },
      availableRamBytes = memoryInfo?.availMem?.takeIf { it >= 0L },
    )
  }

  private fun readMemoryInfo(): ActivityManager.MemoryInfo? {
    val activityManager =
      context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return null
    val memInfo = ActivityManager.MemoryInfo()
    activityManager.getMemoryInfo(memInfo)
    return memInfo
  }

  private fun readCpuProcessor(): String {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val soc = Build.SOC_MODEL.trim()
      if (soc.isNotEmpty() && !soc.equals(Build.UNKNOWN, ignoreCase = true)) {
        return soc
      }
    }
    val procName = readCpuModelFromProc()
    if (!procName.isNullOrBlank()) return procName
    return Build.HARDWARE?.takeIf {
      it.isNotBlank() && !it.equals(Build.UNKNOWN, ignoreCase = true)
    } ?: Constants.UNKNOWN_VALUE
  }

  private fun readCpuModelFromProc(): String? =
    try {
      File("/proc/cpuinfo")
        .takeIf { it.canRead() }
        ?.useLines { lines ->
          lines
            .firstOrNull { line ->
              line.startsWith("Hardware", ignoreCase = true) ||
                line.startsWith("model name", ignoreCase = true)
            }
            ?.substringAfter(":")
            ?.trim()
        }
    } catch (_: Exception) {
      null
    }

  private fun readCpuArchitecture(): String {
    val abis = Build.SUPPORTED_ABIS?.filter { it.isNotBlank() }.orEmpty()
    if (abis.isNotEmpty()) return abis.joinToString(", ")
    return System.getProperty("os.arch")?.takeIf { it.isNotBlank() } ?: Constants.UNKNOWN_VALUE
  }
}
