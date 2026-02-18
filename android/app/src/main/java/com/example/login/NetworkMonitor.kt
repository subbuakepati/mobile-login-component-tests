package com.example.login

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}

class FakeNetworkMonitor(initialOnline: Boolean) : NetworkMonitor {
    private val state = MutableStateFlow(initialOnline)
    override val isOnline = state.asStateFlow()
    fun setOnline(value: Boolean) { state.value = value }
}
