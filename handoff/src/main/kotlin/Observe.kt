package dev.nadeemaslam.handoff

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import java.io.Closeable
import java.util.concurrent.atomic.AtomicBoolean

/** Entries arrive on the main thread. Close in onStop to release the callback. */
fun ConnectivityManager.observeDefault(emit: (Entry) -> Unit): Closeable {
    val closed = AtomicBoolean()
    val timeline = Timeline(SystemClock.elapsedRealtime())
    fun send(entry: Entry?) {
        if (!closed.get() && entry != null) emit(entry)
    }
    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            send(timeline.available(network.networkHandle, SystemClock.elapsedRealtime()))
        }

        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            val transports = buildList {
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) add("Wi-Fi")
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) add("Cellular")
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) add("Ethernet")
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) add("VPN")
            }.joinToString(" + ").ifEmpty { "Other" }
            val state = Link(transports, caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
            send(timeline.update(network.networkHandle, state, SystemClock.elapsedRealtime()))
        }

        override fun onLost(network: Network) {
            send(timeline.lost(network.networkHandle, SystemClock.elapsedRealtime()))
        }
    }
    registerDefaultNetworkCallback(callback, Handler(Looper.getMainLooper()))
    return Closeable {
        if (closed.compareAndSet(false, true)) unregisterNetworkCallback(callback)
    }
}
