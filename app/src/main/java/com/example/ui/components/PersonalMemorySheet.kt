package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ScreenshotMonitor
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalMemorySheet(
    memories: List<PersonalMemoryEntity>,
    activeCopilotPersona: String,
    selectedLanguage: String,
    telemetrySummary: String,
    onSelectCopilotPersona: (String) -> Unit,
    onAddMemory: (key: String, category: String, content: String) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onExecuteCommand: (String) -> Unit,
    onRefreshTelemetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isUrdu = selectedLanguage == "ur" || selectedLanguage == "pa"
    val isHindi = selectedLanguage == "hi"

    var memoryInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Preference") }

    val categories = listOf("Profile", "Preference", "Project", "Fact")
    val personas = listOf(
        "JARVIS",
        "Code Architect",
        "Language Tutor",
        "Study Buddy",
        "Interview Coach",
        "Fitness Coach"
    )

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
                    .background(JarvisPurple.copy(alpha = 0.55f))
            )
        }
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .testTag("personal_memory_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                // Header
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
                                .background(JarvisPurple.copy(alpha = 0.18f))
                                .border(1.dp, JarvisPurple, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = "Personal Memory",
                                tint = JarvisPurple,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = when {
                                    isUrdu -> "پرسنل میموری اور کوپائلٹ ہب"
                                    isHindi -> "पर्सनल मेमोरी और कोपायलट हब"
                                    else -> "Personal JARVIS Core & Memory"
                                },
                                color = JarvisTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "${memories.size} LONG-TERM MEMORIES • COPILOT: ${activeCopilotPersona.uppercase()}",
                                color = JarvisPurple,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = JarvisTextSecondary)
                    }
                }
            }

            // Live System Telemetry Card
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = JarvisCardBg,
                    border = BorderStroke(1.dp, JarvisEmerald.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DeveloperBoard, contentDescription = null, tint = JarvisEmerald, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "LIVE SYSTEM TELEMETRY",
                                    color = JarvisEmerald,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Surface(
                                onClick = onRefreshTelemetry,
                                shape = RoundedCornerShape(8.dp),
                                color = JarvisEmerald.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, JarvisEmerald.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "REFRESH",
                                    color = JarvisEmerald,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = telemetrySummary,
                            color = JarvisTextSecondary,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Copilot Persona Switcher
            item {
                Column {
                    Text(
                        text = "SPECIALIZED COPILOT MODE",
                        color = JarvisTextDim,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        personas.forEach { persona ->
                            val selected = activeCopilotPersona.equals(persona, ignoreCase = true)
                            Surface(
                                onClick = { onSelectCopilotPersona(persona) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) JarvisGold.copy(alpha = 0.22f) else JarvisCardBg,
                                border = BorderStroke(1.dp, if (selected) JarvisGold else JarvisCardBorder),
                                modifier = Modifier.testTag("copilot_chip_${persona.lowercase().replace(" ", "_")}")
                            ) {
                                Text(
                                    text = persona,
                                    color = if (selected) JarvisGold else JarvisTextSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Personal Actions (Screen Reader, Daily Briefing, Security Vault)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            onDismiss()
                            onExecuteCommand("read my screen")
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = JarvisCyan.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, JarvisCyan.copy(alpha = 0.5f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(Icons.Default.ScreenshotMonitor, contentDescription = null, tint = JarvisCyan, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Read Screen", color = JarvisCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = {
                            onDismiss()
                            onExecuteCommand("give my personal daily briefing")
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = JarvisGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, JarvisGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(Icons.Default.WbSunny, contentDescription = null, tint = JarvisGold, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Daily Briefing", color = JarvisGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = {
                            onDismiss()
                            onExecuteCommand("check security vault status")
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = JarvisCrimson.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, JarvisCrimson.copy(alpha = 0.5f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, tint = JarvisCrimson, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Security Vault", color = JarvisCrimson, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Add New Long-Term Personal Memory
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = JarvisCardBg,
                    border = BorderStroke(1.dp, JarvisCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = when {
                                isUrdu -> "نئی ذاتی یادداشت شامل کریں"
                                isHindi -> "नई व्यक्तिगत जानकारी जोड़ें"
                                else -> "TEACH JARVIS A NEW PERSONAL FACT"
                            },
                            color = JarvisCyan,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.forEach { cat ->
                                val isSel = selectedCategory == cat
                                Surface(
                                    onClick = { selectedCategory = cat },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSel) JarvisPurple.copy(alpha = 0.25f) else JarvisObsidian,
                                    border = BorderStroke(1.dp, if (isSel) JarvisPurple else JarvisCardBorder)
                                ) {
                                    Text(
                                        text = cat,
                                        color = if (isSel) JarvisPurple else JarvisTextDim,
                                        fontSize = 10.5.sp,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = memoryInput,
                                onValueChange = { memoryInput = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("personal_memory_input"),
                                placeholder = {
                                    Text(
                                        text = "e.g., My main language is Kotlin",
                                        fontSize = 12.sp,
                                        color = JarvisTextDim
                                    )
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
                                    val trimmed = memoryInput.trim()
                                    if (trimmed.isNotEmpty()) {
                                        val key = trimmed.split(" ").take(3).joinToString(" ")
                                        onAddMemory(key, selectedCategory, trimmed)
                                        memoryInput = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = JarvisPurple, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("personal_memory_add_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Save memory")
                            }
                        }
                    }
                }
            }

            if (memories.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(JarvisCardBg)
                            .border(1.dp, JarvisCardBorder, RoundedCornerShape(14.dp))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
                                isUrdu -> "ابھی کوئی ذاتی یادداشت محفوظ نہیں ہے۔"
                                isHindi -> "अभी कोई व्यक्तिगत मेमोरी सहेजी नहीं गई है।"
                                else -> "No saved memories yet. Add facts above or say \"Remember that...\""
                            },
                            color = JarvisTextSecondary,
                            fontSize = 12.5.sp
                        )
                    }
                }
            } else {
                items(memories, key = { it.id }) { mem ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = JarvisCardBg,
                        border = BorderStroke(1.dp, JarvisCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mem.category.uppercase(),
                                    color = JarvisPurple,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = mem.content,
                                    color = JarvisTextPrimary,
                                    fontSize = 13.sp
                                )
                            }
                            IconButton(
                                onClick = { onDeleteMemory(mem.id) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete memory",
                                    tint = JarvisCrimson.copy(alpha = 0.8f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
