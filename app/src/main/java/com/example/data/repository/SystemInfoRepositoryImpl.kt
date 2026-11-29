package com.example.data.repository

import com.example.data.datasource.BatteryDataSource
import com.example.data.datasource.DeviceDataSource
import com.example.data.datasource.DisplayDataSource
import com.example.data.datasource.HardwareDataSource
import com.example.data.datasource.NetworkDataSource
import com.example.data.datasource.SensorDataSource
import com.example.data.datasource.StorageDataSource
import com.example.data.datasource.SystemOsDataSource
import com.example.data.mapper.SystemInfoMapper
import com.example.domain.model.SystemInfo
import com.example.domain.repository.SystemInfoRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SystemInfoRepositoryImpl(
  private val deviceDataSource: DeviceDataSource,
  private val hardwareDataSource: HardwareDataSource,
  private val storageDataSource: StorageDataSource,
  private val displayDataSource: DisplayDataSource,
  private val batteryDataSource: BatteryDataSource,
  private val systemOsDataSource: SystemOsDataSource,
  private val networkDataSource: NetworkDataSource,
  private val sensorDataSource: SensorDataSource,
  private val mapper: SystemInfoMapper,
  private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SystemInfoRepository {

  override suspend fun getSystemInfo(): SystemInfo =
    withContext(ioDispatcher) {
      mapper.map(
        device = deviceDataSource.getDeviceInfo(),
        hardware = hardwareDataSource.getHardwareInfo(),
        storage = storageDataSource.getStorageInfo(),
        display = displayDataSource.getDisplayInfo(),
        battery = batteryDataSource.getBatteryInfo(),
        systemOs = systemOsDataSource.getSystemOsInfo(),
        network = networkDataSource.getNetworkInfo(),
        sensor = sensorDataSource.getSensorInfo(),
      )
    }
}
