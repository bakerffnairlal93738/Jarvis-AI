package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class SuperpowerItem(
    val id: String,
    val icon: ImageVector,
    val titleEn: String,
    val titleUr: String,
    val descEn: String,
    val descUr: String,
    val samplePrompt: String,
    val category: String,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeaturesHubSheet(
    isOpen: Boolean,
    selectedLanguage: String,
    onExecuteFeature: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val isUrdu = selectedLanguage == "ur" || selectedLanguage == "pa"
    val isHindi = selectedLanguage == "hi"

    val features = remember { SuperpowersCatalog.getAllSuperpowers() }

    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val categories = listOf(
        "All",
        "JARVIS System",
        "Research & Intel",
        "Productivity & AI",
        "Finance & Commerce",
        "System & Sensors",
        "Health & Lifestyle",
        "Security & Safety",
        "Travel & Navigation",
        "Media & Creative",
        "Communication"
    )

    val filtered = remember(selectedCategory, searchQuery) {
        features.filter { item ->
            val matchesCategory = (selectedCategory == "All" || item.category == selectedCategory)
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isBlank() ||
                item.titleEn.lowercase().contains(q) ||
                item.titleUr.lowercase().contains(q) ||
                item.descEn.lowercase().contains(q) ||
                item.descUr.lowercase().contains(q) ||
                item.samplePrompt.lowercase().contains(q)
            matchesCategory && matchesSearch
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = JarvisObsidian,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .width(48.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(JarvisCyan.copy(alpha = 0.5f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            // Header: 95 AI Superpowers Hub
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
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = JarvisCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isUrdu) "${features.size} جدید اے آئی سپر پاورز" else if (isHindi) "${features.size} आधुनिक एआई सुपरपावर्स" else "${features.size} AI Superpowers Hub",
                            color = JarvisTextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = if (isUrdu) "تمام ${features.size} فیچرز آواز اور کلک دونوں سے فعال ہیں" else if (isHindi) "सभी ${features.size} फीचर्स आवाज़ और क्लिक दोनों से सक्रिय" else "All ${features.size} tools runnable by voice or single tap",
                            color = JarvisCyan,
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = JarvisTextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search Bar for 90 features
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("superpowers_search_input"),
                placeholder = {
                    Text(
                        text = if (isUrdu) "${features.size} فیچرز میں تلاش کریں (مثلاً: میموری، اسکرین، کرنسی)…" else if (isHindi) "${features.size} फीचर्स में खोजें…" else "Search ${features.size} AI powers (e.g. Memory, Screen, Telemetry)…",
                        fontSize = 11.5.sp,
                        color = JarvisTextDim
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = JarvisCyan, modifier = Modifier.size(18.dp))
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = JarvisTextDim, modifier = Modifier.size(16.dp))
                        }
                    }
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
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Category Filter Pills (Scrollable Row)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    Surface(
                        onClick = { selectedCategory = cat },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) JarvisCyan.copy(alpha = 0.25f) else JarvisCardBg,
                        border = BorderStroke(1.dp, if (isSelected) JarvisCyan else JarvisCardBorder)
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) JarvisCyan else JarvisTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Count Indicator
            Text(
                text = "${filtered.size} / ${features.size} AI SUPERPOWERS READY",
                color = JarvisTextDim,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // Features List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    SuperpowerCard(
                        item = item,
                        isUrdu = isUrdu,
                        onTestNow = {
                            onDismiss()
                            onExecuteFeature(item.samplePrompt)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SuperpowerCard(
    item: SuperpowerItem,
    isUrdu: Boolean,
    onTestNow: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = JarvisCardBg,
        border = BorderStroke(1.dp, JarvisCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("superpower_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(item.color.copy(alpha = 0.15f))
                        .border(1.dp, item.color.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = item.color,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.titleEn,
                        color = JarvisTextPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.titleUr,
                        color = item.color,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = onTestNow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = item.color.copy(alpha = 0.2f),
                        contentColor = item.color
                    ),
                    border = BorderStroke(1.dp, item.color),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = if (isUrdu) "آزمائیں" else "TEST",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isUrdu) item.descUr else item.descEn,
                color = JarvisTextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Voice Command Chip
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(JarvisDarkNavy)
                    .border(1.dp, JarvisCardBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null,
                    tint = JarvisTextDim,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Voice: \"${item.samplePrompt}\"",
                    color = JarvisTextDim,
                    fontSize = 10.5.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
