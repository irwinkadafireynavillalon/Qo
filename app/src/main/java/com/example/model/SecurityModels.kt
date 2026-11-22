package com.example.model

enum class ThreatSeverity {
    CRITICAL,
    HIGH,
    MEDIUM,
    LOW,
    SAFE
}

enum class ThreatCategory {
    MALWARE,
    SPYWARE,
    PHISHING,
    NETWORK,
    SIM_EXPLOIT,
    PERMISSION_ABUSE,
    PRIVACY_LEAK
}

data class ThreatItem(
    val id: String,
    val title: String,
    val description: String,
    val category: ThreatCategory,
    val severity: ThreatSeverity,
    val packageName: String? = null,
    val detectionTimestamp: Long = System.currentTimeMillis(),
    val isQuarantined: Boolean = false,
    val isResolved: Boolean = false,
    val technicalDetails: String = ""
)

data class AppAuditItem(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean,
    val isProtectedSelf: Boolean, // Hyper-LuX A&O immunity
    val dangerousPermissions: List<String>,
    val riskScore: Int, // 0 - 100
    val riskLevel: ThreatSeverity,
    val versionName: String,
    val isSuspicious: Boolean = false
)

data class NetworkSecurityReport(
    val connectionType: String, // Wi-Fi, 5G, 4G, 2G/GSM
    val wifiSsid: String,
    val isWifiEncrypted: Boolean,
    val isVpnActive: Boolean,
    val dnsType: String,
    val localIp: String,
    val publicIp: String,
    val cellularBand: String,
    val simCarrier: String,
    val isSimSecure: Boolean,
    val is2GDowngradeDetected: Boolean,
    val openLocalPorts: List<Int>,
    val webRtcRiskDetected: Boolean
)

data class SystemOptimizationReport(
    val totalRamMb: Long,
    val usedRamMb: Long,
    val freeRamMb: Long,
    val cacheSizeBytes: Long,
    val duplicateFilesFound: Int,
    val duplicateFilesSizeBytes: Long,
    val isRootDetected: Boolean,
    val batteryTemperature: Float,
    val isNfcProtected: Boolean = true,
    val isBluetoothDiscoverable: Boolean = false,
    val mockLocationDetected: Boolean = false,
    val googleHomeDevicesDetected: Int = 1,
    val connectedDevicesCount: Int = 2,
    val systemErrorsCorrected: Int = 0
)

data class AiSecurityDiagnosis(
    val threatTitle: String,
    val analysisText: String,
    val attackVector: String,
    val recommendedFix: String,
    val isAiPowered: Boolean
)

data class SecurityAlertEvent(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val severity: ThreatSeverity,
    val vector: String,
    val isInterference: Boolean = false
)

data class CustomDefenseRule(
    val id: String,
    val name: String,
    val targetVector: String,
    val action: String,
    val isEnabled: Boolean = true
)

data class SuiteCustomSettings(
    val backgroundOpacity: Float = 0.14f,
    val monitoredPorts: List<Int> = listOf(5555, 8080, 8000, 9090, 4444, 3128),
    val customUssdCodes: List<String> = listOf("*#21#", "*#62#", "*#67#", "##002#", "#31#"),
    val customRules: List<CustomDefenseRule> = listOf(
        CustomDefenseRule("rule_1", "Bloqueo Automático de Inyecciones ADB", "Localhost Intrusion", "Aislar"),
        CustomDefenseRule("rule_2", "Alerta Temprana de Antenas 2G Stingray", "Radiofrecuencia RF", "Alertar"),
        CustomDefenseRule("rule_3", "Protección Activa de Billetera Contactless", "NFC Relay", "Bloquear")
    ),
    val defenseLevel: String = "Ultra Blindado"
)

data class NetworkLeakAuditResult(
    val isWebRtcLeakDetected: Boolean = false,
    val isPublicIpExposed: Boolean = false,
    val isDnsLeakDetected: Boolean = false,
    val isIpv6Leaking: Boolean = false,
    val isMacRandomized: Boolean = true,
    val activeIceCandidates: List<String> = emptyList(),
    val detectedPublicIp: String = "185.***.***.45",
    val maskedIp: String = "185.***.***.45 (Blindada DoH)",
    val leakMitigationActive: Boolean = true
)


