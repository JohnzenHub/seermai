package com.indianbrains.seermaithamizh;


import android.annotation.SuppressLint;
import android.inputmethodservice.InputMethodService;
import android.inputmethodservice.Keyboard;
import android.inputmethodservice.KeyboardView;
import android.media.AudioManager;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;

import androidx.appcompat.content.res.AppCompatResources;
import androidx.emoji2.emojipicker.EmojiPickerView;

import com.zera.seermaithamizh.voice.VoiceInputManager;
import com.indianbrains.seermaithamizh.constants.KeyConstants;
import com.indianbrains.seermaithamizh.features.EmojiManager;
import com.indianbrains.seermaithamizh.features.SuggestionManager;
import com.indianbrains.seermaithamizh.features.VoiceTypingManager;
import com.indianbrains.seermaithamizh.helpers.KeyRenderer;
import com.indianbrains.seermaithamizh.helpers.MyLogger;
import com.indianbrains.seermaithamizh.uiutils.MyImageView;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@SuppressWarnings("deprecation")
public class MyKeyboard extends InputMethodService implements KeyboardView.OnKeyboardActionListener {
    private static final String TAG = "MyKeyboard";
    private VoiceInputManager voiceInputManager;
    private final Handler handler = new Handler();
    private enum KeyboardLayout {THAMIZH, ENGLISH, SYMBOL, SPECIAL}
    private KeyboardLayout kbType = KeyboardLayout.THAMIZH;
    private InputConnection inputConnection;
    private KeyboardView keyboardView;
    private Keyboard keyboard;
    private KeyRenderer keyRenderer;
    private List<Keyboard.Key> keyList;
    private ExecutorService executorService;
    private VoiceTypingManager voiceTypingManager;
    private SuggestionManager suggestionManager;
    private EmojiPickerView emojiPickerView;
    private ShiftDeleteKeyHandler shiftDeleteKeyHandler;
    private LinearLayout layoutSuggestions;
    private MyImageView imgVoice;
    private MyImageView imgEmoticon;
    private View inputView;
    private boolean isThamizh = true;

    @SuppressLint("InflateParams")
    @Override
    public View onCreateInputView() {
        voiceInputManager = new VoiceInputManager(this);
        voiceInputManager.setListener(new VoiceInputManager.Listener() {
            @Override public void onPartial(String text) { /* optional: show in layoutSuggestions */ }
            @Override public void onResult(String text) {
                InputConnection ic = getCurrentInputConnection();
                if (ic != null && text != null && !text.isEmpty()) ic.commitText(text, 1);
                voiceInputManager.cancel();
            }
            @Override public void onError(String message) {
                android.widget.Toast.makeText(MyKeyboard.this, message, android.widget.Toast.LENGTH_SHORT).show();
            }
            @Override public void onPermissionDenied() {
                // launch VoicePermissionActivity, or show a Toast
                android.widget.Toast.makeText(MyKeyboard.this, "Microphone permission needed", android.widget.Toast.LENGTH_SHORT).show();
            }
        });

        inputView = getLayoutInflater().inflate(R.layout.keyboard_view, null);
        keyboardView = inputView.findViewById(R.id.keyboardView);
        layoutSuggestions = inputView.findViewById(R.id.layoutSuggestions);
        emojiPickerView = inputView.findViewById(R.id.emojiPickerView);
        imgEmoticon = inputView.findViewById(R.id.imgEmoticon);
        imgVoice = inputView.findViewById(R.id.imgVoice);
        executorService = Executors.newSingleThreadExecutor();
        inputConnection = getCurrentInputConnection();
        if (shiftDeleteKeyHandler == null)
            shiftDeleteKeyHandler = new ShiftDeleteKeyHandler(this);

        keyboard = new Keyboard(this, R.xml.keyboard_thamizh);
        keyboardView.setKeyboard(keyboard);
        keyboardView.setOnKeyboardActionListener(this);
        keyList = keyboard.getKeys();
        keyRenderer = new KeyRenderer(this, keyList.get(13));

        loadNumbers();
        loadVowels();
        loadConsonants();
        implementFeatures();
        return inputView;
    }

