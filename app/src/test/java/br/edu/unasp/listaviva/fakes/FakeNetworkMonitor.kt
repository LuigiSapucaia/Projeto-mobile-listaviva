package br.edu.unasp.listaviva.fakes

import br.edu.unasp.listaviva.core.NetworkMonitorContract
import kotlinx.coroutines.flow.MutableStateFlow

class FakeNetworkMonitor(online: Boolean = true) : NetworkMonitorContract {
    override val isOnline = MutableStateFlow(online)
}
