package com.anhnn.android_netspot.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anhnn.android_netspot.domain.model.NetworkState
import com.anhnn.android_netspot.domain.repository.NetworkRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class NetworkViewModel(
    private val repository: NetworkRepository
) : ViewModel() {

    val networkState: StateFlow<NetworkState> = repository.observeNetworkState()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = NetworkState.Loading
        )
}