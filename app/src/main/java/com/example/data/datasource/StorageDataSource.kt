package com.example.data.datasource

import android.content.Context
import android.os.Environment
import android.os.StatFs
import androidx.core.content.ContextCompat
import java.io.File

data class StorageInfoData(
  val internalTotalBytes: Long?,
  val internalFreeBytes: Long?,
  val externalTotalBytes: Long?,
  val externalFreeBytes: Long?,
)

interface StorageDataSource {
  fun getStorageInfo(): StorageInfoData
}

class StorageDataSourceImpl(
  private val context: Context,
) : StorageDataSource {

  override fun getStorageInfo(): StorageInfoData {
    val internalStats = readStatFs(Environment.getDataDirectory())
    val externalDir = findRemovableOrExternalDir()
    val externalStats = externalDir?.let(::readStatFs)
    return StorageInfoData(
      internalTotalBytes = internalStats?.first,
      internalFreeBytes = internalStats?.second,
      externalTotalBytes = externalStats?.first,
      externalFreeBytes = externalStats?.second,
    )
  }

  private fun findRemovableOrExternalDir(): File? {
    if (Environment.getExternalStorageState() != Environment.MEDIA_MOUNTED) {
      return null
    }
    val dirs = ContextCompat.getExternalFilesDirs(context, null)
    val removable = dirs.drop(1).firstOrNull { it != null && it.exists() }
    if (removable != null) return removable
    return if (!Environment.isExternalStorageEmulated()) {
      dirs.firstOrNull { it != null && it.exists() }
    } else {
      null
    }
  }

  private fun readStatFs(directory: File): Pair<Long, Long>? =
    try {
      val statFs = StatFs(directory.path)
      val total = statFs.totalBytes
      val free = statFs.availableBytes
      if (total > 0L) Pair(total, free) else null
    } catch (_: Exception) {
      null
    }
}
