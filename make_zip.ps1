#!/usr/bin/env bash
set -e
ROOT="seermai_new_features"
rm -rf "$ROOT" && mkdir -p "$ROOT"

# ---- voice ----
mkdir -p "$ROOT/app/src/main/java/com/indianbrains/seermaithamizh/voice"
cat > "$ROOT/app/src/main/java/com/indianbrains/seermaithamizh/voice/VoiceState.kt" <<'EOF'
package com.indianbrains.seermaithamizh.voice

sealed interface VoiceState {
    data object Idle : VoiceState
    data object Listening : VoiceState
    data class Partial(val text: String) : VoiceState
    data class Result(val text: String) : VoiceState
    data class Error(val code: Int, val message: String) : VoiceState
    data object PermissionDenied : VoiceState
}
EOF

cat > "$ROOT/app/src/main/java/com/indianbrains/seermaithamizh/voice/VoicePermissionHelper.kt" <<'EOF'
package com.indianbrains.seermaithamizh.voice

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

object VoicePermissionHelper {
    const val PERMISSION = Manifest.permission.RECORD_AUDIO

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, PERMISSION) ==
            PackageManager.PERMISSION_GRANTED
}
EOF

cat > "$ROOT/app/src/main/java/com/indianbrains/seermaithamizh/voice/VoiceInputManager.kt" <<'EOF'
package com.indianbrains.seermaithamizh.voice

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class VoiceInputManager(
    private val context: Context,
    private val locale: Locale = Locale("ta", "IN")
) {
    private val _state = MutableStateFlow<VoiceState>(VoiceState.Idle)
    val state: StateFlow<VoiceState> = _state.asStateFlow()

    private var recognizer: SpeechRecognizer? = null
    private var isOnDevice = false

    fun isOnDeviceAvailable(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(context)

    fun start() {
        if (!VoicePermissionHelper.hasPermission(context)) {
            _state.value = VoiceState.PermissionDenied
            return
        }
        destroyRecognizer()

        isOnDevice = isOnDeviceAvailable()
        recognizer = if (isOnDevice) {
            SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
        } else {
            SpeechRecognizer.createSpeechRecognizer(context)
        }.apply { setRecognitionListener(listener) }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            if (isOnDevice) putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        }
        _state.value = VoiceState.Listening
        recognizer?.startListening(intent)
    }

    fun stop() { recognizer?.stopListening() }

    fun cancel() {
        destroyRecognizer()
        _state.value = VoiceState.Idle
    }

    fun destroy() {
        destroyRecognizer()
        _state.value = VoiceState.Idle
    }

    private fun destroyRecognizer() {
        recognizer?.apply {
            setRecognitionListener(null)
            destroy()
        }
        recognizer = null
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onPartialResults(partialResults: Bundle?) {
            val text = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
            if (!text.isNullOrBlank()) _state.value = VoiceState.Partial(text)
        }

        override fun onResults(results: Bundle?) {
            val text = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                .orEmpty()
            _state.value = VoiceState.Result(text)
            destroyRecognizer()
        }

        override fun onError(error: Int) {
            val msg = when (error) {
                SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                SpeechRecognizer.ERROR_CLIENT -> "Client error"
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission denied"
                SpeechRecognizer.ERROR_NETWORK -> "Network error"
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized"
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
                SpeechRecognizer.ERROR_SERVER -> "Server error"
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected"
                else -> "Speech recognition error ($error)"
            }
            _state.value = if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS)
                VoiceState.PermissionDenied
            else VoiceState.Error(error, msg)
            destroyRecognizer()
        }

        override fun onEndOfSpeech() {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    }
}
EOF

# ---- share ----
mkdir -p "$ROOT/app/src/main/java/com/indianbrains/seermaithamizh/share"
cat > "$ROOT/app/src/main/java/com/indianbrains/seermaithamizh/share/ShareManager.kt" <<'EOF'
package com.indianbrains.seermaithamizh.share

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object ShareManager {

    fun shareText(context: Context, text: String, subject: String = "Seermai-Thamizh") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_SUBJECT, subject)
        }
        context.startActivity(Intent.createChooser(intent, "Share text"))
    }

    fun shareImage(context: Context, imageFile: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share image"))
    }

    fun shareDocument(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.seermai.stf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share document"))
    }
}
EOF

# ---- res/xml/file_paths.xml ----
mkdir -p "$ROOT/app/src/main/res/xml"
cat > "$ROOT/app/src/main/res/xml/file_paths.xml" <<'EOF'
<?xml version="1.0" encoding="utf-8"?>
<paths>
    <cache-path name="shared_images" path="shared/" />
    <files-path name="documents" path="documents/" />
</paths>
EOF

# ---- manifest snippets ----
mkdir -p "$ROOT/snippets"
cat > "$ROOT/snippets/manifest_additions.xml" <<'EOF'
<!-- Add inside <manifest> (top level) -->
<queries>
    <intent>
        <action android:name="android.speech.RecognitionService" />
    </intent>
</queries>

<!-- Add inside <application> -->
<provider
    android:name="androidx.core.content.FileProvider"
    android:authorities="${applicationId}.fileprovider"
    android:exported="false"
    android:grantUriPermissions="true">
    <meta-data
        android:name="android.support.FILE_PROVIDER_PATHS"
        android:resource="@xml/file_paths" />
</provider>

<!-- Replace the broad .stf filter in MainActivity with these two -->
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="content" android:mimeType="application/vnd.seermai.stf" />
    <data android:scheme="content" android:mimeType="application/octet-stream"
          android:pathPattern=".*\\.stf" />
</intent-filter>

<intent-filter>
    <action android:name="android.intent.action.SEND" />
    <category android:name="android.intent.category.DEFAULT" />
    <data android:mimeType="text/plain" />
</intent-filter>
EOF

# ---- docs ----
cat > "$ROOT/README.md" <<'EOF'
# Seermai-Thamizh — voice + share modules

Drop the `app/src/main/...` files into your Android project.
See `snippets/manifest_additions.xml` for manifest changes.
Dependencies: core-ktx, activity-compose, lifecycle-runtime-compose, coroutines-android.
EOF

# ---- zip ----
zip -r seermai_new_features.zip "$ROOT"
echo "Created seermai_new_features.zip"