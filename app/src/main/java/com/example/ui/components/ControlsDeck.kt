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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AssistantStatus
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@Composable
fun ControlsDeck(
    status: AssistantStatus,
    isSpeaking: Boolean,
    isMuted: Boolean,
    isVoiceOutputEnabled: Boolean,
    selectedLanguage: String,
    selectedMode: String = "UNIFIED", // Unified Gemini Live + JARVIS engine
    selectedModelPersona: String = "JARVIS", // Persona
    isConversationActive: Boolean = false,
    onToggleLive: () -> Unit,
    onStopSpeaking: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleVoiceOutput: () -> Unit,
    onLanguageSelected: (String) -> Unit,
    onModeChanged: (String) -> Unit = {},
    onModelPersonaChanged: (String) -> Unit = {},
    speechRate: Float = 1.2f,
    onCycleSpeechRate: () -> Unit = {},
    onQuickCommand: (String) -> Unit,
    onOpenFeedback: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // AI Model Voice Selector Pills & Speed
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Language Selector: Auto, English, Urdu, Punjabi, Hindi
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(JarvisCardBg)
                    .border(1.dp, JarvisCardBorder, RoundedCornerShape(20.dp))
                    .padding(3.dp)
            ) {
                LanguageButton(code = "auto", label = "AUTO 🌐", selected = selectedLanguage == "auto", onClick = { onLanguageSelected("auto") })
                LanguageButton(code = "en", label = "EN", selected = selectedLanguage == "en", onClick = { onLanguageSelected("en") })
                LanguageButton(code = "ur", label = "اردو", selected = selectedLanguage == "ur", onClick = { onLanguageSelected("ur") })
                LanguageButton(code = "pa", label = "پنجابی", selected = selectedLanguage == "pa", onClick = { onLanguageSelected("pa") })
                LanguageButton(code = "hi", label = "हिंदी", selected = selectedLanguage == "hi", onClick = { onLanguageSelected("hi") })
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Unified AI Engine Badge: Gemini Live + JARVIS Combined
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isConversationActive) Color(0xFF00E676).copy(alpha = 0.15f) else JarvisDarkNavy)
                    .border(
                        1.dp,
                        if (isConversationActive) Color(0xFF00E676) else JarvisCyan.copy(alpha = 0.4f),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isConversationActive) Color(0xFF00E676) else JarvisCyan)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isConversationActive) {
                        when (selectedLanguage) {
                            "ur" -> "ہینڈز فری لائیو گفتگو جاری ہے (مستقل فعال)"
                            "hi" -> "हैंड्स-फ्री लाइव बातचीत सक्रिय (चालू)"
                            else -> "HANDS-FREE LIVE CONVERSATION (ACTIVE)"
                        }
                    } else {
                        when (selectedLanguage) {
                            "ur" -> "جاروس + جیمنائی لائیو (مشترکہ انجن)"
                            "hi" -> "जार्विस + जेमिनी लाइव (एकीकृत इंजन)"
                            else -> "JARVIS + GEMINI LIVE (UNIFIED ENGINE)"
                        }
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isConversationActive) Color(0xFF00E676) else JarvisCyan,
                    letterSpacing = 0.8.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Text Command Input Bar for keyboard submission
        var textInput by remember { mutableStateOf("") }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("text_command_input"),
                placeholder = {
                    Text(
                        text = when (selectedLanguage) {
                            "hi" -> "Ask JARVIS anything… (उदा. डीप रिसर्च करो, आज की न्यूज़)"
                            "ur" -> "جاروس سے پوچھیں… (مثلاً خبریں ریسرچ کرو)"
                            else -> "Ask JARVIS anything… (e.g. Deep research, weather)"
                        },
                        fontSize = 11.5.sp,
                        color = JarvisTextDim
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = JarvisCardBg,
                    unfocusedContainerColor = JarvisCardBg,
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisCardBorder,
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (textInput.isNotBlank()) {
                            val cmd = textInput.trim()
                            textInput = ""
                            onQuickCommand(cmd)
                        }
                    }
                )
            )

            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = {
                    if (textInput.isNotBlank()) {
                        val cmd = textInput.trim()
                        textInput = ""
                        onQuickCommand(cmd)
                    }
                },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(JarvisCyan.copy(alpha = 0.2f))
                    .border(1.dp, JarvisCyan.copy(alpha = 0.6f), CircleShape)
                    .testTag("send_command_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send Command",
                    tint = JarvisCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

    }
}

@Composable
fun ModelPill(title: String, selected: Boolean, isSpecial: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) {
                    if (isSpecial) JarvisCyan else JarvisPurple
                } else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isSpecial) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = if (selected) JarvisObsidian else JarvisCyan,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = title,
                color = if (selected) JarvisObsidian else JarvisTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

data class QuickActionItem(
    val id: String,
    val icon: ImageVector,
    val command: String,
    val description: String
)

@Composable
fun QuickActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String = ""
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(JarvisCardBg)
            .border(1.dp, JarvisCardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = JarvisCyan,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun QuickCommandChip(text: String, onClick: () -> Unit) {
    QuickActionButton(
        icon = Icons.Default.AutoAwesome,
        contentDescription = text,
        onClick = onClick
    )
}


@Composable
fun ModeButton(title: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) JarvisCyan else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = title,
            color = if (selected) JarvisObsidian else JarvisTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun LanguageButton(code: String, label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) JarvisCyan.copy(alpha = 0.2f) else Color.Transparent)
            .border(
                1.dp,
                if (selected) JarvisCyan else Color.Transparent,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = if (selected) JarvisCyan else JarvisTextSecondary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
