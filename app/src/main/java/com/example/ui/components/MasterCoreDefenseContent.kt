package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PersonalMemoryEntity
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

/**
 * Reusable Master Core v4.0, Command Modes, Ethical Cyber Defense & Custom Rules panel.
 * Embedded inside SettingsSheet and MasterPromptDefenseSheet so all controls share identical logic.
 */
@Composable
fun MasterCoreDefenseContent(
    commandMode: String,
    isWebsiteDefenseEnabled: Boolean,
    isDefenseLockedByMisuse: Boolean = false,
    monitoredWebsiteUrl: String,
    lastDefenseReport: String,
    isDefenseScanning: Boolean,
    customRules: List<PersonalMemoryEntity>,
    selectedLanguage: String,
    onSelectCommandMode: (String) -> Unit,
    onToggleWebsiteDefense: (Boolean) -> Unit,
    onAuditWebsite: (String) -> Unit,
    onExecuteCommand: (String) -> Unit,
    onAddMasterRule: (String) -> Unit,
    onDeleteMasterRule: (Long) -> Unit,
    onEmergencyStop: () -> Unit,
    showHeaderBanner: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isHindi = selectedLanguage == "hi"
    val isUrdu = selectedLanguage == "ur" || selectedLanguage == "pa"

    var websiteInput by remember(monitoredWebsiteUrl) { mutableStateOf(monitoredWebsiteUrl) }
    var ruleInput by remember { mutableStateOf("") }

    val modes = listOf(
        "AUTO" to "Auto",
        "QUICK" to "Quick ⚡",
        "DETAIL" to "Detail 📋",
        "BUILD" to "Build 🔨",
        "TERMUX" to "Termux 🖥️",
        "DEFENSE" to "Defense 🛡️"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showHeaderBanner) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = JarvisCardBg,
                border = BorderStroke(
                    1.dp,
                    when {
                        isDefenseLockedByMisuse -> JarvisCrimson.copy(alpha = 0.65f)
                        isWebsiteDefenseEnabled -> JarvisEmerald.copy(alpha = 0.6f)
                        else -> JarvisEmerald.copy(alpha = 0.35f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(JarvisEmerald.copy(alpha = 0.18f))
                                .border(1.dp, JarvisEmerald, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Master Core & Defense",
                                tint = JarvisEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = when {
                                    isHindi -> "मास्टर कोर v4.0 और डिफेंस"
                                    isUrdu -> "ماسٹر کور v4.0 اور ڈیفنس"
                                    else -> "MASTER CORE v4.0 & DEFENSE"
                                },
                                color = JarvisTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = when {
                                    isDefenseLockedByMisuse -> "MODE: AUTO-OFF (MISUSE BLOCKED)"
                                    else -> "MODE: $commandMode • DEFENSE: ${if (isWebsiteDefenseEnabled) "ON" else "STANDBY"}"
                                },
                                color = when {
                                    isDefenseLockedByMisuse -> JarvisCrimson
                                    isWebsiteDefenseEnabled -> JarvisEmerald
                                    else -> JarvisCyan
                                },
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    IconButton(
                        onClick = onEmergencyStop,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("master_emergency_stop_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.StopCircle,
                            contentDescription = "Emergency Stop All",
                            tint = JarvisCrimson
                        )
                    }
                }
            }
        }

        // Section 1: Command Mode Switcher
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = JarvisCardBg,
            border = BorderStroke(1.dp, JarvisCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = JarvisGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PERFORMANCE ENGINE • COMMAND MODES",
                        color = JarvisGold,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    modes.forEach { (key, label) ->
                        val selected = commandMode.equals(key, ignoreCase = true)
                        Surface(
                            onClick = { onSelectCommandMode(key) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) JarvisCyan.copy(alpha = 0.22f) else JarvisObsidian,
                            border = BorderStroke(1.dp, if (selected) JarvisCyan else JarvisCardBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("command_mode_chip_${key.lowercase()}")
                        ) {
                            Text(
                                text = label,
                                color = if (selected) JarvisCyan else JarvisTextSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Ethical Cyber Defense Mode
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = JarvisCardBg,
            border = BorderStroke(
                1.dp,
                when {
                    isDefenseLockedByMisuse -> JarvisCrimson.copy(alpha = 0.7f)
                    isWebsiteDefenseEnabled -> JarvisEmerald.copy(alpha = 0.65f)
                    else -> JarvisCardBorder
                }
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (isDefenseLockedByMisuse) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(JarvisCrimson.copy(alpha = 0.14f))
                            .border(1.dp, JarvisCrimson.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                            .testTag("defense_misuse_warning_banner")
                    ) {
                        Text(
                            text = when {
                                isUrdu -> "انتباہ: غلط استعمال کی کوشش پر ایتھیکل سیکیورٹی موڈ آٹو آف کر دیا گیا ہے۔ صرف قانونی دفاع اور اپنی سائٹ کے تحفظ کی اجازت ہے۔"
                                isHindi -> "चेतावनी: दुरुपयोग की कोशिश पर एथिकल सिक्योरिटी मोड ऑटो-OFF कर दिया गया है। केवल वैध रक्षा और अपनी वेबसाइट के ऑडिट की अनुमति है।"
                                else -> "ALERT: Ethical Security Mode was automatically turned OFF due to a misuse attempt. Only authorized defense and protection are permitted."
                            },
                            color = JarvisCrimson,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 15.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            tint = if (isDefenseLockedByMisuse) JarvisCrimson else JarvisEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "ETHICAL CYBER DEFENSE MODE",
                                color = if (isDefenseLockedByMisuse) JarvisCrimson else JarvisEmerald,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = when {
                                    isUrdu -> "صرف قانونی سیکیورٹی آڈٹ و تحفظ • غلط استعمال پر فوراً آف"
                                    isHindi -> "केवल वैध सुरक्षा ऑडिट व बचाव • दुरुपयोग पर तुरंत बंद"
                                    else -> "Authorized defense & audit only • Auto-OFF on misuse"
                                },
                                color = JarvisTextDim,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                    Switch(
                        checked = isWebsiteDefenseEnabled,
                        onCheckedChange = onToggleWebsiteDefense,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = JarvisObsidian,
                            checkedTrackColor = JarvisEmerald
                        ),
                        modifier = Modifier.testTag("website_defense_switch")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = websiteInput,
                        onValueChange = { websiteInput = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("defense_website_url_input"),
                        placeholder = {
                            Text("https://yourwebsite.com", fontSize = 12.sp, color = JarvisTextDim)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = JarvisObsidian,
                            unfocusedContainerColor = JarvisObsidian,
                            focusedBorderColor = JarvisEmerald,
                            unfocusedBorderColor = JarvisCardBorder,
                            focusedTextColor = JarvisTextPrimary,
                            unfocusedTextColor = JarvisTextPrimary
                        )
                    )
                    Button(
                        onClick = { onAuditWebsite(websiteInput) },
                        enabled = !isDefenseScanning,
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisEmerald, contentColor = JarvisObsidian),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("defense_scan_button")
                    ) {
                        if (isDefenseScanning) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = JarvisObsidian, strokeWidth = 2.dp)
                        } else {
                            Text("AUDIT", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val quickDefense = listOf(
                        "Site Down" to "site down $websiteInput",
                        "Hack Recovery" to "hack हो गया $websiteInput",
                        "Secure Setup" to "secure my site $websiteInput",
                        "Privacy Audit" to "privacy audit"
                    )
                    quickDefense.forEach { (label, cmd) ->
                        Surface(
                            onClick = { onExecuteCommand(cmd.trim()) },
                            shape = RoundedCornerShape(10.dp),
                            color = JarvisObsidian,
                            border = BorderStroke(1.dp, JarvisEmerald.copy(alpha = 0.4f)),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = label,
                                color = JarvisEmerald,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                if (lastDefenseReport.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(JarvisObsidian)
                            .border(1.dp, JarvisEmerald.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = lastDefenseReport,
                            color = JarvisTextSecondary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Section 3: Privacy Core & Termux Quick Bridge
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = JarvisCardBg,
            border = BorderStroke(1.dp, JarvisCyan.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = JarvisCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "PRIVACY CORE • CLOUD & LOCAL SYNC",
                            color = JarvisCyan,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Master Prompt v4.0 (160 Rules) Active • Room + Firestore",
                            color = JarvisTextDim,
                            fontSize = 10.5.sp
                        )
                    }
                }
                Surface(
                    onClick = { onExecuteCommand("build portfolio website in termux") },
                    shape = RoundedCornerShape(10.dp),
                    color = JarvisPurple.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, JarvisPurple.copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("master_build_app_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Icon(Icons.Default.Terminal, contentDescription = null, tint = JarvisPurple, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Build App", color = JarvisPurple, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section 4: Expandable Custom Master Prompt Rules
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = JarvisCardBg,
            border = BorderStroke(1.dp, JarvisCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "EXPANDABLE MASTER PROMPT RULES (${customRules.size} CUSTOM)",
                    color = JarvisPurple,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = ruleInput,
                        onValueChange = { ruleInput = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("master_rule_input"),
                        placeholder = {
                            Text("e.g., Always reply with Termux & Python code first", fontSize = 11.5.sp, color = JarvisTextDim)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = JarvisObsidian,
                            unfocusedContainerColor = JarvisObsidian,
                            focusedBorderColor = JarvisPurple,
                            unfocusedBorderColor = JarvisCardBorder,
                            focusedTextColor = JarvisTextPrimary,
                            unfocusedTextColor = JarvisTextPrimary
                        )
                    )
                    Button(
                        onClick = {
                            val trimmed = ruleInput.trim()
                            if (trimmed.isNotEmpty()) {
                                onAddMasterRule(trimmed)
                                ruleInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisPurple, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("master_rule_add_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Master Rule")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (customRules.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(JarvisObsidian)
                            .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Master Prompt v4.0 & 160 baseline rules are active. Add custom override rules above.",
                            color = JarvisTextSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        customRules.forEach { rule ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = JarvisObsidian,
                                border = BorderStroke(1.dp, JarvisPurple.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "PRIORITY OVERRIDE RULE",
                                            color = JarvisPurple,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = rule.content,
                                            color = JarvisTextPrimary,
                                            fontSize = 12.sp
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteMasterRule(rule.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete master rule",
                                            tint = JarvisCrimson.copy(alpha = 0.85f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
