package id.fnatyx.musemulti;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Layout;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class BroadcastActivity extends Activity {
    private static final Class<?>[] ACCOUNTS = {Acc1Activity.class, Acc2Activity.class, Acc3Activity.class, Acc4Activity.class, Acc5Activity.class, Acc6Activity.class, Acc7Activity.class, Acc8Activity.class, Acc9Activity.class, Acc10Activity.class};
    private static final int FIELD_MAX_DP = 140;
    private static final int FIELD_MIN_DP = 46;
    private static final int VIOLET = -9683735;
    private static final int VIOLET_END = -7643914;
    private LoadingMark broadcastMark;
    private TextView counterText;
    private boolean createdDark;
    private int createdStyle;
    private float density;
    private int listedCount;
    private EditText messageInput;
    private TextView noteText;
    private int okCount;
    private SharedPreferences prefs;
    private TextView resultDetail;
    private ResultMark resultMark;
    private LinearLayout resultOverlay;
    private long resultShowingJob;
    private TextView resultTitle;
    private SwitchView selectAllSwitch;
    private TextView sendButton;
    private boolean sending;
    private LinearLayout sendingOverlay;
    private TextView sendingProgress;
    private LinearLayout slotList;
    private AppTheme theme;
    private int totalSelected;
    private TextView wakeButton;
    private final List<TextView> templateChips = new ArrayList();
    private final Runnable dismissResult = new Runnable() { // from class: id.fnatyx.musemulti.BroadcastActivity$$ExternalSyntheticLambda10
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.hideResultOverlay();
        }
    };
    private final Map<Integer, CheckView> slotChecks = new HashMap();
    private final Map<Integer, TextView> rowStatus = new HashMap();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable stateTick = new Runnable() { // from class: id.fnatyx.musemulti.BroadcastActivity.1
        @Override // java.lang.Runnable
        public void run() {
            BroadcastActivity.this.syncFromService();
            BroadcastActivity.this.handler.postDelayed(this, 500L);
        }
    };

    private String wakeMessage() {
        return Lang.t(this, "Bangun, cek Muse Talk ya, ada pesan baru di sana.", "Wake up, please check Muse Talk, there is a new message there.");
    }

    private String[][] templates() {
        return new String[][]{new String[]{Lang.t(this, "Cek Muse Talk", "Check Muse Talk"), Lang.t(this, "Cek Muse Talk ya, ada pesan baru di sana.", "Please check Muse Talk, there is a new message there.")}, new String[]{Lang.t(this, "Lapor Progres", "Report Progress"), Lang.t(this, "Lapor progres terakhir kamu di Muse Talk ya.", "Please report your latest progress in Muse Talk.")}, new String[]{Lang.t(this, "Cek Stok", "Check Stock"), Lang.t(this, "Cek Stok Konten ya, ada yang nunggu ACC owner.", "Please check Content Stock, something is awaiting owner ACC.")}};
    }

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
        this.prefs = getSharedPreferences("slot_names", 0);
        this.density = getResources().getDisplayMetrics().density;
        this.theme = AppTheme.of(this);
        this.createdDark = this.theme.dark;
        this.createdStyle = this.theme.style;
        getWindow().setBackgroundDrawable(new AuroraBackground(this.theme, true));
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackground(new AuroraBackground(this.theme, true));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(20), dp(24), dp(20), dp(16));
        frameLayout.addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
        setContentView(frameLayout);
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
        int i = 17;
        textView.setGravity(17);
        textView.setPadding(0, 0, 0, dp(3));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(this.theme.pillGlassFill);
        gradientDrawable.setStroke(dp(1), this.theme.pillGlassStroke);
        textView.setBackground(gradientDrawable);
        textView.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(38)));
        textView.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.BroadcastActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m25lambda$onCreate$0$idfnatyxmusemultiBroadcastActivity(view);
            }
        });
        linearLayout2.addView(textView);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = dp(14);
        linearLayout3.setLayoutParams(layoutParams);
        TextView textView2 = new TextView(this);
        textView2.setText(Lang.tr(this, "BROADCAST"));
        textView2.setTextColor(this.theme.textPrimary);
        textView2.setTextSize(18.0f);
        textView2.setTypeface(Typeface.create(Typeface.DEFAULT, 600, false));
        textView2.setLetterSpacing(0.16f);
        textView2.setSingleLine(true);
        linearLayout3.addView(textView2);
        TextView textView3 = new TextView(this);
        textView3.setText(Lang.tr(this, "SATU PESAN KE BANYAK AKUN"));
        textView3.setTextColor(this.theme.subtitle);
        textView3.setTextSize(10.5f);
        textView3.setTypeface(Typeface.DEFAULT_BOLD);
        textView3.setLetterSpacing(0.22f);
        textView3.setSingleLine(true);
        textView3.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.topMargin = dp(5);
        textView3.setLayoutParams(layoutParams2);
        linearLayout3.addView(textView3);
        linearLayout2.addView(linearLayout3);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(0);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = dp(10);
        linearLayout4.setLayoutParams(layoutParams3);
        String[][] strArrTemplates = templates();
        int i2 = 0;
        while (i2 < strArrTemplates.length) {
            final String str = strArrTemplates[i2][1];
            TextView textView4 = new TextView(this);
            textView4.setText(strArrTemplates[i2][0]);
            textView4.setTextColor(this.theme.textPrimary);
            textView4.setTextSize(12.5f);
            textView4.setTypeface(Typeface.DEFAULT_BOLD);
            textView4.setGravity(i);
            textView4.setSingleLine(true);
            textView4.setEllipsize(TextUtils.TruncateAt.END);
            textView4.setPadding(dp(8), 0, dp(8), 0);
            GradientDrawable gradientDrawable2 = new GradientDrawable();
            gradientDrawable2.setColor(this.theme.pillGlassFill);
            gradientDrawable2.setStroke(dp(1), this.theme.pillGlassStroke);
            gradientDrawable2.setCornerRadius(dp(100));
            textView4.setBackground(gradientDrawable2);
            LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, dp(34), 1.0f);
            if (i2 > 0) {
                layoutParams4.leftMargin = dp(8);
            }
            textView4.setLayoutParams(layoutParams4);
            textView4.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.BroadcastActivity$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m26lambda$onCreate$1$idfnatyxmusemultiBroadcastActivity(str, view);
                }
            });
            this.templateChips.add(textView4);
            linearLayout4.addView(textView4);
            i2++;
            i = 17;
        }
        this.messageInput = new EditText(this);
        this.messageInput.setHint(Lang.tr(this, "Tulis pesan broadcast…"));
        this.messageInput.setHintTextColor(this.theme.textFaint);
        this.messageInput.setTextSize(14.5f);
        this.messageInput.setTextColor(this.theme.textPrimary);
        this.messageInput.setInputType(147457);
        this.messageInput.setMinLines(1);
        this.messageInput.setGravity(8388659);
        this.messageInput.setPadding(dp(16), dp(12), dp(16), dp(12));
        this.messageInput.setVerticalScrollBarEnabled(false);
        this.messageInput.setBackground(CardDrawable.glass(this.theme, dp(18), dp(1)));
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, dp(FIELD_MIN_DP));
        layoutParams5.topMargin = dp(16);
        this.messageInput.setLayoutParams(layoutParams5);
        this.messageInput.addTextChangedListener(new TextWatcher() { // from class: id.fnatyx.musemulti.BroadcastActivity.2
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i3, int i4, int i5) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i3, int i4, int i5) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                BroadcastActivity.this.adjustFieldHeight();
                BroadcastActivity.this.updateSummary();
            }
        });
        this.messageInput.post(new Runnable() { // from class: id.fnatyx.musemulti.BroadcastActivity$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.adjustFieldHeight();
            }
        });
        linearLayout.addView(this.messageInput);
        linearLayout.addView(linearLayout4);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(0);
        linearLayout5.setGravity(16);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams6.topMargin = dp(18);
        linearLayout5.setLayoutParams(layoutParams6);
        TextView textView5 = new TextView(this);
        textView5.setText(Lang.tr(this, "Pilih akun tujuan"));
        textView5.setTextColor(this.theme.textPrimary);
        textView5.setTextSize(13.5f);
        textView5.setTypeface(Typeface.DEFAULT_BOLD);
        textView5.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout5.addView(textView5);
        this.counterText = new TextView(this);
        this.counterText.setTextColor(this.theme.textMuted);
        this.counterText.setTextSize(12.0f);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams7.rightMargin = dp(10);
        this.counterText.setLayoutParams(layoutParams7);
        linearLayout5.addView(this.counterText);
        this.selectAllSwitch = new SwitchView(this);
        this.selectAllSwitch.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(26)));
        this.selectAllSwitch.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.BroadcastActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m27lambda$onCreate$2$idfnatyxmusemultiBroadcastActivity(view);
            }
        });
        linearLayout5.addView(this.selectAllSwitch);
        linearLayout.addView(linearLayout5);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setHorizontalScrollBarEnabled(false);
        scrollView.setFillViewport(false);
        LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams8.topMargin = dp(12);
        scrollView.setLayoutParams(layoutParams8);
        this.slotList = new LinearLayout(this);
        this.slotList.setOrientation(1);
        scrollView.addView(this.slotList);
        linearLayout.addView(scrollView);
        this.sendButton = new TextView(this);
        this.sendButton.setTextColor(this.theme.pillSolidText);
        this.sendButton.setTextSize(15.0f);
        this.sendButton.setTypeface(Typeface.DEFAULT_BOLD);
        this.sendButton.setGravity(17);
        this.sendButton.setSingleLine(true);
        GradientDrawable gradientDrawable3 = new GradientDrawable();
        gradientDrawable3.setColor(this.theme.pillSolidBg);
        gradientDrawable3.setCornerRadius(dp(100));
        this.sendButton.setBackground(gradientDrawable3);
        this.sendButton.setElevation(dp(6));
        this.sendButton.setOutlineAmbientShadowColor(1073741824);
        this.sendButton.setOutlineSpotShadowColor(1073741824);
        LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(-1, dp(48));
        layoutParams9.topMargin = dp(12);
        this.sendButton.setLayoutParams(layoutParams9);
        this.sendButton.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.BroadcastActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m28lambda$onCreate$3$idfnatyxmusemultiBroadcastActivity(view);
            }
        });
        linearLayout.addView(this.sendButton);
        this.wakeButton = new TextView(this);
        this.wakeButton.setText(Lang.tr(this, "Bangunkan Semua"));
        this.wakeButton.setTextColor(this.theme.textPrimary);
        this.wakeButton.setTextSize(14.5f);
        this.wakeButton.setTypeface(Typeface.DEFAULT_BOLD);
        this.wakeButton.setGravity(17);
        this.wakeButton.setSingleLine(true);
        GradientDrawable gradientDrawable4 = new GradientDrawable();
        gradientDrawable4.setColor(this.theme.pillGlassFill);
        gradientDrawable4.setStroke(dp(1), this.theme.pillGlassStroke);
        gradientDrawable4.setCornerRadius(dp(100));
        this.wakeButton.setBackground(gradientDrawable4);
        LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(-1, dp(FIELD_MIN_DP));
        layoutParams10.topMargin = dp(10);
        this.wakeButton.setLayoutParams(layoutParams10);
        this.wakeButton.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.BroadcastActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m29lambda$onCreate$4$idfnatyxmusemultiBroadcastActivity(view);
            }
        });
        linearLayout.addView(this.wakeButton);
        this.noteText = new TextView(this);
        this.noteText.setText(Lang.tr(this, "Pesan dikirim sebagai chat baru di tiap akun, satu per satu"));
        this.noteText.setTextColor(this.theme.textFaint);
        this.noteText.setTextSize(11.0f);
        this.noteText.setGravity(17);
        LinearLayout.LayoutParams layoutParams11 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams11.topMargin = dp(10);
        this.noteText.setLayoutParams(layoutParams11);
        linearLayout.addView(this.noteText);
        this.sendingOverlay = new LinearLayout(this);
        this.sendingOverlay.setOrientation(1);
        this.sendingOverlay.setGravity(17);
        this.sendingOverlay.setBackground(new AuroraBackground(this.theme, true));
        this.sendingOverlay.setClickable(true);
        this.sendingOverlay.setFocusable(true);
        this.sendingOverlay.setVisibility(8);
        this.broadcastMark = new LoadingMark(this);
        LinearLayout.LayoutParams layoutParams12 = new LinearLayout.LayoutParams(dp(84), dp(84));
        layoutParams12.gravity = 1;
        this.broadcastMark.setLayoutParams(layoutParams12);
        this.broadcastMark.setVisibility(8);
        this.sendingOverlay.addView(this.broadcastMark);
        TextView textView6 = new TextView(this);
        textView6.setText(Lang.tr(this, "Mengirim…"));
        textView6.setTextColor(this.theme.textPrimary);
        textView6.setTextSize(19.0f);
        textView6.setTypeface(Typeface.DEFAULT_BOLD);
        textView6.setGravity(17);
        LinearLayout.LayoutParams layoutParams13 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams13.topMargin = dp(22);
        layoutParams13.gravity = 1;
        textView6.setLayoutParams(layoutParams13);
        this.sendingOverlay.addView(textView6);
        this.sendingProgress = new TextView(this);
        this.sendingProgress.setTextColor(this.theme.textMuted);
        this.sendingProgress.setTextSize(14.5f);
        this.sendingProgress.setGravity(17);
        LinearLayout.LayoutParams layoutParams14 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams14.topMargin = dp(8);
        layoutParams14.gravity = 1;
        this.sendingProgress.setLayoutParams(layoutParams14);
        this.sendingOverlay.addView(this.sendingProgress);
        frameLayout.addView(this.sendingOverlay, new FrameLayout.LayoutParams(-1, -1));
        this.resultOverlay = new LinearLayout(this);
        this.resultOverlay.setOrientation(1);
        this.resultOverlay.setGravity(17);
        this.resultOverlay.setBackground(new AuroraBackground(this.theme, true));
        this.resultOverlay.setPadding(dp(36), dp(24), dp(36), dp(24));
        this.resultOverlay.setClickable(true);
        this.resultOverlay.setFocusable(true);
        this.resultOverlay.setVisibility(8);
        this.resultOverlay.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.BroadcastActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m30lambda$onCreate$5$idfnatyxmusemultiBroadcastActivity(view);
            }
        });
        this.resultMark = new ResultMark(this);
        LinearLayout.LayoutParams layoutParams15 = new LinearLayout.LayoutParams(dp(96), dp(96));
        layoutParams15.gravity = 1;
        this.resultMark.setLayoutParams(layoutParams15);
        this.resultOverlay.addView(this.resultMark);
        this.resultTitle = new TextView(this);
        this.resultTitle.setTextColor(this.theme.textPrimary);
        this.resultTitle.setTextSize(20.0f);
        this.resultTitle.setTypeface(Typeface.DEFAULT_BOLD);
        this.resultTitle.setGravity(17);
        LinearLayout.LayoutParams layoutParams16 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams16.topMargin = dp(24);
        layoutParams16.gravity = 1;
        this.resultTitle.setLayoutParams(layoutParams16);
        this.resultOverlay.addView(this.resultTitle);
        this.resultDetail = new TextView(this);
        this.resultDetail.setTextColor(this.theme.textMuted);
        this.resultDetail.setTextSize(14.5f);
        this.resultDetail.setGravity(17);
        this.resultDetail.setLineSpacing(0.0f, 1.25f);
        LinearLayout.LayoutParams layoutParams17 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams17.topMargin = dp(10);
        layoutParams17.gravity = 1;
        this.resultDetail.setLayoutParams(layoutParams17);
        this.resultOverlay.addView(this.resultDetail);
        TextView textView7 = new TextView(this);
        textView7.setText(Lang.tr(this, "Ketuk untuk tutup"));
        textView7.setTextColor(this.theme.textFaint);
        textView7.setTextSize(11.5f);
        textView7.setGravity(17);
        LinearLayout.LayoutParams layoutParams18 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams18.topMargin = dp(26);
        layoutParams18.gravity = 1;
        textView7.setLayoutParams(layoutParams18);
        this.resultOverlay.addView(textView7);
        frameLayout.addView(this.resultOverlay, new FrameLayout.LayoutParams(-1, -1));
        buildSlotRows();
        updateSummary();
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$id-fnatyx-musemulti-BroadcastActivity, reason: not valid java name */
    /* synthetic */ void m25lambda$onCreate$0$idfnatyxmusemultiBroadcastActivity(View view) {
        finish();
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$id-fnatyx-musemulti-BroadcastActivity, reason: not valid java name */
    /* synthetic */ void m26lambda$onCreate$1$idfnatyxmusemultiBroadcastActivity(String str, View view) {
        if (this.sending) {
            return;
        }
        this.messageInput.setText(str);
        this.messageInput.setSelection(str.length());
    }

    /* JADX INFO: renamed from: lambda$onCreate$2$id-fnatyx-musemulti-BroadcastActivity, reason: not valid java name */
    /* synthetic */ void m27lambda$onCreate$2$idfnatyxmusemultiBroadcastActivity(View view) {
        if (this.sending || this.listedCount == 0) {
            return;
        }
        boolean z = !allSelected();
        Iterator<CheckView> it = this.slotChecks.values().iterator();
        while (it.hasNext()) {
            it.next().setChecked(z);
        }
        updateSummary();
    }

    /* JADX INFO: renamed from: lambda$onCreate$3$id-fnatyx-musemulti-BroadcastActivity, reason: not valid java name */
    /* synthetic */ void m28lambda$onCreate$3$idfnatyxmusemultiBroadcastActivity(View view) {
        startSend();
    }

    /* JADX INFO: renamed from: lambda$onCreate$4$id-fnatyx-musemulti-BroadcastActivity, reason: not valid java name */
    /* synthetic */ void m29lambda$onCreate$4$idfnatyxmusemultiBroadcastActivity(View view) {
        startWake();
    }

    /* JADX INFO: renamed from: lambda$onCreate$5$id-fnatyx-musemulti-BroadcastActivity, reason: not valid java name */
    /* synthetic */ void m30lambda$onCreate$5$idfnatyxmusemultiBroadcastActivity(View view) {
        hideResultOverlay();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void adjustFieldHeight() {
        if (this.messageInput == null) {
            return;
        }
        Layout layout = this.messageInput.getLayout();
        int i = 1;
        int lineCount = layout != null ? layout.getLineCount() : 1;
        if (lineCount >= 1) {
            i = lineCount;
        }
        int iMax = Math.max(dp(FIELD_MIN_DP), Math.min(dp(FIELD_MAX_DP), this.messageInput.getPaddingTop() + this.messageInput.getPaddingBottom() + (i * this.messageInput.getLineHeight())));
        ViewGroup.LayoutParams layoutParams = this.messageInput.getLayoutParams();
        if (layoutParams != null && layoutParams.height != iMax) {
            layoutParams.height = iMax;
            this.messageInput.setLayoutParams(layoutParams);
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        AppTheme appThemeOf = AppTheme.of(this);
        if (appThemeOf.dark != this.createdDark || appThemeOf.style != this.createdStyle) {
            recreate();
            return;
        }
        syncFromService();
        if (!this.sending) {
            buildSlotRows();
            updateSummary();
        }
        this.handler.removeCallbacks(this.stateTick);
        this.handler.post(this.stateTick);
    }

    @Override // android.app.Activity
    protected void onPause() {
        this.handler.removeCallbacks(this.stateTick);
        super.onPause();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        this.handler.removeCallbacks(this.stateTick);
        this.handler.removeCallbacks(this.dismissResult);
        super.onDestroy();
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.resultOverlay != null && this.resultOverlay.getVisibility() == 0) {
            hideResultOverlay();
        } else {
            super.onBackPressed();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void syncFromService() {
        BroadcastService.Snapshot snapshot = BroadcastService.snapshot(this);
        boolean z = false;
        if (snapshot.running) {
            this.sending = true;
            this.okCount = snapshot.ok;
            this.totalSelected = snapshot.total;
            setInputsEnabled(false);
            this.sendButton.setText(Lang.tr(this, "Mengirim…"));
            updateSendingProgress();
            this.handler.removeCallbacks(this.dismissResult);
            this.resultOverlay.setVisibility(8);
            this.resultShowingJob = 0L;
            this.sendingOverlay.setVisibility(0);
            this.broadcastMark.setVisibility(0);
            return;
        }
        boolean z2 = this.sending;
        this.sending = false;
        this.broadcastMark.setVisibility(8);
        this.sendingOverlay.setVisibility(8);
        if (snapshot.jobId != 0 && !snapshot.result.isEmpty() && this.prefs.getLong("broadcast_shown_job", 0L) != snapshot.jobId) {
            z = true;
        }
        if (z2 || z) {
            if (!snapshot.result.isEmpty()) {
                this.noteText.setText(Lang.tr(this, snapshot.result));
            }
            setInputsEnabled(true);
            updateSummary();
            if (!snapshot.result.isEmpty() && this.resultShowingJob != snapshot.jobId) {
                this.prefs.edit().putLong("broadcast_shown_job", snapshot.jobId).apply();
                showResultOverlay(snapshot);
            }
        }
    }

    private void showResultOverlay(BroadcastService.Snapshot snapshot) {
        String str;
        String str2;
        this.resultShowingJob = snapshot.jobId;
        int i = 1;
        boolean z = snapshot.fail == 0 && snapshot.ok > 0;
        boolean z2 = snapshot.ok > 0 && snapshot.fail > 0;
        ResultMark resultMark = this.resultMark;
        if (z) {
            i = 0;
        } else if (!z2) {
            i = 2;
        }
        resultMark.setMode(i);
        String strTrim = snapshot.failures == null ? "" : snapshot.failures.trim();
        if (z) {
            TextView textView = this.resultTitle;
            if (snapshot.wake) {
                str2 = "Semua akun dibangunkan";
            } else {
                str2 = "Semua pesan terkirim";
            }
            textView.setText(Lang.tr(this, str2));
            this.resultDetail.setText(Lang.tr(this, snapshot.total + " dari " + snapshot.total + " akun menerima pesan."));
        } else if (z2) {
            this.resultTitle.setText(Lang.tr(this, "Sebagian terkirim"));
            this.resultDetail.setText(Lang.tr(this, snapshot.ok + " terkirim, " + snapshot.fail + " gagal dari " + snapshot.total + " akun." + (strTrim.isEmpty() ? "" : "\n" + strTrim)));
        } else {
            TextView textView2 = this.resultTitle;
            if (snapshot.wake) {
                str = "Gagal membangunkan akun";
            } else {
                str = "Pesan gagal terkirim";
            }
            textView2.setText(Lang.tr(this, str));
            this.resultDetail.setText(Lang.tr(this, "0 terkirim, " + snapshot.fail + " gagal dari " + snapshot.total + " akun." + (strTrim.isEmpty() ? "" : "\n" + strTrim)));
        }
        this.resultOverlay.setAlpha(0.0f);
        this.resultOverlay.setVisibility(0);
        this.resultOverlay.animate().alpha(1.0f).setDuration(220L).start();
        this.resultMark.play();
        this.handler.removeCallbacks(this.dismissResult);
        this.handler.postDelayed(this.dismissResult, z ? 2800L : 5000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideResultOverlay() {
        this.handler.removeCallbacks(this.dismissResult);
        if (this.resultOverlay == null || this.resultOverlay.getVisibility() != 0) {
            return;
        }
        this.resultShowingJob = 0L;
        this.resultOverlay.animate().alpha(0.0f).setDuration(200L).withEndAction(new Runnable() { // from class: id.fnatyx.musemulti.BroadcastActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m24lambda$hideResultOverlay$6$idfnatyxmusemultiBroadcastActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$hideResultOverlay$6$id-fnatyx-musemulti-BroadcastActivity, reason: not valid java name */
    /* synthetic */ void m24lambda$hideResultOverlay$6$idfnatyxmusemultiBroadcastActivity() {
        this.resultOverlay.setVisibility(8);
        this.resultOverlay.setAlpha(1.0f);
    }

    private void buildSlotRows() {
        Bitmap bitmapDecodeFile;
        this.slotList.removeAllViews();
        this.slotChecks.clear();
        this.rowStatus.clear();
        this.listedCount = 0;
        int i = 0;
        boolean z = true;
        while (i < ACCOUNTS.length) {
            i++;
            if (SlotStore.isLinked(this, i)) {
                this.listedCount++;
                LinearLayout linearLayout = new LinearLayout(this);
                linearLayout.setOrientation(0);
                linearLayout.setGravity(16);
                linearLayout.setPadding(dp(14), 0, dp(14), 0);
                linearLayout.setBackground(CardDrawable.glass(this.theme, dp(18), dp(1)));
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(56));
                if (!z) {
                    layoutParams.topMargin = dp(8);
                }
                linearLayout.setLayoutParams(layoutParams);
                ImageView imageView = new ImageView(this);
                int iDp = dp(36);
                imageView.setLayoutParams(new LinearLayout.LayoutParams(iDp, iDp));
                File fileDisplayAvatarFile = SlotStore.displayAvatarFile(this, i);
                if (fileDisplayAvatarFile == null) {
                    bitmapDecodeFile = null;
                } else {
                    bitmapDecodeFile = BitmapFactory.decodeFile(fileDisplayAvatarFile.getAbsolutePath());
                }
                if (bitmapDecodeFile != null) {
                    imageView.setImageBitmap(circleBitmap(bitmapDecodeFile, iDp));
                } else {
                    imageView.setImageDrawable(new PlaceholderDrawable(iDp, this.theme.dark));
                }
                linearLayout.addView(imageView);
                LinearLayout linearLayout2 = new LinearLayout(this);
                linearLayout2.setOrientation(1);
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
                layoutParams2.leftMargin = dp(12);
                linearLayout2.setLayoutParams(layoutParams2);
                TextView textView = new TextView(this);
                textView.setText(slotName(i));
                textView.setTextColor(this.theme.textPrimary);
                textView.setTextSize(14.5f);
                textView.setTypeface(Typeface.DEFAULT_BOLD);
                textView.setSingleLine(true);
                textView.setEllipsize(TextUtils.TruncateAt.END);
                linearLayout2.addView(textView);
                TextView textView2 = new TextView(this);
                textView2.setText(Lang.tr(this, "Siap kirim"));
                textView2.setTextColor(this.theme.green);
                textView2.setTextSize(11.0f);
                textView2.setSingleLine(true);
                textView2.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
                layoutParams3.topMargin = dp(1);
                textView2.setLayoutParams(layoutParams3);
                linearLayout2.addView(textView2);
                this.rowStatus.put(Integer.valueOf(i), textView2);
                linearLayout.addView(linearLayout2);
                final CheckView checkView = new CheckView(this);
                checkView.setLayoutParams(new LinearLayout.LayoutParams(dp(22), dp(22)));
                checkView.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.BroadcastActivity$$ExternalSyntheticLambda8
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        this.f$0.m22lambda$buildSlotRows$7$idfnatyxmusemultiBroadcastActivity(checkView, view);
                    }
                });
                this.slotChecks.put(Integer.valueOf(i), checkView);
                linearLayout.addView(checkView);
                linearLayout.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.BroadcastActivity$$ExternalSyntheticLambda9
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        this.f$0.m23lambda$buildSlotRows$8$idfnatyxmusemultiBroadcastActivity(checkView, view);
                    }
                });
                this.slotList.addView(linearLayout);
                z = false;
            }
        }
        if (this.listedCount == 0) {
            TextView textView3 = new TextView(this);
            textView3.setText(Lang.tr(this, "Belum ada akun yang masuk"));
            textView3.setTextColor(this.theme.textMuted);
            textView3.setTextSize(13.0f);
            textView3.setGravity(17);
            textView3.setPadding(0, dp(28), 0, dp(28));
            this.slotList.addView(textView3);
        }
    }

    /* JADX INFO: renamed from: lambda$buildSlotRows$7$id-fnatyx-musemulti-BroadcastActivity, reason: not valid java name */
    /* synthetic */ void m22lambda$buildSlotRows$7$idfnatyxmusemultiBroadcastActivity(CheckView checkView, View view) {
        if (!this.sending) {
            checkView.setChecked(!checkView.isChecked());
            updateSummary();
        }
    }

    /* JADX INFO: renamed from: lambda$buildSlotRows$8$id-fnatyx-musemulti-BroadcastActivity, reason: not valid java name */
    /* synthetic */ void m23lambda$buildSlotRows$8$idfnatyxmusemultiBroadcastActivity(CheckView checkView, View view) {
        if (!this.sending) {
            checkView.setChecked(!checkView.isChecked());
            updateSummary();
        }
    }

    private String slotName(int i) {
        return Lang.slotDisplay(this, this.prefs.getString("name_" + i, null), i);
    }

    private boolean allSelected() {
        if (this.slotChecks.isEmpty()) {
            return false;
        }
        Iterator<CheckView> it = this.slotChecks.values().iterator();
        while (it.hasNext()) {
            if (!it.next().isChecked()) {
                return false;
            }
        }
        return true;
    }

    private List<Integer> selectedSlots() {
        ArrayList arrayList = new ArrayList();
        for (int i = 1; i <= ACCOUNTS.length; i++) {
            CheckView checkView = this.slotChecks.get(Integer.valueOf(i));
            if (checkView != null && checkView.isChecked()) {
                arrayList.add(Integer.valueOf(i));
            }
        }
        return arrayList;
    }

    private List<Integer> listedSlots() {
        ArrayList arrayList = new ArrayList();
        for (int i = 1; i <= ACCOUNTS.length; i++) {
            if (this.slotChecks.containsKey(Integer.valueOf(i))) {
                arrayList.add(Integer.valueOf(i));
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSummary() {
        if (this.sending) {
            return;
        }
        int size = selectedSlots().size();
        this.counterText.setText(Lang.tr(this, size + " dipilih"));
        this.selectAllSwitch.setOn(this.listedCount > 0 && size == this.listedCount);
        this.selectAllSwitch.setEnabled(this.listedCount > 0);
        this.sendButton.setText(Lang.tr(this, size > 0 ? "Kirim ke " + size + " akun" : "Kirim"));
        boolean z = this.listedCount > 0 && hasMessage();
        this.sendButton.setEnabled(z);
        this.sendButton.setAlpha(z ? 1.0f : 0.55f);
        boolean z2 = this.listedCount > 0;
        this.wakeButton.setEnabled(z2);
        this.wakeButton.setAlpha(z2 ? 1.0f : 0.55f);
    }

    private void setInputsEnabled(boolean z) {
        this.messageInput.setEnabled(z);
        Iterator<TextView> it = this.templateChips.iterator();
        while (it.hasNext()) {
            it.next().setEnabled(z);
        }
        this.selectAllSwitch.setEnabled(z && this.listedCount > 0);
        boolean z2 = z && this.listedCount > 0 && hasMessage();
        this.sendButton.setEnabled(z2);
        this.sendButton.setAlpha(z2 ? 1.0f : 0.55f);
        this.wakeButton.setEnabled(z && this.listedCount > 0);
        this.wakeButton.setAlpha((!z || this.listedCount <= 0) ? 0.55f : 1.0f);
    }

    private boolean hasMessage() {
        return (this.messageInput == null || this.messageInput.getText().toString().trim().isEmpty()) ? false : true;
    }

    private void startSend() {
        if (this.sending) {
            return;
        }
        String strTrim = this.messageInput.getText().toString().trim();
        if (strTrim.isEmpty()) {
            Toast.makeText(this, Lang.tr(this, "Tulis pesan dulu"), 0).show();
            return;
        }
        List<Integer> listSelectedSlots = selectedSlots();
        if (listSelectedSlots.isEmpty()) {
            Toast.makeText(this, Lang.tr(this, "Pilih minimal satu akun"), 0).show();
        } else {
            startRun(strTrim, listSelectedSlots, false);
        }
    }

    private void startWake() {
        if (this.sending) {
            return;
        }
        List<Integer> listListedSlots = listedSlots();
        if (listListedSlots.isEmpty()) {
            Toast.makeText(this, Lang.tr(this, "Belum ada akun yang masuk"), 0).show();
        } else {
            startRun(wakeMessage(), listListedSlots, true);
        }
    }

    private void startRun(String str, List<Integer> list, boolean z) {
        if (str == null || str.trim().isEmpty() || list == null || list.isEmpty()) {
            return;
        }
        this.sending = true;
        this.okCount = 0;
        this.totalSelected = list.size();
        setInputsEnabled(false);
        this.sendButton.setText(Lang.tr(this, "Mengirim…"));
        updateSendingProgress();
        this.sendingOverlay.setVisibility(0);
        this.broadcastMark.setVisibility(0);
        if (!BroadcastService.start(this, str, list, z)) {
            syncFromService();
        }
    }

    private void updateSendingProgress() {
        this.sendingProgress.setText(Lang.tr(this, this.okCount + " dari " + this.totalSelected + " terkirim"));
    }

    private Bitmap circleBitmap(Bitmap bitmap, int i) {
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(i, i, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Paint paint = new Paint(1);
        paint.setColor(this.theme.avatarRing);
        float f = i / 2.0f;
        canvas.drawCircle(f, f, f, paint);
        int iMax = i - (Math.max(2, i / 28) * 2);
        float f2 = iMax;
        float fMax = Math.max(f2 / bitmap.getWidth(), f2 / bitmap.getHeight());
        int iRound = Math.round(bitmap.getWidth() * fMax);
        int iRound2 = Math.round(bitmap.getHeight() * fMax);
        Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmap, iRound, iRound2, true);
        int iMax2 = Math.max(0, (iRound - iMax) / 2);
        int iMax3 = Math.max(0, (iRound2 - iMax) / 2);
        paint.setShader(new BitmapShader(Bitmap.createBitmap(bitmapCreateScaledBitmap, iMax2, iMax3, Math.min(iMax, iRound - iMax2), Math.min(iMax, iRound2 - iMax3)), Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        paint.setAlpha(255);
        canvas.drawCircle(f, f, f2 / 2.0f, paint);
        return bitmapCreateBitmap;
    }

    private int dp(int i) {
        return Math.round(i * this.density);
    }

    private int dpF(float f) {
        return Math.round(f * this.density);
    }

    /* JADX INFO: Access modifiers changed from: private */
    class ResultMark extends View {
        static final int MODE_FAIL = 2;
        static final int MODE_OK = 0;
        static final int MODE_PARTIAL = 1;
        private ValueAnimator animator;
        private int mode;
        private final Paint paint;
        private float progress;

        ResultMark(Context context) {
            super(context);
            this.paint = new Paint(MODE_PARTIAL);
            this.mode = MODE_OK;
        }

        void setMode(int i) {
            this.mode = i;
            this.progress = 0.0f;
            invalidate();
        }

        void play() {
            if (this.animator != null) {
                this.animator.cancel();
            }
            this.progress = 0.0f;
            this.animator = ValueAnimator.ofFloat(0.0f, 1.0f);
            this.animator.setDuration(650L);
            this.animator.setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f));
            this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: id.fnatyx.musemulti.BroadcastActivity$ResultMark$$ExternalSyntheticLambda0
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.m31lambda$play$0$idfnatyxmusemultiBroadcastActivity$ResultMark(valueAnimator);
                }
            });
            this.animator.start();
        }

        /* JADX INFO: renamed from: lambda$play$0$id-fnatyx-musemulti-BroadcastActivity$ResultMark, reason: not valid java name */
        /* synthetic */ void m31lambda$play$0$idfnatyxmusemultiBroadcastActivity$ResultMark(ValueAnimator valueAnimator) {
            this.progress = ((Float) valueAnimator.getAnimatedValue()).floatValue();
            invalidate();
        }

        @Override // android.view.View
        protected void onDetachedFromWindow() {
            if (this.animator != null) {
                this.animator.cancel();
                this.animator = null;
            }
            super.onDetachedFromWindow();
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            int i;
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width <= 0.0f || height <= 0.0f) {
                return;
            }
            float f = width / 2.0f;
            float f2 = height / 2.0f;
            float fMin = Math.min(width, height) / 2.0f;
            if (this.mode == 0) {
                i = BroadcastActivity.this.theme.green;
            } else {
                i = this.mode == MODE_PARTIAL ? BroadcastActivity.this.theme.amber : BroadcastActivity.this.theme.red;
            }
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(i);
            this.paint.setAlpha((int) (this.progress * 34.0f));
            canvas.drawCircle(f, f2, 0.92f * fMin, this.paint);
            float f3 = fMin * 0.075f;
            float fMax = Math.max(3.0f, f3);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(fMax);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setStrokeJoin(Paint.Join.ROUND);
            this.paint.setColor(i);
            this.paint.setAlpha(255);
            canvas.drawArc(new RectF((f - fMin) + fMax, (f2 - fMin) + fMax, (f + fMin) - fMax, (f2 + fMin) - fMax), -90.0f, this.progress * 360.0f, false, this.paint);
            float fMax2 = Math.max(0.0f, Math.min(1.0f, (this.progress - 0.35f) / 0.65f));
            if (fMax2 <= 0.0f) {
                return;
            }
            this.paint.setStrokeWidth(Math.max(3.5f, 0.1f * fMin));
            if (this.mode != 0) {
                if (this.mode == MODE_PARTIAL) {
                    float f4 = f2 - (0.44f * fMin);
                    canvas.drawLine(f, f4, f, f4 + ((((0.14f * fMin) + f2) - f4) * fMax2), this.paint);
                    if (fMax2 > 0.75f) {
                        this.paint.setStyle(Paint.Style.FILL);
                        canvas.drawCircle(f, f2 + (fMin * 0.4f), Math.max(3.0f, f3), this.paint);
                        return;
                    }
                    return;
                }
                float f5 = fMin * 0.34f;
                if (fMax2 < 0.5f) {
                    float f6 = f - f5;
                    float f7 = f2 - f5;
                    float f8 = f5 * 2.0f * (fMax2 / 0.5f);
                    canvas.drawLine(f6, f7, f6 + f8, f7 + f8, this.paint);
                    return;
                }
                float f9 = f - f5;
                float f10 = f2 - f5;
                float f11 = f + f5;
                canvas.drawLine(f9, f10, f11, f2 + f5, this.paint);
                float f12 = f5 * 2.0f * ((fMax2 - 0.5f) / 0.5f);
                canvas.drawLine(f11, f10, f11 - f12, f10 + f12, this.paint);
                return;
            }
            float f13 = f - (0.42f * fMin);
            float f14 = f2 + (0.02f * fMin);
            float f15 = f - (0.13f * fMin);
            float f16 = f2 + (0.32f * fMin);
            float f17 = f + (0.46f * fMin);
            float f18 = f2 - (fMin * 0.34f);
            if (fMax2 < 0.4f) {
                float f19 = fMax2 / 0.4f;
                canvas.drawLine(f13, f14, f13 + ((f15 - f13) * f19), f14 + ((f16 - f14) * f19), this.paint);
            } else {
                float f20 = (fMax2 - 0.4f) / 0.6f;
                canvas.drawLine(f13, f14, f15, f16, this.paint);
                canvas.drawLine(f15, f16, f15 + ((f17 - f15) * f20), f16 + ((f18 - f16) * f20), this.paint);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    class CheckView extends View {
        private boolean checked;
        private final Paint paint;

        CheckView(Context context) {
            super(context);
            this.paint = new Paint(1);
        }

        boolean isChecked() {
            return this.checked;
        }

        void setChecked(boolean z) {
            if (this.checked != z) {
                this.checked = z;
                invalidate();
            }
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            float f = height * 0.32f;
            if (!this.checked) {
                this.paint.setStyle(Paint.Style.FILL);
                this.paint.setColor(BroadcastActivity.this.theme.cardBg);
                canvas.drawRoundRect(0.0f, 0.0f, width, height, f, f, this.paint);
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setColor(BroadcastActivity.this.theme.checkOffStroke);
                this.paint.setStrokeWidth(Math.max(1.5f, 0.07f * height));
                float strokeWidth = this.paint.getStrokeWidth() / 2.0f;
                canvas.drawRoundRect(strokeWidth, strokeWidth, width - strokeWidth, height - strokeWidth, f, f, this.paint);
                return;
            }
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(BroadcastActivity.this.theme.accent);
            canvas.drawRoundRect(0.0f, 0.0f, width, height, f, f, this.paint);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setColor(BroadcastActivity.this.theme.onAccent);
            this.paint.setStrokeWidth(Math.max(2.0f, 0.1f * height));
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setStrokeJoin(Paint.Join.ROUND);
            Path path = new Path();
            path.moveTo(0.27f * width, 0.53f * height);
            path.lineTo(0.43f * width, 0.69f * height);
            path.lineTo(width * 0.74f, height * 0.33f);
            canvas.drawPath(path, this.paint);
        }
    }

    private class SwitchView extends View {
        private boolean on;
        private final Paint paint;

        SwitchView(Context context) {
            super(context);
            this.paint = new Paint(1);
        }

        void setOn(boolean z) {
            if (this.on != z) {
                this.on = z;
                invalidate();
            }
        }

        boolean isOn() {
            return this.on;
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(this.on ? BroadcastActivity.this.theme.accent : BroadcastActivity.this.theme.switchOff);
            if (!isEnabled()) {
                this.paint.setAlpha(BroadcastActivity.FIELD_MAX_DP);
            }
            float f = height / 2.0f;
            canvas.drawRoundRect(0.0f, 0.0f, width, height, f, f, this.paint);
            this.paint.setAlpha(255);
            float fDpF = height - dpF(6.0f);
            float fDpF2 = this.on ? (width - fDpF) - dpF(3.0f) : dpF(3.0f);
            this.paint.setColor(-1);
            float f2 = fDpF / 2.0f;
            canvas.drawCircle(fDpF2 + f2, f, f2, this.paint);
        }

        private float dpF(float f) {
            return f * getResources().getDisplayMetrics().density;
        }
    }
}
