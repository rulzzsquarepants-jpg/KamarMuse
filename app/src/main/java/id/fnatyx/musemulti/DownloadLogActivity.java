package id.fnatyx.musemulti;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
public class DownloadLogActivity extends Activity {
    private LinearLayout content;
    private boolean createdDark;
    private int createdStyle;
    private float density;
    private ScrollView scroll;
    private AppTheme theme;

    @Override // android.app.Activity, android.view.ContextThemeWrapper, android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(AppTheme.pinnedContext(context));
    }

    @Override // android.app.Activity
    public void finish() {
        super.finish();
        NavAnim.pop(this);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.density = getResources().getDisplayMetrics().density;
        this.theme = AppTheme.of(this);
        this.createdDark = this.theme.dark;
        this.createdStyle = this.theme.style;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(new AuroraBackground(this.theme, true));
        linearLayout.setPadding(dp(20), dp(24), dp(20), dp(16));
        setContentView(linearLayout);
        AppTheme.applyChrome(this);
        AppTheme.applyHighRefresh(getWindow());
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout.addView(linearLayout2);
        TextView textView = new TextView(this);
        textView.setText("‹");
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(22.0f);
        textView.setGravity(17);
        textView.setPadding(0, 0, 0, dp(3));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(this.theme.pillGlassFill);
        gradientDrawable.setStroke(dp(1), this.theme.pillGlassStroke);
        textView.setBackground(gradientDrawable);
        textView.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(38)));
        textView.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.DownloadLogActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m37lambda$onCreate$0$idfnatyxmusemultiDownloadLogActivity(view);
            }
        });
        linearLayout2.addView(textView);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(14);
        linearLayout3.setLayoutParams(layoutParams);
        TextView textView2 = new TextView(this);
        textView2.setText(Lang.tr(this, "Log Unduhan"));
        textView2.setTextColor(this.theme.textPrimary);
        textView2.setTextSize(20.0f);
        textView2.setTypeface(Typeface.DEFAULT_BOLD);
        textView2.setSingleLine(true);
        linearLayout3.addView(textView2);
        TextView textView3 = new TextView(this);
        textView3.setText(Lang.tr(this, "30 percobaan unduhan terakhir, semua akun"));
        textView3.setTextColor(this.theme.textMuted);
        textView3.setTextSize(12.0f);
        textView3.setSingleLine(true);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.topMargin = dp(1);
        textView3.setLayoutParams(layoutParams2);
        linearLayout3.addView(textView3);
        linearLayout2.addView(linearLayout3);
        this.scroll = new ScrollView(this);
        this.scroll.setVerticalScrollBarEnabled(false);
        this.scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams3.topMargin = dp(14);
        this.scroll.setLayoutParams(layoutParams3);
        this.content = new LinearLayout(this);
        this.content.setOrientation(1);
        this.scroll.addView(this.content);
        linearLayout.addView(this.scroll);
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$id-fnatyx-musemulti-DownloadLogActivity, reason: not valid java name */
    /* synthetic */ void m37lambda$onCreate$0$idfnatyxmusemultiDownloadLogActivity(View view) {
        finish();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        AppTheme appThemeOf = AppTheme.of(this);
        if (appThemeOf.dark != this.createdDark || appThemeOf.style != this.createdStyle) {
            recreate();
        } else {
            buildContent();
        }
    }

    private void buildContent() {
        this.content.removeAllViews();
        final String all = DownloadLog.readAll(this);
        if (all.isEmpty()) {
            TextView textView = new TextView(this);
            textView.setText(Lang.tr(this, "Belum ada percobaan unduhan tercatat."));
            textView.setTextColor(this.theme.textMuted);
            textView.setTextSize(13.5f);
            textView.setGravity(17);
            textView.setPadding(dp(24), dp(48), dp(24), dp(20));
            this.content.addView(textView);
            return;
        }
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(8388629);
        linearLayout.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        TextView textViewPillButton = pillButton(Lang.tr(this, "Salin"));
        textViewPillButton.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.DownloadLogActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m36lambda$buildContent$1$idfnatyxmusemultiDownloadLogActivity(all, view);
            }
        });
        linearLayout.addView(textViewPillButton);
        this.content.addView(linearLayout);
        final ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setHorizontalScrollBarEnabled(false);
        scrollView.setBackground(CardDrawable.glass(this.theme, dp(16), dp(1)));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(480));
        layoutParams.topMargin = dp(10);
        scrollView.setLayoutParams(layoutParams);
        TextView textView2 = new TextView(this);
        textView2.setText(all);
        textView2.setTextColor(this.theme.textPrimary);
        textView2.setTextSize(11.0f);
        textView2.setTypeface(Typeface.MONOSPACE);
        textView2.setPadding(dp(12), dp(10), dp(12), dp(10));
        scrollView.addView(textView2);
        this.content.addView(scrollView);
        scrollView.post(new Runnable() { // from class: id.fnatyx.musemulti.DownloadLogActivity$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                scrollView.fullScroll(130);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$buildContent$1$id-fnatyx-musemulti-DownloadLogActivity, reason: not valid java name */
    /* synthetic */ void m36lambda$buildContent$1$idfnatyxmusemultiDownloadLogActivity(String str, View view) {
        ClipboardManager clipboardManager = (ClipboardManager) getSystemService("clipboard");
        if (clipboardManager != null) {
            clipboardManager.setPrimaryClip(ClipData.newPlainText("log unduhan", str));
        }
        Toast.makeText(this, Lang.tr(this, "Log disalin"), 0).show();
    }

    private TextView pillButton(String str) {
        TextView textView = new TextView(this);
        textView.setText(Lang.tr(this, str));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(12.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(17);
        textView.setPadding(dp(16), dp(7), dp(16), dp(7));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setCornerRadius(dp(22));
        gradientDrawable.setColor(this.theme.pillGlassFill);
        gradientDrawable.setStroke(dp(1), this.theme.pillGlassStroke);
        textView.setBackground(gradientDrawable);
        return textView;
    }

    private int dp(int i) {
        return Math.round(i * this.density);
    }
}
