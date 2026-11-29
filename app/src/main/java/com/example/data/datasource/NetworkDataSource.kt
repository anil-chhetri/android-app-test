package com.example.data.datasource

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.example.util.Constants
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Collections

data class NetworkInfoData(
  val networkType: String,
  val isOnline: Boolean,
  val carrierName: String,
  val simStatus: String,
  val ipAddress: String,
  val macAddress: String,
  val bluetoothStatus: String,
)

interface NetworkDataSource {
  fun getNetworkInfo(): NetworkInfoData
}

class NetworkDataSourceImpl(
  private val context: Context,
) : NetworkDataSource {

  override fun getNetworkInfo(): NetworkInfoData {
    val (networkType, isOnline) = readNetworkConnectivity()
    val (carrierName, simStatus) = readTelephonyInfo()
    return NetworkInfoData(
      networkType = networkType,
      isOnline = isOnline,
      carrierName = carrierName,
      simStatus = simStatus,
      ipAddress = readLocalIpv4Address(),
      macAddress = readWifiMacAddress(),
      bluetoothStatus = readBluetoothStatus(),
    )
  }

  private fun readNetworkConnectivity(): Pair<String, Boolean> {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
      ?: return "No Connection" to false
    val activeNetwork = cm.activeNetwork ?: return "No Connection" to false
    val caps = cm.getNetworkCapabilities(activeNetwork) ?: return "No Connection" to false
    val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    val type =
      when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
        hasInternet -> "Connected"
        else -> "No Connection"
      }
    return type to (type != "No Connection")
  }

  private fun readTelephonyInfo(): Pair<String, String> {
    val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
      ?: return Constants.UNKNOWN_VALUE to Constants.UNKNOWN_VALUE
    val carrier =
      try {
        tm.networkOperatorName?.trim()?.takeIf { it.isNotEmpty() } ?: Constants.UNKNOWN_VALUE
      } catch (_: Exception) {
        Constants.UNKNOWN_VALUE
      }
    val sim =
      try {
        mapSimState(tm.simState)
      } catch (_: Exception) {
        Constants.UNKNOWN_VALUE
      }
    return carrier to sim
  }

  private fun mapSimState(state: Int): String =
    when (state) {
      TelephonyManager.SIM_STATE_READY -> "Ready"
      TelephonyManager.SIM_STATE_ABSENT -> "Absent"
      TelephonyManager.SIM_STATE_PIN_REQUIRED -> "PIN Required"
      TelephonyManager.SIM_STATE_PUK_REQUIRED -> "PUK Required"
      TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "Network Locked"
      TelephonyManager.SIM_STATE_NOT_READY -> "Not Ready"
      TelephonyManager.SIM_STATE_PERM_DISABLED -> "Disabled"
      else -> Constants.UNKNOWN_VALUE
    }

  private fun readLocalIpv4Address(): String =
    try {
      Collections.list(NetworkInterface.getNetworkInterfaces())
        .asSequence()
        .filter { it.isUp && !it.isLoopback }
        .flatMap { Collections.list(it.inetAddresses).asSequence() }
        .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
        ?.hostAddress
        ?.takeIf { it.isNotBlank() } ?: Constants.UNKNOWN_VALUE
    } catch (_: Exception) {
      Constants.UNKNOWN_VALUE
    }

  @SuppressLint("HardwareIds")
  private fun readWifiMacAddress(): String {
    val interfaceMac = readMacFromNetworkInterface()
    if (interfaceMac != Constants.UNKNOWN_VALUE) return interfaceMac

    val wifiManager =
      context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        ?: return Constants.UNKNOWN_VALUE
    return try {
      @Suppress("DEPRECATION")
      val raw = wifiManager.connectionInfo?.macAddress?.trim()
      if (raw.isNullOrEmpty() || raw == Constants.INVALID_MAC_ADDRESS) {
        Constants.UNKNOWN_VALUE
      } else {
        raw
      }
    } catch (_: Exception) {
      Constants.UNKNOWN_VALUE
    }
  }

  private fun readMacFromNetworkInterface(): String =
    try {
      val wlan =
        Collections.list(NetworkInterface.getNetworkInterfaces())
          .firstOrNull { it.name.equals("wlan0", ignoreCase = true) }
      val bytes = wlan?.hardwareAddress
      if (bytes == null || bytes.isEmpty()) {
        Constants.UNKNOWN_VALUE
      } else {
        val formatted = bytes.joinToString(":") { "%02X".format(it) }
        if (formatted.equals(Constants.INVALID_MAC_ADDRESS, ignoreCase = true)) {
          Constants.UNKNOWN_VALUE
        } else {
          formatted
        }
      }
    } catch (_: Exception) {
      Constants.UNKNOWN_VALUE
    }

  @SuppressLint("MissingPermission")
  private fun readBluetoothStatus(): String {
    val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    val adapter = btManager?.adapter ?: return Constants.UNKNOWN_VALUE
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
      val hasLegacyPerm =
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH) ==
          PackageManager.PERMISSION_GRANTED
      if (!hasLegacyPerm) return Constants.UNKNOWN_VALUE
    }
    return try {
      if (adapter.isEnabled) "Enabled" else "Disabled"
    } catch (_: SecurityException) {
      Constants.UNKNOWN_VALUE
    } catch (_: Exception) {
      Constants.UNKNOWN_VALUE
    }
  }
}
