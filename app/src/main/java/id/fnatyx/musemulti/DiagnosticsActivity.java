package id.fnatyx.musemulti;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;

/* JADX INFO: loaded from: classes.dex */
public class DiagnosticsActivity extends Activity {
    private static final Class<?>[] ACCOUNTS = {Acc1Activity.class, Acc2Activity.class, Acc3Activity.class, Acc4Activity.class, Acc5Activity.class, Acc6Activity.class, Acc7Activity.class, Acc8Activity.class, Acc9Activity.class, Acc10Activity.class};
    public static final String EXTRA_SLOT = "id.fnatyx.musemulti.DIAG_SLOT";
    private static final String PREFS = "slot_names";
    private LinearLayout content;
    private boolean createdDark;
    private int createdStyle;
    private float density;
    private int slot;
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
        this.slot = getIntent().getIntExtra(EXTRA_SLOT, 1);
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
        textView.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.DiagnosticsActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m34lambda$onCreate$0$idfnatyxmusemultiDiagnosticsActivity(view);
            }
        });
        linearLayout2.addView(textView);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(14);
        linearLayout3.setLayoutParams(layoutParams);
        TextView textView2 = new TextView(this);
        textView2.setText(slotName(this.slot));
        textView2.setTextColor(this.theme.textPrimary);
        textView2.setTextSize(20.0f);
        textView2.setTypeface(Typeface.DEFAULT_BOLD);
        textView2.setSingleLine(true);
        linearLayout3.addView(textView2);
        TextView textView3 = new TextView(this);
        textView3.setText(Lang.tr(this, "Diagnostik probe pemakaian"));
        textView3.setTextColor(this.theme.textMuted);
        textView3.setTextSize(12.0f);
        textView3.setSingleLine(true);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.topMargin = dp(1);
        textView3.setLayoutParams(layoutParams2);
        linearLayout3.addView(textView3);
        linearLayout2.addView(linearLayout3);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams3.topMargin = dp(14);
        scrollView.setLayoutParams(layoutParams3);
        this.content = new LinearLayout(this);
        this.content.setOrientation(1);
        scrollView.addView(this.content);
        linearLayout.addView(scrollView);
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$id-fnatyx-musemulti-DiagnosticsActivity, reason: not valid java name */
    /* synthetic */ void m34lambda$onCreate$0$idfnatyxmusemultiDiagnosticsActivity(View view) {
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
        File fileProbeLogFile = SlotStore.probeLogFile(this, this.slot);
        final String textFile = fileProbeLogFile.isFile() ? readTextFile(fileProbeLogFile) : null;
        if (textFile == null) {
            TextView textView = new TextView(this);
            textView.setText(Lang.tr(this, "Probe belum pernah dijalankan untuk akun ini."));
            textView.setTextColor(this.theme.textMuted);
            textView.setTextSize(13.5f);
            textView.setGravity(17);
            textView.setPadding(dp(24), dp(48), dp(24), dp(20));
            this.content.addView(textView);
            TextView textViewRunButton = runButton(Lang.tr(this, "Jalankan probe"));
            textViewRunButton.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
            this.content.addView(textViewRunButton);
            return;
        }
        this.content.addView(sectionLabel(Lang.tr(this, "Tangkapan probe")));
        File fileProbeShotFile = SlotStore.probeShotFile(this, this.slot);
        Bitmap bitmapDecodeFile = fileProbeShotFile.isFile() ? BitmapFactory.decodeFile(fileProbeShotFile.getAbsolutePath()) : null;
        if (bitmapDecodeFile != null) {
            ImageView imageView = new ImageView(this);
            imageView.setImageBitmap(bitmapDecodeFile);
            imageView.setAdjustViewBounds(true);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imageView.setBackground(CardDrawable.glass(this.theme, dp(16), dp(1)));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.topMargin = dp(8);
            imageView.setLayoutParams(layoutParams);
            this.content.addView(imageView);
        } else {
            TextView textView2 = new TextView(this);
            textView2.setText(Lang.tr(this, "Tidak ada tangkapan tersimpan."));
            textView2.setTextColor(this.theme.textFaint);
            textView2.setTextSize(12.5f);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams2.topMargin = dp(8);
            textView2.setLayoutParams(layoutParams2);
            this.content.addView(textView2);
        }
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(8388629);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = dp(14);
        linearLayout.setLayoutParams(layoutParams3);
        linearLayout.addView(runButton(Lang.tr(this, "Jalankan lagi")));
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(10), -2));
        linearLayout.addView(view);
        TextView textViewPillButton = pillButton(Lang.tr(this, "Salin log"));
        textViewPillButton.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.DiagnosticsActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                this.f$0.m33lambda$buildContent$1$idfnatyxmusemultiDiagnosticsActivity(textFile, view2);
            }
        });
        linearLayout.addView(textViewPillButton);
        this.content.addView(linearLayout);
        this.content.addView(sectionLabel(Lang.tr(this, "Log probe")));
        ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setHorizontalScrollBarEnabled(false);
        scrollView.setBackground(CardDrawable.glass(this.theme, dp(16), dp(1)));
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, dp(320));
        layoutParams4.topMargin = dp(8);
        scrollView.setLayoutParams(layoutParams4);
        TextView textView3 = new TextView(this);
        textView3.setText(textFile);
        textView3.setTextColor(this.theme.textPrimary);
        textView3.setTextSize(11.0f);
        textView3.setTypeface(Typeface.MONOSPACE);
        textView3.setPadding(dp(12), dp(10), dp(12), dp(10));
        scrollView.addView(textView3);
        this.content.addView(scrollView);
    }

    /* JADX INFO: renamed from: lambda$buildContent$1$id-fnatyx-musemulti-DiagnosticsActivity, reason: not valid java name */
    /* synthetic */ void m33lambda$buildContent$1$idfnatyxmusemultiDiagnosticsActivity(String str, View view) {
        ClipboardManager clipboardManager = (ClipboardManager) getSystemService("clipboard");
        if (clipboardManager != null) {
            clipboardManager.setPrimaryClip(ClipData.newPlainText("probelog", str));
        }
        Toast.makeText(this, Lang.tr(this, "Log disalin"), 0).show();
    }

    private TextView sectionLabel(String str) {
        TextView textView = new TextView(this);
        textView.setText(Lang.tr(this, str));
        textView.setTextColor(this.theme.textMuted);
        textView.setTextSize(12.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(16);
        textView.setLayoutParams(layoutParams);
        return textView;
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

    private TextView runButton(String str) {
        TextView textViewPillButton = pillButton(str);
        textViewPillButton.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.DiagnosticsActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m35lambda$runButton$2$idfnatyxmusemultiDiagnosticsActivity(view);
            }
        });
        return textViewPillButton;
    }

    /* JADX INFO: renamed from: lambda$runButton$2$id-fnatyx-musemulti-DiagnosticsActivity, reason: not valid java name */
    /* synthetic */ void m35lambda$runButton$2$idfnatyxmusemultiDiagnosticsActivity(View view) {
        Intent intent = new Intent(this, ACCOUNTS[this.slot - 1]);
        intent.putExtra(BaseAccountActivity.EXTRA_PROBE_USAGE, true);
        intent.putExtra(BaseAccountActivity.EXTRA_PROBE_RETURN, true);
        intent.addFlags(268435456);
        startActivity(intent);
        NavAnim.push(this);
    }

    private String slotName(int i) {
        return Lang.slotDisplay(this, getSharedPreferences(PREFS, 0).getString("name_" + i, null), i);
    }

    private String readTextFile(File file) {
        try {
            StringBuilder sb = new StringBuilder();
            InputStreamReader inputStreamReader = new InputStreamReader(new FileInputStream(file), "UTF-8");
            char[] cArr = new char[4096];
            do {
                int i = inputStreamReader.read(cArr);
                if (i == -1) {
                    break;
                }
                sb.append(cArr, 0, i);
            } while (sb.length() <= 200000);
            inputStreamReader.close();
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private int dp(int i) {
        return Math.round(i * this.density);
    }
}
