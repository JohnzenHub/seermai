package com.indianbrains.seermaithamizh.features;

public class FancyTextConverter {

    public enum Style {
        BOLD, ITALIC, SCRIPT, DOUBLE_STRUCK, MONOSPACE, CIRCLED
    }

    public static String convert(String input, Style style) {
        StringBuilder sb = new StringBuilder();
        for (char c : input.toCharArray()) {
            sb.append(convertChar(c, style));
        }
        return sb.toString();
    }

    private static String convertChar(char c, Style style) {
        if (Character.isWhitespace(c)) return String.valueOf(c);

        switch (style) {
            case BOLD:
                if (c >= 'A' && c <= 'Z') return codePointToString(0x1D400 + (c - 'A')); // A–Z
                if (c >= 'a' && c <= 'z') return codePointToString(0x1D41A + (c - 'a')); // a–z
                break;
            case ITALIC:
                if (c >= 'A' && c <= 'Z') return codePointToString(0x1D434 + (c - 'A'));
                if (c >= 'a' && c <= 'z') return codePointToString(0x1D44E + (c - 'a'));
                break;
            case SCRIPT:
                if (c >= 'A' && c <= 'Z') return codePointToString(0x1D49C + (c - 'A')); // skip G, H
                if (c >= 'a' && c <= 'z') return codePointToString(0x1D4B6 + (c - 'a'));
                break;
            case DOUBLE_STRUCK:
                if (c >= 'A' && c <= 'Z') return codePointToString(0x1D538 + (c - 'A'));
                if (c >= 'a' && c <= 'z') return codePointToString(0x1D552 + (c - 'a'));
                break;
            case MONOSPACE:
                if (c >= 'A' && c <= 'Z') return codePointToString(0x1D670 + (c - 'A'));
                if (c >= 'a' && c <= 'z') return codePointToString(0x1D68A + (c - 'a'));
                break;
            case CIRCLED:
                if (c >= 'A' && c <= 'Z') return codePointToString(0x24B6 + (c - 'A')); // Ⓐ to Ⓩ
                if (c >= 'a' && c <= 'z') return codePointToString(0x24D0 + (c - 'a')); // ⓐ to ⓩ
                break;
        }

        return String.valueOf(c); // fallback for other chars
    }

    private static String codePointToString(int codePoint) {
        return new String(Character.toChars(codePoint));
    }
}
