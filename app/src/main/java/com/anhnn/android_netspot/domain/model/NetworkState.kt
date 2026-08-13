package com.anhnn.android_netspot.domain.model


sealed interface NetworkState {
    // Trạng thái vừa mở app , dò tìm trạng thái
    data object Loading : NetworkState

    // Trạng thái mất kết nối mạng
    data object Disconnected : NetworkState

    data class Connected(
        val networkType: NetworkType,
        val signalStrengthPercent: Int,
        val downloadSpeedBps: Long,
        val uploadSpeedBps: Long,
    ) : NetworkState

}

enum class NetworkType { WIFI, CELLULAR, UNKNOWN }
