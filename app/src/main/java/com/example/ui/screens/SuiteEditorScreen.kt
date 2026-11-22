package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
fun SuiteEditorScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val settings = state.suiteSettings

    var newPortText by remember { mutableStateOf("") }
    var newUssdText by remember { mutableStateOf("") }
    var newRuleName by remember { mutableStateOf("") }
    var newRuleVector by remember { mutableStateOf("") }
    var selectedAction by remember { mutableStateOf("Bloquear") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SvgIcon(
                resourceId = R.drawable.ic_suite_editor,
                contentDescription = "Editor de la Suite",
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Editor & Personalizador Hyper-LuX",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.isDarkMode) PlatinumLight else Color.Black
                )
                Text(
                    text = "Personaliza módulos, reglas defensivas e intensidad de fondo",
                    fontSize = 11.sp,
                    color = SilverDark
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Background Image Overlay Intensity Slider
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Text(
                text = "Fondo de la Interfaz (Emblema Real)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GoldPure
            )
            Text(
                text = "Ajusta la visibilidad y presencia del escudo sagrado en el fondo de la aplicación:",
                fontSize = 11.sp,
                color = SilverDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            Slider(
                value = settings.backgroundOpacity,
                onValueChange = { viewModel.updateBackgroundOpacity(it) },
                valueRange = 0.04f..0.40f,
                colors = SliderDefaults.colors(
                    thumbColor = GoldPure,
                    activeTrackColor = GoldMetallic,
                    inactiveTrackColor = DarkTitaniumBorder
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Sutil (4%)", fontSize = 10.sp, color = SilverDark)
                Text("${(settings.backgroundOpacity * 100).toInt()}% Opacidad", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldGlow)
                Text("Destacado (40%)", fontSize = 10.sp, color = SilverDark)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Defense Profile Selector
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = SilverBorder
        ) {
            Text(
                text = "Perfil de Blindaje del Sistema",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (state.isDarkMode) PlatinumLight else Color.Black
            )
            Text(
                text = "Selecciona la rigurosidad de los filtros heurísticos y cortafuegos:",
                fontSize = 11.sp,
                color = SilverDark
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Estándar", "Avanzado", "Ultra Blindado").forEach { level ->
                    val isSelected = settings.defenseLevel == level
                    Button(
                        onClick = { viewModel.setDefenseLevel(level, context) },
                        modifier = Modifier.weight(1f).height(38.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) GoldMetallic else DarkTitaniumCard
                        ),
                        border = if (isSelected) null else BorderStroke(1.dp, SilverBorder)
                    ) {
                        Text(
                            text = level,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color(0xFF1E1700) else SilverMedium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Custom Monitored Ports Editor
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Text(
                text = "Puertos de Red Vigilados (Localhost / MitM)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GoldPure
            )
            Text(
                text = "Agrega puertos TCP/UDP específicos a supervisar continuamente:",
                fontSize = 11.sp,
                color = SilverDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Chip list of monitored ports
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                settings.monitoredPorts.forEach { port ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (state.isDarkMode) DarkTitaniumBg else LightPlatinumCard)
                            .border(1.dp, GoldMetallic, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = ":$port",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isDarkMode) PlatinumLight else Color.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newPortText,
                    onValueChange = { newPortText = it.filter { ch -> ch.isDigit() } },
                    placeholder = { Text("Ej. 2222", fontSize = 11.sp, color = SilverDark) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldMetallic,
                        unfocusedBorderColor = SilverBorder
                    )
                )

                Button(
                    onClick = {
                        val portNum = newPortText.toIntOrNull()
                        if (portNum != null && portNum in 1..65535) {
                            viewModel.addMonitoredPort(portNum, context)
                            newPortText = ""
                        }
                    },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic)
                ) {
                    Text("+ Agregar", fontSize = 11.sp, color = Color(0xFF1E1700), fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Custom Defense Rules
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = SilverBorder
        ) {
            Text(
                text = "Reglas de Ciberdefensa Personalizadas (${settings.customRules.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (state.isDarkMode) PlatinumLight else Color.Black
            )
            Text(
                text = "Define contramedidas activas para vectores de amenaza particulares:",
                fontSize = 11.sp,
                color = SilverDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            settings.customRules.forEach { rule ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (state.isDarkMode) DarkTitaniumBg else LightPlatinumCard)
                        .border(1.dp, if (rule.isEnabled) GoldMetallic else DarkTitaniumBorder, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (state.isDarkMode) PlatinumLight else Color.Black
                            )
                            Text(
                                text = "Vector: ${rule.targetVector} • Acción: ${rule.action}",
                                fontSize = 10.sp,
                                color = SilverMedium
                            )
                        }
                        Switch(
                            checked = rule.isEnabled,
                            onCheckedChange = { viewModel.toggleCustomRule(rule.id) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF1E1700),
                                checkedTrackColor = GoldMetallic
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = newRuleName,
                onValueChange = { newRuleName = it },
                placeholder = { Text("Nombre de la regla (ej. Bloquear Spoofing GPS)", fontSize = 11.sp, color = SilverDark) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldMetallic,
                    unfocusedBorderColor = SilverBorder
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newRuleVector,
                    onValueChange = { newRuleVector = it },
                    placeholder = { Text("Vector (ej. Phishing, SS7)", fontSize = 11.sp, color = SilverDark) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldMetallic,
                        unfocusedBorderColor = SilverBorder
                    )
                )

                Button(
                    onClick = {
                        if (newRuleName.isNotBlank()) {
                            viewModel.addCustomDefenseRule(newRuleName, newRuleVector, selectedAction, context)
                            newRuleName = ""
                            newRuleVector = ""
                        }
                    },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldDeep)
                ) {
                    Text("+ Crear Regla", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}
