package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.service.CapCutEditingEngine
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisStatusReady
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CapCutEditingSheet(
    initialPrompt: String = "",
    selectedLanguage: String = "auto",
    onSpeakResult: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val isUrdu = selectedLanguage == "ur" || selectedLanguage == "pa"
    val isHindi = selectedLanguage == "hi"
    val capCutAccent = Color(0xFFFF4081)

    var selectedStyleId by remember { mutableStateOf("reels_velocity") }
    var selectedAspectRatio by remember { mutableStateOf("9:16") }
    var selectedQuality by remember { mutableStateOf("1080p 60fps") }
    var editPrompt by remember(initialPrompt) { mutableStateOf(initialPrompt) }

    var selectedMediaUri by remember { mutableStateOf<Uri?>(null) }
    var isVideoMedia by remember { mutableStateOf(false) }

    var isGenerating by remember { mutableStateOf(false) }
    var editBlueprint by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val isCapCutInstalled = remember { CapCutEditingEngine.findInstalledCapCutPackage(context) != null }

    // Zero-permission Photo & Video Picker (Play Policy compliant)
    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedMediaUri = uri
            val mimeType = context.contentResolver.getType(uri).orEmpty()
            isVideoMedia = mimeType.startsWith("video/", ignoreCase = true)
            errorMessage = null
            statusMessage = if (isVideoMedia) {
                "Video selected! Preview frame ready for AI editing analysis."
            } else {
                "Photo selected! Ready for AI CapCut retouch & grade."
            }
        }
    }

    val generatePlan: (String) -> Unit = { promptToRun ->
        coroutineScope.launch {
            isGenerating = true
            errorMessage = null
            statusMessage = null
            editBlueprint = ""

            val result = CapCutEditingEngine.generateEditBlueprint(
                context = context,
                userPrompt = promptToRun,
                styleId = selectedStyleId,
                aspectRatio = selectedAspectRatio,
                exportQuality = selectedQuality,
                language = selectedLanguage,
                mediaUri = selectedMediaUri,
                isVideoMedia = isVideoMedia,
                onStreamingChunk = { partial ->
                    editBlueprint = partial
                }
            )
            isGenerating = false
            result.onSuccess { finalBlueprint ->
                editBlueprint = finalBlueprint
                CapCutEditingEngine.copyBlueprintToClipboard(context, finalBlueprint)
                statusMessage = if (isUrdu) {
                    "AI ایڈٹ پلان تیار ہے اور کلپ بورڈ پر کاپی ہو گیا! اب CapCut کھولیں۔"
                } else if (isHindi) {
                    "AI एडिट प्लान तैयार है और क्लिपबोर्ड पर कॉपी हो गया! अब CapCut खोलें।"
                } else {
                    "AI Edit Blueprint ready & copied to clipboard! Tap 'Open & Edit in CapCut'."
                }
            }.onFailure { err ->
                editBlueprint = null
                errorMessage = err.localizedMessage ?: "Failed to generate CapCut AI edit blueprint."
            }
        }
    }

    LaunchedEffect(initialPrompt) {
        if (initialPrompt.isNotBlank()) {
            generatePlan(initialPrompt)
        }
    }

    BackHandler { onDismiss() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = JarvisDarkNavy
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .testTag("capcut_editing_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(capCutAccent.copy(alpha = 0.16f))
                            .border(1.dp, capCutAccent.copy(alpha = 0.5f), CircleShape)
                            .testTag("capcut_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = capCutAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "CAPCUT AI STUDIO",
                                color = capCutAccent,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (isCapCutInstalled) JarvisEmerald.copy(alpha = 0.2f)
                                        else JarvisGold.copy(alpha = 0.2f)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isCapCutInstalled) "APP READY" else "AI + WEB",
                                    color = if (isCapCutInstalled) JarvisEmerald else JarvisGold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                        Text(
                            text = when {
                                isUrdu -> "تمام قسم کی ویڈیو اور فوٹو AI ایڈٹنگ • کیپ کٹ لنک"
                                isHindi -> "हर तरह की वीडियो व फोटो AI एडिटिंग • CapCut डायरेक्ट लिंक"
                                else -> "All-styles AI video & photo editing + direct CapCut launch"
                            },
                            color = JarvisTextSecondary,
                            fontSize = 10.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 1. Media Picker (Video / Photo)
            Card(
                colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (selectedMediaUri != null) capCutAccent.copy(alpha = 0.65f) else JarvisCardBorder,
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VideoLibrary,
                                contentDescription = null,
                                tint = capCutAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "1. SELECT VIDEO OR PHOTO (OPTIONAL)",
                                color = JarvisTextPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        if (selectedMediaUri != null) {
                            IconButton(
                                onClick = {
                                    selectedMediaUri = null
                                    statusMessage = null
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear media",
                                    tint = JarvisTextDim,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (selectedMediaUri != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AsyncImage(
                                model = selectedMediaUri,
                                contentDescription = "Selected media preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, capCutAccent, RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isVideoMedia) "🎬 Video Clip Loaded" else "🖼️ Photo Loaded",
                                    color = JarvisCyan,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "JARVIS analyzes your clip & opens it straight in CapCut.",
                                    color = JarvisTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Button(
                        onClick = {
                            mediaPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JarvisDarkNavy,
                            contentColor = capCutAccent
                        ),
                        border = BorderStroke(1.dp, capCutAccent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("capcut_pick_media_button")
                    ) {
                        Icon(Icons.Default.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (selectedMediaUri == null) "Pick Video or Photo from Gallery" else "Change Selected Video / Photo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. All CapCut Editing Styles
            Text(
                text = "2. ALL EDITING STYLES (ہر طرح کی ایڈٹنگ)",
                color = JarvisCyan,
                fontSize = 11.sp,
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
                CapCutEditingEngine.editingStyles.forEach { style ->
                    val isSelected = selectedStyleId == style.id
                    Surface(
                        onClick = { selectedStyleId = style.id },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) capCutAccent.copy(alpha = 0.22f) else JarvisCardBg,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) capCutAccent else JarvisCardBorder
                        ),
                        modifier = Modifier.testTag("capcut_style_${style.id}")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = style.badge,
                                color = if (isSelected) capCutAccent else JarvisCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = style.title,
                                color = JarvisTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Aspect Ratio & Export Quality
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("9:16", "16:9", "1:1", "4:5").forEach { ratio ->
                    val active = selectedAspectRatio == ratio
                    Surface(
                        onClick = { selectedAspectRatio = ratio },
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) JarvisCyan.copy(alpha = 0.2f) else JarvisCardBg,
                        border = BorderStroke(1.dp, if (active) JarvisCyan else JarvisCardBorder)
                    ) {
                        Text(
                            text = ratio,
                            color = if (active) JarvisCyan else JarvisTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                listOf("4K 60fps", "1080p 60fps", "1080p 30fps").forEach { q ->
                    val active = selectedQuality == q
                    Surface(
                        onClick = { selectedQuality = q },
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) JarvisPurple.copy(alpha = 0.22f) else JarvisCardBg,
                        border = BorderStroke(1.dp, if (active) JarvisPurple else JarvisCardBorder)
                    ) {
                        Text(
                            text = q,
                            color = if (active) JarvisPurple else JarvisTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Prompt Box for Any Custom Edit Request
            Text(
                text = "3. DESCRIBE YOUR EDIT (جیسی ایڈٹنگ چاہیے بتائیں)",
                color = JarvisCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = editPrompt,
                onValueChange = { editPrompt = it },
                placeholder = {
                    Text(
                        text = when {
                            isUrdu -> "مثال: سلو موشن بیٹ سنک ریل، گولڈن کلر گریڈ اور اردو کیپشن..."
                            isHindi -> "उदाहरण: स्लो-मो बीट सिंक रील, सिनेमैटिक कलर ग्रेड और ऑटो कैप्शन..."
                            else -> "e.g. Beat-sync velocity slow-mo with golden glow & auto captions..."
                        },
                        color = JarvisTextDim,
                        fontSize = 12.sp
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = capCutAccent,
                    unfocusedBorderColor = JarvisCardBorder,
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("capcut_prompt_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Prompt Templates
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "⚡ Viral Beat Velocity" to "Create a viral 9:16 beat-sync velocity edit with 3.5x -> 0.35x Optical Flow slow-mo and Pull-In transitions",
                    "🎬 Dark Moody Cinematic" to "Dark moody cinematic color grade with halation, 24fps film blur, and deep contrast LUT sliders",
                    "🌙 Eid Golden Highlight" to "Festive Eid celebration montage with warm golden glow, 0.5x slow-mo, sparkles, and Urdu/English captions",
                    "🎙️ Clean Podcast + Captions" to "Voice isolation cleanup, silence jump cuts, and dynamic animated Auto-Captions"
                ).forEach { (chipLabel, chipPrompt) ->
                    Surface(
                        onClick = {
                            editPrompt = chipPrompt
                            generatePlan(chipPrompt)
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = JarvisCardBg,
                        border = BorderStroke(1.dp, JarvisCyan.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = chipLabel,
                            color = JarvisCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary CTAs: Generate AI Blueprint + Launch CapCut
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { generatePlan(editPrompt) },
                    enabled = !isGenerating,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = capCutAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("capcut_generate_edit_button")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Designing…", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI Edit Plan", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Button(
                    onClick = {
                        val outcome = CapCutEditingEngine.launchCapCut(
                            context = context,
                            mediaUri = selectedMediaUri,
                            isVideoMedia = isVideoMedia,
                            blueprintToCopy = editBlueprint
                        )
                        statusMessage = outcome.message
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JarvisCyan,
                        contentColor = JarvisObsidian
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("capcut_launch_app_button")
                ) {
                    Icon(Icons.Default.MovieCreation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open CapCut", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }

            if (!isCapCutInstalled) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { CapCutEditingEngine.openCapCutPlayStore(context) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, JarvisGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = JarvisGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Install CapCut from Play Store", color = JarvisGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (statusMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(JarvisStatusReady.copy(alpha = 0.12f))
                        .border(1.dp, JarvisStatusReady.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = JarvisStatusReady, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(statusMessage ?: "", color = JarvisStatusReady, fontSize = 11.5.sp)
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage ?: "",
                    color = JarvisCrimson,
                    fontSize = 12.sp,
                    modifier = Modifier.testTag("capcut_error_text")
                )
            }

            if (!editBlueprint.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, capCutAccent.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .testTag("capcut_blueprint_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CAPCUT PRO AI BLUEPRINT",
                                color = capCutAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        CapCutEditingEngine.copyBlueprintToClipboard(context, editBlueprint ?: "")
                                        statusMessage = "Blueprint copied to clipboard!"
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy blueprint", tint = JarvisCyan, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { onSpeakResult(editBlueprint ?: "") },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak edit plan", tint = JarvisCyan, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = editBlueprint ?: "",
                            color = JarvisTextPrimary,
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}
