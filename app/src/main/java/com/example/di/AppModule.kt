package com.example.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.datasource.BatteryDataSourceImpl
import com.example.data.datasource.DeviceDataSourceImpl
import com.example.data.datasource.DisplayDataSourceImpl
import com.example.data.datasource.HardwareDataSourceImpl
import com.example.data.datasource.NetworkDataSourceImpl
import com.example.data.datasource.SensorDataSourceImpl
import com.example.data.datasource.StorageDataSourceImpl
import com.example.data.datasource.SystemOsDataSourceImpl
import com.example.data.mapper.SystemInfoMapper
import com.example.data.repository.SystemInfoRepositoryImpl
import com.example.domain.repository.SystemInfoRepository
import com.example.domain.usecase.GetSystemInfoUseCase
import com.example.domain.usecase.RefreshSystemInfoUseCase
import com.example.presentation.MainViewModel

object AppModule {

  fun provideSystemInfoRepository(context: Context): SystemInfoRepository {
    val appContext = context.applicationContext
    return SystemInfoRepositoryImpl(
      deviceDataSource = DeviceDataSourceImpl(appContext),
      hardwareDataSource = HardwareDataSourceImpl(appContext),
      storageDataSource = StorageDataSourceImpl(appContext),
      displayDataSource = DisplayDataSourceImpl(appContext),
      batteryDataSource = BatteryDataSourceImpl(appContext),
      systemOsDataSource = SystemOsDataSourceImpl(),
      networkDataSource = NetworkDataSourceImpl(appContext),
      sensorDataSource = SensorDataSourceImpl(appContext),
      mapper = SystemInfoMapper(),
    )
  }

  fun provideMainViewModelFactory(context: Context): ViewModelProvider.Factory {
    val repository = provideSystemInfoRepository(context)
    val getUseCase = GetSystemInfoUseCase(repository)
    val refreshUseCase = RefreshSystemInfoUseCase(repository)
    return MainViewModelFactory(getUseCase, refreshUseCase)
  }
}

class MainViewModelFactory(
  private val getSystemInfoUseCase: GetSystemInfoUseCase,
  private val refreshSystemInfoUseCase: RefreshSystemInfoUseCase,
) : ViewModelProvider.Factory {

  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
      return MainViewModel(getSystemInfoUseCase, refreshSystemInfoUseCase) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}
