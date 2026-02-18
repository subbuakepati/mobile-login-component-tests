package com.example.login.doubles

import com.example.login.NetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TestNetworkMonitor(initialOnline: Boolean = true) : NetworkMonitor {
    private val state = MutableStateFlow(initialOnline)
    override val isOnline = state.asStateFlow()
    fun setOnline(value: Boolean) { state.value = value }
}
