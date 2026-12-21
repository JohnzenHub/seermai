package com.indianbrains.seermaithamizh.helpers;

import android.util.Log;

public class MyLogger {
//    private static final boolean DEBUG = BuildConfig.DEBUG;
    private static final boolean DEBUG = true;

    public static void d(String tag, String message) {
        if (DEBUG) Log.d(tag, message);
    }

    public static void e(String tag, String message) {
        if (DEBUG) Log.e(tag, message);
    }

    public static void e(String tag, String message, Throwable throwable) {
        if (DEBUG) Log.e(tag, message, throwable);
    }
}
