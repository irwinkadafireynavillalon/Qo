package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.MetallicBadge
import com.example.ui.components.SvgIcon
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SecurityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            HyperLuxTheme(darkTheme = state.isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HyperLuxApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun HyperLuxApp(viewModel: SecurityViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = state.currentTab != 0) {
        viewModel.setTab(0)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            HyperLuxTopBar(
                isDark = state.isDarkMode,
                isSentinelActive = state.isSentinelActive,
                onToggleTheme = { viewModel.toggleTheme() }
            )
        },
        bottomBar = {
            HyperLuxBottomNavBar(
                currentTab = state.currentTab,
                isDark = state.isDarkMode,
                onSelectTab = { viewModel.setTab(it) }
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Regal Crest Background Texture
            Image(
                painter = painterResource(id = R.drawable.ic_hyperlux_crest),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(state.suiteSettings.backgroundOpacity),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (state.currentTab) {
                    0 -> DashboardScreen(state = state, viewModel = viewModel)
                    1 -> ThreatsScreen(state = state, viewModel = viewModel)
                    2 -> PermissionsScreen(state = state, viewModel = viewModel)
                    3 -> NetworkPrivacyScreen(state = state, viewModel = viewModel)
                    4 -> OptimizerAiScreen(state = state, viewModel = viewModel)
                    5 -> SuiteEditorScreen(state = state, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun HyperLuxTopBar(
    isDark: Boolean,
    isSentinelActive: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = if (isDark) DarkTitaniumSurface else LightPlatinumSurface,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_hyperlux_svg_shield,
                    contentDescription = "Hyper-LuX A&O Crest",
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "HYPER-LUX",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = GoldPure
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        MetallicBadge(text = "A & Ω", isGold = false)
                    }
                    Text(
                        text = if (isSentinelActive) "ESCUDO ACTIVO EN SEGUNDO PLANO" else "ESCUDO PAUSADO",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSentinelActive) CyberGreen else CyberWarning,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Share Hyper-LuX Application Action
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isDark) DarkTitaniumCard else LightPlatinumCard)
                        .border(1.dp, SilverBorder, CircleShape)
                        .clickable {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Hyper-LuX A&O")
                                putExtra(Intent.EXTRA_TEXT, "Protege tu dispositivo con la suite avanzada Hyper-LuX A&O: Ciberdefensa, blindaje de red y permisos.")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Compartir Hyper-LuX A&O"))
                        }
                        .padding(8.dp)
                ) {
                    SvgIcon(
                        resourceId = R.drawable.ic_share_app,
                        contentDescription = "Compartir Hyper-LuX",
                        modifier = Modifier.size(18.dp),
                        tint = GoldGlow
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Theme Switch Button (Dark / Light) - Pure Metallic, No Emojis
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isDark) DarkTitaniumCard else LightPlatinumCard)
                        .border(1.dp, GoldMetallic, CircleShape)
                        .clickable(onClick = onToggleTheme)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                        .testTag("theme_toggle_button")
                ) {
                    Text(
                        text = if (isDark) "ORO" else "PLATA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldGlow
                    )
                }
            }
        }
    }
}

@Composable
fun HyperLuxBottomNavBar(
    currentTab: Int,
    isDark: Boolean,
    onSelectTab: (Int) -> Unit
) {
    val navItems = listOf(
        NavigationItem("Escudo", R.drawable.ic_shield_check),
        NavigationItem("Amenazas", R.drawable.ic_bug_hunt),
        NavigationItem("Permisos", R.drawable.ic_permission_gear),
        NavigationItem("Red", R.drawable.ic_network_cell),
        NavigationItem("IA", R.drawable.ic_ai_spark),
        NavigationItem("Editor", R.drawable.ic_suite_editor)
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = if (isDark) DarkTitaniumSurface else LightPlatinumSurface,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEachIndexed { index, item ->
                val isSelected = currentTab == index
                val itemColor = if (isSelected) GoldPure else SilverDark

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(index) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("nav_item_$index"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) GoldMetallic.copy(alpha = 0.2f) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        SvgIcon(
                            resourceId = item.iconRes,
                            contentDescription = item.label,
                            modifier = Modifier.size(20.dp),
                            tint = itemColor
                        )
                    }
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = itemColor
                    )
                }
            }
        }
    }
}

private data class NavigationItem(val label: String, val iconRes: Int)
