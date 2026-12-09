package id.fnatyx.musemulti;

import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/* JADX INFO: loaded from: classes.dex */
final class SettingsTab implements TabPage {
    static final int REQ_KEEP_ALIVE = 43;
    static final int REQ_PICK_WALLPAPER = 42;
    private static Toast themeToast;
    private final LinearLayout content;
    private final float density;
    private View headerOverlay;
    private final MainActivity host;
    private boolean pendingKeepAlive;
    private final FrameLayout root;
    private final ScrollView scrollView;
    private AppTheme theme;
    private static final String[] BUILTIN_WALLPAPERS = {"wallpapers/wp1-rumput.jpg", "wallpapers/wp2-van.jpg", "wallpapers/wp3-bulan.jpg", "wallpapers/wp4-awan.jpg", "wallpapers/wp5-lavender.jpg"};
    private static final String[] THEME_LABELS = {"Terang", "Gelap", "Ikuti sistem"};
    private static final String[] STYLE_LABELS = {"Aurora", "Obsidian Lime"};

    /* JADX INFO: Access modifiers changed from: private */
    interface SegmentPick {
        void onPick(int i);
    }

    SettingsTab(MainActivity mainActivity, AppTheme appTheme, float f) {
        this.host = mainActivity;
        this.theme = appTheme;
        this.density = f;
        this.root = new FrameLayout(mainActivity);
        this.scrollView = new ScrollView(mainActivity);
        this.scrollView.setVerticalScrollBarEnabled(false);
        this.scrollView.setHorizontalScrollBarEnabled(false);
        this.scrollView.setFillViewport(true);
        GlassEdge.scrollFade(this.scrollView, f);
        this.content = new LinearLayout(mainActivity);
        this.content.setOrientation(1);
        this.content.setPadding(dp(20), dp(86), dp(20), dp(118));
        this.scrollView.addView(this.content);
        this.root.addView(this.scrollView);
        buildContent();
    }

    @Override // id.fnatyx.musemulti.TabPage
    public View view() {
        return this.root;
    }

    @Override // id.fnatyx.musemulti.TabPage
    public void onShow() {
        buildContent();
    }

    @Override // id.fnatyx.musemulti.TabPage
    public void onHide() {
    }

    private void buildContent() {
        this.theme = AppTheme.of(this.host);
        this.content.removeAllViews();
        this.content.addView(buildLanguageSection());
        this.content.addView(buildLayoutSection());
        this.content.addView(buildWallpaperSection());
        this.content.addView(buildThemeSection());
        this.content.addView(buildKeepAliveSection());
        this.content.addView(buildLockedNetworkSection());
        this.content.addView(buildAboutSection());
        refreshHeaderOverlay();
    }

