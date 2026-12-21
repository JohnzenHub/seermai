package com.indianbrains.seermaithamizh.uiutils;

import android.content.Context;
import android.content.res.XmlResourceParser;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;

import org.xmlpull.v1.XmlPullParser;

import java.util.ArrayList;
import java.util.List;

public class CustomKeyboard {
    public static final int KEYCODE_SHIFT = -1;
    public static final int KEYCODE_DONE = -4;
    public static final int KEYCODE_DELETE = -5;

    private final Context context;
    private int keyHeight;
    private int horizontalGap;
    private int verticalGap;
    private float defaultKeyWidthPercent = 10f;
    private final List<Row> rows = new ArrayList<>();
    private final List<Key> keys = new ArrayList<>();

    public CustomKeyboard(Context context, int xmlId) {
        this.context = context;
        parse(xmlId);
        if (keyHeight <= 0) keyHeight = dp(36);
        if (horizontalGap <= 0) horizontalGap = dp(2);
        if (verticalGap <= 0) verticalGap = dp(4);
    }

    private void parse(int xmlId) {
        try (XmlResourceParser parser = context.getResources().getXml(xmlId)) {
            Row currentRow = null;
            float rowKeyWidthPercent = defaultKeyWidthPercent;
            int event;
            while ((event = parser.next()) != XmlPullParser.END_DOCUMENT) {
                if (event != XmlPullParser.START_TAG) continue;
                String name = parser.getName();
                if ("Keyboard".equals(name)) {
                    defaultKeyWidthPercent = parsePercent(parser.getAttributeValue(null, "keyWidth"), 10f);
                    rowKeyWidthPercent = defaultKeyWidthPercent;
                    keyHeight = parseDimension(parser.getAttributeValue(null, "keyHeight"), dp(36));
                    horizontalGap = parsePercentPixels(parser.getAttributeValue(null, "horizontalGap"), 1f);
                    verticalGap = parseDimension(parser.getAttributeValue(null, "verticalGap"), dp(4));
                } else if ("Row".equals(name)) {
                    rowKeyWidthPercent = parsePercent(parser.getAttributeValue(null, "keyWidth"), defaultKeyWidthPercent);
                    currentRow = new Row(rowKeyWidthPercent);
                    rows.add(currentRow);
                } else if ("Key".equals(name) && currentRow != null) {
                    Key key = new Key();
                    key.label = parser.getAttributeValue(null, "keyLabel");
                    String iconName = parser.getAttributeValue(null, "keyIcon");
                    if (iconName != null) {
                        String drawableName = iconName.startsWith("@drawable/")
                                ? iconName.substring("@drawable/".length())
                                : iconName;
                        int drawableId = context.getResources().getIdentifier(drawableName, "drawable", context.getPackageName());
                        if (drawableId != 0) key.icon = context.getDrawable(drawableId);
                    }
                    String codes = parser.getAttributeValue(null, "codes");
                    if (codes != null) {
                        String[] parts = codes.split(",");
                        key.codes = new int[parts.length];
                        for (int i = 0; i < parts.length; i++) {
                            key.codes[i] = Integer.parseInt(parts[i].trim());
                        }
                    }
                    key.repeatable = "true".equals(parser.getAttributeValue(null, "isRepeatable"));
                    key.widthPercent = parsePercent(parser.getAttributeValue(null, "keyWidth"), rowKeyWidthPercent);
                    key.height = parseDimension(parser.getAttributeValue(null, "keyHeight"), keyHeight);
                    currentRow.keys.add(key);
                    keys.add(key);
                }
            }
        } catch (Exception ignored) {
        }
    }

    public void layout(int width, int height) {
        int y = 0;
        for (Row row : rows) {
            int x = 0;
            int rowHeight = keyHeight;
            for (Key key : row.keys) {
                key.width = (int) (width * key.widthPercent / 100f);
                key.height = key.height > 0 ? key.height : rowHeight;
                key.x = x;
                key.y = y;
                x += key.width + horizontalGap;
                rowHeight = Math.max(rowHeight, key.height);
            }
            y += rowHeight + verticalGap;
        }
        for (Key key : keys) {
            if (key.height <= 0) key.height = keyHeight;
        }
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics());
    }

    private int parseDimension(String value, int fallback) {
        if (value == null) return fallback;
        if (value.endsWith("dp")) {
            try {
                return dp(Integer.parseInt(value.substring(0, value.length() - 2).trim()));
            } catch (NumberFormatException ignored) {}
        }
        return fallback;
    }

    private float parsePercent(String value, float fallback) {
        if (value == null) return fallback;
        if (value.endsWith("%p")) {
            try {
                return Float.parseFloat(value.substring(0, value.length() - 2));
            } catch (NumberFormatException ignored) {}
        }
        return fallback;
    }

    private int parsePercentPixels(String value, float fallbackPercent) {
        if (value != null && value.endsWith("%")) {
            try {
                return (int) (parsePercent(value, fallbackPercent) / 100f);
            } catch (NumberFormatException ignored) {}
        }
        return parseDimension(value, dp(4));
    }

    public List<Key> getKeys() {
        return keys;
    }

    public static class Key {
        public CharSequence label;
        public Drawable icon;
        public int[] codes = new int[1];
        public int width;
        public int height;
        public int x;
        public int y;
        public boolean repeatable;
        public float widthPercent;

        public int[] getCodes() {
            return codes;
        }
    }

    private static class Row {
        final float keyWidthPercent;
        final List<Key> keys = new ArrayList<>();

        Row(float keyWidthPercent) {
            this.keyWidthPercent = keyWidthPercent;
        }
    }
}
