package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.model.ThreatItem
import com.example.model.ThreatSeverity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@Composable
fun ThreatsScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Centro de Amenazas",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.isDarkMode) PlatinumLight else Color.Black
                )
                Text(
                    text = "${state.threats.size} vectores identificados",
                    fontSize = 12.sp,
                    color = SilverDark
                )
            }
            MetallicButton(
                text = "Re-Escanear",
                onClick = { viewModel.startDeepScan() },
                iconRes = R.drawable.ic_shield_scan,
                modifier = Modifier.height(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (state.threats.isEmpty()) {
            // Empty State: Shield Clean
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                MetallicCard(
                    isDark = state.isDarkMode,
                    borderColor = CyberGreen.copy(alpha = 0.6f),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        SvgIcon(
                            resourceId = R.drawable.ic_shield_check,
                            contentDescription = "Sin amenazas",
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "¡Dispositivo Blindado!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberGreen
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No se detectaron troyanos, fugas de WebRTC, anomalías de SIM ni aplicaciones maliciosas en el sistema.",
                            fontSize = 13.sp,
                            color = SilverMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(state.threats, key = { it.id }) { threat ->
                    ThreatCardItem(
                        threat = threat,
                        isDark = state.isDarkMode,
                        onNeutralize = { viewModel.neutralizeThreat(threat, context) },
                        onQuarantine = { viewModel.toggleQuarantine(threat, context) },
                        onAiDiagnose = { viewModel.runAiDiagnosis(threat) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ThreatCardItem(
    threat: ThreatItem,
    isDark: Boolean,
    onNeutralize: () -> Unit,
    onQuarantine: () -> Unit,
    onAiDiagnose: () -> Unit
) {
    val severityColor = when (threat.severity) {
        ThreatSeverity.CRITICAL -> CyberRed
        ThreatSeverity.HIGH -> CyberWarning
        ThreatSeverity.MEDIUM -> GoldMetallic
        ThreatSeverity.LOW -> CyberCyan
        ThreatSeverity.SAFE -> CyberGreen
    }

    val severityText = when (threat.severity) {
        ThreatSeverity.CRITICAL -> "CRÍTICO"
        ThreatSeverity.HIGH -> "ALTO RIESGO"
        ThreatSeverity.MEDIUM -> "MEDIO"
        ThreatSeverity.LOW -> "LEVE"
        ThreatSeverity.SAFE -> "SEGURO"
    }

    MetallicCard(
        isDark = isDark,
        borderColor = severityColor.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_bug_hunt,
                    contentDescription = "Threat",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = threat.category.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldMetallic
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(severityColor.copy(alpha = 0.2f))
                    .border(1.dp, severityColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = severityText,
                    color = severityColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = threat.title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) PlatinumLight else Color.Black
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = threat.description,
            fontSize = 12.sp,
            color = SilverMedium,
            lineHeight = 17.sp
        )

        if (threat.technicalDetails.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isDark) DarkTitaniumBg else LightPlatinumCard)
                    .padding(8.dp)
            ) {
                Text(
                    text = threat.technicalDetails,
                    fontSize = 11.sp,
                    color = SilverDark,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Action Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Neutralize button
            Button(
                onClick = onNeutralize,
                modifier = Modifier.weight(1f).height(38.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberRed)
            ) {
                Text(
                    text = if (threat.packageName != null) "Desinstalar" else "Neutralizar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Quarantine button
            OutlinedButton(
                onClick = onQuarantine,
                modifier = Modifier.weight(1f).height(38.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, GoldMetallic),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = GoldGlow
                )
            ) {
                Text(
                    text = if (threat.isQuarantined) "En Cuarentena" else "Aislar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (threat.isQuarantined) CyberGreen else GoldGlow
                )
            }

            // AI Diagnose button
            IconButton(
                onClick = onAiDiagnose,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GoldMetallic.copy(alpha = 0.2f))
                    .border(1.dp, GoldMetallic, RoundedCornerShape(10.dp))
            ) {
                SvgIcon(
                    resourceId = R.drawable.ic_ai_spark,
                    contentDescription = "Diagnóstico IA",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
