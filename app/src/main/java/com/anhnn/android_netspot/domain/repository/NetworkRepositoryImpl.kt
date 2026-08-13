package com.anhnn.android_netspot.domain.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.TrafficStats
import android.os.Build
import com.anhnn.android_netspot.domain.model.NetworkState
import com.anhnn.android_netspot.domain.model.NetworkType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.callbackFlow

class NetworkRepositoryImpl(context: Context) : NetworkRepository {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    override fun observeNetworkState(): Flow<NetworkState> {

        // LUỒNG 1: Lắng nghe trạng thái kết nối mạng (Bắn data khi mạng thay đổi)
        val connectionFlow = callbackFlow {
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                    val type = when {
                        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
                        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkType.CELLULAR
                        else -> NetworkType.UNKNOWN
                    }

                    // Lấy cường độ sóng (API 29+). Dưới 29 tạm fix 100% để đơn giản hóa.
                    val signal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        caps.signalStrength // Giá trị này thực tế cần công thức map về 0-100
                    } else 100

                    trySend(Pair(type, signal))
                }

                override fun onLost(network: Network) {
                    trySend(null) // Gửi null đại diện cho rớt mạng
                }
            }

            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()

            connectivityManager.registerNetworkCallback(request, callback)

            // Kiểm tra trạng thái hiện tại ngay khi vừa đăng ký
            if (connectivityManager.activeNetwork == null) {
                trySend(null)
            }

            // awaitClose giữ cho luồng không bị đóng ngay lập tức
            // Khi Coroutine bị hủy, nó sẽ dọn dẹp (unregister) để chống rò rỉ bộ nhớ
            awaitClose {
                connectivityManager.unregisterNetworkCallback(callback)
            }
        }.distinctUntilChanged() // Tránh bắn lại data nếu mạng không thay đổi

        // LUỒNG 2: Đo tốc độ mạng liên tục (Bắn data mỗi giây)
        val speedFlow = flow {
            var lastRx = TrafficStats.getTotalRxBytes()
            var lastTx = TrafficStats.getTotalTxBytes()

            while (true) {
                delay(1000L) // Dừng 1 giây

                val currentRx = TrafficStats.getTotalRxBytes()
                val currentTx = TrafficStats.getTotalTxBytes()

                // Tính toán byte tải về / đẩy lên trong 1 giây qua
                val rxSpeed = if (currentRx == TrafficStats.UNSUPPORTED.toLong()) 0L else currentRx - lastRx
                val txSpeed = if (currentTx == TrafficStats.UNSUPPORTED.toLong()) 0L else currentTx - lastTx

                lastRx = currentRx
                lastTx = currentTx

                emit(Pair(rxSpeed, txSpeed))
            }
        }

        // GỘP 2 LUỒNG BẰNG COMBINE
        return combine(connectionFlow, speedFlow) { status, speed ->
            if (status == null) {
                NetworkState.Disconnected
            } else {
                NetworkState.Connected(
                    networkType = status.first,
                    signalStrengthPercent = status.second,
                    downloadSpeedBps = speed.first, // rxSpeed
                    uploadSpeedBps = speed.second   // txSpeed
                )
            }
        }
            .onStart { emit(NetworkState.Loading) } // Emit Loading ngay lúc vừa khởi tạo
            .catch { emit(NetworkState.Disconnected) } // Bắt lỗi an toàn không làm crash app
    }
}