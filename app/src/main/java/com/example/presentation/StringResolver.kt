package com.example.presentation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.domain.model.InfoCategory
import com.example.domain.model.InfoFieldKey

@StringRes
fun InfoCategory.titleRes(): Int =
  when (this) {
    InfoCategory.DEVICE -> R.string.category_device
    InfoCategory.HARDWARE -> R.string.category_hardware
    InfoCategory.SYSTEM -> R.string.category_system
    InfoCategory.SENSORS -> R.string.category_sensors
    InfoCategory.NETWORK -> R.string.category_network
  }

fun InfoCategory.icon(): ImageVector =
  when (this) {
    InfoCategory.DEVICE -> Icons.Rounded.PhoneAndroid
    InfoCategory.HARDWARE -> Icons.Rounded.Memory
    InfoCategory.SYSTEM -> Icons.Rounded.SettingsSuggest
    InfoCategory.SENSORS -> Icons.Rounded.Sensors
    InfoCategory.NETWORK -> Icons.Rounded.Wifi
  }

@StringRes
fun InfoFieldKey.labelRes(): Int =
  when (this) {
    InfoFieldKey.DEVICE_MODEL -> R.string.info_device_model
    InfoFieldKey.MANUFACTURER -> R.string.info_manufacturer
    InfoFieldKey.BRAND -> R.string.info_brand
    InfoFieldKey.PRODUCT_NAME -> R.string.info_product_name
    InfoFieldKey.ANDROID_VERSION -> R.string.info_android_version
    InfoFieldKey.API_LEVEL -> R.string.info_api_level
    InfoFieldKey.BUILD_ID -> R.string.info_build_id
    InfoFieldKey.DEVICE_SERIAL -> R.string.info_device_serial
    InfoFieldKey.CPU_PROCESSOR -> R.string.info_cpu_processor
    InfoFieldKey.CPU_CORES -> R.string.info_cpu_cores
    InfoFieldKey.CPU_ARCHITECTURE -> R.string.info_cpu_architecture
    InfoFieldKey.TOTAL_RAM -> R.string.info_total_ram
    InfoFieldKey.AVAILABLE_RAM -> R.string.info_available_ram
    InfoFieldKey.INTERNAL_STORAGE_TOTAL -> R.string.info_internal_storage_total
    InfoFieldKey.INTERNAL_STORAGE_FREE -> R.string.info_internal_storage_free
    InfoFieldKey.EXTERNAL_STORAGE -> R.string.info_external_storage
    InfoFieldKey.SCREEN_RESOLUTION -> R.string.info_screen_resolution
    InfoFieldKey.SCREEN_DENSITY -> R.string.info_screen_density
    InfoFieldKey.SCREEN_SIZE -> R.string.info_screen_size
    InfoFieldKey.BATTERY_LEVEL -> R.string.info_battery_level
    InfoFieldKey.BATTERY_HEALTH -> R.string.info_battery_health
    InfoFieldKey.BATTERY_TEMPERATURE -> R.string.info_battery_temperature
    InfoFieldKey.CHARGING_STATUS -> R.string.info_charging_status
    InfoFieldKey.KERNEL_VERSION -> R.string.info_kernel_version
    InfoFieldKey.BOOTLOADER_VERSION -> R.string.info_bootloader_version
    InfoFieldKey.UPTIME -> R.string.info_uptime
    InfoFieldKey.TIMEZONE -> R.string.info_timezone
    InfoFieldKey.LANGUAGE_LOCALE -> R.string.info_language_locale
    InfoFieldKey.IP_ADDRESS -> R.string.info_ip_address
    InfoFieldKey.MAC_ADDRESS -> R.string.info_mac_address
    InfoFieldKey.BLUETOOTH_STATUS -> R.string.info_bluetooth_status
    InfoFieldKey.SENSOR_ACCELEROMETER -> R.string.info_sensor_accelerometer
    InfoFieldKey.SENSOR_GYROSCOPE -> R.string.info_sensor_gyroscope
    InfoFieldKey.SENSOR_PROXIMITY -> R.string.info_sensor_proximity
    InfoFieldKey.SENSOR_LIGHT -> R.string.info_sensor_light
    InfoFieldKey.SENSOR_MAGNETOMETER -> R.string.info_sensor_magnetometer
    InfoFieldKey.SENSOR_BAROMETER -> R.string.info_sensor_barometer
    InfoFieldKey.SENSOR_STEP_COUNTER -> R.string.info_sensor_step_counter
    InfoFieldKey.NETWORK_TYPE -> R.string.info_network_type
    InfoFieldKey.CARRIER_NAME -> R.string.info_carrier_name
    InfoFieldKey.SIM_STATUS -> R.string.info_sim_status
  }
