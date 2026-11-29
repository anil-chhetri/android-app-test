package com.example.data.datasource

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager

data class SensorInfoData(
  val hasAccelerometer: Boolean,
  val hasGyroscope: Boolean,
  val hasProximity: Boolean,
  val hasLight: Boolean,
  val hasMagnetometer: Boolean,
  val hasBarometer: Boolean,
  val hasStepCounter: Boolean,
)

interface SensorDataSource {
  fun getSensorInfo(): SensorInfoData
}

class SensorDataSourceImpl(
  private val context: Context,
) : SensorDataSource {

  override fun getSensorInfo(): SensorInfoData {
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    return SensorInfoData(
      hasAccelerometer = hasSensor(sensorManager, Sensor.TYPE_ACCELEROMETER),
      hasGyroscope = hasSensor(sensorManager, Sensor.TYPE_GYROSCOPE),
      hasProximity = hasSensor(sensorManager, Sensor.TYPE_PROXIMITY),
      hasLight = hasSensor(sensorManager, Sensor.TYPE_LIGHT),
      hasMagnetometer = hasSensor(sensorManager, Sensor.TYPE_MAGNETIC_FIELD),
      hasBarometer = hasSensor(sensorManager, Sensor.TYPE_PRESSURE),
      hasStepCounter = hasSensor(sensorManager, Sensor.TYPE_STEP_COUNTER),
    )
  }

  private fun hasSensor(sensorManager: SensorManager?, sensorType: Int): Boolean =
    sensorManager?.getDefaultSensor(sensorType) != null
}
