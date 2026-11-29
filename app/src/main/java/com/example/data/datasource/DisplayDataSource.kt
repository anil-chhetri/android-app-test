package com.example.data.datasource

import android.content.Context
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import kotlin.math.pow
import kotlin.math.sqrt

data class DisplayInfoData(
  val widthPx: Int?,
  val heightPx: Int?,
  val densityDpi: Int?,
  val screenSizeInches: Double?,
)

interface DisplayDataSource {
  fun getDisplayInfo(): DisplayInfoData
}

class DisplayDataSourceImpl(
  private val context: Context,
) : DisplayDataSource {

  override fun getDisplayInfo(): DisplayInfoData {
    val metrics = context.resources.displayMetrics
    val (widthPx, heightPx) = readRealResolution(metrics)
    val inches = calculateDiagonalInches(widthPx, heightPx, metrics.xdpi, metrics.ydpi)
    return DisplayInfoData(
      widthPx = widthPx.takeIf { it > 0 },
      heightPx = heightPx.takeIf { it > 0 },
      densityDpi = metrics.densityDpi.takeIf { it > 0 },
      screenSizeInches = inches,
    )
  }

  private fun readRealResolution(fallbackMetrics: DisplayMetrics): Pair<Int, Int> {
    val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
      ?: return fallbackMetrics.widthPixels to fallbackMetrics.heightPixels

    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      val bounds = windowManager.currentWindowMetrics.bounds
      bounds.width() to bounds.height()
    } else {
      val realMetrics = DisplayMetrics()
      @Suppress("DEPRECATION")
      windowManager.defaultDisplay?.getRealMetrics(realMetrics)
      if (realMetrics.widthPixels > 0 && realMetrics.heightPixels > 0) {
        realMetrics.widthPixels to realMetrics.heightPixels
      } else {
        fallbackMetrics.widthPixels to fallbackMetrics.heightPixels
      }
    }
  }

  private fun calculateDiagonalInches(
    widthPx: Int,
    heightPx: Int,
    xdpi: Float,
    ydpi: Float,
  ): Double? {
    if (widthPx <= 0 || heightPx <= 0 || xdpi <= 0f || ydpi <= 0f) return null
    val widthInches = (widthPx / xdpi).toDouble()
    val heightInches = (heightPx / ydpi).toDouble()
    return sqrt(widthInches.pow(2) + heightInches.pow(2))
  }
}
