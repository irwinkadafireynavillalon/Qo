package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppAuditItem
import com.example.model.ThreatSeverity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@Composable
fun PermissionsScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val filteredApps = state.apps
        .filter { app ->
            if (state.filterSystemApps) app.isSystemApp else !app.isSystemApp
        }
        .filter { app ->
            if (state.appSearchQuery.isBlank()) true
            else app.appName.contains(state.appSearchQuery, ignoreCase = true) ||
                    app.packageName.contains(state.appSearchQuery, ignoreCase = true)
        }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Title & Header
        Text(
            text = "Centro de Control de Permisos",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = if (state.isDarkMode) PlatinumLight else Color.Black
        )
        Text(
            text = "Supervisión granular de privilegios y seguridad",
            fontSize = 12.sp,
            color = SilverDark
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Immunity Notice
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_shield_check,
                    contentDescription = "Inmunidad",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Aislamiento e Inmunidad Hyper-LuX",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "La revocación de permisos de terceros no afecta el núcleo defensivo de esta aplicación.",
                        fontSize = 11.sp,
                        color = SilverMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // System vs User Apps Segmented Switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.setFilterSystemApps(false) },
                modifier = Modifier.weight(1f).height(42.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!state.filterSystemApps) GoldMetallic else DarkTitaniumCard
                ),
                border = if (!state.filterSystemApps) null else BorderStroke(1.dp, SilverBorder)
            ) {
                Text(
                    text = "Apps de Usuario",
                    color = if (!state.filterSystemApps) Color(0xFF1E1600) else SilverMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Button(
                onClick = { viewModel.setFilterSystemApps(true) },
                modifier = Modifier.weight(1f).height(42.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.filterSystemApps) GoldMetallic else DarkTitaniumCard
                ),
                border = if (state.filterSystemApps) null else BorderStroke(1.dp, SilverBorder)
            ) {
                Text(
                    text = "Apps del Sistema",
                    color = if (state.filterSystemApps) Color(0xFF1E1600) else SilverMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = state.appSearchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text("Buscar aplicación o paquete...", color = SilverDark, fontSize = 13.sp) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldMetallic,
                unfocusedBorderColor = SilverBorder,
                focusedTextColor = if (state.isDarkMode) PlatinumLight else Color.Black,
                unfocusedTextColor = if (state.isDarkMode) PlatinumLight else Color.Black
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Apps List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(filteredApps, key = { it.packageName }) { app ->
                AppPermissionItemCard(
                    app = app,
                    isDark = state.isDarkMode,
                    onOpenSettings = { viewModel.openAppDetails(app.packageName, context) },
                    onForceDisableRoot = { viewModel.forceDisableWithRoot(app.packageName, context) },
                    onShareApp = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "App: ${app.appName}")
                            putExtra(Intent.EXTRA_TEXT, "Aplicación auditada por Hyper-LuX A&O: ${app.appName} (${app.packageName})\nNivel de Riesgo: ${app.riskScore}%\nPermisos: ${app.dangerousPermissions.joinToString(", ")}")
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Compartir ${app.appName}"))
                    }
                )
            }
        }
    }
}

@Composable
private fun AppPermissionItemCard(
    app: AppAuditItem,
    isDark: Boolean,
    onOpenSettings: () -> Unit,
    onForceDisableRoot: () -> Unit,
    onShareApp: () -> Unit
) {
    val severityColor = when (app.riskLevel) {
        ThreatSeverity.CRITICAL -> CyberRed
        ThreatSeverity.HIGH -> CyberWarning
        ThreatSeverity.MEDIUM -> GoldMetallic
        ThreatSeverity.LOW -> CyberCyan
        ThreatSeverity.SAFE -> CyberGreen
    }

    MetallicCard(
        isDark = isDark,
        borderColor = if (app.isProtectedSelf) GoldPure else SilverBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = app.appName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (app.isProtectedSelf) GoldPure else if (isDark) PlatinumLight else Color.Black
                    )
                    if (app.isProtectedSelf) {
                        Spacer(modifier = Modifier.width(6.dp))
                        MetallicBadge(text = "BLINDADO", isGold = true)
                    }
                }
                Text(
                    text = app.packageName,
                    fontSize = 11.sp,
                    color = SilverDark
                )
            }

            // Risk Score Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(severityColor.copy(alpha = 0.2f))
                    .border(1.dp, severityColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Riesgo ${app.riskScore}%",
                    color = severityColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (app.dangerousPermissions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Permisos Críticos Concedidos:",
                fontSize = 11.sp,
                color = SilverMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                app.dangerousPermissions.take(3).forEach { perm ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isDark) DarkTitaniumBg else LightPlatinumCard)
                            .border(1.dp, SilverBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = perm.replace("_", " "),
                            fontSize = 9.sp,
                            color = if (isDark) PlatinumLight else Color.Black
                        )
                    }
                }
                if (app.dangerousPermissions.size > 3) {
                    Text(
                        text = "+${app.dangerousPermissions.size - 3}",
                        fontSize = 10.sp,
                        color = GoldMetallic,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Open Settings & Root Force Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!app.isProtectedSelf) {
                Button(
                    onClick = onForceDisableRoot,
                    modifier = Modifier.weight(1f).height(34.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberRed),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    SvgIcon(
                        resourceId = R.drawable.ic_terminal_root,
                        contentDescription = "Root",
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (app.isSystemApp) "Inhabilitar (Root)" else "Desinstalar Forzado",
                        fontSize = 10.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenSettings,
                modifier = Modifier.weight(1f).height(34.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, GoldMetallic),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text(
                    text = "Ajustes",
                    fontSize = 10.sp,
                    color = GoldGlow,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(
                onClick = onShareApp,
                modifier = Modifier.size(34.dp)
            ) {
                SvgIcon(
                    resourceId = R.drawable.ic_share_app,
                    contentDescription = "Compartir Aplicación",
                    modifier = Modifier.size(18.dp),
                    tint = GoldMetallic
                )
            }
        }
    }
}
