package com.example.service

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

data class CapCutEditStyle(
    val id: String,
    val title: String,
    val badge: String,
    val promptHint: String
)

data class CapCutLaunchOutcome(
    val launchedApp: Boolean,
    val openedFallback: Boolean,
    val message: String
)

object CapCutEditingEngine {
    private const val TAG = "CapCutEditingEngine"
    private const val EDITOR_MODEL_NAME = "gemini-3.8-flash"
    private const val EDIT_TIMEOUT_MS = 60_000L

    private val capCutPackages = listOf(
        "com.lemon.lvoverseas", // CapCut Global
        "com.lemon.lv"          // CapCut / Jianying
    )

    val editingStyles = listOf(
        CapCutEditStyle(
            id = "reels_velocity",
            title = "Reels Velocity",
            badge = "VIRAL",
            promptHint = "Viral TikTok/Reels beat-sync velocity edit with speed curve (3.5x burst to 0.35x Optical Flow slow-mo), motion blur, Pull-In zoom keyframes, and bass-drop flash transitions."
        ),
        CapCutEditStyle(
            id = "cinematic_film",
            title = "Cinematic Film",
            badge = "4K LUT",
            promptHint = "Hollywood cinematic film look: 24fps motion blur, Kodak 2383 / Teal & Orange color grade, halation bloom, 2.39:1 letterbox, subtle film grain, and smooth J/L audio cuts."
        ),
        CapCutEditStyle(
            id = "eid_celebration",
            title = "Eid / Wedding",
            badge = "GLOW",
            promptHint = "Festive Eid & celebration highlight reel: warm golden-hour glow, 0.5x smooth slow motion, dreamy soft-focus vignette, golden sparkles overlay, and synced Urdu/English lyric captions."
        ),
        CapCutEditStyle(
            id = "gaming_montage",
            title = "Gaming Montage",
            badge = "60FPS",
            promptHint = "High-energy PUBG/Free Fire/Valorant montage: beat-drop impact shakes, chromatic aberration flash, glow-edge VFX on kills, 60fps high-bitrate export."
        ),
        CapCutEditStyle(
            id = "anime_phonk",
            title = "Anime / AMV",
            badge = "TWITCH",
            promptHint = "Anime AMV / Phonk style: hard rhythmic cuts, directional whip-pan transitions, RGB split glitch, sharp contrast, and Optical Flow frame interpolation."
        ),
        CapCutEditStyle(
            id = "youtube_pro",
            title = "YouTube / Vlog",
            badge = "STUDIO",
            promptHint = "Clean YouTube / Podcast studio edit: jump-cut silence removal, animated bold Auto-Captions, subtle B-roll zoom keyframes, and Voice Isolation normalized to -14 LUFS."
        ),
        CapCutEditStyle(
            id = "product_promo",
            title = "Product Promo",
            badge = "ADS",
            promptHint = "Commercial product showcase: crisp studio color pop, keyframe scale pop-ins, swoosh transitions, kinetic price/feature callouts, and CTA end screen."
        ),
        CapCutEditStyle(
            id = "ai_photo_retouch",
            title = "AI Photo Grade",
            badge = "PHOTO",
            promptHint = "Pro photo & thumbnail retouch: natural skin retouch, crisp subject sharpness, selective vignette, depth blur, and vibrant HDR balance."
        )
    )

