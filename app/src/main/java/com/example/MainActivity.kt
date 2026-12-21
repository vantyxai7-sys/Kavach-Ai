package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.IntentCompat
import com.example.core.security.configureAppCheck

class MainActivity : ComponentActivity() {

    private val incomingSharedText = mutableStateOf<String?>(null)
    private val incomingSharedImageUri = mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute first before Compose UI or Firebase AI Logic / Firestore calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        extractSharedContent(intent)

        setContent {
            KavachApp(
                sharedIncomingText = incomingSharedText.value,
                onSharedTextConsumed = { incomingSharedText.value = null },
                sharedIncomingImageUri = incomingSharedImageUri.value,
                onSharedImageConsumed = { incomingSharedImageUri.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractSharedContent(intent)
    }

    private fun extractSharedContent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val mime = intent.type.orEmpty()
        when {
            mime == "text/plain" -> {
                val shared = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()
                if (!shared.isNullOrBlank()) {
                    incomingSharedText.value = shared.take(8_000)
                }
            }
            mime.startsWith("image/") -> {
                val uri = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                if (uri != null) {
                    incomingSharedImageUri.value = uri
                }
            }
        }
    }
}
