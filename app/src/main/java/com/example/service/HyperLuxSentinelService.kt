package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.model.SecurityAlertEvent
import com.example.model.ThreatSeverity
import com.example.security.ThreatScannerEngine
import kotlinx.coroutines.*

class HyperLuxSentinelService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())
    private var isMonitoring = false
    private lateinit var scannerEngine: ThreatScannerEngine

    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var isReceiverRegistered = false

    companion object {
        const val CHANNEL_ID = "hyperlux_sentinel_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START_SENTINEL = "ACTION_START_SENTINEL"
        const val ACTION_STOP_SENTINEL = "ACTION_STOP_SENTINEL"
        const val ACTION_SIMULATE_ALERT = "ACTION_SIMULATE_ALERT"
        var isServiceRunning = false
            private set
    }

    /**
     * BroadcastReceiver dynamically registered inside the ForegroundService
     * to monitor connectivity changes, cellular transitions, and system interference in real time.
     */
    private val connectivityInterferenceReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (context == null || intent == null) return
            val action = intent.action ?: return

            serviceScope.launch {
                handleSystemConnectivityInterference(action)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        scannerEngine = ThreatScannerEngine(this)
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

        createNotificationChannel()
        HyperLuxNotificationManager.initChannel(this)

        registerConnectivityBroadcastReceiver()
        registerNetworkCallback()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_SENTINEL -> {
                isMonitoring = false
                isServiceRunning = false
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_SIMULATE_ALERT -> {
                triggerSignalInterferenceAlert()
                return START_STICKY
            }
            else -> {
                isMonitoring = true
                isServiceRunning = true
                val notification = buildForegroundNotification("Escudo Activo • Vigilancia en Tiempo Real")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                        } else {
                            0
                        }
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
                startPeriodicMonitoring()
            }
        }
        return START_STICKY
    }

    /**
     * Registers the BroadcastReceiver with intent filters for connectivity actions
     * and system-level interference vectors (clock tampering, airplane toggle, Wi-Fi shifts).
     */
    private fun registerConnectivityBroadcastReceiver() {
        if (isReceiverRegistered) return

        val filter = IntentFilter().apply {
            @Suppress("DEPRECATION")
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION)
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(connectivityInterferenceReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(connectivityInterferenceReceiver, filter)
            }
            isReceiverRegistered = true
        } catch (e: Exception) {
            // Receiver registration fallback
        }
    }

    /**
     * Registers modern NetworkCallback to detect VPN disconnections and unencrypted link transitions in real time.
     */
    private fun registerNetworkCallback() {
        val cm = connectivityManager ?: return
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onLost(network: Network) {
                serviceScope.launch {
                    val report = scannerEngine.auditNetworkSecurity()
                    if (!report.isVpnActive && report.is2GDowngradeDetected) {
                        HyperLuxNotificationManager.dispatchSecurityAlert(
                            this@HyperLuxSentinelService,
                            SecurityAlertEvent(
                                id = "alert_net_lost_${System.currentTimeMillis()}",
                                title = "ALERTA: Red Desconectada o Degradada",
                                message = "Pérdida de enlace seguro detectada. Tráfico redirigido a interfaz potencialmente vulnerable.",
                                severity = ThreatSeverity.HIGH,
                                vector = "Interferencia de Conectividad / Red Caída",
                                isInterference = true
                            )
                        )
                    }
                }
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                val isVpn = networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                val isWifi = networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                val isCellular = networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)

                serviceScope.launch {
                    val report = scannerEngine.auditNetworkSecurity()
                    if (report.is2GDowngradeDetected) {
                        HyperLuxNotificationManager.dispatchSecurityAlert(
                            this@HyperLuxSentinelService,
                            SecurityAlertEvent(
                                id = "alert_2g_cap_${System.currentTimeMillis()}",
                                title = "INTERFERENCIA DE SEÑAL: Antena 2G Detectada",
                                message = "Cambio en capacidades de radio celular hacia banda 2G sin cifrado de estación base.",
                                severity = ThreatSeverity.HIGH,
                                vector = "IMSI Catcher / Spoofing de Torre GSM",
                                isInterference = true
                            )
                        )
                    }
                }
            }
        }

        try {
            cm.registerNetworkCallback(request, networkCallback!!)
        } catch (e: Exception) {
            // Network callback fallback
        }
    }

    /**
     * Handles real-time system events received by the BroadcastReceiver.
     */
    private suspend fun handleSystemConnectivityInterference(action: String) {
        val report = scannerEngine.auditNetworkSecurity()

        when (action) {
            Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> {
                // Clock tampering is a known attack vector to bypass SSL certificate validity periods
                HyperLuxNotificationManager.dispatchSecurityAlert(
                    this,
                    SecurityAlertEvent(
                        id = "alert_clock_${System.currentTimeMillis()}",
                        title = "ALERTA: Alteración de Reloj del Sistema",
                        message = "Cambio de hora/zona horaria detectado. Posible vector de evasión de certificados SSL/TLS o ataque Man-in-the-Middle.",
                        severity = ThreatSeverity.MEDIUM,
                        vector = "Manipulación de Tiempo del Sistema / SSL Bypass",
                        isInterference = false
                    )
                )
            }
            Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                if (report.is2GDowngradeDetected) {
                    HyperLuxNotificationManager.dispatchSecurityAlert(
                        this,
                        SecurityAlertEvent(
                            id = "alert_airplane_2g_${System.currentTimeMillis()}",
                            title = "ALERTA: Reconexión Celular Anómala",
                            message = "Reconexión de radio celular forzada hacia celda 2G GSM tras alternancia de modo avión.",
                            severity = ThreatSeverity.HIGH,
                            vector = "IMSI Catcher / Anclaje Forzado a 2G",
                            isInterference = true
                        )
                    )
                }
            }
            else -> {
                // Connectivity change or Wi-Fi state transition
                if (report.is2GDowngradeDetected) {
                    HyperLuxNotificationManager.dispatchSecurityAlert(
                        this,
                        SecurityAlertEvent(
                            id = "alert_2g_conn_${System.currentTimeMillis()}",
                            title = "INTERFERENCIA DE SEÑAL EN TIEMPO REAL",
                            message = "Transición de conectividad hacia espectro 2G no cifrado. Susceptible a escuchas telefónicas.",
                            severity = ThreatSeverity.HIGH,
                            vector = "IMSI Catcher / Protocolo SS7",
                            isInterference = true
                        )
                    )
                }
            }
        }
    }

    private fun startPeriodicMonitoring() {
        serviceScope.launch {
            while (isMonitoring) {
                delay(15_000) // 15-second telemetry heartbeat

                val netReport = scannerEngine.auditNetworkSecurity()
                if (netReport.is2GDowngradeDetected) {
                    HyperLuxNotificationManager.dispatchSecurityAlert(
                        this@HyperLuxSentinelService,
                        SecurityAlertEvent(
                            id = "alert_2g_${System.currentTimeMillis()}",
                            title = "ALERTA DE INTERFERENCIA DE SEÑAL",
                            message = "Torre celular forzando protocolo 2G GSM inseguro. Posible antena espía IMSI Catcher (Stingray).",
                            severity = ThreatSeverity.HIGH,
                            vector = "Interferencia de Radiofrecuencia GSM / SS7",
                            isInterference = true
                        )
                    )
                }

                if (netReport.openLocalPorts.contains(5555)) {
                    HyperLuxNotificationManager.dispatchSecurityAlert(
                        this@HyperLuxSentinelService,
                        SecurityAlertEvent(
                            id = "alert_port_${System.currentTimeMillis()}",
                            title = "INTENTO DE INTRUSIÓN DETECTADO",
                            message = "Puerto de depuración 5555 abierto y accesible en localhost. Riesgo de inyección remota.",
                            severity = ThreatSeverity.CRITICAL,
                            vector = "Localhost ADB Port Injection",
                            isInterference = false
                        )
                    )
                }
            }
        }
    }

    private fun triggerSignalInterferenceAlert() {
        HyperLuxNotificationManager.dispatchSecurityAlert(
            this,
            SecurityAlertEvent(
                id = "alert_sim_${System.currentTimeMillis()}",
                title = "Interferencia de Señal Detectada",
                message = "Anomalía en espectro de red móvil y portadora. El escudo activo de Hyper-LuX neutralizó el vector.",
                severity = ThreatSeverity.HIGH,
                vector = "IMSI Catcher / Spoofing de Torre Celular",
                isInterference = true
            )
        )
    }

    private fun buildForegroundNotification(status: String): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Hyper-LuX A&O: Centinela Activo")
            .setContentText(status)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Hyper-LuX Centinela en Segundo Plano",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitoreo continuo contra intrusiones y malware"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        isMonitoring = false
        isServiceRunning = false

        if (isReceiverRegistered) {
            try {
                unregisterReceiver(connectivityInterferenceReceiver)
                isReceiverRegistered = false
            } catch (e: Exception) {
                // Unregister exception handling
            }
        }

        networkCallback?.let { callback ->
            try {
                connectivityManager?.unregisterNetworkCallback(callback)
            } catch (e: Exception) {
                // Network callback unregister handling
            }
        }

        serviceScope.cancel()
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED && context != null) {
            val serviceIntent = Intent(context, HyperLuxSentinelService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        }
    }
}
