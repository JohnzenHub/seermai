package com.indianbrains.seermaithamizh.features;

import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.ImageView;

import androidx.emoji2.emojipicker.EmojiPickerView;

import com.indianbrains.seermaithamizh.R;
import com.indianbrains.seermaithamizh.helpers.MyLogger;

public class EmojiManager {
    private final String TAG = "EmojiManager";
    private final EmojiPickerView emojiPickerView;
    private final ImageView imgEmoticon;
    private final InputConnection inputConnection;
    private final View keyboardView;
    private boolean isEmoticonVisible = false;

    public EmojiManager(InputConnection inputConnection, View keyboardView,
                        EmojiPickerView emojiPickerView, ImageView imgEmoticon) {
        this.inputConnection = inputConnection;
        this.keyboardView = keyboardView;
        this.emojiPickerView = emojiPickerView;
        this.imgEmoticon = imgEmoticon;
    }

    @SuppressLint("ClickableViewAccessibility")
    public void initialize() {
        emojiPickerView.setVisibility(View.GONE);

        emojiPickerView.setOnEmojiPickedListener(emojiViewItem -> {
            String emoji = emojiViewItem.getEmoji();
            inputConnection.commitText(emoji, 1);
            MyLogger.d(TAG, "EmojiPicked: " + emoji);
        });

        imgEmoticon.setOnTouchListener((view, motionEvent) -> {
            if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                toggleEmojiView();
                view.performClick(); // keeps accessibility intact
            }
            return false;
        });
    }

    private void toggleEmojiView() {
        isEmoticonVisible = !isEmoticonVisible;
        if (isEmoticonVisible) {
            keyboardView.setVisibility(View.GONE);
            emojiPickerView.setVisibility(View.VISIBLE);
            imgEmoticon.setImageResource(R.drawable.keyboard_icon);
        } else {
            keyboardView.setVisibility(View.VISIBLE);
            emojiPickerView.setVisibility(View.GONE);
            imgEmoticon.setImageResource(R.drawable.smile_icon);
        }
    }
}
