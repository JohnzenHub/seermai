package com.indianbrains.seermaithamizh.features;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.indianbrains.seermaithamizh.MyKeyboard;
import com.indianbrains.seermaithamizh.R;
import com.indianbrains.seermaithamizh.constants.KeyConstants;
import com.indianbrains.seermaithamizh.helpers.MyLogger;
import com.indianbrains.seermaithamizh.helpers.NetworkUtils;
import com.indianbrains.seermaithamizh.uiutils.MyImageView;
import com.indianbrains.seermaithamizh.uiutils.VoicePermissionActivity;

import java.util.ArrayList;

public class VoiceTypingManager {
    private final String TAG = "VoiceTypingManager";
    private final SpeechRecognizer speechRecognizer;
    private final Intent speechRecognizerIntent;
    private final LinearLayout layoutSuggestions;
    private final MyImageView imgVoice;
    private final MyKeyboard keyboard;
    private final Typeface typeface;
    private final Context context;
    private final Handler handler;
    private TextView messageTextView;
    private boolean isThamizh;

    public VoiceTypingManager(MyKeyboard keyboard, MyImageView imgVoice, LinearLayout layoutSuggestions, Handler handler, boolean isThamizh) {
        this.keyboard = keyboard;
        this.context = keyboard;
        this.imgVoice = imgVoice;
        this.isThamizh = isThamizh;
        this.layoutSuggestions = layoutSuggestions;
        this.handler = handler;
        this.typeface = ResourcesCompat.getFont(context, R.font.seermai_thamizh);
        this.speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context);

        speechRecognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, isThamizh ? "ta-IN" : "en-IN");
        imgVoice.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                if (NetworkUtils.isNetworkAvailable(context)) {
                    speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, isThamizh ? "ta-IN" : "en-IN");
                    speechRecognizer.startListening(speechRecognizerIntent);
                }
            }
        });
    }

    public void setThamizhEnabled(boolean isThamizh) {
        this.isThamizh = isThamizh;
    }

    public void initialize() {
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle bundle) {
                MyLogger.d(TAG, "onReadyForSpeech()");
                if (isThamizh)
                    updateMessage("கேட்கிறது, தொடர்ந்து பேசவும்\n இறுதியில் வார்த்தைகள் தோன்றும்");
                else
                    updateMessage("Listening, Speak Continuously\n All words appear at end");
            }

            @Override
            public void onBeginningOfSpeech() {
                MyLogger.d(TAG, "onBeginningOfSpeech(): ");
            }

            @Override
            public void onRmsChanged(float v) {
                MyLogger.d(TAG, "onRmsChanged()");
            }

            @Override
            public void onBufferReceived(byte[] bytes) { MyLogger.d(TAG, "onBufferReceived()"); }

            @Override
            public void onEndOfSpeech() {
                imgVoice.setImageResource(R.drawable.ic_mic_off);
                MyLogger.d(TAG, "onEndOfSpeech()");
                updateMessage("");
            }

            @Override
            public void onError(int errorCode) {
                imgVoice.setImageResource(R.drawable.ic_mic_off);
                MyLogger.d(TAG, "onError() " + errorCode);
                updateMessage(getErrorMessage(errorCode));
                handler.postDelayed(() -> updateMessage(""), 1500);
            }

            @Override
            public void onResults(Bundle bundle) {
                ArrayList<String> resultList = bundle.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (resultList != null && !resultList.isEmpty()) {
                    String data = resultList.get(0);
                    MyLogger.d(TAG, "onResults() => Original: " + data);
                    if (isThamizh) {
                        data = getSeermaiThamizhData(data);
                        MyLogger.d(TAG, "onResults() => Seermai-Thamizh: " + data);
                    }
                    keyboard.getCurrentInputConnection().commitText(data + " ", 1);
                }
            }

            @Override
            public void onPartialResults(Bundle bundle) {
                MyLogger.d(TAG, "onPartialResults()");
            }

            @Override
            public void onEvent(int i, Bundle bundle) {
                MyLogger.d(TAG, "onEvent()");
            }
        });

        imgVoice.setOnTouchListener((view, motionEvent) -> {
            if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    if (NetworkUtils.isNetworkAvailable(context)) {
                        imgVoice.setImageResource(R.drawable.ic_mic_on);
                        speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, isThamizh ? "ta-IN" : "en-IN");
                        speechRecognizer.startListening(speechRecognizerIntent);
                        view.performClick();
                    } else {
                        if (isThamizh) updateMessage("இணைய இணைப்பு இல்லை!");
                        else updateMessage("No Internet Connection!");
                        handler.postDelayed(() -> updateMessage(""), 1500);
                    }
                } else {
                    Intent intent = new Intent(keyboard, VoicePermissionActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    keyboard.startActivity(intent);
                }
            }
            return false;
        });
    }

    private void updateMessage(String message) {
        if (layoutSuggestions == null || context == null) return;

        handler.post(() -> {
            if (messageTextView == null) {
                messageTextView = new TextView(context);
                messageTextView.setTypeface(typeface);
                messageTextView.setTextColor(ContextCompat.getColor(context, R.color.teal_700));
                messageTextView.setGravity(Gravity.CENTER);

                // Enable multi-line
                messageTextView.setSingleLine(false);
                messageTextView.setMaxLines(2);

                // Enable wrapping
                messageTextView.setEllipsize(null);

                // Enable auto-size text
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    messageTextView.setAutoSizeTextTypeUniformWithConfiguration(
                            8, // min text size
                            16, // max text size
                            1,  // step granularity
                            TypedValue.COMPLEX_UNIT_SP
                    );
                }

                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                messageTextView.setLayoutParams(layoutParams);

                layoutSuggestions.removeAllViews(); // Optional
                layoutSuggestions.addView(messageTextView);
            }

            messageTextView.setText(message);
        });
    }

    private String getSeermaiThamizhData(String data) {
        StringBuilder result = new StringBuilder();
        char[] chars = data.toCharArray();
        int i = 0;
        while (i < chars.length) {
            char ch = chars[i];

            // Handle SSA / SA / JA / HA
            if (ch == KeyConstants.CONSONANT_SSA || ch == KeyConstants.CONSONANT_SA ||
                    ch == KeyConstants.CONSONANT_JA || ch == KeyConstants.CONSONANT_HA) {

                boolean isCompoundChar = (i + 1 < chars.length) && isVowelSign(chars[i + 1]);

                if (isCompoundChar) {
                    char vowel = chars[i + 1];
                    if (ch == KeyConstants.CONSONANT_SSA || ch == KeyConstants.CONSONANT_SA) {
                        result.append((char) KeyConstants.CONSONANT_CA).append(vowel).append((char) KeyConstants.SYMBOL_KURIL);
                    } else if (ch == KeyConstants.CONSONANT_JA) {
                        result.append((char) KeyConstants.CONSONANT_CA).append(vowel).append((char) KeyConstants.SYMBOL_NEDIL);
                    } else {
                        result.append((char) KeyConstants.CONSONANT_KA).append(vowel).append((char) KeyConstants.SYMBOL_KURIL);
                    }
                    MyLogger.d(TAG, "Replaced Compound: " + ch + vowel);
                    i += 2;
                } else {
                    if (ch == KeyConstants.CONSONANT_SSA || ch == KeyConstants.CONSONANT_SA) {
                        result.append((char) KeyConstants.CONSONANT_CA).append((char) KeyConstants.SYMBOL_KURIL);
                    } else if (ch == KeyConstants.CONSONANT_JA) {
                        result.append((char) KeyConstants.CONSONANT_CA).append((char) KeyConstants.SYMBOL_NEDIL);
                    } else {
                        result.append((char) KeyConstants.CONSONANT_KA).append((char) KeyConstants.SYMBOL_KURIL);
                    }
                    MyLogger.d(TAG, "Replaced Simple: " + ch);
                    i++;
                }
            }

            // Handle AU Sign Replacement
            else if (ch == KeyConstants.VOWEL_SIGN_AU) {
                if (result.length() > 0) {
                    char prevChar = result.charAt(result.length() - 1);
                    result.setLength(result.length() - 1); // remove previous char
                    result.append(prevChar)
                            .append((char) KeyConstants.CONSONANT_VA)
                            .append((char) KeyConstants.VOWEL_SIGN_MEI);
                    MyLogger.d(TAG, "Replaced AU: " + prevChar + ch);
                }
                i++;
            }

            // Handle AH Vowel
            else if (ch == KeyConstants.VOWEL_AH) {
                result.append((char) KeyConstants.CONSONANT_KA)
                        .append((char) KeyConstants.VOWEL_SIGN_MEI)
                        .append((char) KeyConstants.SYMBOL_NEDIL);
                MyLogger.d(TAG, "Replaced AH: " + ch);
                i++;
            }

            // Default case
            else {
                result.append(ch);
                i++;
            }
        }

        return result.toString();
    }

    private String getErrorMessage(int errorCode) {
        if (isThamizh) {
            switch (errorCode) {
                case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                    return "இணைய செயல்பாடு நேரம் முடிந்தது!";
                case SpeechRecognizer.ERROR_NETWORK:
                case SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED:
                    return "இணைய இணைப்பு இல்லை!";
                case SpeechRecognizer.ERROR_AUDIO:
                    return "பேச்சு இல்லை!";
                case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                    return "பேச்சு உள்ளீடு இல்லை!";
                case SpeechRecognizer.ERROR_NO_MATCH:
                    return "பொருத்தமான வார்த்தைகள் இல்லை!";
                case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                    return "சர்வர் பிஸியாக உள்ளது!";
                case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                    return "போதிய அனுமதி இல்லை!";
                case SpeechRecognizer.ERROR_TOO_MANY_REQUESTS:
                    return "மிக அதிகமான கோரிக்கைகள்!";
                default:
                    return "Error (" + errorCode + ") Occurred!";
            }
        } else {
            switch (errorCode) {
                case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                    return "Network operation timed out!";
                case SpeechRecognizer.ERROR_NETWORK:
                    return "Network Error!";
                case SpeechRecognizer.ERROR_AUDIO:
                    return "No Audio!";
                case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                    return "No Speech Input!";
                case SpeechRecognizer.ERROR_NO_MATCH:
                    return "No Recognition Result Matched!";
                case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                    return "Recognition Service Busy!";
                case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                    return "Insufficient Permission!";
                case SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED:
                    //return "Language Not Available! Check Internet!";
                    return "No Internet Connection!";
                case SpeechRecognizer.ERROR_TOO_MANY_REQUESTS:
                    return "Too Many Requests!";
                default:
                    return "Error (" + errorCode + ") Occurred!";
            }
        }
    }

    private boolean isVowelSign(int code) {
        return code >= KeyConstants.VOWEL_SIGN_AA && code <= KeyConstants.VOWEL_SIGN_MEI;
    }

    public void destroy() {
        if (speechRecognizer != null) {
            speechRecognizer.stopListening();
            speechRecognizer.cancel();
            speechRecognizer.destroy();
        }
    }
}