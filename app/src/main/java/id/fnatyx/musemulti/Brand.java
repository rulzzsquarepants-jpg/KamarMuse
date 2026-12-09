package id.fnatyx.musemulti;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import id.fnatyx.musemulti.free.R;
import java.io.InputStream;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public final class Brand {
    public static final String APP_NAME = "Musenatix Free";
    public static final String BASE_NAME = "Musenatix";
    public static final String BY_LABEL = "by FNATIX";
    public static final String CERT_LINE = "Aplikasi ini adalah karya asli FNATIX dan teridentifikasi melalui sertifikat penanda tangan digitalnya.";
    public static final String FOOTER_LABEL = "Musenatix by FNATIX";
    public static final String MADE_BY_LABEL = "Dibuat oleh FNATIX";
    public static final String OWNER = "FNATIX";
    private static Bitmap glyphDark;
    private static Bitmap glyphLight;

    private Brand() {
    }

    static Bitmap glyphBitmap(Context context, boolean z) {
        if (z && glyphDark != null) {
            return glyphDark;
        }
        if (!z && glyphLight != null) {
            return glyphLight;
        }
        Bitmap bitmap = null;
        String str = z ? "logo_m_dark_alpha.png" : "logo_m_light_alpha.png";
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            int i = 1;
            options.inJustDecodeBounds = true;
            InputStream inputStreamOpen = context.getAssets().open(str);
            BitmapFactory.decodeStream(inputStreamOpen, null, options);
            inputStreamOpen.close();
            while (options.outWidth / i > 512) {
                i *= 2;
            }
            BitmapFactory.Options options2 = new BitmapFactory.Options();
            options2.inSampleSize = i;
            InputStream inputStreamOpen2 = context.getAssets().open(str);
            Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpen2, null, options2);
            inputStreamOpen2.close();
            bitmap = bitmapDecodeStream;
        } catch (Exception e) {
        }
        if (z) {
            glyphDark = bitmap;
        } else {
            glyphLight = bitmap;
        }
        return bitmap;
    }

    public static CharSequence wordmark(AppTheme appTheme) {
        return BASE_NAME.toUpperCase(Locale.US);
    }

    public static CharSequence footerLabel(Context context) {
        AppTheme appThemeOf = AppTheme.of(context);
        String upperCase = BASE_NAME.toUpperCase(Locale.US);
        String str = upperCase + " " + BY_LABEL;
        SpannableString spannableString = new SpannableString(str);
        spannableString.setSpan(new ForegroundColorSpan(appThemeOf.textMuted), 0, upperCase.length(), 33);
        spannableString.setSpan(new ForegroundColorSpan(appThemeOf.textFaint), upperCase.length(), str.length(), 33);
        return spannableString;
    }

    public static LinearLayout brandRow(Context context, CharSequence charSequence, View.OnClickListener onClickListener) {
        float f = context.getResources().getDisplayMetrics().density;
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(17);
        linearLayout.setPadding(0, dp(f, 4), 0, dp(f, 4));
        if (onClickListener != null) {
            linearLayout.setOnClickListener(onClickListener);
            linearLayout.setClickable(true);
        }
        TextView textView = new TextView(context);
        textView.setText(charSequence);
        textView.setTextColor(AppTheme.of(context).textFaint);
        textView.setTextSize(11.0f);
        textView.setLetterSpacing(0.18f);
        textView.setSingleLine(true);
        textView.setGravity(17);
        textView.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        linearLayout.addView(textView);
        return linearLayout;
    }

    public static void showAbout(Activity activity) {
        String str;
        float f = activity.getResources().getDisplayMetrics().density;
        AppTheme appThemeOf = AppTheme.of(activity);
        LinearLayout linearLayoutBox = FormStyle.box(activity, appThemeOf, false);
        linearLayoutBox.setGravity(1);
        int iDp = dp(f, 24);
        linearLayoutBox.setPadding(iDp, dp(f, 14), iDp, iDp);
        int iDp2 = dp(f, 64);
        FrameLayout frameLayout = new FrameLayout(activity);
        frameLayout.setLayoutParams(new LinearLayout.LayoutParams(iDp2, iDp2));
        frameLayout.setBackground(CardDrawable.glassTile(appThemeOf, dp(f, 16), dp(f, 1)));
        ImageView imageView = new ImageView(activity);
        Bitmap bitmapGlyphBitmap = glyphBitmap(activity, appThemeOf.dark);
        if (bitmapGlyphBitmap != null) {
            imageView.setImageBitmap(bitmapGlyphBitmap);
        }
        int iDp3 = dp(f, 13);
        imageView.setPadding(iDp3, iDp3, iDp3, iDp3);
        frameLayout.addView(imageView, new FrameLayout.LayoutParams(-1, -1));
        linearLayoutBox.addView(frameLayout);
        TextView textView = new TextView(activity);
        textView.setText(wordmark(appThemeOf));
        textView.setTextColor(appThemeOf.textPrimary);
        textView.setTextSize(17.0f);
        textView.setTypeface(Typeface.create(Typeface.DEFAULT, 600, false));
        textView.setLetterSpacing(0.2f);
        textView.setGravity(17);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.topMargin = dp(f, 12);
        textView.setLayoutParams(layoutParams);
        linearLayoutBox.addView(textView);
        try {
            str = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
        } catch (Exception e) {
            str = "3.4";
        }
        TextView textView2 = new TextView(activity);
        textView2.setText(Lang.tr(activity, "Versi " + str));
        textView2.setTextColor(appThemeOf.textMuted);
        textView2.setTextSize(13.0f);
        textView2.setGravity(17);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.topMargin = dp(f, 4);
        textView2.setLayoutParams(layoutParams2);
        linearLayoutBox.addView(textView2);
        TextView textView3 = new TextView(activity);
        textView3.setText(Lang.tr(activity, MADE_BY_LABEL));
        textView3.setTextColor(appThemeOf.textPrimary);
        textView3.setTextSize(13.0f);
        textView3.setGravity(17);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams3.topMargin = dp(f, 10);
        textView3.setLayoutParams(layoutParams3);
        linearLayoutBox.addView(textView3);
        TextView textView4 = new TextView(activity);
        textView4.setText(Lang.tr(activity, CERT_LINE));
        textView4.setTextColor(appThemeOf.textMuted);
        textView4.setTextSize(12.0f);
        textView4.setGravity(17);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams4.topMargin = dp(f, 8);
        textView4.setLayoutParams(layoutParams4);
        linearLayoutBox.addView(textView4);
        TextView textViewPrimaryButton = FormStyle.primaryButton(activity, appThemeOf, "OK");
        LinearLayout.LayoutParams layoutParams5 = (LinearLayout.LayoutParams) textViewPrimaryButton.getLayoutParams();
        layoutParams5.topMargin = dp(f, 18);
        textViewPrimaryButton.setLayoutParams(layoutParams5);
        linearLayoutBox.addView(textViewPrimaryButton);
        final AlertDialog alertDialogCreate = new AlertDialog.Builder(AppTheme.dialogContext(activity)).setView(linearLayoutBox).create();
        textViewPrimaryButton.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.Brand$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                alertDialogCreate.dismiss();
            }
        });
        if (alertDialogCreate.getWindow() != null) {
            alertDialogCreate.getWindow().setBackgroundDrawable(new ColorDrawable(0));
            WindowManager.LayoutParams attributes = alertDialogCreate.getWindow().getAttributes();
            attributes.windowAnimations = R.style.SheetScaleAnim;
            alertDialogCreate.getWindow().setAttributes(attributes);
        }
        alertDialogCreate.show();
        AppTheme.applyHighRefresh(alertDialogCreate.getWindow());
    }

    private static Bitmap roundedBitmap(Bitmap bitmap, int i) {
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Paint paint = new Paint(1);
        paint.setShader(new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        RectF rectF = new RectF(0.0f, 0.0f, bitmap.getWidth(), bitmap.getHeight());
        float f = i;
        canvas.drawRoundRect(rectF, f, f, paint);
        return bitmapCreateBitmap;
    }

    private static int dp(float f, int i) {
        return Math.round(i * f);
    }
}
