package id.fnatyx.musemulti;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
final class MonitorTab implements TabPage {
    private static final Class<?>[] ACCOUNTS = {Acc1Activity.class, Acc2Activity.class, Acc3Activity.class, Acc4Activity.class, Acc5Activity.class, Acc6Activity.class, Acc7Activity.class, Acc8Activity.class, Acc9Activity.class, Acc10Activity.class};
    private static final String PREFS = "slot_names";
    static final int REQ_ACC_NOTIFY = 1859;
    private static final int SLOT_COUNT = 10;
    private final LinearLayout cardList;
    private final float density;
    private final Activity host;
    private boolean pendingAccNotify;
    private final FrameLayout root;
    private final AppTheme theme;

    MonitorTab(Activity activity, AppTheme appTheme, float f) {
        this.host = activity;
        this.theme = appTheme;
        this.density = f;
        this.root = new FrameLayout(activity);
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView = new TextView(activity);
        textView.setText(Lang.tr(activity, "MONITOR"));
        textView.setTextColor(appTheme.textPrimary);
        textView.setTextSize(18.0f);
        textView.setTypeface(Typeface.create(Typeface.DEFAULT, 600, false));
        textView.setLetterSpacing(0.16f);
        textView.setSingleLine(true);
        linearLayout2.addView(textView);
        TextView textView2 = new TextView(activity);
        textView2.setText(Lang.tr(activity, "AKUN TERTAUT DI PERANGKAT INI"));
        textView2.setTextColor(appTheme.subtitle);
        textView2.setTextSize(10.5f);
        textView2.setTypeface(Typeface.DEFAULT_BOLD);
        textView2.setLetterSpacing(0.22f);
        textView2.setSingleLine(true);
        textView2.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.topMargin = dp(5);
        textView2.setLayoutParams(layoutParams);
        linearLayout2.addView(textView2);
        linearLayout.addView(linearLayout2);
        ScrollView scrollView = new ScrollView(activity);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setHorizontalScrollBarEnabled(false);
        GlassEdge.scrollFade(scrollView, f);
        scrollView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        this.cardList = new LinearLayout(activity);
        this.cardList.setOrientation(1);
        this.cardList.setPadding(dp(20), dp(108), dp(20), dp(112));
        scrollView.addView(this.cardList);
        this.root.addView(scrollView);
        linearLayout.setPadding(dp(20), dp(24), dp(20), dp(26));
        linearLayout.setBackground(GlassEdge.headerScrim(appTheme));
        linearLayout.setClickable(false);
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-1, -2);
        layoutParams2.gravity = 48;
        linearLayout.setLayoutParams(layoutParams2);
        this.root.addView(linearLayout);
    }

    @Override // id.fnatyx.musemulti.TabPage
    public View view() {
        return this.root;
    }

    @Override // id.fnatyx.musemulti.TabPage
    public void onShow() {
        buildList();
    }

    @Override // id.fnatyx.musemulti.TabPage
    public void onHide() {
    }

    private void buildList() {
        this.cardList.removeAllViews();
        this.cardList.addView(buildStatsCard());
        View viewBuildNotifyCard = buildNotifyCard();
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(12);
        viewBuildNotifyCard.setLayoutParams(layoutParams);
        this.cardList.addView(viewBuildNotifyCard);
        View viewBuildDownloadLogCard = buildDownloadLogCard();
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(12);
        viewBuildDownloadLogCard.setLayoutParams(layoutParams2);
        this.cardList.addView(viewBuildDownloadLogCard);
        Iterator<Integer> it = SlotStore.linkedSlots(this.host, SLOT_COUNT).iterator();
        boolean z = false;
        while (it.hasNext()) {
            View viewBuildCard = buildCard(it.next().intValue());
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams3.topMargin = dp(12);
            viewBuildCard.setLayoutParams(layoutParams3);
            this.cardList.addView(viewBuildCard);
            z = true;
        }
        if (!z) {
            TextView textView = new TextView(this.host);
            textView.setText(Lang.tr(this.host, "Belum ada akun tertaut. Tambahkan akun dulu dari halaman utama."));
            textView.setTextColor(this.theme.textMuted);
            textView.setTextSize(13.5f);
            textView.setGravity(17);
            textView.setPadding(dp(24), dp(64), dp(24), dp(64));
            this.cardList.addView(textView);
        }
    }

    private View buildNotifyCard() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(16), dp(14), dp(16), dp(14));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(20), dp(1)));
        LinearLayout linearLayout2 = new LinearLayout(this.host);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, "Notifikasi pesan akun"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(15.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        linearLayout2.addView(textView);
        TextView textView2 = new TextView(this.host);
        textView2.setText(Lang.tr(this.host, "Suara bawaan HP saat ada pesan baru di akun yang tabnya sedang hangat"));
        textView2.setTextColor(this.theme.textMuted);
        textView2.setTextSize(12.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(2);
        textView2.setLayoutParams(layoutParams);
        linearLayout2.addView(textView2);
        linearLayout.addView(linearLayout2);
        Switch r1 = new Switch(this.host);
        this.theme.styleNotificationSwitch(r1);
        r1.setChecked(SlotStore.accNotifyEnabled(this.host));
        r1.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        r1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: id.fnatyx.musemulti.MonitorTab$$ExternalSyntheticLambda0
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.m73lambda$buildNotifyCard$0$idfnatyxmusemultiMonitorTab(compoundButton, z);
            }
        });
        linearLayout.addView(r1);
        return linearLayout;
    }

    /* JADX INFO: renamed from: lambda$buildNotifyCard$0$id-fnatyx-musemulti-MonitorTab, reason: not valid java name */
    /* synthetic */ void m73lambda$buildNotifyCard$0$idfnatyxmusemultiMonitorTab(CompoundButton compoundButton, boolean z) {
        if (z) {
            enableAccNotify();
        } else {
            SlotStore.setAccNotifyEnabled(this.host, false);
        }
    }

    private View buildDownloadLogCard() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(16), dp(14), dp(16), dp(14));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(20), dp(1)));
        LinearLayout linearLayout2 = new LinearLayout(this.host);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, "Log Unduhan"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(15.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        linearLayout2.addView(textView);
        TextView textView2 = new TextView(this.host);
        textView2.setText(Lang.tr(this.host, "Riwayat unduhan dari semua akun, lengkap dengan sebab gagalnya"));
        textView2.setTextColor(this.theme.textMuted);
        textView2.setTextSize(12.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(2);
        textView2.setLayoutParams(layoutParams);
        linearLayout2.addView(textView2);
        linearLayout.addView(linearLayout2);
        TextView textView3 = new TextView(this.host);
        textView3.setText("›");
        textView3.setTextColor(this.theme.textMuted);
        textView3.setTextSize(22.0f);
        textView3.setGravity(17);
        textView3.setPadding(dp(6), 0, 0, dp(3));
        linearLayout.addView(textView3);
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.MonitorTab$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m72lambda$buildDownloadLogCard$1$idfnatyxmusemultiMonitorTab(view);
            }
        });
        return linearLayout;
    }

    /* JADX INFO: renamed from: lambda$buildDownloadLogCard$1$id-fnatyx-musemulti-MonitorTab, reason: not valid java name */
    /* synthetic */ void m72lambda$buildDownloadLogCard$1$idfnatyxmusemultiMonitorTab(View view) {
        this.host.startActivity(new Intent(this.host, (Class<?>) DownloadLogActivity.class));
        NavAnim.push(this.host);
    }

    private void enableAccNotify() {
        if (Build.VERSION.SDK_INT >= 33 && this.host.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            this.pendingAccNotify = true;
            this.host.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_ACC_NOTIFY);
        } else {
            applyAccNotifyOn();
        }
    }

    private void applyAccNotifyOn() {
        SlotStore.setAccNotifyEnabled(this.host, true);
        SlotStore.clearAccBaselines(this.host, SLOT_COUNT);
    }

    void onAccNotifyPermissionResult(int[] iArr) {
        if (!this.pendingAccNotify) {
            return;
        }
        this.pendingAccNotify = false;
        if (iArr.length > 0 && iArr[0] == 0) {
            applyAccNotifyOn();
        } else {
            Toast.makeText(this.host, Lang.tr(this.host, "Izin notifikasi ditolak, notifikasi akun tetap mati"), 0).show();
        }
        buildList();
    }

    private View buildStatsCard() {
        int i;
        int size = SlotStore.linkedSlots(this.host, SLOT_COUNT).size();
        int i2 = 0;
        int i3 = 1;
        int i4 = 0;
        for (int i5 = 1; i5 <= SLOT_COUNT; i5++) {
            if (SlotStore.hasAccount(this.host, i5)) {
                i4++;
            }
        }
        int size2 = SlotStore.warmSlots(this.host, SLOT_COUNT).size();
        int i6 = SlotStore.totalOpens(this.host, SLOT_COUNT);
        int[] iArrOpensLast7Days = SlotStore.opensLast7Days(this.host);
        int i7 = 0;
        for (int i8 : iArrOpensLast7Days) {
            i7 += i8;
        }
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(16), dp(14), dp(16), dp(14));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(20), dp(1)));
        LinearLayout linearLayout2 = new LinearLayout(this.host);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, "Ringkasan Sesi"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(15.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(textView);
        TextView textView2 = new TextView(this.host);
        textView2.setText(Lang.tr(this.host, i7 + " sesi minggu ini"));
        textView2.setTextColor(this.theme.textMuted);
        textView2.setTextSize(11.0f);
        textView2.setTypeface(Typeface.DEFAULT_BOLD);
        textView2.setPadding(dp(SLOT_COUNT), dp(4), dp(SLOT_COUNT), dp(4));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setCornerRadius(dp(12));
        gradientDrawable.setColor(this.theme.pillGlassFill);
        gradientDrawable.setStroke(dp(1), this.theme.pillGlassStroke);
        textView2.setBackground(gradientDrawable);
        linearLayout2.addView(textView2);
        linearLayout.addView(linearLayout2);
        LinearLayout linearLayoutStatRow = statRow();
        linearLayoutStatRow.addView(statBox("Profil", size + " Akun"));
        View viewStatBox = statBox("Login", i4 + "/" + size);
        int i9 = 8;
        ((LinearLayout.LayoutParams) viewStatBox.getLayoutParams()).leftMargin = dp(8);
        linearLayoutStatRow.addView(viewStatBox);
        linearLayout.addView(linearLayoutStatRow);
        LinearLayout linearLayoutStatRow2 = statRow();
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) linearLayoutStatRow2.getLayoutParams();
        layoutParams.topMargin = dp(8);
        linearLayoutStatRow2.setLayoutParams(layoutParams);
        linearLayoutStatRow2.addView(statBox("Tab Hangat", size2 + " Warm"));
        View viewStatBox2 = statBox("Total Dibuka", i6 + "x");
        ((LinearLayout.LayoutParams) viewStatBox2.getLayoutParams()).leftMargin = dp(8);
        linearLayoutStatRow2.addView(viewStatBox2);
        linearLayout.addView(linearLayoutStatRow2);
        TextView textView3 = new TextView(this.host);
        textView3.setText(Lang.tr(this.host, "Aktivitas Sesi 7 Hari"));
        textView3.setTextColor(this.theme.textPrimary);
        textView3.setTextSize(13.0f);
        textView3.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(14);
        textView3.setLayoutParams(layoutParams2);
        linearLayout.addView(textView3);
        int iMax = 1;
        for (int i10 : iArrOpensLast7Days) {
            iMax = Math.max(iMax, i10);
        }
        int i11 = 7;
        String[] strArr = {"Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};
        Calendar calendar = Calendar.getInstance();
        calendar.add(6, -6);
        LinearLayout linearLayout3 = new LinearLayout(this.host);
        linearLayout3.setOrientation(0);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = dp(8);
        linearLayout3.setLayoutParams(layoutParams3);
        int i12 = 0;
        while (i12 < i11) {
            LinearLayout linearLayout4 = new LinearLayout(this.host);
            linearLayout4.setOrientation(i3);
            linearLayout4.setGravity(i3);
            linearLayout4.setLayoutParams(new LinearLayout.LayoutParams(i2, -2, 1.0f));
            int iMax2 = iArrOpensLast7Days[i12] == 0 ? 4 : Math.max(i9, Math.round((iArrOpensLast7Days[i12] * 52.0f) / iMax));
            FrameLayout frameLayout = new FrameLayout(this.host);
            frameLayout.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(72)));
            View view = new View(this.host);
            view.setBackgroundColor(this.theme.barTrack);
            FrameLayout.LayoutParams layoutParams4 = new FrameLayout.LayoutParams(-1, Math.max(i3, dp(i3)));
            layoutParams4.gravity = 80;
            view.setLayoutParams(layoutParams4);
            frameLayout.addView(view);
            View view2 = new View(this.host);
            GradientDrawable gradientDrawable2 = new GradientDrawable();
            gradientDrawable2.setShape(0);
            gradientDrawable2.setCornerRadius(dp(4));
            gradientDrawable2.setColor(iArrOpensLast7Days[i12] == 0 ? this.theme.barTrack : this.theme.accent);
            view2.setBackground(gradientDrawable2);
            FrameLayout.LayoutParams layoutParams5 = new FrameLayout.LayoutParams(dp(16), dp(iMax2));
            layoutParams5.gravity = 81;
            view2.setLayoutParams(layoutParams5);
            frameLayout.addView(view2);
            TextView textView4 = new TextView(this.host);
            textView4.setText(Integer.toString(iArrOpensLast7Days[i12]));
            if (iArrOpensLast7Days[i12] != 0) {
                i = this.theme.textMuted;
            } else {
                i = this.theme.textFaint;
            }
            textView4.setTextColor(i);
            textView4.setTextSize(9.5f);
            textView4.setGravity(17);
            FrameLayout.LayoutParams layoutParams6 = new FrameLayout.LayoutParams(-1, dp(14));
            layoutParams6.gravity = 81;
            layoutParams6.bottomMargin = dp(iMax2 + 3);
            textView4.setLayoutParams(layoutParams6);
            frameLayout.addView(textView4);
            linearLayout4.addView(frameLayout);
            TextView textView5 = new TextView(this.host);
            textView5.setText(Lang.tr(this.host, strArr[calendar.get(7) - 1]));
            textView5.setTextColor(this.theme.textMuted);
            textView5.setTextSize(9.5f);
            textView5.setGravity(17);
            textView5.setSingleLine(true);
            LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-1, dp(16));
            layoutParams7.topMargin = dp(5);
            textView5.setLayoutParams(layoutParams7);
            linearLayout4.addView(textView5);
            calendar.add(6, 1);
            linearLayout3.addView(linearLayout4);
            i12++;
            i3 = 1;
            i11 = 7;
            i2 = 0;
            i9 = 8;
        }
        linearLayout.addView(linearLayout3);
        return linearLayout;
    }

    private LinearLayout statRow() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(0);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(SLOT_COUNT);
        linearLayout.setLayoutParams(layoutParams);
        return linearLayout;
    }

    private View statBox(String str, String str2) {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(12), dp(9), dp(12), dp(9));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(14), dp(1)));
        linearLayout.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, str));
        textView.setTextColor(this.theme.textMuted);
        textView.setTextSize(11.0f);
        textView.setSingleLine(true);
        linearLayout.addView(textView);
        TextView textView2 = new TextView(this.host);
        textView2.setText(Lang.tr(this.host, str2));
        textView2.setTextColor(this.theme.textPrimary);
        textView2.setTextSize(15.0f);
        textView2.setTypeface(Typeface.DEFAULT_BOLD);
        textView2.setSingleLine(true);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.topMargin = dp(1);
        textView2.setLayoutParams(layoutParams);
        linearLayout.addView(textView2);
        return linearLayout;
    }

    private View buildCard(final int i) {
        Bitmap bitmapDecodeFile;
        String str;
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(16), dp(14), dp(16), dp(14));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(20), dp(1)));
        LinearLayout linearLayout2 = new LinearLayout(this.host);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout.addView(linearLayout2);
        int iDp = dp(52);
        ImageView imageView = new ImageView(this.host);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(iDp, iDp));
        File fileDisplayAvatarFile = SlotStore.displayAvatarFile(this.host, i);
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
        linearLayout2.addView(imageView);
        LinearLayout linearLayout3 = new LinearLayout(this.host);
        linearLayout3.setOrientation(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(12);
        linearLayout3.setLayoutParams(layoutParams);
        TextView textView = new TextView(this.host);
        textView.setText(slotName(i));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(16.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout3.addView(textView);
        LinearLayout linearLayout4 = new LinearLayout(this.host);
        linearLayout4.setOrientation(0);
        linearLayout4.setGravity(16);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(3);
        linearLayout4.setLayoutParams(layoutParams2);
        View view = new View(this.host);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(this.theme.green);
        view.setBackground(gradientDrawable);
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(8), dp(8)));
        linearLayout4.addView(view);
        TextView textView2 = new TextView(this.host);
        textView2.setText(Lang.tr(this.host, "Sudah masuk"));
        textView2.setTextColor(this.theme.green);
        textView2.setTextSize(12.0f);
        textView2.setTypeface(Typeface.DEFAULT_BOLD);
        textView2.setSingleLine(true);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams3.leftMargin = dp(6);
        textView2.setLayoutParams(layoutParams3);
        linearLayout4.addView(textView2);
        linearLayout3.addView(linearLayout4);
        TextView textView3 = new TextView(this.host);
        long jLastOpened = SlotStore.lastOpened(this.host, i);
        Activity activity = this.host;
        if (jLastOpened > 0) {
            str = "Terakhir dibuka: " + formatLastOpened(jLastOpened);
        } else {
            str = "Terakhir dibuka: belum tercatat";
        }
        textView3.setText(Lang.tr(activity, str));
        textView3.setTextColor(this.theme.textMuted);
        textView3.setTextSize(12.0f);
        textView3.setSingleLine(true);
        textView3.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams4.topMargin = dp(3);
        textView3.setLayoutParams(layoutParams4);
        linearLayout3.addView(textView3);
        linearLayout2.addView(linearLayout3);
        SlotStore.Usage usage = SlotStore.readUsage(this.host, i);
        LinearLayout linearLayout5 = new LinearLayout(this.host);
        linearLayout5.setOrientation(1);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams5.topMargin = dp(SLOT_COUNT);
        linearLayout5.setLayoutParams(layoutParams5);
        if (usage != null) {
            linearLayout5.addView(usageLine("Paket", usage.plan));
            linearLayout5.addView(usageLine("Pemakaian mingguan", usage.weekly != null ? usage.weekly + " terpakai" : null));
            View viewWeeklyBar = weeklyBar(usage.weekly);
            if (viewWeeklyBar != null) {
                linearLayout5.addView(viewWeeklyBar);
            }
            linearLayout5.addView(usageLine("Reset", usage.reset));
            String str2 = usage.extra;
            if (usage.expiry != null) {
                if (str2 != null) {
                    str2 = str2 + " · " + usage.expiry;
                } else {
                    str2 = usage.expiry;
                }
            }
            linearLayout5.addView(usageLine("Token ekstra tersisa", str2));
            TextView textView4 = new TextView(this.host);
            textView4.setText(Lang.tr(this.host, "Terakhir diperbarui: " + (usage.at > 0 ? formatLastOpened(usage.at) : "-")));
            textView4.setTextColor(this.theme.textFaint);
            textView4.setTextSize(11.5f);
            textView4.setSingleLine(true);
            LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams6.topMargin = dp(4);
            textView4.setLayoutParams(layoutParams6);
            linearLayout5.addView(textView4);
        } else {
            TextView textView5 = new TextView(this.host);
            textView5.setText(Lang.tr(this.host, "Buka akun untuk membaca pemakaian"));
            textView5.setTextColor(this.theme.textMuted);
            textView5.setTextSize(12.5f);
            textView5.setSingleLine(true);
            linearLayout5.addView(textView5);
        }
        linearLayout.addView(linearLayout5);
        LinearLayout linearLayout6 = new LinearLayout(this.host);
        linearLayout6.setOrientation(0);
        linearLayout6.setGravity(8388613);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams7.topMargin = dp(SLOT_COUNT);
        linearLayout6.setLayoutParams(layoutParams7);
        TextView textView6 = new TextView(this.host);
        textView6.setText(Lang.tr(this.host, "Perbarui"));
        textView6.setTextColor(this.theme.textPrimary);
        textView6.setTextSize(12.5f);
        textView6.setTypeface(Typeface.DEFAULT_BOLD);
        textView6.setGravity(17);
        textView6.setPadding(dp(16), dp(7), dp(16), dp(7));
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setShape(0);
        gradientDrawable2.setCornerRadius(dp(22));
        gradientDrawable2.setColor(this.theme.pillGlassFill);
        gradientDrawable2.setStroke(dp(1), this.theme.pillGlassStroke);
        textView6.setBackground(gradientDrawable2);
        textView6.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.MonitorTab$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                this.f$0.m70lambda$buildCard$2$idfnatyxmusemultiMonitorTab(i, view2);
            }
        });
        TextView textView7 = new TextView(this.host);
        textView7.setText(Lang.tr(this.host, "Diagnostik"));
        textView7.setTextColor(this.theme.textMuted);
        textView7.setTextSize(12.5f);
        textView7.setTypeface(Typeface.DEFAULT_BOLD);
        textView7.setGravity(16);
        textView7.setPadding(dp(4), dp(7), dp(SLOT_COUNT), dp(7));
        textView7.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.MonitorTab$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                this.f$0.m71lambda$buildCard$3$idfnatyxmusemultiMonitorTab(i, view2);
            }
        });
        linearLayout6.addView(textView7);
        View view2 = new View(this.host);
        view2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout6.addView(view2);
        linearLayout6.addView(textView6);
        linearLayout.addView(linearLayout6);
        return linearLayout;
    }

    /* JADX INFO: renamed from: lambda$buildCard$2$id-fnatyx-musemulti-MonitorTab, reason: not valid java name */
    /* synthetic */ void m70lambda$buildCard$2$idfnatyxmusemultiMonitorTab(int i, View view) {
        Intent intent = new Intent(this.host, ACCOUNTS[i - 1]);
        intent.putExtra(BaseAccountActivity.EXTRA_PROBE_USAGE, true);
        intent.addFlags(268435456);
        this.host.startActivity(intent);
        NavAnim.push(this.host);
    }

    /* JADX INFO: renamed from: lambda$buildCard$3$id-fnatyx-musemulti-MonitorTab, reason: not valid java name */
    /* synthetic */ void m71lambda$buildCard$3$idfnatyxmusemultiMonitorTab(int i, View view) {
        Intent intent = new Intent(this.host, (Class<?>) DiagnosticsActivity.class);
        intent.putExtra(DiagnosticsActivity.EXTRA_SLOT, i);
        this.host.startActivity(intent);
        NavAnim.push(this.host);
    }

    private View weeklyBar(String str) {
        final int i;
        if (str == null) {
            return null;
        }
        try {
            String strReplaceAll = str.replaceAll("[^0-9]", "");
            if (strReplaceAll.isEmpty()) {
                return null;
            }
            final int iMax = Math.max(0, Math.min(100, Integer.parseInt(strReplaceAll)));
            if (iMax >= 90) {
                i = this.theme.red;
            } else {
                i = iMax >= 50 ? this.theme.amber : this.theme.accent;
            }
            View view = new View(this.host) { // from class: id.fnatyx.musemulti.MonitorTab.1
                private final Paint paint = new Paint(1);

                @Override // android.view.View
                protected void onDraw(Canvas canvas) {
                    float width = getWidth();
                    float height = getHeight();
                    if (width <= 0.0f || height <= 0.0f) {
                        return;
                    }
                    float f = height / 2.0f;
                    this.paint.setColor(MonitorTab.this.theme.barTrack);
                    canvas.drawRoundRect(0.0f, 0.0f, width, height, f, f, this.paint);
                    if (iMax > 0) {
                        this.paint.setColor(i);
                        canvas.drawRoundRect(0.0f, 0.0f, Math.min(Math.max((iMax * width) / 100.0f, height), width), height, f, f, this.paint);
                    }
                }
            };
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(6));
            layoutParams.topMargin = dp(5);
            view.setLayoutParams(layoutParams);
            return view;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private TextView usageLine(String str, String str2) {
        String strTr = Lang.tr(this.host, str);
        SpannableString spannableString = new SpannableString(strTr + ": " + ((str2 == null || str2.isEmpty()) ? "-" : Lang.tr(this.host, str2)));
        spannableString.setSpan(new ForegroundColorSpan(this.theme.textMuted), 0, strTr.length() + 2, 33);
        spannableString.setSpan(new ForegroundColorSpan(this.theme.textPrimary), strTr.length() + 2, spannableString.length(), 33);
        TextView textView = new TextView(this.host);
        textView.setText(spannableString);
        textView.setTextSize(12.5f);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(2);
        textView.setLayoutParams(layoutParams);
        return textView;
    }

    private String slotName(int i) {
        return Lang.slotDisplay(this.host, this.host.getSharedPreferences(PREFS, 0).getString("name_" + i, null), i);
    }

    private String formatLastOpened(long j) {
        Calendar calendar = Calendar.getInstance();
        Calendar calendar2 = Calendar.getInstance();
        calendar2.setTimeInMillis(j);
        if (calendar.get(1) == calendar2.get(1) && calendar.get(6) == calendar2.get(6)) {
            return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(j));
        }
        calendar.add(6, -1);
        if (calendar.get(1) == calendar2.get(1) && calendar.get(6) == calendar2.get(6)) {
            return Lang.tr(this.host, "kemarin");
        }
        return new SimpleDateFormat("d MMM yyyy", Lang.locale(this.host)).format(new Date(j));
    }

    private Bitmap circleBitmap(Bitmap bitmap, int i) {
        if (i <= 0) {
            i = dp(52);
        }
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
}
