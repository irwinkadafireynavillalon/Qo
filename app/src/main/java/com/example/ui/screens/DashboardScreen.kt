package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@Composable
fun DashboardScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Royal Shield Crest
        MetallicShieldCrest(
            isScanning = state.isScanning,
            score = state.securityScore,
            onClick = { viewModel.startDeepScan() }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Scanning Status Bar
        AnimatedVisibility(visible = state.isScanning) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { state.scanProgress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = GoldMetallic,
                    trackColor = DarkTitaniumBorder,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${state.scanProgress}% • ${state.scanStatusText}",
                    color = GoldGlow,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        if (!state.isScanning) {
            Text(
                text = state.scanStatusText,
                color = if (state.threats.isEmpty()) CyberGreen else CyberWarning,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Action Button: Iniciar Escaneo Completo
        MetallicButton(
            text = if (state.isScanning) "ESCANEANDO SISTEMA..." else "INICIAR ESCANEO PROFUNDO",
            onClick = { viewModel.startDeepScan() },
            iconRes = R.drawable.ic_shield_scan,
            enabled = !state.isScanning,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Overview Metric Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Threats Card
            MetallicCard(
                modifier = Modifier.weight(1f),
                isDark = state.isDarkMode,
                borderColor = if (state.threats.isEmpty()) CyberGreen.copy(alpha = 0.5f) else CyberRed.copy(alpha = 0.8f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_bug_hunt,
                        contentDescription = "Amenazas",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Amenazas",
                        fontSize = 12.sp,
                        color = SilverMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${state.threats.size}",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (state.threats.isEmpty()) CyberGreen else CyberRed
                )
                Text(
                    text = if (state.threats.isEmpty()) "Dispositivo seguro" else "Acción requerida",
                    fontSize = 11.sp,
                    color = SilverDark
                )
            }

            // Permissions Audited Card
            MetallicCard(
                modifier = Modifier.weight(1f),
                isDark = state.isDarkMode,
                borderColor = GoldMetallic.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_permission_gear,
                        contentDescription = "Permisos",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Aplicaciones",
                        fontSize = 12.sp,
                        color = SilverMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${state.apps.size}",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldPure
                )
                Text(
                    text = "Permisos auditados",
                    fontSize = 11.sp,
                    color = SilverDark
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Real-Time Background Protection Toggle Banner
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SvgIcon(
                        resourceId = R.drawable.ic_shield_check,
                        contentDescription = "Escudo Centinela",
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Escudo en Segundo Plano",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isDarkMode) PlatinumLight else Color.Black
                        )
                        Text(
                            text = if (state.isSentinelActive) "Vigilancia constante activa" else "Protección pausada",
                            fontSize = 12.sp,
                            color = if (state.isSentinelActive) CyberGreen else CyberWarning
                        )
                    }
                }
                Switch(
                    checked = state.isSentinelActive,
                    onCheckedChange = { viewModel.toggleSentinelService(context) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF1E1700),
                        checkedTrackColor = GoldMetallic,
                        uncheckedThumbColor = SilverMedium,
                        uncheckedTrackColor = DarkTitaniumBorder
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cúpula de Desviación de Ingeniería Social & Hacker Profile Card
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_key_password,
                        contentDescription = "Hacker Profile Block",
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Cúpula Anti-Hackeo & Ingeniería Social",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPure
                        )
                        Text(
                            text = if (state.antiHatShieldEnabled) "Blindaje heurístico contra perfiles Hacker y suplantaciones" else "Cúpula en modo de monitoreo pasivo",
                            fontSize = 11.sp,
                            color = SilverDark
                        )
                    }
                }
                Switch(
                    checked = state.antiHatShieldEnabled,
                    onCheckedChange = { viewModel.toggleAntiHatShield(context) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF1E1700),
                        checkedTrackColor = GoldMetallic
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "CORTAFUEGOS HEURÍSTICO MULTI-CAPA:",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = SilverDark,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Sub lists of hacker profiles & technical attacks blocked
            val blocks = listOf(
                "Perfiles Black Hat / Grey Hat" to "Cúpula Blindada",
                "Ingeniería Social (Phishing, Smishing, Vishing)" to "Filtros Activos",
                "Ataques DDoS / DoS local" to "Mitigación Proxy",
                "Inyecciones de Código (SQLi, XSS)" to "Cifrado Sockets",
                "Fuerza Bruta & Credential Stuffing" to "Módulo Seguro",
                "Ataques Zero-Day & Spoofing Heurístico" to "Heurística Activa",
                "Script Kiddies & Hacktivismo" to "Desviador de Puerto"
            )

            blocks.forEach { (title, status) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 11.sp,
                        color = if (state.isDarkMode) PlatinumLight else Color(0xFF1E293B)
                    )
                    Text(
                        text = status,
                        fontSize = 11.sp,
                        color = if (state.antiHatShieldEnabled) CyberGreen else SilverDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Security Defense Pillars
        Text(
            text = "DEFENSAS ACTIVAS HYPER-LUX A&O",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = GoldMetallic,
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp)
        )

        DefensePillarRow(
            title = "Blindaje SIM & Protocolos SS7",
            desc = "Monitorea ataques IMSI Catcher y degradación a 2G insegura",
            iconRes = R.drawable.ic_network_cell,
            status = "ACTIVO",
            isDark = state.isDarkMode
        )

        DefensePillarRow(
            title = "Anti-Espía & Sensores",
            desc = "Supervisa accesos no autorizados a Cámara, Micrófono y GPS",
            iconRes = R.drawable.ic_eye_privacy,
            status = "PROTEGIDO",
            isDark = state.isDarkMode
        )

        DefensePillarRow(
            title = "Aislamiento WebRTC & Localhost",
            desc = "Previene fugas de dirección IP pública y puertos de depuración",
            iconRes = R.drawable.ic_shield_scan,
            status = "BLINDADO",
            isDark = state.isDarkMode
        )

        DefensePillarRow(
            title = "Optimizador & Memoria Limpia",
            desc = "Depuración de caché, archivos duplicados y consumo en segundo plano",
            iconRes = R.drawable.ic_cleaner,
            status = "DISPONIBLE",
            isDark = state.isDarkMode
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun DefensePillarRow(
    title: String,
    desc: String,
    iconRes: Int,
    status: String,
    isDark: Boolean
) {
    MetallicCard(
        isDark = isDark,
        borderColor = SilverBorder,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SvgIcon(
                resourceId = iconRes,
                contentDescription = title,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) PlatinumLight else Color(0xFF0F172A)
                )
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = SilverDark,
                    lineHeight = 15.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            MetallicBadge(text = status, isGold = true)
        }
    }
}
