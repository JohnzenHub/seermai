package com.indianbrains.seermaithamizh;

import android.os.Handler;
import android.os.Looper;
import android.view.inputmethod.InputConnection;

import com.indianbrains.seermaithamizh.helpers.MyLogger;
import com.indianbrains.seermaithamizh.uiutils.WebViewSelectionListener;
import com.indianbrains.seermaithamizh.uiutils.CustomKeyboard;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Handles long-press logic for the Delete and Shift keys in the keyboard.
 * <p>
 * Features:
 * - Repeated deletion on long press of the Delete key.
 * - Shift key behavior including toggle and caps-lock via long press.
 * - Auto-switching to caps after punctuation (e.g., after ". ").
 * - Integration with WebView for selected text deletion.
 * <p>
 * Threading:
 * - Uses an ExecutorService to perform background tasks like input context analysis.
 * - Posts UI updates to the main thread via a dedicated Handler.
 */
public class ShiftDeleteKeyHandler {
    private static final String TAG = "ShiftDeleteKeyHandler";
    private static final int LONG_PRESS_DELAY = 500;
    private static final int LONG_PRESS_REPEAT_INTERVAL = 50;

    private final MyKeyboard myKeyboard;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private static String selectedText = "";
    private boolean isCalledProgrammatically = false;
    private boolean isLongPress = false;
    private boolean isCapsOn = false;
    private boolean isCaps = false;
    private boolean isWebViewInput = false;

    public ShiftDeleteKeyHandler(MyKeyboard myKeyboard) {
        this.myKeyboard = myKeyboard;
    }

    /**
     * Call this when a key is pressed.
     */
    public void onPress(int primaryCode) {
        if (primaryCode == CustomKeyboard.KEYCODE_DELETE) {
            // Start the long-press handler with an initial delay
            handler.postDelayed(deleteKeyRunnable, LONG_PRESS_DELAY);
        } else if (primaryCode == CustomKeyboard.KEYCODE_SHIFT) {
            // Start a timer to detect long press
            handler.postDelayed(longPressRunnable, LONG_PRESS_DELAY);
        }
    }

    /**
     * Call this when a key is released.
     */
    public void onRelease(int primaryCode) {
        if (primaryCode == CustomKeyboard.KEYCODE_DELETE) {
            // Stop the long-press handler
            handler.removeCallbacks(deleteKeyRunnable);
        } else if (primaryCode == CustomKeyboard.KEYCODE_SHIFT) {
            // Cancel the long press timer
            handler.removeCallbacks(longPressRunnable);
            doShiftKeyProcess();
        }
    }

    // Define the delete key runnable
    private final Runnable deleteKeyRunnable = new Runnable() {
        @Override
        public void run() {
            InputConnection ic = myKeyboard.getCurrentInputConnection();
            if (ic != null) {
                // Delete multiple characters
                ic.deleteSurroundingText(1, 0);
                // Schedule the next delete after a delay
                handler.postDelayed(this, LONG_PRESS_REPEAT_INTERVAL);
            }
        }
    };

    // Define the long press shift runnable
    private final Runnable longPressRunnable = () -> {
        isLongPress = true;
        isCalledProgrammatically = true;
        onRelease(CustomKeyboard.KEYCODE_SHIFT);
    };

    private void doShiftKeyProcess() {
        if (isLongPress) {
            if (isCalledProgrammatically) { // onRelease() called through code
                isCaps = true;
                isCapsOn = true;
                isCalledProgrammatically = false;
                myKeyboard.handleShiftState();
            } else { // onRelease() called through user action (taking finger)
                isLongPress = false;
            }
        } else {
            isCaps = !isCaps;
            isCapsOn = false;
            myKeyboard.handleShiftState();
        }
    }

    /**
     * Call this when delete key is pressed normally or programmatically.
     */
    public void doDelete(boolean isEnglishKeyboard) {
        InputConnection inputConnection = myKeyboard.getCurrentInputConnection();
        if (inputConnection == null) return;

        if (isWebViewInput) {
            // Handle based on WebViewSelectionHandler
            if (!selectedText.isEmpty()) {
                // Delete the selected text
                inputConnection.commitText("", 1);
            } else {
                // Delete the character before the cursor
                inputConnection.deleteSurroundingText(1, 0);
            }
        }
        else {
            CharSequence selected = inputConnection.getSelectedText(0);
            if (selected != null && selected.length() > 0) {
                inputConnection.commitText("", 1);
            } else {
                inputConnection.deleteSurroundingText(1, 0);
            }
        }

        if (isEnglishKeyboard && !isCapsOn) {
            checkAndSwitchCaps(inputConnection);
        }
    }

    private void checkAndSwitchCaps(InputConnection inputConnection) {
        executorService.execute(() -> {
            CharSequence lastTwoChars = inputConnection.getTextBeforeCursor(2, 0);
            String lastTwo = (lastTwoChars != null) ? lastTwoChars.toString() : "";
            boolean shouldSwitchToCaps = lastTwo.isEmpty() || lastTwo.equals(". ");

            mainHandler.post(() -> {
                if (shouldSwitchToCaps != isCaps) {
                    isCaps = shouldSwitchToCaps;
                    myKeyboard.handleShiftState();
                }
            });
        });
    }

    public boolean isCapsOn() {
        return isCapsOn;
    }

    public boolean isCaps() {
        return isCaps;
    }

    public void setCaps(boolean isCaps) {
        this.isCaps = isCaps;
    }

    public void setWebViewInput(boolean isWebViewInput) {
        this.isWebViewInput = isWebViewInput;
    }

    /**
     * WebView text selection handler that stores selected text locally.
     */
    public static class WebViewSelectionHandler implements WebViewSelectionListener {
        @Override
        public void onTextSelected(String selectedText) {
            MyLogger.d(TAG, "onTextSelected (WebViewSelectionHandler):" + selectedText);
            ShiftDeleteKeyHandler.selectedText = selectedText;
        }
    }

    /**
     * Call this to release resources on destroy.
     */
    public void destroy() {
        executorService.shutdownNow();
    }
}
