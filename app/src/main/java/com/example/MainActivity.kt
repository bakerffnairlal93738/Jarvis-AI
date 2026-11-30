package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.firebase.JarvisCloudRepository
import com.example.firebase.configureAppCheck
import com.example.ui.JarvisScreen
import com.example.ui.JarvisViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutWithCredentialClear
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val pendingAssistTrigger = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        handleAssistIntent(intent)

        val firestoreDbId = getString(R.string.firestore_database_id)

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = JarvisObsidian
                ) {
                    val auth = remember { Firebase.auth }
                    var currentUser by remember { mutableStateOf(auth.currentUser) }
                    var manualSignOutRequested by remember { mutableStateOf(false) }
                    val scope = rememberCoroutineScope()

                    DisposableEffect(auth) {
                        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                            val updatedUser = firebaseAuth.currentUser
                            if (updatedUser != null) {
                                manualSignOutRequested = false
                            }
                            currentUser = updatedUser
                        }
                        auth.addAuthStateListener(listener)
                        onDispose { auth.removeAuthStateListener(listener) }
                    }

                    val signedInUser = currentUser
                    if (signedInUser == null) {
                        AuthScreen(attemptSilentSignIn = !manualSignOutRequested)
                    } else {
                        key(signedInUser.uid) {
                            val cloudRepo = remember(signedInUser.uid, firestoreDbId) {
                                JarvisCloudRepository(
                                    db = FirebaseFirestore.getInstance(firestoreDbId),
                                    auth = auth
                                )
                            }
                            val viewModel: JarvisViewModel = viewModel(
                                key = signedInUser.uid,
                                factory = viewModelFactory {
                                    initializer {
                                        JarvisViewModel(
                                            application = application,
                                            cloudRepository = cloudRepo,
                                            currentUserId = signedInUser.uid,
                                            userDisplayName = signedInUser.displayName,
                                            userEmail = signedInUser.email
                                        )
                                    }
                                }
                            )

                            val shouldStartAssist by pendingAssistTrigger
                            LaunchedEffect(shouldStartAssist, signedInUser.uid) {
                                if (shouldStartAssist) {
                                    pendingAssistTrigger.value = false
                                    viewModel.startAssistListening()
                                }
                            }

                            JarvisScreen(
                                viewModel = viewModel,
                                onSignOut = {
                                    manualSignOutRequested = true
                                    scope.launch {
                                        signOutWithCredentialClear(this@MainActivity)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAssistIntent(intent)
    }

    private fun handleAssistIntent(intent: Intent?) {
        if (intent != null) {
            val isAssistAction = intent.action == Intent.ACTION_ASSIST
            val shouldStart = intent.getBooleanExtra(EXTRA_START_LISTENING, false) || isAssistAction
            if (shouldStart) {
                pendingAssistTrigger.value = true
            }
        }
    }

    companion object {
        const val EXTRA_START_LISTENING = "extra_start_listening"
    }
}
