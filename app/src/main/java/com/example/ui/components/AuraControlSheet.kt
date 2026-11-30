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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AssistantStatus
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisStatusReady
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuraControlSheet(
    currentOrbType: String,
    currentOrbSize: Float,
    currentColorHue: Float,
    isAuraBorderMode: Boolean,
    showVoiceSpectrum: Boolean,
    launcherIdentity: String,
    isHapticFeedbackEnabled: Boolean,
    onSaveAuraSettings: (
        orbType: String,
        orbSize: Float,
        colorHue: Float,
        auraBorder: Boolean,
        spectrum: Boolean,
        identity: String,
        haptics: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedOrbType by remember { mutableStateOf(currentOrbType) }
    var selectedOrbSize by remember { mutableFloatStateOf(currentOrbSize) }
    var selectedColorHue by remember { mutableFloatStateOf(currentColorHue) }
    var selectedAuraBorderMode by remember { mutableStateOf(isAuraBorderMode) }
    var selectedShowSpectrum by remember { mutableStateOf(showVoiceSpectrum) }
    var selectedIdentity by remember { mutableStateOf(launcherIdentity) }
    var selectedHaptics by remember { mutableStateOf(isHapticFeedbackEnabled) }

    val hueColor = remember(selectedColorHue) {
        Color.hsv(selectedColorHue, 0.9f, 1f)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = JarvisDarkNavy,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .verticalScroll(rememberScrollState())
                .testTag("aura_control_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(JarvisPurple.copy(alpha = 0.2f))
                            .border(1.dp, hueColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Aura Control",
                            tint = hueColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "AURA CONTROL",
                            color = JarvisTextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Customize JARVIS Holographic Orb & Visual Presence",
                            color = JarvisTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("aura_control_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = JarvisTextDim
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Interactive Live Orb Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(JarvisObsidian)
                    .border(1.dp, JarvisCardBorder, RoundedCornerShape(16.dp))
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "LIVE ORB PREVIEW",
                        color = JarvisTextDim,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ArcReactorOrb(
                        status = AssistantStatus.READY,
                        amplitude = 0.15f,
                        isSpeaking = false,
                        orbType = selectedOrbType,
                        colorHue = selectedColorHue,
                        size = (selectedOrbSize * 0.85f).coerceIn(110f, 210f).dp,
                        onClick = { /* Preview click */ }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section 1: Orb Type (Classic, Energy, Neon)
            Text(
                text = "ORB TYPE",
                color = JarvisTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("CLASSIC", "ENERGY", "NEON").forEach { type ->
                    val isSelected = selectedOrbType.equals(type, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) hueColor.copy(alpha = 0.22f) else JarvisCardBg)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) hueColor else JarvisCardBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedOrbType = type }
                            .padding(vertical = 10.dp)
                            .testTag("orb_type_$type"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = type,
                            color = if (isSelected) hueColor else JarvisTextSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section 2: Adjust Orb Size
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ADJUST ORB SIZE",
                    color = JarvisTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "${selectedOrbSize.toInt()} dp",
                    color = hueColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Slider(
                value = selectedOrbSize,
                onValueChange = { selectedOrbSize = it },
                valueRange = 120f..250f,
                colors = SliderDefaults.colors(
                    thumbColor = hueColor,
                    activeTrackColor = hueColor,
                    inactiveTrackColor = JarvisCardBorder
                ),
                modifier = Modifier.testTag("orb_size_slider")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Section 3: Adjust Color Hue
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ADJUST COLOR HUE",
                    color = JarvisTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(hueColor)
                        .border(1.dp, Color.White, CircleShape)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            // Gradient spectrum preview bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFFF1744), // Red
                                Color(0xFFFFD600), // Gold
                                Color(0xFF00E676), // Green
                                Color(0xFF00E5FF), // Cyan
                                Color(0xFF2979FF), // Blue
                                Color(0xFFD500F9), // Purple
                                Color(0xFFFF1744)  // Red
                            )
                        )
                    )
            )
            Slider(
                value = selectedColorHue,
                onValueChange = { selectedColorHue = it },
                valueRange = 0f..360f,
                colors = SliderDefaults.colors(
                    thumbColor = hueColor,
                    activeTrackColor = hueColor,
                    inactiveTrackColor = JarvisCardBorder
                ),
                modifier = Modifier.testTag("orb_color_hue_slider")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Section 4: System Presence Toggles
            Text(
                text = "SYSTEM PRESENCE",
                color = JarvisTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Aura Border Mode Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(JarvisCardBg)
                    .border(1.dp, JarvisCardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Aura Border Mode",
                        color = JarvisTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Shows a pulsing neon glow along the outer screen edges",
                        color = JarvisTextSecondary,
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = selectedAuraBorderMode,
                    onCheckedChange = { selectedAuraBorderMode = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = hueColor,
                        checkedTrackColor = hueColor.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.testTag("aura_border_switch")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Voice Visualizer Spectrum Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(JarvisCardBg)
                    .border(1.dp, JarvisCardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Voice Visualizer Spectrum",
                        color = JarvisTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Display real-time audio spectrum frequency on home screen",
                        color = JarvisTextSecondary,
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = selectedShowSpectrum,
                    onCheckedChange = { selectedShowSpectrum = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = hueColor,
                        checkedTrackColor = hueColor.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.testTag("voice_spectrum_switch")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Haptic Feedback (Somatic Vibrations) Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(JarvisCardBg)
                    .border(1.dp, JarvisCardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Haptic Somatic Feedback",
                        color = JarvisTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Subtle haptic pulses during speech and interactions",
                        color = JarvisTextSecondary,
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = selectedHaptics,
                    onCheckedChange = { selectedHaptics = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = hueColor,
                        checkedTrackColor = hueColor.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.testTag("haptic_feedback_switch")
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section 5: Launcher Core / Visual Identity
            Text(
                text = "LAUNCHER CORE IDENTITY",
                color = JarvisTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "DEFAULT" to "Default",
                    "ARC_REACTOR" to "Arc Reactor",
                    "MIDNIGHT" to "Midnight",
                    "CYBER" to "Cyber Neon"
                ).forEach { (id, label) ->
                    val isSel = selectedIdentity == id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSel) hueColor.copy(alpha = 0.22f) else JarvisCardBg)
                            .border(
                                1.dp,
                                if (isSel) hueColor else JarvisCardBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedIdentity = id }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (isSel) hueColor else JarvisTextSecondary,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Save Changes Button
            Button(
                onClick = {
                    onSaveAuraSettings(
                        selectedOrbType,
                        selectedOrbSize,
                        selectedColorHue,
                        selectedAuraBorderMode,
                        selectedShowSpectrum,
                        selectedIdentity,
                        selectedHaptics
                    )
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_aura_changes_button"),
                colors = ButtonDefaults.buttonColors(containerColor = hueColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Save",
                    tint = JarvisObsidian,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SAVE CHANGES",
                    color = JarvisObsidian,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