    // Lazy initialization ensures Firebase.ai is only evaluated during an actual editing request.
    private val editorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = EDITOR_MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.55f
                topP = 0.94f
                maxOutputTokens = 2048
            },
            systemInstruction = content {
                text(
                    "You are JARVIS CapCut Pro AI Editing Director. You master every single video & photo editing discipline in CapCut " +
                        "(Cinematic LUTs, Speed Curves & Optical Flow Slow-Mo, Keyframes, Beat Sync, Masking, Chroma Key, Motion Blur, " +
                        "CapCut Adjust numeric sliders, Video & Body Effects, Audio Isolation/SFX, Auto-Captions, and 4K/60fps Export). " +
                        "When given a user's editing goal (and optionally an image or video preview frame), generate a crystal-clear, " +
                        "immediately usable CapCut Edit Blueprint with exact CapCut tool names and numeric slider values so the user can " +
                        "execute it in seconds. Structure cleanly into: " +
                        "1) Timeline Cuts & Speed Curve, 2) Keyframes & Transitions, 3) Exact CapCut Adjust Color Sliders (numbers -50..+50), " +
                        "4) Filters, VFX & Overlays, 5) Audio, Beat Sync & Auto-Captions, 6) Export Specs. " +
                        "Always respond in the user's preferred language (Urdu, Hindi, Punjabi, or English)."
                )
            }
        )
    }

    suspend fun generateEditBlueprint(
        context: Context,
        userPrompt: String,
        styleId: String,
        aspectRatio: String,
        exportQuality: String,
        language: String,
        mediaUri: Uri? = null,
        isVideoMedia: Boolean = false,
        onStreamingChunk: (String) -> Unit = {}
    ): Result<String> {
        val style = editingStyles.find { it.id == styleId } ?: editingStyles.first()
        val effectiveLang = when {
            language.lowercase().startsWith("ur") || userPrompt.any { it in '\u0600'..'\u06FF' } -> "Urdu (اردو)"
            language.lowercase().startsWith("hi") || userPrompt.any { it in '\u0900'..'\u097F' } -> "Hindi (हिन्दी)"
            language.lowercase().startsWith("pa") || userPrompt.any { it in '\u0A00'..'\u0A7F' } -> "Punjabi (پنجابی)"
            else -> "English"
        }

        val cleanRequest = userPrompt.trim().ifBlank { style.promptHint }
        val promptText = buildString {
            appendLine("Create a complete, pro-level CapCut editing blueprint tailored to this request:")
            appendLine("- User Editing Goal: $cleanRequest")
            appendLine("- Selected Style Preset: ${style.title} (${style.promptHint})")
            appendLine("- Target Aspect Ratio: $aspectRatio")
            appendLine("- Target Export Settings: $exportQuality")
            appendLine("- Response Language: $effectiveLang (keep exact CapCut button/effect names clear in English alongside $effectiveLang explanation)")
            if (mediaUri != null) {
                appendLine("- Media Attached: ${if (isVideoMedia) "Video Clip (preview frame analyzed)" else "Photo / Image"} — analyze the visual lighting, framing, skin tones, and background in the attached frame to give exact customized CapCut Adjust numbers.")
            }
        }

        return try {
            val previewBitmap = if (mediaUri != null) {
                withContext(Dispatchers.IO) {
                    extractScaledPreviewBitmap(context, mediaUri, isVideoMedia)
                }
            } else {
                null
            }

            val inputContent = content {
                if (previewBitmap != null) {
                    image(previewBitmap)
                }
                text(promptText)
            }

            val accumulated = StringBuilder()
            withTimeout(EDIT_TIMEOUT_MS) {
                editorModel.generateContentStream(inputContent).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        withContext(Dispatchers.Main) {
                            onStreamingChunk(accumulated.toString().trim())
                        }
                    }
                }
            }

            val finalText = accumulated.toString().trim()
            if (finalText.isBlank()) {
                Result.failure(IllegalStateException("CapCut AI Editor returned an empty response. Please try again."))
            } else {
                Result.success(finalText)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: TimeoutCancellationException) {
            Log.e(TAG, "CapCut AI blueprint generation timed out after 60s")
            Result.failure(IllegalStateException("AI editing plan timed out after 60 seconds. Please try again."))
        } catch (e: Exception) {
            Log.e(TAG, "CapCut AI blueprint generation failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    private fun extractScaledPreviewBitmap(
        context: Context,
        uri: Uri,
        isVideo: Boolean
    ): Bitmap? {
        return try {
            val rawBitmap = if (isVideo) {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(context, uri)
                    retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        ?: retriever.frameAtTime
                } finally {
                    try {
                        retriever.release()
                    } catch (_: Exception) {
                    }
                }
            } else {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    BitmapFactory.decodeStream(input)
                }
            }

            if (rawBitmap == null) return null
            val maxDim = 1024
            if (rawBitmap.width > maxDim || rawBitmap.height > maxDim) {
                val ratio = minOf(maxDim.toFloat() / rawBitmap.width, maxDim.toFloat() / rawBitmap.height)
                Bitmap.createScaledBitmap(
                    rawBitmap,
                    (rawBitmap.width * ratio).toInt().coerceAtLeast(1),
                    (rawBitmap.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                rawBitmap
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to decode preview frame for CapCut AI: ${e.message}")
            null
        }
    }

    fun findInstalledCapCutPackage(context: Context): String? {
        val pm = context.packageManager
        for (pkg in capCutPackages) {
            try {
                if (pm.getLaunchIntentForPackage(pkg) != null) {
                    return pkg
                }
            } catch (_: Exception) {
            }
        }
        return null
    }

    fun copyBlueprintToClipboard(context: Context, blueprint: String) {
        if (blueprint.isBlank()) return
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("JARVIS CapCut AI Edit Blueprint", blueprint))
        } catch (e: Exception) {
            Log.w(TAG, "Clipboard copy skipped: ${e.message}")
        }
    }

    fun launchCapCut(
        context: Context,
        mediaUri: Uri? = null,
        isVideoMedia: Boolean = false,
        blueprintToCopy: String? = null
    ): CapCutLaunchOutcome {
        if (!blueprintToCopy.isNullOrBlank()) {
            copyBlueprintToClipboard(context, blueprintToCopy)
        }

        val installedPkg = findInstalledCapCutPackage(context)
        if (installedPkg != null) {
            // 1. If user selected media, share it directly into CapCut's project editor
            if (mediaUri != null) {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    setPackage(installedPkg)
                    type = if (isVideoMedia) "video/*" else "image/*"
                    putExtra(Intent.EXTRA_STREAM, mediaUri)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    context.startActivity(sendIntent)
                    return CapCutLaunchOutcome(
                        launchedApp = true,
                        openedFallback = false,
                        message = "Sent your media directly into CapCut and copied AI edit settings to clipboard!"
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "ACTION_SEND to CapCut failed, falling back to package launch: ${e.message}")
                }
            }

            // 2. Otherwise launch CapCut directly
            val launchIntent = context.packageManager.getLaunchIntentForPackage(installedPkg)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (launchIntent != null) {
                try {
                    context.startActivity(launchIntent)
                    return CapCutLaunchOutcome(
                        launchedApp = true,
                        openedFallback = false,
                        message = "CapCut launched! Your AI editing blueprint is copied to clipboard."
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Failed launching CapCut package: ${e.message}", e)
                }
            }
        }

        // 3. Fallback: CapCut Web Editor or Play Store listing
        return try {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.capcut.com/editor")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
            CapCutLaunchOutcome(
                launchedApp = false,
                openedFallback = true,
                message = "CapCut app not detected on device — opened CapCut Web Editor and copied your AI edit blueprint."
            )
        } catch (e: Exception) {
            try {
                val storeIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=com.lemon.lvoverseas")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(storeIntent)
                CapCutLaunchOutcome(
                    launchedApp = false,
                    openedFallback = true,
                    message = "Opened CapCut on Play Store. Your AI edit blueprint is saved on clipboard."
                )
            } catch (e2: Exception) {
                CapCutLaunchOutcome(
                    launchedApp = false,
                    openedFallback = false,
                    message = "CapCut is not installed on this device (${e2.localizedMessage ?: "no browser"})."
                )
            }
        }
    }

    fun openCapCutPlayStore(context: Context): Boolean {
        return try {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=com.lemon.lvoverseas")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
