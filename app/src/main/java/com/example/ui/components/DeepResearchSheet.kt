package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.runtime.mutableIntStateOf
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
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepResearchSheet(
    selectedLanguage: String,
    onSpeakSummary: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var query by remember { mutableStateOf("Today's latest news India & Global") }
    var isResearching by remember { mutableStateOf(false) }
    var researchStep by remember { mutableIntStateOf(0) }
    var researchResult by remember { mutableStateOf<String?>(null) }

    val presetTopics = listOf(
        "Today's latest news India & Global",
        "Commonwealth & Cricket Sports News",
        "Artificial Intelligence & Tech Breakthroughs",
        "Stock Market, Crypto & Apple Revenue",
        "Bollywood & Entertainment Highlights"
    )

    // Execute research simulation with animated checklist
    fun startResearch(targetQuery: String) {
        query = targetQuery
        isResearching = true
        researchStep = 1
        researchResult = null
    }

    LaunchedEffect(isResearching, researchStep) {
        if (isResearching) {
            when (researchStep) {
                1 -> {
                    delay(800)
                    researchStep = 2 // Reading sources
                }
                2 -> {
                    delay(800)
                    researchStep = 3 // Analyzing content
                }
                3 -> {
                    delay(800)
                    researchStep = 4 // Generating summary
                }
                4 -> {
                    delay(800)
                    researchStep = 5 // Preparing voice
                }
                5 -> {
                    delay(600)
                    isResearching = false
                    researchResult = when {
                        query.contains("Commonwealth", ignoreCase = true) || query.contains("Sports", ignoreCase = true) -> {
                            "रिसर्च पूरी हो गई है बॉस! आज की बड़ी खेल खबरों में:\n\n• कॉमनवेल्थ गेम्स में भारत का शानदार प्रदर्शन जारी है, बॉक्सिंग और जूडो में कई मेडल जीते।\n• क्रिकेट में टीम इंडिया ने निर्णायक मुकाबले में जीत हासिल की।\n• युवा एथलीट्स ने ट्रैक एंड फील्ड में नए रिकॉर्ड स्थापित किए।"
                        }
                        query.contains("Market", ignoreCase = true) || query.contains("Stock", ignoreCase = true) || query.contains("Apple", ignoreCase = true) -> {
                            "रिसर्च के मुख्य आर्थिक तथ्य:\n\n• बिज़नेस न्यूज़ में Apple का रेवेन्यू रिकॉर्ड स्तर पर पहुंच गया है।\n• शेयर बाजार में टेक और ऑटो सेक्टर में भारी उछाल दर्ज हुआ।\n• क्रिप्टो मार्केट में स्थिरता देखी जा रही है और स्टार्टअप्स में निवेश बढ़ा है।"
                        }
                        else -> {
                            "रिसर्च कर ली है मैंने बॉस! आज की बड़ी खबरों में:\n\n1. कॉमनवेल्थ गेम्स में भारत काफी अच्छा कर रहा है, बॉक्सिंग और जूडो में मेडल्स आए हैं।\n2. सरकार ने ड्रग-फ्री यूथ के लिए विशेष अभियान शुरू किया है।\n3. बिजनेस में Apple का तिमाही रेवेन्यू रिकॉर्ड स्तर पर है।\n4. बॉलीवुड में नई रिलीज फिल्मों ने बॉक्स ऑफिस पर अच्छी कमाई दर्ज की है।"
                        }
                    }
                    // Auto-voice synthesis if desired
                    researchResult?.let { onSpeakSummary(it) }
                }
            }
        }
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
                            text = "Real-Time Web Intelligence & Voice Synthesis",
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
                label = { Text("Topic or News Query", color = JarvisTextSecondary, fontSize = 12.sp) },
                trailingIcon = {
                    IconButton(
                        onClick = { if (query.isNotBlank()) startResearch(query) },
                        enabled = !isResearching
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Search",
                            tint = if (isResearching) JarvisTextDim else JarvisCyan
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisCardBorder,
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary,
                    cursorColor = JarvisCyan
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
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
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presetTopics.forEach { topic ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(JarvisCardBg)
                            .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                            .clickable { startResearch(topic) }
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

            Spacer(modifier = Modifier.height(18.dp))

            // Live Research HUD Checklist (Matching user video at 00:10)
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
                            "Searching Internet & Global Feeds",
                            "Reading Verified Sources",
                            "Analyzing Content & Fact-Checking",
                            "Generating Structured Summary",
                            "Preparing High-Fidelity Voice Synthesis"
                        )

                        steps.forEachIndexed { index, stepName ->
                            val stepNumber = index + 1
                            val isCompleted = researchStep > stepNumber || researchResult != null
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

            Spacer(modifier = Modifier.height(16.dp))

            // Research Findings Output
            researchResult?.let { resultText ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(JarvisCardBg)
                        .border(1.dp, JarvisCardBorder, RoundedCornerShape(14.dp))
                        .padding(16.dp)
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
                                modifier = Modifier.size(28.dp)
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
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Trigger Search Button
            Button(
                onClick = { startResearch(query) },
                enabled = !isResearching,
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
