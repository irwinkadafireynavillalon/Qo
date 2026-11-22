package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

@Composable
fun SvgIcon(
    resourceId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    tint: Color? = null
) {
    Image(
        painter = painterResource(id = resourceId),
        contentDescription = contentDescription,
        modifier = modifier,
        colorFilter = tint?.let { ColorFilter.tint(it) }
    )
}

@Composable
fun MetallicCard(
    modifier: Modifier = Modifier,
    isDark: Boolean = true,
    borderColor: Color = GoldMetallic.copy(alpha = 0.5f),
    content: @Composable ColumnScope.() -> Unit
) {
    val bg = if (isDark) DarkTitaniumCard else LightPlatinumSurface
    val borderStroke = BorderStroke(1.dp, borderColor)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(borderStroke, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = bg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun MetallicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    isGold: Boolean = true,
    enabled: Boolean = true
) {
    val gradient = if (isGold) GoldMetallicBrush else SilverMetallicBrush
    val textColor = if (isGold) Color(0xFF1F1600) else Color(0xFF0F172A)

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(52.dp)
            .testTag("metallic_button_$text"),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
        ),
        contentPadding = PaddingValues()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (iconRes != null) {
                    SvgIcon(
                        resourceId = iconRes,
                        contentDescription = "Icono $text",
                        modifier = Modifier.size(22.dp),
                        tint = textColor
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
fun MetallicBadge(
    text: String,
    isGold: Boolean = true,
    modifier: Modifier = Modifier
) {
    val gradient = if (isGold) GoldMetallicBrush else SilverMetallicBrush
    val textColor = if (isGold) Color(0xFF281C00) else Color(0xFF1E293B)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(gradient)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun MetallicShieldCrest(
    isScanning: Boolean,
    score: Int,
    size: Dp = 190.dp,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isScanning) 1.08f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val rotateAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .size(size)
            .clickable(onClick = onClick)
            .testTag("metallic_shield_crest"),
        contentAlignment = Alignment.Center
    ) {
        // Glowing Radar Halo when scanning
        if (isScanning) {
            Box(
                modifier = Modifier
                    .size(size)
                    .rotate(rotateAngle)
                    .border(
                        BorderStroke(
                            2.dp,
                            Brush.sweepGradient(listOf(GoldMetallic, Color.Transparent, SilverMedium, GoldPure))
                        ),
                        CircleShape
                    )
            )
        }

        // Animated Outer Halo
        Box(
            modifier = Modifier
                .size(size * 0.94f)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            GoldMetallic.copy(alpha = if (isScanning) 0.35f else 0.15f),
                            Color.Transparent
                        )
                    )
                )
        )

        // The Emblem SVG Vector Drawable
        SvgIcon(
            resourceId = R.drawable.ic_hyperlux_svg_shield,
            contentDescription = "Hyper-LuX A&O Emblema Escudo Real",
            modifier = Modifier.size(size * 0.82f)
        )

        // Center Security Score Overlay Badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 10.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(GoldDeep, GoldPure, GoldMetallic)
                    )
                )
                .border(1.dp, PlatinumLight, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 3.dp)
        ) {
            Text(
                text = "$score% BLINDAJE",
                color = Color(0xFF1E1700),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}
