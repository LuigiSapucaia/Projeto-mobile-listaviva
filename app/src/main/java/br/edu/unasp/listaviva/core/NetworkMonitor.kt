package br.edu.unasp.listaviva.core

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Interface pequena (ajuste da Fase 16) que permite um fake nos testes
 * de ViewModel, no mesmo padrão usado para todo Repository do projeto.
 */
interface NetworkMonitorContract {
    val isOnline: Flow<Boolean>
}

/**
 * RNF03: expõe conectividade como Flow, para um aviso DISCRETO na UI.
 * Importante (RNF09): o Android pode reportar "conectado" numa rede
 * Wi-Fi sem internet de verdade (portal cativo, por exemplo) — por isso
 * isto nunca substitui o tratamento de AppError.Network de uma chamada
 * real (Fase 9); é só um sinal antecipado para melhorar a experiência.
 */
class NetworkMonitor(context: Context) : NetworkMonitorContract {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    override val isOnline: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { trySend(true) }
            override fun onLost(network: Network) { trySend(false) }
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                trySend(capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, callback)
        trySend(connectivityManager.activeNetwork != null)

        awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()
}
