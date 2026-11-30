package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.DeepResearchSource
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisStatusReady
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepResearchSheet(
    initialQuery: String,
    isResearching: Boolean,
    researchStep: Int,
    researchResult: String?,
    sources: List<DeepResearchSource>,
    errorMessage: String?,
    selectedLanguage: String,
    onStartResearch: (String) -> Unit,
    onSpeakSummary: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val isUrdu = selectedLanguage.startsWith("ur") || selectedLanguage.startsWith("pa")
    val isHindi = selectedLanguage.startsWith("hi")

    var query by remember { mutableStateOf(initialQuery) }
    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank() && initialQuery != query) {
            query = initialQuery
        }
    }

    val presetTopics = remember(selectedLanguage) {
        when {
            isUrdu -> listOf(
                "Artificial Intelligence 2026 breakthroughs",
                "Quantum Computing explained in detail",
                "Global Economy & Tech Market News",
                "SpaceX Starship & Mars Missions",
                "Pakistan & Global Renewable Energy"
            )
            isHindi -> listOf(
                "Artificial Intelligence latest breakthroughs",
                "ISRO & Global Space Exploration News",
                "Quantum Computing & Semiconductor Chips",
                "Global Economy & Stock Market Trends",
                "Climate Change & Clean Energy Tech"
            )
            else -> listOf(
                "Artificial Intelligence latest breakthroughs",
                "Quantum Computing & Real-World Applications",
                "Global Economy & Tech Industry News",
                "Space Exploration & Mars Missions",
                "Clean Energy & Solid-State Batteries"
            )
        }
    }

    fun triggerSearch(targetQuery: String) {
        val clean = targetQuery.trim()
        if (clean.isBlank() || isResearching) return
        query = clean
        keyboardController?.hide()
        onStartResearch(clean)
    }

    BackHandler { onDismiss() }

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
                .testTag("deep_research_sheet")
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
                            .background(JarvisCyan.copy(alpha = 0.2f))
                            .border(1.dp, JarvisCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Research",
                            tint = JarvisCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "JARVIS DEEP RESEARCH",
                            color = JarvisTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = when {
                                isUrdu -> "لائیو ویب انٹیلیجنس، متعدد ذرائع اور مکمل تحقیق"
                                isHindi -> "लाइव वेब इंटेलिजेंस, बहु-स्रोत खोज और विश्लेषण"
                                else -> "Multi-Source Live Web Intelligence & Synthesis"
                            },
                            color = JarvisTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("deep_research_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = JarvisTextDim
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Query Input
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = {
                    Text(
                        text = when {
                            isUrdu -> "کس موضوع پر ڈیپ ریسرچ کرنی ہے؟"
                            isHindi -> "किस विषय पर डीप रिसर्च करनी है?"
                            else -> "Enter any topic or question for Deep Research"
                        },
                        color = JarvisTextSecondary,
                        fontSize = 12.sp
                    )
                },
                placeholder = {
                    Text(
                        text = when {
                            isUrdu -> "مثال: Quantum Computing, AI News, Black Holes..."
                            isHindi -> "उदाहरण: Quantum Computing, ISRO, Electric Vehicles..."
                            else -> "e.g. Quantum Computing, Nvidia, Climate Tech..."
                        },
                        color = JarvisTextDim,
                        fontSize = 12.sp
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = { triggerSearch(query) },
                        enabled = !isResearching && query.isNotBlank(),
                        modifier = Modifier.testTag("deep_research_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Search",
                            tint = if (isResearching || query.isBlank()) JarvisTextDim else JarvisCyan
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deep_research_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisCardBorder,
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary,
                    cursorColor = JarvisCyan
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { triggerSearch(query) })
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Preset Topic Pills
            Text(
                text = "POPULAR INTEL DIRECTIVES",
                color = JarvisTextDim,
                fontSize = 10.sp,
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
                presetTopics.forEach { topic ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(JarvisCardBg)
                            .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                            .clickable(enabled = !isResearching) { triggerSearch(topic) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = topic,
                            color = JarvisTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(JarvisGold.copy(alpha = 0.14f))
                        .border(1.dp, JarvisGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = errorMessage,
                        color = JarvisGold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live Research HUD Checklist
            if (isResearching || researchResult != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(JarvisObsidian)
                        .border(1.dp, JarvisCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RESEARCH HUD PROGRESS",
                                color = JarvisCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                            if (isResearching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = JarvisCyan,
                                    strokeWidth = 2.dp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val steps = listOf(
                            "Normalizing Topic & Multi-Feed Dispatch",
                            "Fetching Live Wikipedia, Web & News Feeds",
                            "Cross-Checking & Verifying Sources",
                            "Synthesizing Complete Research Briefing",
                            "Preparing Voice & Source Citations"
                        )

                        steps.forEachIndexed { index, stepName ->
                            val stepNumber = index + 1
                            val isCompleted = researchStep > stepNumber || (!isResearching && researchResult != null)
                            val isInProgress = researchStep == stepNumber && isResearching

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isCompleted) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Done",
                                        tint = JarvisStatusReady,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else if (isInProgress) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(JarvisGold.copy(alpha = 0.2f))
                                            .border(1.dp, JarvisGold, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(JarvisGold)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, JarvisTextDim, CircleShape)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stepName,
                                    color = when {
                                        isCompleted -> JarvisTextPrimary
                                        isInProgress -> JarvisGold
                                        else -> JarvisTextDim
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = if (isInProgress) FontWeight.Bold else FontWeight.Normal,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // Research Findings Output
            researchResult?.let { resultText ->
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(JarvisCardBg)
                        .border(1.dp, JarvisCardBorder, RoundedCornerShape(14.dp))
                        .padding(16.dp)
                        .testTag("deep_research_result_card")
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RESEARCH BRIEFING",
                                color = JarvisStatusReady,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            IconButton(
                                onClick = { onSpeakSummary(resultText) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Read Aloud",
                                    tint = JarvisCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = resultText,
                            color = JarvisTextPrimary,
                            fontSize = 13.5.sp,
                            lineHeight = 21.sp
                        )
                    }
                }
            }

            // Verified Live Web Sources
            if (sources.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "VERIFIED SOURCES (${sources.size})",
                    color = JarvisCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))
                sources.forEach { src ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(JarvisObsidian)
                            .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                            .clickable(enabled = src.url.isNotBlank()) {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(src.url)).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(intent)
                                }
                            }
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = src.sourceName,
                                    tint = JarvisCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = src.title,
                                        color = JarvisTextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = src.sourceName,
                                        color = JarvisTextDim,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            if (src.url.isNotBlank()) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open Source",
                                    tint = JarvisTextSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Trigger Search Button
            Button(
                onClick = { triggerSearch(query) },
                enabled = !isResearching && query.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("execute_deep_research_button"),
                colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Start",
                    tint = JarvisObsidian,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isResearching) "GATHERING INTEL..." else "LAUNCH DEEP RESEARCH",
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
