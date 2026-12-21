package com.indianbrains.seermaithamizh.uiutils;

import android.content.Context;

import com.awesomedialog.blennersilva.awesomedialoglibrary.AwesomeErrorDialog;
import com.awesomedialog.blennersilva.awesomedialoglibrary.AwesomeInfoDialog;
import com.awesomedialog.blennersilva.awesomedialoglibrary.AwesomeSuccessDialog;
import com.awesomedialog.blennersilva.awesomedialoglibrary.AwesomeWarningDialog;
import com.indianbrains.seermaithamizh.R;

public class AwesomeDialogs {
    public AwesomeSuccessDialog successDialog;
    public AwesomeWarningDialog warningDialog;
    public AwesomeErrorDialog errorDialog;
    public AwesomeInfoDialog confirmDialog;
    Context context;

    public AwesomeDialogs(Context context) {
        this.context = context;
        setDialogs();
    }

    private void setDialogs() {
        successDialog = new AwesomeSuccessDialog(context)
                .setTitle("Success!")
                .setColoredCircle(R.color.dialogSuccessBackgroundColor)
                .setDialogIconAndColor(R.drawable.ic_dialog_info, R.color.white)
                .setCancelable(false)
                .setPositiveButtonText("OK")
                .setPositiveButtonTextColor(R.color.white)
                .setPositiveButtonbackgroundColor(R.color.dialogSuccessBackgroundColor)
                .setPositiveButtonClick(() -> {
                });

        errorDialog = new AwesomeErrorDialog(context)
                .setTitle("Failed!")
                .setColoredCircle(R.color.dialogErrorBackgroundColor)
                .setDialogIconAndColor(R.drawable.ic_dialog_error, R.color.white)
                .setCancelable(false)
                .setButtonText("OK")
                .setButtonTextColor(R.color.white)
                .setButtonBackgroundColor(R.color.dialogErrorBackgroundColor)
                .setErrorButtonClick(() -> {
                });

        warningDialog = new AwesomeWarningDialog(context)
                .setTitle("Sorry!")
                .setColoredCircle(R.color.dialogWarningBackgroundColor)
                .setDialogIconAndColor(R.drawable.ic_dialog_warning, R.color.white)
                .setCancelable(false)
                .setButtonText("OK")
                .setButtonTextColor(R.color.white)
                .setButtonBackgroundColor(R.color.dialogWarningBackgroundColor)
                .setWarningButtonClick(() -> {
                });

        confirmDialog = new AwesomeInfoDialog(context)
                .setTitle("Confirm")
                .setColoredCircle(R.color.dialogInfoBackgroundColor)
                .setDialogIconAndColor(R.drawable.ic_dialog_info, R.color.white)
                .setCancelable(false)
                .setPositiveButtonText("Yes")
                .setPositiveButtonbackgroundColor(R.color.dialogInfoBackgroundColor)
                .setPositiveButtonTextColor(R.color.white)
                .setNegativeButtonText("No")
                .setNegativeButtonbackgroundColor(R.color.dialogInfoBackgroundColor)
                .setNegativeButtonTextColor(R.color.white)
                .setPositiveButtonClick(() -> {
                })
                .setNegativeButtonClick(() -> {
                });
    }
}
