package com.indianbrains.seermaithamizh.helpers;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.LruCache;

import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.res.ResourcesCompat;

import com.indianbrains.seermaithamizh.R;
import com.indianbrains.seermaithamizh.uiutils.CustomKeyboard;

public class KeyRenderer {
    private final Paint paint;
    private final Context context;
    private final LruCache<String, Integer> textSizeCache;
    private final LruCache<String, Drawable> iconCache;
    private int initSize;
    private int textSize;

    public KeyRenderer(Context context, CustomKeyboard.Key key) {
        this.context = context;
        this.paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.iconCache = new LruCache<>(200);
        this.textSizeCache = new LruCache<>(500);
        Typeface typeface = ResourcesCompat.getFont(context, R.font.seermai_thamizh);
        this.paint.setTypeface(typeface);
        calculateInitSize(key);
    }

    private void calculateInitSize(CustomKeyboard.Key key) {
        final String text = "க";
        int size = 100;
        paint.setTextSize(size);

        while (true) {
            float textWidth = paint.measureText(text);
            Paint.FontMetrics metrics = paint.getFontMetrics();
            float textHeight = metrics.descent - metrics.ascent;

            if (textWidth <= key.width && textHeight <= key.height || size <= 10) break;

            size--;
            paint.setTextSize(size);
        }

        this.initSize = size;
        this.textSize = size;
    }

    public void scaleTextSize(float scale) {
        textSize = (int) (initSize * scale);
    }

    private int calculateTextSizeToFit(String text, int width, int height) {
        String cacheKey = text + ":" + width + ":" + height;
        Integer cachedSize = textSizeCache.get(cacheKey);
        if (cachedSize != null) return cachedSize;

        int size = textSize;
        while (size > 10) {
            paint.setTextSize(size);
            float textWidth = paint.measureText(text);
            float textHeight = paint.getFontMetrics().descent - paint.getFontMetrics().ascent;

            if (textWidth <= width && textHeight <= height) break;
            size--;
        }

        textSizeCache.put(cacheKey, size);
        return size;
    }

    public Drawable getTextImage(String text, int width, int height, boolean applyColor) {
        int color = applyColor ? Color.BLUE : Color.BLACK;
        int textSize = calculateTextSizeToFit(text, width, height);

        String cacheKey = text + ":" + width + ":" + height + ":" + color + ":" + textSize;
        Drawable cached = iconCache.get(cacheKey);
        if (cached != null) return cached;

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        paint.setColor(color);
        paint.setTextSize(textSize);
        float textWidth = paint.measureText(text);
        float x = (width - textWidth) / 2f;
        float y = (float) (height / 1.4);
        canvas.drawText(text, x, y, paint);

        Drawable drawable = new BitmapDrawable(context.getResources(), bitmap);
        iconCache.put(cacheKey, drawable);
        return drawable;
    }

    public Drawable getIconImage(int resId, int width, int height) {
        String cacheKey = "res:" + resId + ":" + width + ":" + height;
        Drawable cached = iconCache.get(cacheKey);
        if (cached != null) return cached;

        Drawable drawable = AppCompatResources.getDrawable(context, resId);
        if (drawable == null) return null;

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // Maintain aspect ratio
        int drawWidth = drawable.getIntrinsicWidth();
        int drawHeight = drawable.getIntrinsicHeight();
        float scaleX = (float) width / drawWidth;
        float scaleY = (float) height / drawHeight;
        drawable.setBounds(0, 0, (int) (drawWidth * scaleX), (int) (drawHeight * scaleY));
        drawable.draw(canvas);

        Drawable result = new BitmapDrawable(context.getResources(), bitmap);
        iconCache.put(cacheKey, result);
        return result;
    }

    public void drawKeyLabel(CustomKeyboard.Key key, boolean applyColor) {
        if (key.label == null || key.label.length() == 0) return;

        String label = key.label.toString();

        // Build a unique cache key based on label, dimensions, and color
        int color = applyColor ? Color.BLUE : Color.BLACK;
        String iconKey = label + ":" + key.width + ":" + key.height + ":" + color;

        // Check if icon already exists and matches the expected one
        Drawable existingIcon = key.icon;
        Drawable cachedIcon = iconCache.get(iconKey);
        if (existingIcon != null && existingIcon == cachedIcon) {
            return; // Icon is already correct, no need to redraw
        }

        Drawable icon = getTextImage(label, key.width, key.height, applyColor);
        key.label = null;
        key.icon = icon;
    }
}
