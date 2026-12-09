package id.fnatyx.musemulti;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
final class FormStyle {
    private FormStyle() {
    }

    private static int dp(Context context, int i) {
        return Math.round(i * context.getResources().getDisplayMetrics().density);
    }

    static int sheetFill(AppTheme appTheme) {
        return appTheme.sheetFill;
    }

    static int sheetStroke(AppTheme appTheme) {
        return appTheme.sheetStroke;
    }

    static View handle(Context context, AppTheme appTheme) {
        View view = new View(context);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(appTheme.dark ? 1509949439 : 1076108090);
        gradientDrawable.setCornerRadius(dp(context, 3));
        view.setBackground(gradientDrawable);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(context, 44), dp(context, 5));
        layoutParams.gravity = 1;
        layoutParams.bottomMargin = dp(context, 10);
        view.setLayoutParams(layoutParams);
        return view;
    }

    static LinearLayout box(Context context, AppTheme appTheme, boolean z) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        if (z) {
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(sheetFill(appTheme));
            float fDp = dp(context, 26);
            gradientDrawable.setCornerRadii(new float[]{fDp, fDp, fDp, fDp, 0.0f, 0.0f, 0.0f, 0.0f});
            gradientDrawable.setStroke(dp(context, 1), sheetStroke(appTheme));
            linearLayout.setBackground(gradientDrawable);
            linearLayout.setPadding(dp(context, 16), dp(context, 12), dp(context, 16), dp(context, 16));
        } else {
            linearLayout.setBackground(new CardDrawable(sheetFill(appTheme), dp(context, 26), dp(context, 1), sheetStroke(appTheme)));
            linearLayout.setPadding(dp(context, 16), dp(context, 12), dp(context, 16), dp(context, 16));
        }
        linearLayout.addView(handle(context, appTheme));
        return linearLayout;
    }

    static TextView title(Context context, AppTheme appTheme, String str) {
        return titleInternal(context, appTheme, Lang.tr(context, str));
    }

    static TextView titleRaw(Context context, AppTheme appTheme, String str) {
        return titleInternal(context, appTheme, str);
    }

    private static TextView titleInternal(Context context, AppTheme appTheme, String str) {
        TextView textView = new TextView(context);
        textView.setText(str.toUpperCase(Locale.US));
        textView.setTextColor(appTheme.textPrimary);
        textView.setTextSize(13.0f);
        textView.setTypeface(Typeface.create(Typeface.DEFAULT, 600, false));
        textView.setLetterSpacing(0.18f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(context, 12);
        textView.setLayoutParams(layoutParams);
        return textView;
    }

    static EditText input(Context context, AppTheme appTheme, String str, String str2) {
        int i;
        EditText editText = new EditText(context);
        editText.setHint(Lang.tr(context, str));
        editText.setHintTextColor(appTheme.textMuted);
        editText.setTextColor(appTheme.textPrimary);
        editText.setTextSize(13.5f);
        editText.setSingleLine(true);
        editText.setInputType(16385);
        if (str2 != null && !str2.isEmpty()) {
            editText.setText(str2);
            editText.setSelection(editText.getText().length());
        }
        if (appTheme.isObsidianLime()) {
            i = -2145640426;
        } else {
            i = appTheme.dark ? 352321535 : -2130706433;
        }
        editText.setBackground(new CardDrawable(i, dp(context, 14), dp(context, 1), appTheme.inputStroke));
        editText.setMinHeight(dp(context, 44));
        editText.setPadding(dp(context, 14), dp(context, 10), dp(context, 14), dp(context, 10));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(context, 8);
        editText.setLayoutParams(layoutParams);
        return editText;
    }

    static TextView primaryButton(Context context, AppTheme appTheme, String str) {
        TextView textView = new TextView(context);
        textView.setText(Lang.tr(context, str));
        textView.setTextColor(appTheme.onAccent);
        textView.setTextSize(13.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(17);
        textView.setSingleLine(true);
        textView.setClickable(true);
        textView.setMinHeight(dp(context, 44));
        textView.setPadding(dp(context, 16), dp(context, 11), dp(context, 16), dp(context, 11));
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{appTheme.accent, appTheme.accentEnd});
        gradientDrawable.setCornerRadius(dp(context, 28));
        textView.setBackground(gradientDrawable);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(context, 4);
        textView.setLayoutParams(layoutParams);
        return textView;
    }

    static TextView label(Context context, AppTheme appTheme, String str) {
        TextView textView = new TextView(context);
        textView.setText(Lang.tr(context, str));
        textView.setTextColor(appTheme.textPrimary);
        textView.setTextSize(12.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setPadding(dp(context, 2), 0, dp(context, 2), 0);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(context, 5);
        textView.setLayoutParams(layoutParams);
        return textView;
    }

    static TextView secondaryButton(Context context, AppTheme appTheme, String str, boolean z) {
        int i;
        TextView textView = new TextView(context);
        textView.setText(Lang.tr(context, str));
        textView.setTextSize(12.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(17);
        textView.setSingleLine(true);
        textView.setClickable(true);
        textView.setFocusable(true);
        textView.setMinHeight(dp(context, 42));
        textView.setPadding(dp(context, 10), dp(context, 10), dp(context, 10), dp(context, 10));
        if (z) {
            int i2 = appTheme.dark ? -219739 : -2349530;
            int i3 = appTheme.dark ? 536375665 : 349972006;
            int i4 = appTheme.dark ? 1727833509 : 1507599910;
            textView.setTextColor(i2);
            textView.setBackground(new CardDrawable(i3, dp(context, 21), dp(context, 1), i4));
        } else {
            if (appTheme.isObsidianLime()) {
                i = -2145640426;
            } else {
                i = appTheme.dark ? 352321535 : -2130706433;
            }
            int i5 = appTheme.inputStroke;
            textView.setTextColor(appTheme.textPrimary);
            textView.setBackground(new CardDrawable(i, dp(context, 21), dp(context, 1), i5));
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(context, 8);
        textView.setLayoutParams(layoutParams);
        return textView;
    }

    static LinearLayout buttonRow(Context context, TextView... textViewArr) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(0);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(context, 8);
        linearLayout.setLayoutParams(layoutParams);
        for (int i = 0; i < textViewArr.length; i++) {
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
            if (i > 0) {
                layoutParams2.leftMargin = dp(context, 8);
            }
            textViewArr[i].setLayoutParams(layoutParams2);
            linearLayout.addView(textViewArr[i]);
        }
        return linearLayout;
    }
}
