package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ThreatCategory
import com.example.model.ThreatItem
import com.example.model.ThreatSeverity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@Composable
fun OptimizerAiScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val opt = state.optimizationReport

    var customQuestion by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "Optimizador & Diagnóstico IA",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = if (state.isDarkMode) PlatinumLight else Color.Black
        )
        Text(
            text = "Depuración de rendimiento y motor de autocorrección inteligente",
            fontSize = 12.sp,
            color = SilverDark
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Success cleanup banner
        state.cleanSuccessMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyberGreen.copy(alpha = 0.2f))
                    .border(1.dp, CyberGreen, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = msg,
                    color = CyberGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // RAM & Memory Card
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_cpu_chip,
                        contentDescription = "RAM",
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Memoria RAM del Dispositivo",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPure
                        )
                        Text(
                            text = "En uso: ${opt?.usedRamMb ?: 0} MB • Libre: ${opt?.freeRamMb ?: 0} MB",
                            fontSize = 12.sp,
                            color = SilverMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val ramPercent = if ((opt?.totalRamMb ?: 0L) > 0) {
                (opt?.usedRamMb?.toFloat() ?: 0f) / (opt?.totalRamMb?.toFloat() ?: 1f)
            } else 0.4f

            LinearProgressIndicator(
                progress = { ramPercent.coerceIn(0.1f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = GoldMetallic,
                trackColor = DarkTitaniumBorder
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Cache & Duplicate Files Cleaner Card
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = SilverBorder
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_cleaner,
                    contentDescription = "Limpiador",
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Limpieza de Caché & Duplicados",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black
                    )
                    val cacheMb = ((opt?.cacheSizeBytes ?: 0L) / (1024 * 1024)).coerceAtLeast(0)
                    Text(
                        text = "Caché residual: $cacheMb MB • Archivos duplicados: ${opt?.duplicateFilesFound ?: 0}",
                        fontSize = 12.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetallicButton(
                    text = "Limpiar Caché",
                    onClick = { viewModel.cleanDeviceOptimization(context) },
                    iconRes = R.drawable.ic_cleaner,
                    enabled = !state.isCleaning,
                    modifier = Modifier.weight(1f).height(44.dp)
                )

                Button(
                    onClick = { viewModel.cleanDuplicates(context) },
                    enabled = !state.isCleaning,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldDeep)
                ) {
                    SvgIcon(
                        resourceId = R.drawable.ic_duplicate_files,
                        contentDescription = "Duplicados",
                        modifier = Modifier.size(18.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Borrar Duplicados", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hardware Connections, Multi-Device & Wallet Shield Card
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_nfc_wallet,
                    contentDescription = "Billetera y Conexiones",
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Conexiones, Billetera & Multi-Dispositivo",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "Control activo de Bluetooth, NFC, GPS y dispositivos vinculados",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // NFC Wallet Block
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { viewModel.toggleNfcProtection(context) }
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(resourceId = R.drawable.ic_nfc_wallet, contentDescription = "Wallet", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Bloqueo de Billetera & Skimming NFC",
                        fontSize = 12.sp,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black,
                        fontWeight = FontWeight.Medium
                    )
                }
                MetallicBadge(
                    text = if (state.isNfcProtected) "BLINDADO" else "DESACTIVADO",
                    isGold = state.isNfcProtected
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Bluetooth invisibility lock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { viewModel.toggleBluetoothVisibility(context) }
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(resourceId = R.drawable.ic_bluetooth_lock, contentDescription = "Bluetooth", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Bluetooth Invisible & Anti-Sniffing",
                        fontSize = 12.sp,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black,
                        fontWeight = FontWeight.Medium
                    )
                }
                MetallicBadge(
                    text = if (state.isBluetoothInvisible) "OCULTO" else "VISIBLE",
                    isGold = state.isBluetoothInvisible
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // GPS Spoofing Hardening
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { viewModel.toggleGpsHardening(context) }
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(resourceId = R.drawable.ic_location_shield, contentDescription = "GPS", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ubicación GPS & Anti-Mock Spoofing",
                        fontSize = 12.sp,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black,
                        fontWeight = FontWeight.Medium
                    )
                }
                MetallicBadge(
                    text = if (state.isGpsHardened) "BLINDADO" else "ESTÁNDAR",
                    isGold = state.isGpsHardened
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Google Home Devices Anti-Eavesdropping Shield
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { viewModel.toggleGoogleHomeShield(context) }
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(resourceId = R.drawable.ic_devices_multidevice, contentDescription = "IoT", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Google Home & IoT Anti-Escucha",
                        fontSize = 12.sp,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black,
                        fontWeight = FontWeight.Medium
                    )
                }
                MetallicBadge(
                    text = if (state.isGoogleHomeShielded) "PROTEGIDO" else "ESTÁNDAR",
                    isGold = state.isGoogleHomeShielded
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Gemini AI Security Analyst & Self-Correction
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_ai_spark,
                    contentDescription = "AI Spark",
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Motor de Autocorrección Hyper-LuX AI",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "Autocorrección activa • ${opt?.systemErrorsCorrected ?: 0} correcciones aplicadas",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // AI Consultation Box
            OutlinedTextField(
                value = customQuestion,
                onValueChange = { customQuestion = it },
                placeholder = { Text("Consultar vector o anomalía...", color = SilverDark, fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldMetallic,
                    unfocusedBorderColor = SilverBorder,
                    focusedTextColor = if (state.isDarkMode) PlatinumLight else Color.Black,
                    unfocusedTextColor = if (state.isDarkMode) PlatinumLight else Color.Black
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val queryText = customQuestion.ifBlank { "Auditoría completa de vectores Zero-Day y troyanos bancarios" }
                        val customThreat = ThreatItem(
                            id = "custom_audit",
                            title = queryText,
                            description = "Solicitud de autocorrección y auditoría de ciberdefensa",
                            category = ThreatCategory.MALWARE,
                            severity = ThreatSeverity.HIGH,
                            technicalDetails = queryText
                        )
                        viewModel.runAiDiagnosis(customThreat)
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic)
                ) {
                    Text(
                        text = "Analizar con IA",
                        color = Color(0xFF1E1700),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = {
                        viewModel.runSystemSelfRepair(context)
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkTitaniumBorder)
                ) {
                    Text(
                        text = "Autocorrección",
                        color = PlatinumLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI Diagnosis Result Display
        if (state.isAiAnalyzing) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GoldMetallic)
            }
        }

        state.aiDiagnosis?.let { diag ->
            MetallicCard(
                isDark = state.isDarkMode,
                borderColor = GoldPure
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Diagnóstico: ${diag.threatTitle}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldGlow
                    )
                    TextButton(onClick = { viewModel.clearAiDiagnosis() }) {
                        Text("Cerrar", color = SilverMedium, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Vector: ${diag.attackVector}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CyberCyan
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = diag.analysisText,
                    fontSize = 12.sp,
                    color = if (state.isDarkMode) PlatinumLight else Color(0xFF0F172A),
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberGreen.copy(alpha = 0.15f))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Recomendación: ${diag.recommendedFix}",
                        fontSize = 11.sp,
                        color = CyberGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
