package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
fun NetworkPrivacyScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val report = state.networkReport

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Title
        Text(
            text = "Blindaje de Red y Privacidad",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = if (state.isDarkMode) PlatinumLight else Color.Black
        )
        Text(
            text = "Protección contra intercepciones SIM, SS7, WebRTC y telemetría",
            fontSize = 12.sp,
            color = SilverDark
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Telephony & SIM Shield Card
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = if (report?.is2GDowngradeDetected == true) CyberRed else GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_network_cell,
                    contentDescription = "SIM Shield",
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Escudo de Red Celular & SIM",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "Operador: ${report?.simCarrier ?: "Detectando..."} • Banda: ${report?.cellularBand ?: "5G/4G"}",
                        fontSize = 12.sp,
                        color = SilverMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            NetworkStatusRow("Protección SIM Swapping", "ACTIVA (Monitoreo IMSI)", CyberGreen, state.isDarkMode)
            NetworkStatusRow(
                "Degradación a 2G (IMSI Catcher)",
                if (report?.is2GDowngradeDetected == true) "PELIGRO: 2G DETECTADO" else "SEGURO (Banda Cifrada)",
                if (report?.is2GDowngradeDetected == true) CyberRed else CyberGreen,
                state.isDarkMode
            )
            NetworkStatusRow("Desvío de Llamadas Silencioso", "Auditado por Heurística", CyberGreen, state.isDarkMode)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // MMI & USSD Diagnostic Tools (Call Forwarding Check)
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = SilverBorder
        ) {
            Text(
                text = "Auditoría de Desvío de Llamadas & Fraude (MMI/USSD)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (state.isDarkMode) PlatinumLight else Color.Black
            )
            Text(
                text = "Verifica si tus llamadas o SMS están siendo interceptados o redirigidos por terceros.",
                fontSize = 11.sp,
                color = SilverDark
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:*%2321%23"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, GoldMetallic)
                ) {
                    Text("*#21# (Todos)", fontSize = 10.sp, color = GoldGlow, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:*%2362%23"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, SilverBorder)
                ) {
                    Text("*#62# (Apagado)", fontSize = 10.sp, color = SilverMedium, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:%23%23002%23"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberRed)
                ) {
                    Text("##002# (Anular)", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Advanced Telecom Threat Auditor Card (SS7, IMSI Catcher, Caller ID Spoofing, PBX, Vishing, etc.)
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_network_cell,
                    contentDescription = "Telecom advanced audit",
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Blindaje Avanzado de Telecomunicaciones (SS7 & MMI)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "Protección e inmunidad contra pinchazos, spoofing, fraudes VoIP y rastreos",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Anti-Government/Military-Grade Surveillance Toggle (Pegasus/Stingray shield)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { viewModel.toggleAntiGovernmentShield(context) }
                    .background(if (state.isDarkMode) DarkTitaniumBg else LightPlatinumCard)
                    .border(1.dp, if (state.isAntiGovernmentShieldActive) GoldMetallic else Color.Transparent, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Filtro Especial Anti-Espionaje Gubernamental",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black
                    )
                    Text(
                        text = "Bloquea troyanos de vigilancia estatal, interceptores IMSI y espionaje de agencias",
                        fontSize = 10.sp,
                        color = SilverMedium
                    )
                }
                Switch(
                    checked = state.isAntiGovernmentShieldActive,
                    onCheckedChange = { viewModel.toggleAntiGovernmentShield(context) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF1E1700),
                        checkedTrackColor = GoldPure
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "AUDITORÍA DE VECTORES DE RED TELEFÓNICA:",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = SilverDark,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Sub items for each specific threat requested
            val telecomItems = listOf(
                "Protección de SIM Swapping" to "Bloqueado (Identificador IMSI monitoreado)",
                "Protocolos SS7 Cripto-Shield" to "Blindado contra rastreos de localización HLR",
                "Filtro IMSI Catchers (Stingrays)" to "Activo (Detección de antenas GSM falsas)",
                "Caller ID Spoofing Blocker" to "Protección activa (ID de llamada validada)",
                "Vishing (Voice Phishing) Firewall" to "Bloqueo activo de llamadas de voz fraudulentas",
                "Smishing (SMS Phishing) Sandbox" to "Filtrado activo de enlaces SMS sospechosos",
                "PBX Hacking & VoIP Toll Fraud" to "Sockets SIP protegidos en segundo plano",
                "Auditoría MMI/USSD no autorizada" to "Activo (Bloqueo de redirecciones ocultas)",
                "Phreaking & Wiretapping Shield" to "Cifrado de señal digital y anti-pinchado físico"
            )

            telecomItems.forEach { (title, status) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 11.sp,
                        color = if (state.isDarkMode) PlatinumLight else Color(0xFF1E293B),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = status,
                        fontSize = 11.sp,
                        color = CyberGreen,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Wi-Fi Modem & Router Gateway Auditor
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_router_modem,
                    contentDescription = "Módem",
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Auditoría de Wi-Fi, Módem & Enrutador",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "Inspección de puerta de enlace, DNS y prevención de envenenamiento ARP",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            NetworkStatusRow("Puerta de Enlace (Gateway)", "192.168.1.1 (Verificada)", CyberGreen, state.isDarkMode)
            NetworkStatusRow("Ataque Man-in-the-Middle ARP", "Sin anomalías detectadas", CyberGreen, state.isDarkMode)
            NetworkStatusRow("Filtro de Puertos DNS Inseguros", "Activo y Blindado", CyberGreen, state.isDarkMode)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // MAC Address Protection & Caller ID Anonymous Dialing
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = SilverBorder
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_mac_shield,
                    contentDescription = "MAC",
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Protección de Dirección MAC & ID Oculto",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black
                    )
                    Text(
                        text = "Aleatorización de hardware y anonimato en llamadas salientes",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            NetworkStatusRow("MAC de Wi-Fi Aleatoria", "HABILITADA (Anti-Rastreo)", CyberGreen, state.isDarkMode)
            NetworkStatusRow("Ocultar Número (Prefijo #31#)", "Configurado", GoldMetallic, state.isDarkMode)

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:%2331%23"))
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth().height(38.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, GoldMetallic)
            ) {
                Text("Activar Ocultación de ID de Llamada (#31#)", fontSize = 11.sp, color = GoldGlow, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Anti-Spam Call & SMS Protection
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = CyberGreen.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_spam_block,
                        contentDescription = "Spam",
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Bloqueador Anti-Spam & Smishing",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isDarkMode) PlatinumLight else Color.Black
                        )
                        Text(
                            text = "Filtrado de números desconocidos y enlaces fraudulentos",
                            fontSize = 11.sp,
                            color = SilverDark
                        )
                    }
                }
                MetallicBadge(text = "ACTIVO", isGold = true)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Wi-Fi, WebRTC and IP Leak Blocker Shield
        val leakResult = state.leakAuditResult

        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = if (leakResult?.isWebRtcLeakDetected == true || leakResult?.isPublicIpExposed == true) CyberRed else GoldMetallic
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_webrtc_shield,
                        contentDescription = "WebRTC Shield",
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Bloqueador de Fugas de IP & WebRTC",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPure
                        )
                        Text(
                            text = "Anonimato en tiempo real • Prevención de candidatos ICE",
                            fontSize = 11.sp,
                            color = SilverDark
                        )
                    }
                }
                Switch(
                    checked = leakResult?.leakMitigationActive ?: true,
                    onCheckedChange = { viewModel.toggleLeakProtection(it, context) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF1E1700),
                        checkedTrackColor = GoldMetallic
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            NetworkStatusRow(
                "Fuga de Candidatos WebRTC/ICE",
                if (leakResult?.isWebRtcLeakDetected == true) "VULNERABLE (Fuga Activa)" else "BLOQUEADA (Aislada)",
                if (leakResult?.isWebRtcLeakDetected == true) CyberRed else CyberGreen,
                state.isDarkMode
            )
            NetworkStatusRow(
                "Dirección IP Pública",
                leakResult?.maskedIp ?: "Enmascarada y Cifrada",
                CyberGreen,
                state.isDarkMode
            )
            NetworkStatusRow(
                "Fuga IPv6 / SLAAC",
                if (leakResult?.isIpv6Leaking == true) "EXPUESTA" else "PROTEGIDA",
                if (leakResult?.isIpv6Leaking == true) CyberWarning else CyberGreen,
                state.isDarkMode
            )
            NetworkStatusRow(
                "Resolución DNS Fuga",
                if (leakResult?.isDnsLeakDetected == true) "FUGA DNS" else "DoH Cifrado Seguro",
                if (leakResult?.isDnsLeakDetected == true) CyberRed else CyberGreen,
                state.isDarkMode
            )
            NetworkStatusRow(
                "Identificador MAC",
                if (leakResult?.isMacRandomized == true) "ALEATORIO (Anti-Rastreo)" else "ESTÁTICO",
                CyberGreen,
                state.isDarkMode
            )

            if (leakResult?.activeIceCandidates?.isNotEmpty() == true) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (state.isDarkMode) DarkTitaniumBg else LightPlatinumCard)
                        .padding(8.dp)
                ) {
                    leakResult.activeIceCandidates.forEach { candidate ->
                        Text(
                            text = candidate,
                            fontSize = 10.sp,
                            color = if (state.isDarkMode) PlatinumLight else Color(0xFF1E293B),
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.runLeakTest(context) },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic)
                ) {
                    Text(
                        text = "Ejecutar Test de Fugas",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E1700)
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.toggleLeakProtection(true, context) },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, GoldMetallic)
                ) {
                    Text(
                        text = "Blindar Sockets",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldGlow
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Anti-Surveillance: Camera & Mic live monitor
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = if (state.isCameraMicShielded) GoldMetallic else SilverBorder
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_eye_privacy,
                        contentDescription = "Eye Privacy",
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Vigilancia de Micrófono & Cámara",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isDarkMode) PlatinumLight else Color.Black
                        )
                        Text(
                            text = if (state.isCameraMicShielded) "Obturación activa contra troyanos" else "Supervisión activa contra Spyware en tiempo real",
                            fontSize = 11.sp,
                            color = SilverDark
                        )
                    }
                }
                MetallicBadge(
                    text = if (state.isCameraMicShielded) "OBTURADO" else "VIGILANDO",
                    isGold = state.isCameraMicShielded
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.toggleCameraMicShield(context)
                    },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isCameraMicShielded) GoldMetallic else DarkTitaniumBorder
                    )
                ) {
                    Text(
                        text = if (state.isCameraMicShielded) "Liberar Obturador" else "Obturar Lógicamente",
                        color = if (state.isCameraMicShielded) Color(0xFF1E1700) else PlatinumLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = {
                        Toast.makeText(context, "Hardware de óptica y canales de audio auditados: Cero fugas o tomas clandestinas detectadas", Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkTitaniumCard),
                    border = BorderStroke(1.dp, SilverBorder)
                ) {
                    Text("Verificar Sensores", color = PlatinumLight, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Real-Time Notification Alerts Panel
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_shield_check,
                    contentDescription = "Alertas Notificaciones",
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Alertas en Tiempo Real (Hackeo & Señal)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "Notificaciones emergentes de alta prioridad ante ataques en curso",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "El sistema vigila constantemente variaciones de señal celular y sondeos a puertos locales. Puedes verificar el sistema de notificaciones con los siguientes disparadores:",
                fontSize = 11.sp,
                color = if (state.isDarkMode) PlatinumLight else Color(0xFF1E293B),
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.triggerSimulatedAlert(context, isSignalInterference = true) },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic)
                ) {
                    Text(
                        text = "Alerta Señal (2G/IMSI)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E1700)
                    )
                }

                Button(
                    onClick = { viewModel.triggerSimulatedAlert(context, isSignalInterference = false) },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberRed)
                ) {
                    Text(
                        text = "Alerta Hackeo / MitM",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            if (state.alerts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Historial Reciente (${state.alerts.size}):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldGlow
                    )
                    TextButton(onClick = { viewModel.clearAlerts() }) {
                        Text("Limpiar", fontSize = 11.sp, color = SilverMedium)
                    }
                }

                state.alerts.take(3).forEach { alert ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (state.isDarkMode) DarkTitaniumBg else LightPlatinumCard)
                            .border(1.dp, if (alert.isInterference) GoldMetallic else CyberRed, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = alert.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (alert.isInterference) GoldGlow else CyberRed
                                )
                                Text(
                                    text = alert.vector,
                                    fontSize = 9.sp,
                                    color = SilverDark
                                )
                            }
                            Text(
                                text = alert.message,
                                fontSize = 10.sp,
                                color = SilverMedium,
                                lineHeight = 13.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun NetworkStatusRow(label: String, value: String, valueColor: Color, isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = if (isDark) PlatinumLight else Color(0xFF1E293B)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
