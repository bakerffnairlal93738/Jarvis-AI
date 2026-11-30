package com.example.ui.auth

import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisStatusError
import com.example.ui.theme.JarvisStatusReady
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

suspend fun attemptAutoSignIn(context: Context): Boolean {
    return try {
        val credentialManager = CredentialManager.create(context)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(context.getString(R.string.default_web_client_id))
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = credentialManager.getCredential(context, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            Firebase.auth.signInWithCredential(firebaseCredential).await()
            true
        } else {
            false
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: NoCredentialException) {
        Log.i("Auth", "No returning credential found for auto sign-in", e)
        false
    } catch (e: GetCredentialException) {
        Log.w("Auth", "Auto sign-in deferred to interactive button", e)
        false
    } catch (e: Exception) {
        Log.w("Auth", "Auto sign-in failed safely: ${e.message}", e)
        false
    }
}

suspend fun performInteractiveGoogleSignIn(context: Context): Result<Unit> {
    return try {
        val credentialManager = CredentialManager.create(context)
        val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(
            context.getString(R.string.default_web_client_id)
        ).build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        val result = credentialManager.getCredential(context, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            Firebase.auth.signInWithCredential(firebaseCredential).await()
            Result.success(Unit)
        } else {
            Result.failure(IllegalStateException("Unexpected credential type received from Google Sign-In."))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "User cancelled credential selection", e)
        Result.failure(e)
    } catch (e: GetCredentialException) {
        Log.e("Auth", "Google Sign-In failed: ${e.errorMessage}", e)
        Result.failure(e)
    } catch (e: Exception) {
        Log.e("Auth", "Firebase Google auth failed: ${e.message}", e)
        Result.failure(e)
    }
}

suspend fun signOutWithCredentialClear(context: Context) {
    withContext(NonCancellable) {
        try {
            val credentialManager = CredentialManager.create(context)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w("Auth", "Credential state clear skipped: ${e.message}")
        } finally {
            Firebase.auth.signOut()
        }
    }
}

@Composable
fun AuthScreen(
    modifier: Modifier = Modifier,
    attemptSilentSignIn: Boolean = true,
    onSignInButtonClick: (suspend () -> Result<Unit>)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    if (attemptSilentSignIn) {
        LaunchedEffect(Unit) {
            isLoading = true
            attemptAutoSignIn(context)
            isLoading = false
        }
    }

    var selectedAuthLang by remember { mutableStateOf("en") }

    val loginHeadline = when (selectedAuthLang) {
        "ur" -> "جاروس لاگ ان سسٹم"
        "hi" -> "जार्विस लॉगिन सिस्टम"
        "pa" -> "جاروس لاگ ان سسٹم"
        else -> "JARVIS Login System"
    }
    val loginSubtitle = when (selectedAuthLang) {
        "ur" -> "اپنی چیٹس، یادداشت، کیپ کٹ AI ایڈٹس اور کلاؤڈ بیک اپ کو محفوظ بنانے کے لیے Google سے لاگ ان کریں۔"
        "hi" -> "अपनी चैट, पर्सनल मेमोरी और क्लाउड सिंक को सुरक्षित रखने के लिए Google से लॉगिन करें।"
        "pa" -> "اپنی چیٹس، یادداشت تے کلاؤڈ سنک نوں محفوظ کرن لئی Google نال لاگ ان کرو۔"
        else -> "Sign in with Google to securely sync your JARVIS conversations, notes, CapCut edit presets, and personal memory."
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        JarvisObsidian,
                        JarvisDarkNavy,
                        JarvisObsidian
                    )
                )
            )
            .systemBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Language selector pills for Login screen
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("en" to "EN", "ur" to "اردو", "hi" to "हिंदी", "pa" to "پنجابی").forEach { (code, label) ->
                    val active = selectedAuthLang == code
                    Surface(
                        onClick = { selectedAuthLang = code },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) JarvisCyan.copy(alpha = 0.2f) else JarvisCardBg,
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (active) JarvisCyan else JarvisCardBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .testTag("auth_lang_$code")
                    ) {
                        Text(
                            text = label,
                            color = if (active) JarvisCyan else JarvisTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Core JARVIS emblem
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(JarvisCyan.copy(alpha = 0.08f))
                    .border(2.dp, JarvisCyan.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_jarvis_logo),
                    contentDescription = "JARVIS Neural Core Emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "JARVIS",
                color = JarvisCyan,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 4.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "MARK VII • SECURE LOGIN & CLOUD SYNC",
                color = JarvisTextSecondary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = JarvisCardBg,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, JarvisCardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = loginHeadline,
                        color = JarvisTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = loginSubtitle,
                        color = JarvisTextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    AuthFeatureRow(
                        icon = Icons.Default.CloudDone,
                        tint = JarvisCyan,
                        text = "Real-time Firestore cloud sync across devices"
                    )
                    AuthFeatureRow(
                        icon = Icons.Default.Psychology,
                        tint = JarvisPurple,
                        text = "Encrypted personal memory & Master Prompt rules"
                    )
                    AuthFeatureRow(
                        icon = Icons.Default.Security,
                        tint = JarvisStatusReady,
                        text = "Zero-trust per-user isolation enforced by rules"
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (errorMessage != null) {
                Surface(
                    color = JarvisStatusError.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, JarvisStatusError.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(bottom = 2.dp)
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = JarvisStatusError,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            Button(
                onClick = {
                    if (!isLoading) {
                        scope.launch {
                            isLoading = true
                            errorMessage = null
                            val res = if (onSignInButtonClick != null) {
                                onSignInButtonClick()
                            } else {
                                performInteractiveGoogleSignIn(context)
                            }
                            isLoading = false
                            res.onFailure { err ->
                                if (err !is GetCredentialCancellationException) {
                                    errorMessage = err.localizedMessage
                                        ?: "Google Sign-In failed. Please try again."
                                }
                            }
                        }
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = JarvisCyan,
                    contentColor = JarvisObsidian,
                    disabledContainerColor = JarvisCyan.copy(alpha = 0.45f),
                    disabledContentColor = JarvisObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = JarvisObsidian,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "INITIALIZING SECURE LINK...",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sign in with Google",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Secured by Firebase Authentication & Google Credential Manager",
                color = JarvisTextDim,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: ImageVector,
    tint: Color,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            color = JarvisTextPrimary,
            fontSize = 12.sp
        )
    }
}
