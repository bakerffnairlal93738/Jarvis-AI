package com.example.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PersonalMemoryEntity
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasterPromptDefenseSheet(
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
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isHindi = selectedLanguage == "hi"
    val isUrdu = selectedLanguage == "ur" || selectedLanguage == "pa"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = JarvisObsidian,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .width(48.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(JarvisEmerald.copy(alpha = 0.6f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
                .testTag("master_prompt_defense_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(JarvisEmerald.copy(alpha = 0.18f))
                            .border(1.dp, JarvisEmerald, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Master Prompt & Defense",
                            tint = JarvisEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = when {
                                isHindi -> "JARVIS मास्टर कोर v4.0"
                                isUrdu -> "JARVIS ماسٹر کور v4.0"
                                else -> "JARVIS Master Core v4.0"
                            },
                            color = JarvisTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = when {
                                isDefenseLockedByMisuse -> "MODE: AUTO-OFF (MISUSE BLOCKED)"
                                else -> "MODE: $commandMode • ETHICAL DEFENSE: ${if (isWebsiteDefenseEnabled) "ON" else "STANDBY"}"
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
                    Icon(Icons.Default.StopCircle, contentDescription = "Stop All", tint = JarvisCrimson)
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("master_defense_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = JarvisTextSecondary)
                }
            }

            MasterCoreDefenseContent(
                commandMode = commandMode,
                isWebsiteDefenseEnabled = isWebsiteDefenseEnabled,
                isDefenseLockedByMisuse = isDefenseLockedByMisuse,
                monitoredWebsiteUrl = monitoredWebsiteUrl,
                lastDefenseReport = lastDefenseReport,
                isDefenseScanning = isDefenseScanning,
                customRules = customRules,
                selectedLanguage = selectedLanguage,
                onSelectCommandMode = onSelectCommandMode,
                onToggleWebsiteDefense = onToggleWebsiteDefense,
                onAuditWebsite = onAuditWebsite,
                onExecuteCommand = { cmd ->
                    onDismiss()
                    onExecuteCommand(cmd)
                },
                onAddMasterRule = onAddMasterRule,
                onDeleteMasterRule = onDeleteMasterRule,
                onEmergencyStop = onEmergencyStop,
                showHeaderBanner = false
            )
        }
    }
}
