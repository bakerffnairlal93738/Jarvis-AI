package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@Composable
fun QuickDirectivesGrid(
    isVoiceActive: Boolean,
    onToggleVoiceMode: () -> Unit,
    onOpenNeuralLens: () -> Unit,
    onOpenAmoledMap: () -> Unit,
    onOpenAuraControl: () -> Unit,
    onOpenDeepResearch: () -> Unit,
    onOpenProductHunter: () -> Unit,
    onOpenSuperpowers: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quotes = listOf(
        "The best way to predict the future is to create it.",
        "Precision, logic, and intelligence at your service, Boss.",
        "Empowering human potential through sovereign AI.",
        "Always one step ahead. How may I assist you today?"
    )
    var quoteIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .testTag("quick_directives_grid")
    ) {
        // 4 Main Feature Cards (2x2 Grid)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DirectiveCard(
                title = "Voice Mode",
                subtitle = if (isVoiceActive) "Listening Active" else "Holographic Orb",
                icon = Icons.Default.GraphicEq,
                iconColor = if (isVoiceActive) Color(0xFF00E676) else JarvisCyan,
                badgeText = if (isVoiceActive) "LIVE" else null,
                onClick = onToggleVoiceMode,
                modifier = Modifier.weight(1f)
            )
            DirectiveCard(
                title = "Neural Lens",
                subtitle = "Object Scan",
                icon = Icons.Default.CameraAlt,
                iconColor = Color(0xFFFF5252),
                badgeText = "VISION",
                onClick = onOpenNeuralLens,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DirectiveCard(
                title = "AMOLED Map",
                subtitle = "Vector Guide",
                icon = Icons.Default.Explore,
                iconColor = JarvisGold,
                badgeText = "RADAR",
                onClick = onOpenAmoledMap,
                modifier = Modifier.weight(1f)
            )
            DirectiveCard(
                title = "Aura Control",
                subtitle = "Settings & Orb",
                icon = Icons.Default.Tune,
                iconColor = JarvisPurple,
                badgeText = "AURA",
                onClick = onOpenAuraControl,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Directives Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "QUICK DIRECTIVES",
                color = JarvisTextDim,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Horizontal Quick Action Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Deep Research Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(JarvisCyan.copy(alpha = 0.16f))
                    .border(1.dp, JarvisCyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .clickable { onOpenDeepResearch() }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("deep_research_pill")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Deep Research",
                        tint = JarvisCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Deep Research",
                        color = JarvisCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // 80 Superpowers Hub Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(JarvisPurple.copy(alpha = 0.16f))
                    .border(1.dp, JarvisPurple.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .clickable { onOpenSuperpowers() }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("superpowers_hub_pill")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "80 Superpowers",
                        tint = JarvisPurple,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "80 AI Superpowers 🚀",
                        color = JarvisPurple,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Product Hunter Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(JarvisGold.copy(alpha = 0.16f))
                    .border(1.dp, JarvisGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .clickable { onOpenProductHunter() }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("product_hunter_pill")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = "Product Hunter",
                        tint = JarvisGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Product Hunter",
                        color = JarvisGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Predictive / Motivational Quote Ticker Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(JarvisCardBg)
                .border(1.dp, JarvisCardBorder, RoundedCornerShape(12.dp))
                .clickable {
                    quoteIndex = (quoteIndex + 1) % quotes.size
                }
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF5252))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = quotes[quoteIndex],
                    color = JarvisTextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Next Quote",
                    tint = JarvisTextDim,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun DirectiveCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    badgeText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(JarvisCardBg)
            .border(1.dp, JarvisCardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("directive_card_${title.lowercase().replace(" ", "_")}")
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconColor.copy(alpha = 0.16f))
                        .border(1.dp, iconColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(iconColor.copy(alpha = 0.16f))
                            .border(0.7.dp, iconColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = iconColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                color = JarvisTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = JarvisTextSecondary,
                fontSize = 11.sp
            )
        }
    }
}
