package com.anhnn.android_netspot.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anhnn.android_netspot.domain.model.NetworkState
import com.anhnn.android_netspot.ui.components.DataTile
import com.anhnn.android_netspot.ui.theme.CyberBlack
import com.anhnn.android_netspot.ui.theme.GlitchRed
import com.anhnn.android_netspot.ui.theme.NeonGreen
import com.anhnn.android_netspot.ui.theme.NeonPurple
import com.anhnn.android_netspot.ui.theme.TextPrimary
import com.anhnn.android_netspot.ui.viewmodel.NetworkViewModel
import com.anhnn.android_netspot.utils.toReadableSpeed


@Composable
fun DashboardScreen(modifier: Modifier = Modifier, viewModel: NetworkViewModel) {

    val networkState by viewModel.networkState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        when (val state = networkState) {
            is NetworkState.Loading -> {
                // Vòng xoay neon khi đang dò tín hiệu
                CircularProgressIndicator(color = NeonGreen)
            }

            is NetworkState.Disconnected -> {
                // Giao diện khi rớt mạng - Phong cách lỗi hệ thống (Glitch)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Offline",
                        tint = GlitchRed,
                        modifier = Modifier
                            .size(80.dp)
                            .padding(bottom = 16.dp)
                    )
                    Text(
                        text = "SYSTEM OFFLINE",
                        color = GlitchRed,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }

            is NetworkState.Connected -> {
                // Giao diện khi có mạng ổn định
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(48.dp))

                    // Khu vực Header: Logo WiFi phát sáng
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Connection Status",
                        tint = NeonGreen,
                        modifier = Modifier.size(72.dp)
                    )
                    Text(
                        text = "CONNECTED",
                        color = NeonGreen,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        text = "TYPE: ${state.networkType.name}",
                        color = TextPrimary,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(56.dp))

                    // Lưới hiển thị 4 thông số (2 hàng, mỗi hàng 2 cột)

                    // Hàng 1: Download & Upload
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DataTile(
                            title = "Download",
                            value = state.downloadSpeedBps.toReadableSpeed(), // Gọi Extension func
                            icon = Icons.Default.KeyboardArrowDown,
                            neonColor = NeonGreen,
                            modifier = Modifier.weight(1f) // Chiếm 50% chiều ngang
                        )

                        DataTile(
                            title = "Upload",
                            value = state.uploadSpeedBps.toReadableSpeed(),
                            icon = Icons.Default.KeyboardArrowUp,
                            neonColor = NeonPurple,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Hàng 2: Signal & Ping (Hiện tại thay bằng trạng thái mạng)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Tính toán màu sóng: Xanh nếu > 50%, Đỏ nếu yếu
                        val signalColor =
                            if (state.signalStrengthPercent > 50) NeonGreen else GlitchRed

                        DataTile(
                            title = "Signal",
                            value = "${state.signalStrengthPercent}%",
                            icon = Icons.Default.LocationOn,
                            neonColor = signalColor,
                            modifier = Modifier.weight(1f)
                        )

                        DataTile(
                            title = "Status",
                            value = "ACTIVE",
                            icon = Icons.Default.Create,
                            neonColor = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            else -> {}
        }

    }

}