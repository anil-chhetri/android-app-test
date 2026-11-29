package com.example.domain

import com.example.data.datasource.BatteryDataSource
import com.example.data.datasource.BatteryInfoData
import com.example.data.datasource.DeviceDataSource
import com.example.data.datasource.DeviceInfoData
import com.example.data.datasource.DisplayDataSource
import com.example.data.datasource.DisplayInfoData
import com.example.data.datasource.HardwareDataSource
import com.example.data.datasource.HardwareInfoData
import com.example.data.datasource.NetworkDataSource
import com.example.data.datasource.NetworkInfoData
import com.example.data.datasource.SensorDataSource
import com.example.data.datasource.SensorInfoData
import com.example.data.datasource.StorageDataSource
import com.example.data.datasource.StorageInfoData
import com.example.data.datasource.SystemOsDataSource
import com.example.data.datasource.SystemOsInfoData
import com.example.data.mapper.SystemInfoMapper
import com.example.data.repository.SystemInfoRepositoryImpl
import com.example.domain.model.InfoCategory
import com.example.domain.model.InfoFieldKey
import com.example.domain.usecase.GetSystemInfoUseCase
import com.example.util.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetSystemInfoUseCaseTest {

  @Test
  fun givenAllDataSources_whenInvoke_thenCombinesAllFiveCategories() = runTest {
    val repository =
      SystemInfoRepositoryImpl(
        deviceDataSource =
          object : DeviceDataSource {
            override fun getDeviceInfo() =
              DeviceInfoData("Pixel 8", "Google", "google", "shiba", "14", "34", "AP1A", "N/A")
          },
        hardwareDataSource =
          object : HardwareDataSource {
            override fun getHardwareInfo() =
              HardwareInfoData("Tensor G3", 8, "arm64-v8a", 8_000_000_000L, 4_000_000_000L)
          },
        storageDataSource =
          object : StorageDataSource {
            override fun getStorageInfo() =
              StorageInfoData(128_000_000_000L, 64_000_000_000L, null, null)
          },
        displayDataSource =
          object : DisplayDataSource {
            override fun getDisplayInfo() = DisplayInfoData(1080, 2400, 420, 6.2)
          },
        batteryDataSource =
          object : BatteryDataSource {
            override fun getBatteryInfo() =
              BatteryInfoData(85, "Good", 29.5, "Charging (USB)", true)
          },
        systemOsDataSource =
          object : SystemOsDataSource {
            override fun getSystemOsInfo() =
              SystemOsInfoData("5.15.123", "ripcurrent-1.0", 3_661_000L, "UTC", "English (en-US)")
          },
        networkDataSource =
          object : NetworkDataSource {
            override fun getNetworkInfo() =
              NetworkInfoData("Wi-Fi", true, "Carrier", "Ready", "192.168.1.10", "N/A", "Enabled")
          },
        sensorDataSource =
          object : SensorDataSource {
            override fun getSensorInfo() =
              SensorInfoData(true, true, true, true, true, false, true)
          },
        mapper = SystemInfoMapper(),
        ioDispatcher = Dispatchers.Unconfined,
      )

    val useCase = GetSystemInfoUseCase(repository)
    val result = useCase()

    assertEquals(5, result.sections.size)
    assertEquals(InfoCategory.DEVICE, result.sections[0].category)
    assertEquals("Pixel 8", result.summary.deviceModel)
    assertEquals(85, result.summary.batteryPercent)
    val barometer =
      result.sections
        .first { it.category == InfoCategory.SENSORS }
        .items
        .first { it.key == InfoFieldKey.SENSOR_BAROMETER }
    assertEquals(Constants.VALUE_NO, barometer.value)
    assertEquals(false, barometer.isAvailable)
  }
}
