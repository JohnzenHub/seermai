package com.indianbrains.seermaithamizh.uiutils;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.indianbrains.seermaithamizh.R;

public class VoicePermissionActivity extends AppCompatActivity {

    private final ActivityResultLauncher<String> requestVoicePermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
        if (isGranted) {
            Toast.makeText(this, "Voice Typing Enabled!", Toast.LENGTH_SHORT).show();
            VoicePermissionActivity.this.finish();
        } else if (shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)) {
            Toast.makeText(this, "Microphone Permission is Required for Voice Input...", Toast.LENGTH_LONG).show();
            VoicePermissionActivity.this.finish();
        } else {
            Toast.makeText(this, "Microphone Permission Denied! Please Enable Permission in Settings!", Toast.LENGTH_LONG).show();
            new AwesomeDialogs(this).confirmDialog
                    .setMessage("Open App Settings for Permission?")
                    .setPositiveButtonText(getString(R.string.yes_eng))
                    .setPositiveButtonClick(() -> {
                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null));
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        VoicePermissionActivity.this.finish();
                    })
                    .setNegativeButtonText(getString(R.string.no_eng))
                    .setNegativeButtonClick(VoicePermissionActivity.this::finish)
                    .show();
        }
    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voice_permission);
        ImageView imgMicrophone = findViewById(R.id.imgMicrophone);
        imgMicrophone.setOnClickListener(view -> requestVoicePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO));
    }
}