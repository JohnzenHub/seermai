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