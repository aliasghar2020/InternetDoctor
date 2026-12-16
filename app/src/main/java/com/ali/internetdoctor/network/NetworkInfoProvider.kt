package com.ali.internetdoctor.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import java.net.Inet4Address

data class NetworkInfo(
    val networkType: String,
    val deviceIp: String,
    val gatewayIp: String,
    val hasInternet: Boolean
)

class NetworkInfoProvider(private val context: Context) {

    fun getNetworkInfo(): NetworkInfo {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val capabilities = network?.let { cm.getNetworkCapabilities(it) }
        val linkProperties = network?.let { cm.getLinkProperties(it) }

        val hasInternet = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

        val networkType = when {
            capabilities == null -> "قطع"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WiFi"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "داده موبایل"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "کابل"
            else -> "نامشخص"
        }

        val deviceIp = linkProperties?.linkAddresses
            ?.firstOrNull { it.address is Inet4Address }
            ?.address?.hostAddress ?: ""

        val gatewayIp = linkProperties?.routes
            ?.firstOrNull { it.isDefaultRoute && it.gateway is Inet4Address }
            ?.gateway?.hostAddress
            ?: getGatewayFromWifi()

        return NetworkInfo(
            networkType = networkType,
            deviceIp = deviceIp,
            gatewayIp = gatewayIp ?: "",
            hasInternet = hasInternet
        )
    }

    @Suppress("DEPRECATION")
    private fun getGatewayFromWifi(): String? {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val dhcp = wifiManager.dhcpInfo
            if (dhcp != null && dhcp.gateway != 0) {
                intToIp(dhcp.gateway)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun intToIp(ip: Int): String {
        return "\( {ip and 0xFF}. \){ip shr 8 and 0xFF}.\( {ip shr 16 and 0xFF}. \){ip shr 24 and 0xFF}"
    }
}
