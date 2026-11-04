package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.DefaultAssistantHelper
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisStatusReady
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefaultAssistantSheet(
    isOpen: Boolean,
    selectedLanguage: String,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isUrdu = selectedLanguage.startsWith("ur")
    val isHindi = selectedLanguage.startsWith("hi")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = JarvisDarkNavy,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(18.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(JarvisCyan.copy(alpha = 0.2f))
                            .border(1.dp, JarvisCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = null,
                            tint = JarvisCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "PRIMARY ASSISTANT",
                            color = JarvisCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = if (isUrdu) "پاور بٹن سے جاروس آن کریں" else "POWER BUTTON LONG-PRESS AGENT",
                            color = JarvisTextDim,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(JarvisCardBg)
                        .testTag("close_default_assistant_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = JarvisTextDim
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Hero Graphic Orb / Icon
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(JarvisCardBg)
                    .border(2.dp, JarvisCyan.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = JarvisCyan,
                    modifier = Modifier.size(46.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isUrdu) "پاور بٹن کو دبا کر رکھیں اور جاروس حاضر!"
                       else if (isHindi) "पावर बटन दबाकर रखें और जार्वیس सक्रिय!"
                       else "Set JARVIS as Default Assistant",
                color = JarvisTextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isUrdu)
                    "یہ فیچر آپ کو کسی بھی ایپ میں یا اسکرین آف ہونے پر فون کا پاور بٹن (یا ہوم بٹن) دبا کر رکھنے پر براہ راست جاروس اسسٹنٹ لانے کی اجازت دیتا ہے۔"
                else if (isHindi)
                    "यह आपको किसी भी ऐप में या फोन लॉक होने पर पावर बटन को दबाकर रखने पर तुरंत जار्विस सक्रिय करने की सुविधा देता है।"
                else
                    "This lets you activate JARVIS instantly by holding down your device Power button (or Home button), even when the app is closed or phone is locked.",
                color = JarvisTextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Step by Step Guidance Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
                border = BorderStroke(1.dp, JarvisPurple.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TouchApp, contentDescription = null, tint = JarvisPurple, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUrdu) "3 آسان مراحل میں سیٹ کریں:" else "EASY 3-STEP ACTIVATION:",
                            color = JarvisPurple,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    AssistantStepRow(
                        step = "1",
                        title = if (isUrdu) "نیچے دیا گیا بٹن دبائیں" else "Tap 'Set as Default Agent' below",
                        subtitle = if (isUrdu) "اینڈرائیڈ کی ڈیجیٹل اسسٹنٹ سیٹنگز کھلے گی" else "Opens Android Digital Assistant settings"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    AssistantStepRow(
                        step = "2",
                        title = if (isUrdu) "Default digital assistant app پر ٹیپ کریں" else "Select 'Default digital assistant app'",
                        subtitle = if (isUrdu) "لسٹ میں سے 'JARVIS' کو منتخب کریں" else "Choose 'JARVIS' from the application list"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    AssistantStepRow(
                        step = "3",
                        title = if (isUrdu) "'OK' پر کلک کریں اور تیار!" else "Confirm 'OK' and you're set!",
                        subtitle = if (isUrdu) "اب پاور بٹن دبا کر رکھنے سے جاروس فورا بولے گا" else "Now long-pressing Power button instantly starts listening"
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Big CTA Button: SET AS DEFAULT AGENT
            Button(
                onClick = {
                    DefaultAssistantHelper.openDefaultAssistantSettings(context)
                },
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = JarvisCyan,
                    contentColor = JarvisObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("set_default_agent_button")
            ) {
                Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isUrdu) "سیٹنگز کھولیں (SET AS DEFAULT AGENT) ⚡" else "SET AS DEFAULT AGENT ⚡",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Secondary Dismiss
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, JarvisCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text(
                    text = if (isUrdu) "بعد میں کریں" else "SKIP / CONFIGURE LATER",
                    color = JarvisTextDim,
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun AssistantStepRow(step: String, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(JarvisCyan.copy(alpha = 0.2f))
                .border(1.dp, JarvisCyan, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                color = JarvisCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                color = JarvisTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = JarvisTextDim,
                fontSize = 10.5.sp,
                lineHeight = 14.sp
            )
        }
    }
}
