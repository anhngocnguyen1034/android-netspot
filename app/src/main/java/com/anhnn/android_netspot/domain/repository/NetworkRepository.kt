package com.anhnn.android_netspot.domain.repository

import com.anhnn.android_netspot.domain.model.NetworkState
import com.anhnn.android_netspot.domain.model.NetworkType
import kotlinx.coroutines.flow.Flow
interface NetworkRepository {
    fun observeNetworkState(): Flow<NetworkState>
}