    private void implementFeatures() {
        voiceTypingManager = new VoiceTypingManager(this, imgVoice, layoutSuggestions, handler, isThamizh);
        voiceTypingManager.initialize();

        suggestionManager = new SuggestionManager(this);
        suggestionManager.initialize();

        EmojiManager emojiManager = new EmojiManager(getCurrentInputConnection(), keyboardView, emojiPickerView, imgEmoticon);
        emojiManager.initialize();
    }

    @Override
    public void onStartInput(EditorInfo editorInfo, boolean restarting) {
        super.onStartInput(editorInfo, restarting);

        // Detect if input is from WebView or other
        boolean isWebViewInput = editorInfo.packageName.equals("com.indianbrains.seermaithamizh");

        if (shiftDeleteKeyHandler == null)
            shiftDeleteKeyHandler = new ShiftDeleteKeyHandler(this);
        shiftDeleteKeyHandler.setWebViewInput(isWebViewInput);

        MyLogger.d(TAG, "onStartInput(): package = " + editorInfo.packageName +
                ", isWebViewInput = " + isWebViewInput);
    }

    @Override
    public void onPress(int primaryCode) {
        shiftDeleteKeyHandler.onPress(primaryCode);
    }

    @Override
    public void onRelease(int primaryCode) {
        shiftDeleteKeyHandler.onRelease(primaryCode);
    }

    @Override
    public void onKey(int primaryCode, int[] keyCodes) {
        MyLogger.d(TAG, "onKey: primaryCode: " + primaryCode + ", keyCodes: " + Arrays.toString(keyCodes));
        inputConnection = getCurrentInputConnection();
        playClick(primaryCode);

        if (inputConnection == null) return;

        if (keyCodes == null) keyCodes = new int[0];

        if (primaryCode == KeyConstants.SWITCH_LANGUAGE) {
            switchLanguage();
        } else if (primaryCode == KeyConstants.SWITCH_SYMBOL) {
            loadSymbolKeyboard();
        } else if (primaryCode == Keyboard.KEYCODE_DELETE) {
            shiftDeleteKeyHandler.doDelete(kbType == KeyboardLayout.ENGLISH);
        } else {
            switch (kbType) {
                case THAMIZH:
                    processThamizhInput(primaryCode, keyCodes);
                    break;
                case SPECIAL:
                    processSpecialInput(primaryCode, keyCodes);
                    break;
                case ENGLISH:
                    processEnglishInput(primaryCode);
                    break;
                case SYMBOL:
                    processSymbolInput(primaryCode);
                    break;
            }
        }
    }

