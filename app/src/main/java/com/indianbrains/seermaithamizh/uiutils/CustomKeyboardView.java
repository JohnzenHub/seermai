package com.indianbrains.seermaithamizh.uiutils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.indianbrains.seermaithamizh.R;

public class CustomKeyboardView extends View {
    public interface OnKeyboardActionListener {
        void onPress(int primaryCode);
        void onRelease(int primaryCode);
        void onKey(int primaryCode, int[] keyCodes);
    }

    private CustomKeyboard keyboard;
    private OnKeyboardActionListener listener;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private CustomKeyboard.Key pressedKey;

    public CustomKeyboardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(0xFF000000);
    }

    public void setKeyboard(CustomKeyboard keyboard) {
        this.keyboard = keyboard;
        requestLayout();
        invalidate();
    }

    public void setOnKeyboardActionListener(OnKeyboardActionListener listener) {
        this.listener = listener;
    }

    public void invalidateAllKeys() {
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = (keyboard == null) ? getSuggestedMinimumHeight() : (int) TypedDp.dp(36 * 6, getContext());
        setMeasuredDimension(width, resolveHeight(heightMeasureSpec, height));
    }

    private int resolveHeight(int measureSpec, int desiredHeight) {
        int mode = MeasureSpec.getMode(measureSpec);
        int size = MeasureSpec.getSize(measureSpec);
        if (mode == MeasureSpec.EXACTLY) return size;
        if (mode == MeasureSpec.AT_MOST) return Math.min(size, desiredHeight);
        return desiredHeight;
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (keyboard != null) keyboard.layout(getWidth(), getHeight());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (keyboard == null) return;
        Drawable keyBackground = ContextCompat.getDrawable(getContext(), R.drawable.key_background);
        for (CustomKeyboard.Key key : keyboard.getKeys()) {
            if (keyBackground != null) {
                Drawable background = keyBackground.getConstantState() != null
                        ? keyBackground.getConstantState().newDrawable().mutate()
                        : keyBackground;
                background.setBounds(key.x, key.y, key.x + key.width, key.y + key.height);
                background.draw(canvas);
            }
            if (key.icon != null) {
                Drawable icon = key.icon.getConstantState() != null
                        ? key.icon.getConstantState().newDrawable().mutate()
                        : key.icon;
                icon.setBounds(key.x, key.y, key.x + key.width, key.y + key.height);
                icon.draw(canvas);
            } else if (key.label != null) {
                paint.setTextSize(TypedDp.dp(20, getContext()));
                float baseline = key.y + key.height * 0.68f;
                canvas.drawText(key.label.toString(), key.x + key.width / 2f, baseline, paint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (keyboard == null) return false;
        int action = event.getAction();
        float x = event.getX();
        float y = event.getY();
        if (action == MotionEvent.ACTION_DOWN) {
            pressedKey = findKey(x, y);
            if (pressedKey != null && listener != null) {
                listener.onPress(pressedKey.codes[0]);
                invalidate();
            }
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (pressedKey != null) {
                if (action == MotionEvent.ACTION_UP && listener != null) {
                    listener.onKey(pressedKey.codes[0], pressedKey.codes);
                    listener.onRelease(pressedKey.codes[0]);
                }
                pressedKey = null;
                invalidate();
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    private CustomKeyboard.Key findKey(float x, float y) {
        for (CustomKeyboard.Key key : keyboard.getKeys()) {
            if (x >= key.x && x <= key.x + key.width && y >= key.y && y <= key.y + key.height) {
                return key;
            }
        }
        return null;
    }

    private static class TypedDp {
        static float dp(float value, Context context) {
            return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics());
        }
    }
}
