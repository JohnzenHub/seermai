package com.indianbrains.seermaithamizh.uiutils;

import android.content.Context;
import androidx.appcompat.app.AlertDialog;

public class AwesomeDialogs {
    public DialogWrapper successDialog;
    public DialogWrapper warningDialog;
    public DialogWrapper errorDialog;
    public DialogWrapper confirmDialog;
    private final Context context;

    public AwesomeDialogs(Context context) {
        this.context = context;
        setDialogs();
    }

    private void setDialogs() {
        successDialog = new DialogWrapper(context).setTitle("Success!");
        errorDialog = new DialogWrapper(context).setTitle("Failed!");
        warningDialog = new DialogWrapper(context).setTitle("Sorry!");
        confirmDialog = new DialogWrapper(context).setTitle("Confirm");
    }

    public static class DialogWrapper {
        private final Context context;
        private String title;
        private String message;
        private String positiveText = "OK";
        private String negativeText;
        private Runnable positiveClick;
        private Runnable negativeClick;
        private boolean cancelable;

        public DialogWrapper(Context context) {
            this.context = context;
        }

        public DialogWrapper setTitle(String title) {
            this.title = title;
            return this;
        }

        public DialogWrapper setMessage(String message) {
            this.message = message;
            return this;
        }

        public DialogWrapper setPositiveButtonText(String text) {
            positiveText = text;
            return this;
        }

        public DialogWrapper setNegativeButtonText(String text) {
            negativeText = text;
            return this;
        }

        public DialogWrapper setPositiveButtonClick(Runnable click) {
            positiveClick = click;
            return this;
        }

        public DialogWrapper setNegativeButtonClick(Runnable click) {
            negativeClick = click;
            return this;
        }

        public DialogWrapper setButtonText(String text) {
            return setPositiveButtonText(text);
        }

        public DialogWrapper setErrorButtonClick(Runnable click) {
            return setPositiveButtonClick(click);
        }

        public DialogWrapper setWarningButtonClick(Runnable click) {
            return setPositiveButtonClick(click);
        }

        public DialogWrapper setCancelable(boolean cancelable) {
            this.cancelable = cancelable;
            return this;
        }

        public DialogWrapper setColoredCircle(int color) { return this; }
        public DialogWrapper setDialogIconAndColor(int icon, int color) { return this; }
        public DialogWrapper setPositiveButtonTextColor(int color) { return this; }
        public DialogWrapper setPositiveButtonbackgroundColor(int color) { return this; }
        public DialogWrapper setNegativeButtonbackgroundColor(int color) { return this; }
        public DialogWrapper setNegativeButtonTextColor(int color) { return this; }
        public DialogWrapper setButtonTextColor(int color) { return this; }
        public DialogWrapper setButtonBackgroundColor(int color) { return this; }

        public void show() {
            AlertDialog.Builder builder = new AlertDialog.Builder(context)
                    .setTitle(title)
                    .setMessage(message)
                    .setCancelable(cancelable)
                    .setPositiveButton(positiveText, (dialog, which) -> {
                        if (positiveClick != null) {
                            positiveClick.run();
                        }
                    });
            if (negativeText != null) {
                builder.setNegativeButton(negativeText, (dialog, which) -> {
                    if (negativeClick != null) {
                        negativeClick.run();
                    }
                });
            }
            builder.show();
        }
    }
}
