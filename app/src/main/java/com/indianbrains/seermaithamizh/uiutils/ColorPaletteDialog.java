package com.indianbrains.seermaithamizh.uiutils;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.indianbrains.seermaithamizh.R;

public class ColorPaletteDialog extends Dialog {
    private OnColorSelectionListener onColorSelectionListener;

    public ColorPaletteDialog(@NonNull Context context) {
        super(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_color_palette);

        // Retrieve all TextViews by ID and add them to an array
        TextView[] colorTextViews = new TextView[]{
                findViewById(R.id.tvColor1), findViewById(R.id.tvColor2), findViewById(R.id.tvColor3), findViewById(R.id.tvColor4),
                findViewById(R.id.tvColor5), findViewById(R.id.tvColor6), findViewById(R.id.tvColor7), findViewById(R.id.tvColor8),
                findViewById(R.id.tvColor9), findViewById(R.id.tvColor10), findViewById(R.id.tvColor11), findViewById(R.id.tvColor12),
                findViewById(R.id.tvColor13), findViewById(R.id.tvColor14), findViewById(R.id.tvColor15), findViewById(R.id.tvColor16)
        };

        // Set click listeners for all TextViews in the array
        for (TextView textView : colorTextViews) {
            textView.setOnClickListener(view -> { // Handle the click event
                if (onColorSelectionListener != null) {
                    String colorCode = view.getTag().toString();
                    onColorSelectionListener.onColorSelection(colorCode);
                    dismiss();
                }
            });
        }
    }

    public ColorPaletteDialog setOnColorSelectionListener(OnColorSelectionListener onColorSelectionListener) {
        this.onColorSelectionListener = onColorSelectionListener;
        return this;
    }

    public interface OnColorSelectionListener {
        void onColorSelection(String colorCode);
    }
}