    private void refreshHeaderOverlay() {
        if (this.headerOverlay != null) {
            this.root.removeView(this.headerOverlay);
        }
        View viewBuildTopBar = buildTopBar();
        viewBuildTopBar.setPadding(dp(20), dp(24), dp(20), dp(26));
        viewBuildTopBar.setBackground(GlassEdge.headerScrim(this.theme));
        viewBuildTopBar.setClickable(false);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-1, -2);
        layoutParams.gravity = 48;
        viewBuildTopBar.setLayoutParams(layoutParams);
        this.headerOverlay = viewBuildTopBar;
        this.root.addView(viewBuildTopBar);
    }

    private View buildTopBar() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(this.host);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, "PENGATURAN"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(18.0f);
        textView.setTypeface(Typeface.create(Typeface.DEFAULT, 600, false));
        textView.setLetterSpacing(0.16f);
        textView.setSingleLine(true);
        linearLayout2.addView(textView);
        TextView textView2 = new TextView(this.host);
        textView2.setText(Lang.tr(this.host, "TAMPILAN, WALLPAPER, DAN TEMA"));
        textView2.setTextColor(this.theme.subtitle);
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
        return linearLayout;
    }

    private TextView sectionLabel(String str, boolean z) {
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, str));
        textView.setTextColor(this.theme.textMuted);
        textView.setTextSize(10.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setLetterSpacing(0.14f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(z ? 22 : 20);
        layoutParams.bottomMargin = dp(8);
        textView.setLayoutParams(layoutParams);
        return textView;
    }

    private TextView cardTitle(String str) {
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, str));
        textView.setTextColor(this.theme.textMuted);
        textView.setTextSize(11.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        return textView;
    }

    private LinearLayout card() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(14), dp(14), dp(14), dp(14));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(20), dp(1)));
        return linearLayout;
    }

    private View segmented(String[] strArr, int i, final SegmentPick segmentPick) {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(0);
        linearLayout.setPadding(dp(3), dp(3), dp(3), dp(3));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(13), dp(1)));
        for (final int i2 = 0; i2 < strArr.length; i2++) {
            TextView textView = new TextView(this.host);
            textView.setText(Lang.tr(this.host, strArr[i2]));
            textView.setGravity(17);
            textView.setTextSize(13.0f);
            textView.setTypeface(Typeface.DEFAULT_BOLD);
            textView.setSingleLine(true);
            textView.setLayoutParams(new LinearLayout.LayoutParams(0, dp(36), 1.0f));
            if (i2 == i) {
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setColor(this.theme.pillSolidBg);
                gradientDrawable.setCornerRadius(dp(10));
                textView.setBackground(gradientDrawable);
                textView.setTextColor(this.theme.pillSolidText);
                textView.setElevation(dp(2));
            } else {
                textView.setTextColor(this.theme.textMuted);
            }
            textView.setClickable(true);
            textView.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.SettingsTab$$ExternalSyntheticLambda6
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    segmentPick.onPick(i2);
                }
            });
            linearLayout.addView(textView);
        }
        return linearLayout;
    }

    private View buildLanguageSection() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        linearLayout.addView(sectionLabel("BAHASA", true));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(segmented(new String[]{"Bahasa Indonesia", "English"}, Lang.get(this.host), new SegmentPick() { // from class: id.fnatyx.musemulti.SettingsTab$$ExternalSyntheticLambda1
            @Override // id.fnatyx.musemulti.SettingsTab.SegmentPick
            public final void onPick(int i) {
                this.f$0.m85lambda$buildLanguageSection$1$idfnatyxmusemultiSettingsTab(i);
            }
        }));
        linearLayout.addView(linearLayoutCard);
        return linearLayout;
    }

    /* JADX INFO: renamed from: lambda$buildLanguageSection$1$id-fnatyx-musemulti-SettingsTab, reason: not valid java name */
    /* synthetic */ void m85lambda$buildLanguageSection$1$idfnatyxmusemultiSettingsTab(int i) {
        if (i == Lang.get(this.host)) {
            return;
        }
        Lang.set(this.host, i);
        Toast.makeText(this.host, Lang.t(this.host, "Bahasa: Bahasa Indonesia", "Language: English"), 0).show();
        this.host.onSettingsThemeChanged();
    }

    private View buildLayoutSection() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        LinearLayout linearLayoutCard = card();
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(22);
        linearLayoutCard.setLayoutParams(layoutParams);
        linearLayoutCard.addView(cardTitle(Lang.tr(this.host, "Tampilan Daftar Akun")));
        View viewSegmented = segmented(new String[]{"Grid", "List"}, LauncherStore.layoutMode(this.host) != 1 ? 0 : 1, new SegmentPick() { // from class: id.fnatyx.musemulti.SettingsTab$$ExternalSyntheticLambda5
            @Override // id.fnatyx.musemulti.SettingsTab.SegmentPick
            public final void onPick(int i) {
                this.f$0.m86lambda$buildLayoutSection$2$idfnatyxmusemultiSettingsTab(i);
            }
        });
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(10);
        viewSegmented.setLayoutParams(layoutParams2);
        linearLayoutCard.addView(viewSegmented);
        linearLayout.addView(linearLayoutCard);
        return linearLayout;
    }

    /* JADX INFO: renamed from: lambda$buildLayoutSection$2$id-fnatyx-musemulti-SettingsTab, reason: not valid java name */
    /* synthetic */ void m86lambda$buildLayoutSection$2$idfnatyxmusemultiSettingsTab(int i) {
        int i2;
        if (i != 1) {
            i2 = 0;
        } else {
            i2 = 1;
        }
        if (i2 == LauncherStore.layoutMode(this.host)) {
            return;
        }
        LauncherStore.setLayoutMode(this.host, i2);
        Toast.makeText(this.host, Lang.tr(this.host, i2 == 1 ? "Tampilan list" : "Tampilan grid"), 0).show();
        buildContent();
    }

    private View buildWallpaperSection() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        LinearLayout linearLayoutCard = card();
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(20);
        linearLayoutCard.setLayoutParams(layoutParams);
        linearLayoutCard.addView(cardTitle(Lang.tr(this.host, "Wallpaper")));
        GridLayout gridLayout = new GridLayout(this.host);
        gridLayout.setColumnCount(3);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(10);
        gridLayout.setLayoutParams(layoutParams2);
        int iMax = Math.max(dp(56), (((this.host.getResources().getDisplayMetrics().widthPixels - dp(40)) - dp(28)) - dp(18)) / 3);
        int i = (iMax * 4) / 3;
        for (int i2 = 0; i2 < BUILTIN_WALLPAPERS.length; i2++) {
            final String str = BUILTIN_WALLPAPERS[i2];
            ImageView imageView = new ImageView(this.host);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Bitmap bitmapBuiltinThumb = builtinThumb(str, iMax, i);
            if (bitmapBuiltinThumb != null) {
                imageView.setImageBitmap(bitmapBuiltinThumb);
            }
            GridLayout.LayoutParams layoutParams3 = new GridLayout.LayoutParams();
            layoutParams3.width = iMax;
            layoutParams3.height = i;
            layoutParams3.setMargins(dp(3), dp(3), dp(3), dp(3));
            imageView.setLayoutParams(layoutParams3);
            imageView.setClickable(true);
            imageView.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.SettingsTab$$ExternalSyntheticLambda7
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m89lambda$buildWallpaperSection$3$idfnatyxmusemultiSettingsTab(str, view);
                }
            });
            gridLayout.addView(imageView);
        }
        linearLayoutCard.addView(gridLayout);
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, "Custom Wallpaper"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(14.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        textView.setGravity(17);
        textView.setPadding(dp(22), dp(11), dp(22), dp(11));
        textView.setBackground(CardDrawable.glass(this.theme, dp(24), dp(1)));
        textView.setClickable(true);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams4.gravity = 1;
        layoutParams4.topMargin = dp(12);
        textView.setLayoutParams(layoutParams4);
        textView.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.SettingsTab$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m90lambda$buildWallpaperSection$4$idfnatyxmusemultiSettingsTab(view);
            }
        });
        linearLayoutCard.addView(textView);
        if (LauncherStore.hasWallpaper(this.host)) {
            TextView textViewMenuRow = menuRow(Lang.tr(this.host, "Hapus wallpaper"), this.theme.red);
            textViewMenuRow.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.SettingsTab$$ExternalSyntheticLambda9
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m91lambda$buildWallpaperSection$5$idfnatyxmusemultiSettingsTab(view);
                }
            });
            linearLayoutCard.addView(textViewMenuRow);
        }
        linearLayout.addView(linearLayoutCard);
        return linearLayout;
    }

    /* JADX INFO: renamed from: lambda$buildWallpaperSection$3$id-fnatyx-musemulti-SettingsTab, reason: not valid java name */
    /* synthetic */ void m89lambda$buildWallpaperSection$3$idfnatyxmusemultiSettingsTab(String str, View view) {
        setBuiltinWallpaper(str);
    }

    /* JADX INFO: renamed from: lambda$buildWallpaperSection$4$id-fnatyx-musemulti-SettingsTab, reason: not valid java name */
    /* synthetic */ void m90lambda$buildWallpaperSection$4$idfnatyxmusemultiSettingsTab(View view) {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType("image/*");
        this.host.startActivityForResult(intent, REQ_PICK_WALLPAPER);
    }

    /* JADX INFO: renamed from: lambda$buildWallpaperSection$5$id-fnatyx-musemulti-SettingsTab, reason: not valid java name */
    /* synthetic */ void m91lambda$buildWallpaperSection$5$idfnatyxmusemultiSettingsTab(View view) {
        removeWallpaper();
    }

    private TextView menuRow(String str, int i) {
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, str));
        textView.setTextColor(i);
        textView.setTextSize(14.5f);
        textView.setPadding(0, dp(12), 0, dp(12));
        textView.setClickable(true);
        return textView;
    }

    private void showThemeToast(String str) {
        if (themeToast != null) {
            themeToast.cancel();
        }
        themeToast = Toast.makeText(this.host, Lang.tr(this.host, "Tema: " + str), 0);
        themeToast.show();
    }

    private View buildThemeSection() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        linearLayout.addView(sectionLabel(Lang.tr(this.host, "TEMA"), false));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(segmented(STYLE_LABELS, AppTheme.getStyle(this.host), new SegmentPick() { // from class: id.fnatyx.musemulti.SettingsTab$$ExternalSyntheticLambda3
            @Override // id.fnatyx.musemulti.SettingsTab.SegmentPick
            public final void onPick(int i) {
                this.f$0.m87lambda$buildThemeSection$6$idfnatyxmusemultiSettingsTab(i);
            }
        }));
        if (AppTheme.getStyle(this.host) == 0) {
            View viewSegmented = segmented(THEME_LABELS, AppTheme.getMode(this.host), new SegmentPick() { // from class: id.fnatyx.musemulti.SettingsTab$$ExternalSyntheticLambda4
                @Override // id.fnatyx.musemulti.SettingsTab.SegmentPick
                public final void onPick(int i) {
                    this.f$0.m88lambda$buildThemeSection$7$idfnatyxmusemultiSettingsTab(i);
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.topMargin = dp(10);
            viewSegmented.setLayoutParams(layoutParams);
            linearLayoutCard.addView(viewSegmented);
        }
        linearLayout.addView(linearLayoutCard);
        return linearLayout;
    }

    /* JADX INFO: renamed from: lambda$buildThemeSection$6$id-fnatyx-musemulti-SettingsTab, reason: not valid java name */
    /* synthetic */ void m87lambda$buildThemeSection$6$idfnatyxmusemultiSettingsTab(int i) {
        if (i == AppTheme.getStyle(this.host)) {
            return;
        }
        AppTheme.setStyle(this.host, i);
        showThemeToast(AppTheme.styleLabel(AppTheme.getStyle(this.host)));
        this.host.onSettingsThemeChanged();
    }

    /* JADX INFO: renamed from: lambda$buildThemeSection$7$id-fnatyx-musemulti-SettingsTab, reason: not valid java name */
    /* synthetic */ void m88lambda$buildThemeSection$7$idfnatyxmusemultiSettingsTab(int i) {
        if (i == AppTheme.getMode(this.host)) {
            return;
        }
        AppTheme.setMode(this.host, i);
        showThemeToast(AppTheme.modeLabel(AppTheme.getMode(this.host)));
        this.host.onSettingsThemeChanged();
    }

    private View buildKeepAliveSection() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        linearLayout.addView(sectionLabel(Lang.tr(this.host, "SLOT TETAP HIDUP"), false));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.setOrientation(0);
        linearLayoutCard.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(this.host);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, "Jaga slot tetap hidup"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(15.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        linearLayout2.addView(textView);
        TextView textView2 = new TextView(this.host);
        textView2.setText(Lang.tr(this.host, "Membantu Android tidak menutup slot hangat di latar belakang. Baterai lebih boros saat menyala."));
        textView2.setTextColor(this.theme.textMuted);
        textView2.setTextSize(12.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(2);
        textView2.setLayoutParams(layoutParams);
        linearLayout2.addView(textView2);
        linearLayoutCard.addView(linearLayout2);
        Switch r1 = new Switch(this.host);
        this.theme.styleNotificationSwitch(r1);
        r1.setChecked(KeepAliveService.isEnabled(this.host));
        r1.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        r1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: id.fnatyx.musemulti.SettingsTab$$ExternalSyntheticLambda2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.m84lambda$buildKeepAliveSection$8$idfnatyxmusemultiSettingsTab(compoundButton, z);
            }
        });
        linearLayoutCard.addView(r1);
        linearLayout.addView(linearLayoutCard);
        return linearLayout;
    }

    /* JADX INFO: renamed from: lambda$buildKeepAliveSection$8$id-fnatyx-musemulti-SettingsTab, reason: not valid java name */
    /* synthetic */ void m84lambda$buildKeepAliveSection$8$idfnatyxmusemultiSettingsTab(CompoundButton compoundButton, boolean z) {
        if (z) {
            enableKeepAlive();
        } else {
            KeepAliveService.setEnabled(this.host, false);
            Toast.makeText(this.host, Lang.tr(this.host, "Mode jaga slot tetap hidup mati"), 0).show();
        }
    }

    private void enableKeepAlive() {
        if (Build.VERSION.SDK_INT >= 33 && this.host.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            this.pendingKeepAlive = true;
            this.host.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_KEEP_ALIVE);
        } else {
            KeepAliveService.setEnabled(this.host, true);
            Toast.makeText(this.host, Lang.tr(this.host, "Mode jaga slot tetap hidup menyala"), 0).show();
        }
    }

    void onKeepAlivePermissionResult(int[] iArr) {
        if (!this.pendingKeepAlive) {
            return;
        }
        this.pendingKeepAlive = false;
        if (iArr.length > 0 && iArr[0] == 0) {
            KeepAliveService.setEnabled(this.host, true);
            Toast.makeText(this.host, Lang.tr(this.host, "Mode jaga slot tetap hidup menyala"), 0).show();
        } else {
            Toast.makeText(this.host, Lang.tr(this.host, "Izin notifikasi ditolak, mode tetap mati"), 0).show();
        }
        buildContent();
    }

    private View buildLockedNetworkSection() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        linearLayout.addView(sectionLabel("JARINGAN", false));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.setPadding(dp(14), dp(4), dp(14), dp(4));
        String[] strArr = {"VPN & Cek IP", "Proxy Semua Akun", "Proxy per Akun"};
        for (int i = 0; i < 3; i++) {
            if (i > 0) {
                View view = new View(this.host);
                view.setBackgroundColor(this.theme.hairline);
                view.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(1)));
                linearLayoutCard.addView(view);
            }
            LinearLayout linearLayout2 = new LinearLayout(this.host);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.setPadding(0, dp(13), 0, dp(13));
            TextView textView = new TextView(this.host);
            textView.setText(Lang.tr(this.host, strArr[i]));
            textView.setTextColor(this.theme.textPrimary);
            textView.setTextSize(14.5f);
            textView.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout2.addView(textView);
            linearLayout2.addView(lockedNetworkIcon());
            linearLayoutCard.addView(linearLayout2);
        }
        linearLayout.addView(linearLayoutCard);
        return linearLayout;
    }

    private View lockedNetworkIcon() {
        View view = new View(this.host) { // from class: id.fnatyx.musemulti.SettingsTab.1
            @Override // android.view.View
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                float width = getWidth();
                float height = getHeight();
                Paint paint = new Paint(1);
                paint.setColor(SettingsTab.this.theme.violetSoft);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1.6f, 0.085f * width));
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                float f = width * 0.3f;
                float f2 = width * 0.7f;
                canvas.drawArc(new RectF(f, 0.08f * height, f2, 0.52f * height), 180.0f, 180.0f, false, paint);
                float f3 = 0.3f * height;
                float f4 = height * 0.46f;
                canvas.drawLine(f, f3, f, f4, paint);
                canvas.drawLine(f2, f3, f2, f4, paint);
                float f5 = 0.1f * width;
                canvas.drawRoundRect(new RectF(0.18f * width, 0.44f * height, 0.82f * width, 0.92f * height), f5, f5, paint);
                paint.setStyle(Paint.Style.FILL);
                float f6 = width * 0.5f;
                canvas.drawCircle(f6, 0.64f * height, Math.max(1.4f, width * 0.055f), paint);
                canvas.drawLine(f6, height * 0.66f, f6, height * 0.78f, paint);
            }
        };
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(18), dp(18));
        layoutParams.leftMargin = dp(8);
        view.setLayoutParams(layoutParams);
        return view;
    }

    private View buildAboutSection() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        linearLayout.addView(sectionLabel(Lang.tr(this.host, "TENTANG"), false));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.setOrientation(0);
        linearLayoutCard.setGravity(16);
        linearLayoutCard.setClickable(true);
        linearLayoutCard.setOnClickListener(new View.OnClickListener() { // from class: id.fnatyx.musemulti.SettingsTab$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m83lambda$buildAboutSection$9$idfnatyxmusemultiSettingsTab(view);
            }
        });
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, "Tentang Musenatix Free"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(14.5f);
        textView.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutCard.addView(textView);
        TextView textView2 = new TextView(this.host);
        textView2.setText(Lang.tr(this.host, "Versi " + versionName()));
        textView2.setTextColor(this.theme.textMuted);
        textView2.setTextSize(12.0f);
        linearLayoutCard.addView(textView2);
        TextView textView3 = new TextView(this.host);
        textView3.setText("›");
        textView3.setTextColor(this.theme.violetSoft);
        textView3.setTextSize(19.0f);
        textView3.setGravity(17);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(18), -2);
        layoutParams.leftMargin = dp(6);
        textView3.setLayoutParams(layoutParams);
        linearLayoutCard.addView(textView3);
        linearLayout.addView(linearLayoutCard);
        return linearLayout;
    }

    /* JADX INFO: renamed from: lambda$buildAboutSection$9$id-fnatyx-musemulti-SettingsTab, reason: not valid java name */
    /* synthetic */ void m83lambda$buildAboutSection$9$idfnatyxmusemultiSettingsTab(View view) {
        Brand.showAbout(this.host);
    }

    private String versionName() {
        try {
            PackageInfo packageInfo = this.host.getPackageManager().getPackageInfo(this.host.getPackageName(), 0);
            if (packageInfo.versionName != null) {
                return packageInfo.versionName;
            }
            return "3.0";
        } catch (Exception e) {
            return "3.0";
        }
    }

    private void removeWallpaper() {
        LauncherStore.wallpaperFile(this.host).delete();
        Toast.makeText(this.host, Lang.tr(this.host, "Wallpaper dihapus"), 0).show();
        this.host.refreshHostBackground();
        buildContent();
    }

    private Bitmap builtinThumb(String str, int i, int i2) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            int i3 = 1;
            options.inJustDecodeBounds = true;
            InputStream inputStreamOpen = this.host.getAssets().open(str);
            BitmapFactory.decodeStream(inputStreamOpen, null, options);
            inputStreamOpen.close();
            if (options.outWidth > 0 && options.outHeight > 0) {
                while (true) {
                    int i4 = i3 * 2;
                    if (options.outWidth / i4 < i * 2 || options.outHeight / i4 < i2 * 2) {
                        break;
                    }
                    i3 = i4;
                }
                BitmapFactory.Options options2 = new BitmapFactory.Options();
                options2.inSampleSize = i3;
                InputStream inputStreamOpen2 = this.host.getAssets().open(str);
                Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpen2, null, options2);
                inputStreamOpen2.close();
                if (bitmapDecodeStream == null) {
                    return null;
                }
                return roundedBitmap(centerCropFill(bitmapDecodeStream, i, i2), dp(10));
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    private void setBuiltinWallpaper(String str) {
        boolean zSaveWallpaperBitmap;
        try {
            InputStream inputStreamOpen = this.host.getAssets().open(str);
            Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpen);
            inputStreamOpen.close();
            if (bitmapDecodeStream == null) {
                zSaveWallpaperBitmap = false;
            } else {
                zSaveWallpaperBitmap = saveWallpaperBitmap(centerCropFill(bitmapDecodeStream, this.host.getResources().getDisplayMetrics().widthPixels, this.host.getResources().getDisplayMetrics().heightPixels));
            }
        } catch (Exception e) {
            zSaveWallpaperBitmap = false;
        }
        if (zSaveWallpaperBitmap) {
            Toast.makeText(this.host, Lang.tr(this.host, "Wallpaper diganti"), 0).show();
            this.host.refreshHostBackground();
            buildContent();
            return;
        }
        Toast.makeText(this.host, Lang.tr(this.host, "Gagal memasang wallpaper itu"), 0).show();
    }

    void onActivityResult(int i, int i2, Intent intent) {
        if (i != REQ_PICK_WALLPAPER) {
            return;
        }
        Uri data = intent != null ? intent.getData() : null;
        if (i2 != -1 || data == null) {
            return;
        }
        if (saveWallpaperFromUri(data)) {
            Toast.makeText(this.host, Lang.tr(this.host, "Wallpaper diganti"), 0).show();
            this.host.refreshHostBackground();
            buildContent();
            return;
        }
        Toast.makeText(this.host, Lang.tr(this.host, "Gagal memasang wallpaper itu"), 0).show();
    }

    private boolean saveWallpaperFromUri(Uri uri) {
        try {
            ContentResolver contentResolver = this.host.getContentResolver();
            int i = this.host.getResources().getDisplayMetrics().widthPixels;
            int i2 = this.host.getResources().getDisplayMetrics().heightPixels;
            BitmapFactory.Options options = new BitmapFactory.Options();
            int i3 = 1;
            options.inJustDecodeBounds = true;
            InputStream inputStreamOpenInputStream = contentResolver.openInputStream(uri);
            if (inputStreamOpenInputStream == null) {
                return false;
            }
            BitmapFactory.decodeStream(inputStreamOpenInputStream, null, options);
            inputStreamOpenInputStream.close();
            if (options.outWidth > 0 && options.outHeight > 0) {
                while (true) {
                    int i4 = i3 * 2;
                    if (options.outWidth / i4 < i || options.outHeight / i4 < i2) {
                        break;
                    }
                    i3 = i4;
                }
                BitmapFactory.Options options2 = new BitmapFactory.Options();
                options2.inSampleSize = i3;
                InputStream inputStreamOpenInputStream2 = contentResolver.openInputStream(uri);
                if (inputStreamOpenInputStream2 == null) {
                    return false;
                }
                Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpenInputStream2, null, options2);
                inputStreamOpenInputStream2.close();
                if (bitmapDecodeStream == null) {
                    return false;
                }
                return saveWallpaperBitmap(centerCropFill(bitmapDecodeStream, i, i2));
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean saveWallpaperBitmap(Bitmap bitmap) {
        try {
            File fileWallpaperFile = LauncherStore.wallpaperFile(this.host);
            File file = new File(fileWallpaperFile.getParent(), "wallpaper.tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            boolean zCompress = bitmap.compress(Bitmap.CompressFormat.JPEG, 88, fileOutputStream);
            fileOutputStream.close();
            if (zCompress && file.renameTo(fileWallpaperFile)) {
                return true;
            }
            file.delete();
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private Bitmap centerCropFill(Bitmap bitmap, int i, int i2) {
        float f = i / i2;
        float width = bitmap.getWidth() / bitmap.getHeight();
        int width2 = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width > f) {
            width2 = Math.round(bitmap.getHeight() * f);
        } else {
            height = Math.round(bitmap.getWidth() / f);
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap, Math.max(0, (bitmap.getWidth() - width2) / 2), Math.max(0, (bitmap.getHeight() - height) / 2), width2, height);
        if (width2 > i || height > i2) {
            return Bitmap.createScaledBitmap(bitmapCreateBitmap, i, i2, true);
        }
        return bitmapCreateBitmap;
    }

    private Bitmap roundedBitmap(Bitmap bitmap, int i) {
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Paint paint = new Paint(1);
        paint.setShader(new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        RectF rectF = new RectF(0.0f, 0.0f, bitmap.getWidth(), bitmap.getHeight());
        float f = i;
        canvas.drawRoundRect(rectF, f, f, paint);
        return bitmapCreateBitmap;
    }

    private int dp(int i) {
        return Math.round(i * this.density);
    }
}
