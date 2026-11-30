package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private object AiCamVisionEngine {
    private const val VISION_MODEL_NAME = "gemini-3.8-flash"

    val model: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = VISION_MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.4f
                maxOutputTokens = 1024
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCamSheet(
    @Suppress("UNUSED_PARAMETER") apiKey: String = "",
    selectedLanguage: String,
    onSpeakResult: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var queryPrompt by remember { mutableStateOf("") }
    var analysisResult by remember { mutableStateOf<String?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            selectedImageUri = null
            analysisResult = null
            errorMessage = null
        }
    }

    // Photo picker launcher (Zero-permission Android Photo Picker)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            capturedBitmap = null
            analysisResult = null
            errorMessage = null
        }
    }

    val runAnalysis: (String) -> Unit = { customQuery ->
        val prompt = customQuery.ifBlank {
            when (selectedLanguage) {
                "hi" -> "इस छवि को विस्तार से देखें और बताएं कि इसमें क्या है। मुख्य वस्तुओं, पाठ और महत्वपूर्ण विवरणों को हिंदी में समझाएं।"
                "ur" -> "اس تصویر کو تفصیل سے دیکھیں اور بتائیں کہ اس میں کیا ہے۔ اہم چیزوں، متن اور تفصیلات کو اردو میں بیان کریں۔"
                "pa" -> "اس تصویر نوں دھیان نال ویکھو تے دسو ایہدے وچ کی اے، تفصیل پنجابی چ بیان کرو۔"
                else -> "Analyze this image and describe what you see, including key objects, text, and details in concise, conversational sentences."
            }
        }

        coroutineScope.launch {
            isAnalyzing = true
            errorMessage = null
            analysisResult = null

            try {
                val scaledBitmap = withContext(Dispatchers.IO) {
                    val bmp = capturedBitmap ?: selectedImageUri?.let { uri ->
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            BitmapFactory.decodeStream(input)
                        }
                    }
                    if (bmp != null) {
                        val maxDim = 1024
                        if (bmp.width > maxDim || bmp.height > maxDim) {
                            val ratio = minOf(maxDim.toFloat() / bmp.width, maxDim.toFloat() / bmp.height)
                            Bitmap.createScaledBitmap(
                                bmp,
                                (bmp.width * ratio).toInt().coerceAtLeast(1),
                                (bmp.height * ratio).toInt().coerceAtLeast(1),
                                true
                            )
                        } else {
                            bmp
                        }
                    } else {
                        null
                    }
                }

                if (scaledBitmap == null) {
                    errorMessage = "Please take a photo or select an image first."
                    isAnalyzing = false
                    return@launch
                }

                val langInstruction = when (selectedLanguage) {
                    "hi" -> "Always reply in natural, fluent Hindi (हिंदी)."
                    "ur" -> "Always reply in natural, fluent Urdu (اردو)."
                    "pa" -> "Always reply in natural, fluent Punjabi (پنجابی)."
                    else -> "Reply in natural, clear English."
                }

                val inputContent = content {
                    image(scaledBitmap)
                    text("$prompt $langInstruction Keep response concise and conversational (2-3 sentences).")
                }

                val streamed = StringBuilder()
                withTimeout(60_000L) {
                    AiCamVisionEngine.model.generateContentStream(inputContent).collect { chunk ->
                        val chunkText = chunk.text.orEmpty()
                        if (chunkText.isNotEmpty()) {
                            streamed.append(chunkText)
                            analysisResult = streamed.toString().trim()
                        }
                    }
                }

                val finalText = streamed.toString().trim()
                if (finalText.isNotBlank()) {
                    analysisResult = finalText
                    onSpeakResult(finalText)
                } else {
                    errorMessage = "No description received from AI."
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: TimeoutCancellationException) {
                errorMessage = "Vision analysis timed out after 60 seconds. Please try again."
            } catch (e: Exception) {
                Log.e("AiCamSheet", "Firebase AI Logic vision failed: ${e.message}", e)
                errorMessage = "Analysis failed: ${e.localizedMessage ?: "Network or Firebase App Check error."}"
            } finally {
                isAnalyzing = false
            }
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
        ) {
            // Header: Left Back Button + AI Cam title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(JarvisCyan.copy(alpha = 0.15f))
                            .border(1.dp, JarvisCyan.copy(alpha = 0.45f), CircleShape)
                            .testTag("ai_cam_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back / वापस",
                            tint = JarvisCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "JARVIS AI CAM & VISION",
                                color = JarvisCyan,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(JarvisPurple.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("VISION CORE", color = JarvisPurple, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = "Smart object detection, OCR reading & visual Q&A",
                            color = JarvisTextSecondary,
                            fontSize = 10.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons: Camera Capture + Gallery Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { cameraLauncher.launch(null) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisObsidian),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("ai_cam_take_photo_button")
                ) {
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Take Photo", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JarvisCardBg, contentColor = JarvisCyan),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .border(1.dp, JarvisCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .testTag("ai_cam_pick_photo_button")
                ) {
                    Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Choose Photo", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Photo Preview Box
            val hasImage = capturedBitmap != null || selectedImageUri != null
            Card(
                colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .border(1.dp, if (hasImage) JarvisCyan else JarvisCardBorder, RoundedCornerShape(14.dp))
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    when {
                        capturedBitmap != null -> {
                            Image(
                                bitmap = capturedBitmap!!.asImageBitmap(),
                                contentDescription = "Captured photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                        selectedImageUri != null -> {
                            AsyncImage(
                                model = selectedImageUri,
                                contentDescription = "Selected photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                        else -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = JarvisTextDim,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Take a photo or choose an image to scan",
                                    color = JarvisTextDim,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            if (hasImage) {
                Spacer(modifier = Modifier.height(12.dp))

                // Quick Vision Queries
                Text(
                    text = "QUICK SCAN ACTIONS",
                    color = JarvisTextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickScanChip(
                        title = "🔍 Describe Image",
                        onClick = { runAnalysis("Describe everything in this image in detail.") }
                    )
                    QuickScanChip(
                        title = "📝 Read Text (OCR)",
                        onClick = { runAnalysis("Extract and read all text visible in this image accurately.") }
                    )
                    QuickScanChip(
                        title = "🌐 Translate to Hindi/Urdu",
                        onClick = { runAnalysis("Translate all text or objects in this image into Hindi and Urdu.") }
                    )
                    QuickScanChip(
                        title = "💡 Solve / Explain",
                        onClick = { runAnalysis("Explain the contents of this image or solve the problem shown.") }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Custom Query input
                OutlinedTextField(
                    value = queryPrompt,
                    onValueChange = { queryPrompt = it },
                    placeholder = { Text("Ask JARVIS anything about this image...", color = JarvisTextDim, fontSize = 12.sp) },
                    trailingIcon = {
                        if (isAnalyzing) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = JarvisCyan, strokeWidth = 2.dp)
                        } else {
                            IconButton(
                                onClick = { runAnalysis(queryPrompt) },
                                modifier = Modifier.testTag("ai_cam_submit_query_button")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "Scan", tint = JarvisCyan)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JarvisCyan,
                        unfocusedBorderColor = JarvisCardBorder,
                        focusedTextColor = JarvisTextPrimary,
                        unfocusedTextColor = JarvisTextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (isAnalyzing) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(JarvisCardBg)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = JarvisCyan, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "JARVIS NEURAL CORE analyzing image...",
                        color = JarvisCyan,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage!!,
                    color = com.example.ui.theme.JarvisCrimson,
                    fontSize = 12.sp
                )
            }

            if (analysisResult != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, JarvisStatusReady.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = JarvisStatusReady, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "JARVIS ANALYSIS",
                                    color = JarvisStatusReady,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            IconButton(
                                onClick = { onSpeakResult(analysisResult!!) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen", tint = JarvisCyan, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = analysisResult!!,
                            color = JarvisTextPrimary,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun QuickScanChip(
    title: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = JarvisDarkNavy,
        border = androidx.compose.foundation.BorderStroke(1.dp, JarvisCyan.copy(alpha = 0.4f)),
        modifier = Modifier.height(32.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = title,
                color = JarvisCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