    private void playClick(int primaryCode) {
        AudioManager audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        switch (primaryCode) {
            case Keyboard.KEYCODE_DONE:
                audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_RETURN);
                break;
            case Keyboard.KEYCODE_DELETE:
                audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_DELETE);
                break;
            case KeyConstants.ASCII_SPACE:
                audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_SPACEBAR);
                break;
            default:
                audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD);
        }
    }

    private void switchLanguage() {
        isThamizh = !isThamizh;
        voiceTypingManager.setThamizhEnabled(isThamizh);
        if (isThamizh)
            loadThamizhKeyboard();
        else
            loadEnglishKeyboard();
    }

    private void loadThamizhKeyboard() {
        keyboard = new Keyboard(this, R.xml.keyboard_thamizh);
        keyboardView.setKeyboard(keyboard);
        setInputView(inputView);
        keyList = keyboard.getKeys();
        kbType = KeyboardLayout.THAMIZH;
        loadNumbers();
        loadVowels();
        loadConsonants();
    }

    private void loadSpecialKeyboard(int primaryCode) {
        keyboard = new Keyboard(this, R.xml.keyboard_special);
        keyboardView.setKeyboard(keyboard);
        setInputView(inputView);
        keyList = keyboard.getKeys();
        kbType = KeyboardLayout.SPECIAL;
        loadNumbers();
        loadSpecialLetters(primaryCode);
    }

    private void loadEnglishKeyboard() {
        keyboard = new Keyboard(this, R.xml.keyboard_english);
        keyboardView.setKeyboard(keyboard);
        keyList = keyboard.getKeys();
        setInputView(inputView);
        kbType = KeyboardLayout.ENGLISH;
        loadNumbers();
        loadLetters();
    }

    private void loadSymbolKeyboard() {
        keyboard = new Keyboard(this, R.xml.keyboard_symbols);
        keyboardView.setKeyboard(keyboard);
        setInputView(inputView);
        keyList = keyboard.getKeys();
        kbType = KeyboardLayout.SYMBOL;
        loadSymbols();
    }

    private void processThamizhInput(int primaryCode, int[] keyCodes) {
        if (keyCodes[2] != -1) {
            String data = String.valueOf((char) keyCodes[0]) + (char) keyCodes[1] + (char) keyCodes[2];
            inputConnection.deleteSurroundingText(1, 0);
            inputConnection.commitText(data, 1);
            loadVowels();
        } else if (keyCodes[1] != -1) {
            String data = String.valueOf((char) keyCodes[0]) + (char) keyCodes[1];
            inputConnection.deleteSurroundingText(1, 0);
            inputConnection.commitText(data, 1);
            loadVowels();
        } else if (isHardKey(primaryCode)) {
            inputConnection.commitText(String.valueOf((char) primaryCode), 1);
            loadSpecialKeyboard(primaryCode);
        } else if (isConsonant(primaryCode)) {
            inputConnection.commitText(String.valueOf((char) primaryCode), 1);
            loadConsonants(primaryCode);
        } else {
            switch (primaryCode) {
                case Keyboard.KEYCODE_DONE:
                    processEnter();
                    loadVowels();
                    break;
                case KeyConstants.SWITCH_BACK:
                    loadVowels();
                    break;
                case KeyConstants.ASCII_SPACE:
                    inputConnection.commitText(" ", 1);
                    loadVowels();
                    break;
                case KeyConstants.ASCII_DOT:
                    inputConnection.commitText(". ", 1);
                    loadVowels();
                    break;
                case KeyConstants.ASCII_COMMA:
                    inputConnection.commitText(",", 1);
                    loadVowels();
                    break;
                case KeyConstants.VOWEL_AH:
                    inputConnection.commitText(KeyConstants.STRING_AH, 1);
                    break;
                case KeyConstants.CONSONANT_SSA:
                    inputConnection.commitText(KeyConstants.STRING_SSA, 1);
                    loadVowels();
                    break;
                case KeyConstants.CONSONANT_JA:
                    inputConnection.commitText(KeyConstants.STRING_JA, 1);
                    loadVowels();
                    break;
                case KeyConstants.CONSONANT_HA:
                    inputConnection.commitText(KeyConstants.STRING_HA, 1);
                    loadVowels();
                    break;
                case KeyConstants.CONSONANT_KSHA:
                    inputConnection.commitText(KeyConstants.STRING_KSHA, 1);
                    loadVowels();
                    break;
                case KeyConstants.CONSONANT_SRI:
                    inputConnection.commitText(KeyConstants.STRING_SRI, 1);
                    loadVowels();
                    break;
                default:
                    char code = (char) primaryCode;
                    inputConnection.commitText(String.valueOf(code), 1);
            }
        }
    }

    private void processSpecialInput(int primaryCode, int[] keyCodes) {
        switch (primaryCode) {
            case Keyboard.KEYCODE_DONE:
                processEnter();
                loadThamizhKeyboard();
                break;
            case KeyConstants.SWITCH_RETURN:
                loadThamizhKeyboard();
                break;
            case KeyConstants.ASCII_SPACE:
                inputConnection.commitText(" ", 1);
                loadThamizhKeyboard();
                break;
            case KeyConstants.ASCII_DOT:
                inputConnection.commitText(".", 1);
                loadThamizhKeyboard();
                break;
            default:
                String data = buildData(keyCodes);
                inputConnection.deleteSurroundingText(1, 0);
                inputConnection.commitText(data, 1);
                loadThamizhKeyboard();
        }
    }

    private void processEnglishInput(int primaryCode) {
        switch (primaryCode) {
            case Keyboard.KEYCODE_DONE:
                processEnter();
                break;
            case Keyboard.KEYCODE_SHIFT:
                break;
            default:
                char code = (char) primaryCode;
                if (Character.isLetter(code) && shiftDeleteKeyHandler.isCaps()) {
                    code = Character.toUpperCase(code);
                    inputConnection.commitText(String.valueOf(code), 1);
//                    suggestionManager.onCharacterInput(code);
                    if (!shiftDeleteKeyHandler.isCapsOn()) {
                        shiftDeleteKeyHandler.setCaps(false);
                        handleShiftState();
                    }
                }
                else {
                    inputConnection.commitText(String.valueOf(code), 1);
//                    TODO: Implement Suggestion Feature
//                        suggestionManager.onCharacterInput(code);
//                    TODO: Decorative Unicode Font Feature
//                        String fancy = FancyTextConverter.convert(String.valueOf(code), FancyTextConverter.Style.SCRIPT);
//                        inputConnection.commitText(fancy, 1);
                    if (code == '.') {
                        inputConnection.commitText(" ", 1);
                        shiftDeleteKeyHandler.setCaps(true);
                        handleShiftState();
                    }
                }
        }
    }

    private void processSymbolInput(int primaryCode) {
        switch (primaryCode) {
            case Keyboard.KEYCODE_DONE:
                processEnter();
                break;
            case KeyConstants.SWITCH_RETURN:
                if (isThamizh) loadThamizhKeyboard();
                else loadEnglishKeyboard();
                break;
            default:
                char code = (char) primaryCode;
                inputConnection.commitText(String.valueOf(code), 1);
        }
    }

    private void processEnter() {
        // Simulate key press (ACTION_DOWN)
        inputConnection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
        // Simulate key release (ACTION_UP)
        inputConnection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
    }

    public void handleShiftState() {
        loadLetters();
    }

    private void loadVowels() {
        if (keyboardView != null) {
//            keyRenderer.scaleTextSize(0.9f);
            updateKey(10, KeyConstants.VOWEL_A);
            updateKey(11, KeyConstants.VOWEL_AA);
            updateKey(12, KeyConstants.VOWEL_I);
            updateKey(19, KeyConstants.VOWEL_II);
            updateKey(20, KeyConstants.VOWEL_U);
            updateKey(21, KeyConstants.VOWEL_UU);
            updateKey(28, KeyConstants.VOWEL_E);
            updateKey(29, KeyConstants.VOWEL_EE);
            updateKey(30, KeyConstants.VOWEL_O);
            updateKey(37, KeyConstants.VOWEL_OO);
            updateKey(38, KeyConstants.VOWEL_AI);
            updateAuKey();
            keyboardView.invalidateAllKeys();
        }
    }

    private void loadConsonants() {
        if (keyboardView != null) {
//            keyRenderer.scaleTextSize(0.9f);

            updateKey(13, KeyConstants.CONSONANT_KA);
            updateKey(14, KeyConstants.CONSONANT_CA);
            updateKey(15, KeyConstants.CONSONANT_TTA);
            updateKey(16, KeyConstants.CONSONANT_TA);
            updateKey(17, KeyConstants.CONSONANT_PA);
            updateKey(18, KeyConstants.CONSONANT_RRA);

            updateKey(22, KeyConstants.CONSONANT_NGA);
            updateKey(23, KeyConstants.CONSONANT_NYA);
            updateKey(24, KeyConstants.CONSONANT_NNA);
            updateKey(25, KeyConstants.CONSONANT_NA);
            updateKey(26, KeyConstants.CONSONANT_MA);
            updateKey(27, KeyConstants.CONSONANT_NNNA);

            updateKey(31, KeyConstants.CONSONANT_YA);
            updateKey(32, KeyConstants.CONSONANT_RA);
            updateKey(33, KeyConstants.CONSONANT_LA);
            updateKey(34, KeyConstants.CONSONANT_VA);
            updateKey(35, KeyConstants.CONSONANT_LLLA);
            updateKey(36, KeyConstants.CONSONANT_LLA);

            // Redraw Special Letters
            updateSpecialLetter(40, R.drawable.letter_ah);
            updateSpecialLetter(41, R.drawable.letter_ha);
            updateSpecialLetter(42, R.drawable.letter_ja);
            updateSpecialLetter(43, R.drawable.letter_ssa);
            updateSpecialLetter(44, R.drawable.letter_ksha);
            updateSpecialLetter(45, R.drawable.letter_sri);

            updateKey(50, 46);
            keyboardView.invalidateAllKeys();
        }
    }

    private void loadConsonants(int primaryCode) {
        if (keyboardView != null) {
//            keyRenderer.scaleTextSize(0.9f);
            updateKey(10, primaryCode, KeyConstants.VOWEL_SIGN_MEI);
            updateKey(11, primaryCode, KeyConstants.VOWEL_SIGN_AA);
            updateKey(12, primaryCode, KeyConstants.VOWEL_SIGN_I);
            updateKey(19, primaryCode, KeyConstants.VOWEL_SIGN_II);
            updateKey(20, primaryCode, KeyConstants.VOWEL_SIGN_U);
            updateKey(21, primaryCode, KeyConstants.VOWEL_SIGN_UU);
            updateKey(28, primaryCode, KeyConstants.VOWEL_SIGN_E);
            updateKey(29, primaryCode, KeyConstants.VOWEL_SIGN_EE);
            updateKey(30, primaryCode, KeyConstants.VOWEL_SIGN_O);
            updateKey(37, primaryCode, KeyConstants.VOWEL_SIGN_OO);
            updateKey(38, primaryCode, KeyConstants.VOWEL_SIGN_AI);
            updateAuKey(39, primaryCode);
            keyboardView.invalidateAllKeys();
        }
    }

    private void loadSpecialLetters(int primaryCode) {
        if (keyboardView != null) {
//            keyRenderer.scaleTextSize(0.87f);
            updateKey(48, 46);

            updateKey(10, primaryCode, KeyConstants.VOWEL_SIGN_MEI, KeyConstants.SYMBOL_KURIL);
            updateKey(11, primaryCode, KeyConstants.SYMBOL_KURIL);
            updateKey(12, primaryCode, KeyConstants.VOWEL_SIGN_AA, KeyConstants.SYMBOL_KURIL);
            updateKey(19, primaryCode, KeyConstants.VOWEL_SIGN_I, KeyConstants.SYMBOL_KURIL);
            updateKey(20, primaryCode, KeyConstants.VOWEL_SIGN_II, KeyConstants.SYMBOL_KURIL);
            updateKey(21, primaryCode, KeyConstants.VOWEL_SIGN_U, KeyConstants.SYMBOL_KURIL);
            updateKey(28, primaryCode, KeyConstants.VOWEL_SIGN_UU, KeyConstants.SYMBOL_KURIL);
            updateKey(29, primaryCode, KeyConstants.VOWEL_SIGN_E, KeyConstants.SYMBOL_KURIL);
            updateKey(30, primaryCode, KeyConstants.VOWEL_SIGN_EE, KeyConstants.SYMBOL_KURIL);
            updateKey(37, primaryCode, KeyConstants.VOWEL_SIGN_O, KeyConstants.SYMBOL_KURIL);
            updateKey(38, primaryCode, KeyConstants.VOWEL_SIGN_OO, KeyConstants.SYMBOL_KURIL);
            updateKey(39, primaryCode, KeyConstants.VOWEL_SIGN_AI, KeyConstants.SYMBOL_KURIL);

            updateKey14(primaryCode);
            updateKey(13, primaryCode, KeyConstants.VOWEL_SIGN_MEI);
            updateKey(15, primaryCode, KeyConstants.VOWEL_SIGN_AA);
            updateKey(22, primaryCode, KeyConstants.VOWEL_SIGN_I);
            updateKey(23, primaryCode, KeyConstants.VOWEL_SIGN_II);
            updateKey(24, primaryCode, KeyConstants.VOWEL_SIGN_U);
            updateKey(31, primaryCode, KeyConstants.VOWEL_SIGN_UU);
            updateKey(32, primaryCode, KeyConstants.VOWEL_SIGN_E);
            updateKey(33, primaryCode, KeyConstants.VOWEL_SIGN_EE);
            updateKey(40, primaryCode, KeyConstants.VOWEL_SIGN_O);
            updateKey(41, primaryCode, KeyConstants.VOWEL_SIGN_OO);
            updateKey(42, primaryCode, KeyConstants.VOWEL_SIGN_AI);

            updateKey(16, primaryCode, KeyConstants.VOWEL_SIGN_MEI, KeyConstants.SYMBOL_NEDIL);
            updateKey(17, primaryCode, KeyConstants.SYMBOL_NEDIL);
            updateKey(18, primaryCode, KeyConstants.VOWEL_SIGN_AA, KeyConstants.SYMBOL_NEDIL);
            updateKey(25, primaryCode, KeyConstants.VOWEL_SIGN_I, KeyConstants.SYMBOL_NEDIL);
            updateKey(26, primaryCode, KeyConstants.VOWEL_SIGN_II, KeyConstants.SYMBOL_NEDIL);
            updateKey(27, primaryCode, KeyConstants.VOWEL_SIGN_U, KeyConstants.SYMBOL_NEDIL);
            updateKey(34, primaryCode, KeyConstants.VOWEL_SIGN_UU, KeyConstants.SYMBOL_NEDIL);
            updateKey(35, primaryCode, KeyConstants.VOWEL_SIGN_E, KeyConstants.SYMBOL_NEDIL);
            updateKey(36, primaryCode, KeyConstants.VOWEL_SIGN_EE, KeyConstants.SYMBOL_NEDIL);
            updateKey(43, primaryCode, KeyConstants.VOWEL_SIGN_O, KeyConstants.SYMBOL_NEDIL);
            updateKey(44, primaryCode, KeyConstants.VOWEL_SIGN_OO, KeyConstants.SYMBOL_NEDIL);
            updateKey(45, primaryCode, KeyConstants.VOWEL_SIGN_AI, KeyConstants.SYMBOL_NEDIL);

            updateAuKey(49, primaryCode);
            updateAuKey(46, primaryCode, KeyConstants.SYMBOL_KURIL);
            updateAuKey(51, primaryCode, KeyConstants.SYMBOL_NEDIL);
            keyboardView.invalidateAllKeys();
        }
    }

    private void loadNumbers() {
        if (keyboardView != null) {
//            keyRenderer.scaleTextSize(0.95f);
            for (int i = 0; i < 10; i++)
                keyRenderer.drawKeyLabel(keyList.get(i), false);
            keyboardView.invalidateAllKeys();
        }
    }

    private void loadSymbols() {
        if (keyboardView != null) {
//            keyRenderer.scaleTextSize(1.0f);
            for (int i = 0; i <= 40; i++)
                keyRenderer.drawKeyLabel(keyList.get(i), false);
            keyRenderer.drawKeyLabel(keyList.get(42), false);
            keyRenderer.drawKeyLabel(keyList.get(44), false);
            keyboardView.invalidateAllKeys();
        }
    }

    private void loadLetters() {
        if (keyboardView != null) {
//            keyRenderer.scaleTextSize(0.95f);
            String[] letters;
            if (shiftDeleteKeyHandler.isCaps()) {
                letters = new String[]{"Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "A", "S", "D", "F", "G", "H", "J", "K", "L", "Z", "X", "C", "V", "B", "N", "M"};
                if (shiftDeleteKeyHandler.isCapsOn())
                    keyList.get(29).icon = AppCompatResources.getDrawable(this, R.drawable.arrow_caps_on);
                else
                    keyList.get(29).icon = AppCompatResources.getDrawable(this, R.drawable.arrow_caps);
            } else {
                letters = new String[]{"q", "w", "e", "r", "t", "y", "u", "i", "o", "p", "a", "s", "d", "f", "g", "h", "j", "k", "l", "z", "x", "c", "v", "b", "n", "m"};
                keyList.get(29).icon = AppCompatResources.getDrawable(this, R.drawable.arrow_caps_off);
            }
            for (int i = 10, j = 0; i <= 36; i++) {
                if (i == 29) continue;
                keyList.get(i).label = letters[j++];
                keyRenderer.drawKeyLabel(keyList.get(i), false);
            }
            updateKey(39, 44);
            updateKey(43, 64);
            keyboardView.invalidateAllKeys();
        }
    }

    private void updateKey(int index, int code) {
        Keyboard.Key key = keyList.get(index);
        key.label = buildLabel(code);
        key.codes = new int[]{code};
        keyRenderer.drawKeyLabel(key, isVowel(code));
    }

    private void updateKey(int index, int code1, int code2) {
        Keyboard.Key key = keyList.get(index);
        key.label = buildLabel(code1, code2);
        key.codes = new int[]{code1, code2};
        keyRenderer.drawKeyLabel(key, isVowelSign(code2));
    }

    private void updateKey(int index, int code1, int code2, int code3) {
        Keyboard.Key key = keyList.get(index);
        key.label = buildLabel(code1, code2, code3);
        key.codes = new int[]{code1, code2, code3};
        keyRenderer.drawKeyLabel(key, false);
    }

    private void updateKey14(int code) {
        Keyboard.Key key = keyList.get(14);
        key.label = buildLabel(code);
        key.codes = new int[]{code};
        keyRenderer.drawKeyLabel(key, true);
    }

    private void updateAuKey(int index, int code, int specialLetter) {
        Keyboard.Key key = keyList.get(index);
        key.label = buildLabel(code, specialLetter, KeyConstants.CONSONANT_VA, KeyConstants.VOWEL_SIGN_MEI);
        key.codes = new int[]{code, specialLetter, KeyConstants.CONSONANT_VA, KeyConstants.VOWEL_SIGN_MEI};
        keyRenderer.drawKeyLabel(key, false);
    }

    private void updateAuKey(int index, int code) {
        Keyboard.Key key = keyList.get(index);
        key.label = buildLabel(code, KeyConstants.CONSONANT_VA, KeyConstants.VOWEL_SIGN_MEI);
        key.codes = new int[]{code, KeyConstants.CONSONANT_VA, KeyConstants.VOWEL_SIGN_MEI};
        keyRenderer.drawKeyLabel(key, true);
    }

    private void updateAuKey() {
        int index = 39;
        Keyboard.Key key = keyList.get(index);
        key.codes = new int[]{2964};
        key.icon = keyRenderer.getIconImage(R.drawable.letter_au, key.width, key.height);
        key.label = null;
    }

    private void updateSpecialLetter(int index, int drawableId) {
        Keyboard.Key key = keyList.get(index);
        key.icon = keyRenderer.getIconImage(drawableId, key.width, key.height);
        key.label = null;
    }

    private String buildLabel(int... codes) {
        StringBuilder sb = new StringBuilder();
        for (int code : codes) {
            sb.append((char) code);
        }
        return sb.toString();
    }

    private String buildData(int[] codes) {
        StringBuilder sb = new StringBuilder();
        for (int code : codes) {
            if (code == -1) break;
            sb.append((char) code);
        }
        return sb.toString();
    }


    private boolean isHardKey(int code) {
        return code == KeyConstants.CONSONANT_KA ||
                code == KeyConstants.CONSONANT_CA ||
                code == KeyConstants.CONSONANT_TTA ||
                code == KeyConstants.CONSONANT_TA ||
                code == KeyConstants.CONSONANT_PA ||
                code == KeyConstants.CONSONANT_RRA;
    }

    private boolean isConsonant(int code) {
        return code >= KeyConstants.CONSONANT_KA && code <= KeyConstants.CONSONANT_VA && code != KeyConstants.CONSONANT_JA;
    }

    private boolean isVowel(int code) {
        return code >= KeyConstants.VOWEL_A && code <= KeyConstants.VOWEL_OO;
    }

    private boolean isVowelSign(int code) {
        return code >= KeyConstants.VOWEL_SIGN_AA && code <= KeyConstants.VOWEL_SIGN_MEI;
    }

    @Override
    public void swipeLeft() {

    }

    @Override
    public void swipeRight() {

    }

    @Override
    public void swipeUp() {

    }

    @Override
    public void swipeDown() {

    }

    @Override
    public void onText(CharSequence text) {

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (voiceTypingManager != null) voiceTypingManager.destroy();
        if (suggestionManager != null) suggestionManager.destroy();
        if (shiftDeleteKeyHandler != null) shiftDeleteKeyHandler.destroy();

        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}