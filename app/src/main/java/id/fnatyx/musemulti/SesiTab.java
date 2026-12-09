package id.fnatyx.musemulti;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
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
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

final class SesiTab implements TabPage {
    private static final Class<?>[] ACCOUNTS = {Acc1Activity.class, Acc2Activity.class, Acc3Activity.class, Acc4Activity.class, Acc5Activity.class, Acc6Activity.class, Acc7Activity.class, Acc8Activity.class, Acc9Activity.class, Acc10Activity.class};
    private static final String PREFS = "slot_names";
    private static final long REFRESH_MS = 5000;
    private static final int SLOT_COUNT = 10;
    private final float density;
    private final Activity host;
    private final LinearLayout list;
    private final FrameLayout root;
    private final AppTheme theme;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable refreshTick = new Runnable() {
        @Override
        public void run() {
            SesiTab.this.buildList();
            SesiTab.this.handler.postDelayed(this, REFRESH_MS);
        }
    };

    SesiTab(Activity activity, AppTheme appTheme, float f) {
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
        textView.setText(Lang.tr(activity, "SESI"));
        textView.setTextColor(appTheme.textPrimary);
        textView.setTextSize(18.0f);
        textView.setTypeface(Typeface.create(Typeface.DEFAULT, 600, false));
        textView.setLetterSpacing(0.16f);
        textView.setSingleLine(true);
        linearLayout2.addView(textView);
        TextView textView2 = new TextView(activity);
        textView2.setText(Lang.tr(activity, "TAB HANGAT & COOKIE LOGIN"));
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
        this.list = new LinearLayout(activity);
        this.list.setOrientation(1);
        this.list.setPadding(dp(20), dp(108), dp(20), dp(112));
        scrollView.addView(this.list);
        this.root.addView(scrollView);
        linearLayout.setPadding(dp(20), dp(24), dp(20), dp(26));
        linearLayout.setBackground(GlassEdge.headerScrim(appTheme));
        linearLayout.setClickable(false);
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-1, -2);
        layoutParams2.gravity = 48;
        linearLayout.setLayoutParams(layoutParams2);
        this.root.addView(linearLayout);
    }

    @Override
    public View view() {
        return this.root;
    }

    @Override
    public void onShow() {
        buildList();
        this.handler.removeCallbacks(this.refreshTick);
        this.handler.postDelayed(this.refreshTick, REFRESH_MS);
    }

    @Override
    public void onHide() {
        this.handler.removeCallbacks(this.refreshTick);
    }

    private void buildList() {
        this.list.removeAllViews();
        this.list.addView(buildHeaderCard());
        View viewBuildRamCard = buildRamCard(SlotStore.warmSlots(this.host, SLOT_COUNT));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(12);
        viewBuildRamCard.setLayoutParams(layoutParams);
        this.list.addView(viewBuildRamCard);
        List<Integer> listLinkedSlots = SlotStore.linkedSlots(this.host, SLOT_COUNT);
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(18);
        layoutParams2.bottomMargin = dp(SLOT_COUNT);
        linearLayout.setLayoutParams(layoutParams2);
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, "Cookie Login Tersimpan"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(15.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(textView);
        TextView textView2 = new TextView(this.host);
        textView2.setText(Lang.tr(this.host, listLinkedSlots.size() + " profil"));
        textView2.setTextColor(this.theme.textMuted);
        textView2.setTextSize(11.0f);
        textView2.setTypeface(Typeface.DEFAULT_BOLD);
        textView2.setPadding(dp(SLOT_COUNT), dp(4), dp(SLOT_COUNT), dp(4));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setCornerRadius(dp(12));
        gradientDrawable.setColor(this.theme.pillGlassFill);
        boolean first = true;
        gradientDrawable.setStroke(dp(1), this.theme.pillGlassStroke);
        textView2.setBackground(gradientDrawable);
        linearLayout.addView(textView2);
        this.list.addView(linearLayout);
        if (listLinkedSlots.isEmpty()) {
            TextView textView3 = new TextView(this.host);
            textView3.setText(Lang.tr(this.host, "Belum ada akun tertaut. Tambahkan akun dulu dari halaman utama."));
            textView3.setTextColor(this.theme.textMuted);
            textView3.setTextSize(13.5f);
            textView3.setGravity(17);
            textView3.setPadding(dp(24), dp(32), dp(24), dp(32));
            this.list.addView(textView3);
        }
        Iterator<Integer> it = listLinkedSlots.iterator();
        while (it.hasNext()) {
            View viewBuildCookieRow = buildCookieRow(it.next());
            if (!first) {
                LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
                layoutParams3.topMargin = dp(SLOT_COUNT);
                viewBuildCookieRow.setLayoutParams(layoutParams3);
            }
            this.list.addView(viewBuildCookieRow);
            first = false;
        }
    }

    private View buildHeaderCard() {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(16), dp(14), dp(16), dp(14));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(20), dp(1)));
        LinearLayout linearLayout2 = new LinearLayout(this.host);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, "Sesi & Memori"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(17.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(textView);
        LinearLayout linearLayout3 = new LinearLayout(this.host);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        linearLayout3.setPadding(dp(SLOT_COUNT), dp(4), dp(SLOT_COUNT), dp(4));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setCornerRadius(dp(12));
        gradientDrawable.setColor(this.theme.pillGlassFill);
        gradientDrawable.setStroke(dp(1), this.theme.pillGlassStroke);
        linearLayout3.setBackground(gradientDrawable);
        View view = new View(this.host);
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setShape(1);
        gradientDrawable2.setColor(this.theme.green);
        view.setBackground(gradientDrawable2);
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(7), dp(7)));
        linearLayout3.addView(view);
        TextView textView2 = new TextView(this.host);
        textView2.setText(Lang.tr(this.host, "LIVE"));
        textView2.setTextColor(this.theme.textPrimary);
        textView2.setTextSize(10.5f);
        textView2.setTypeface(Typeface.DEFAULT_BOLD);
        textView2.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = dp(6);
        textView2.setLayoutParams(layoutParams);
        linearLayout3.addView(textView2);
        linearLayout2.addView(linearLayout3);
        linearLayout.addView(linearLayout2);
        TextView textView3 = new TextView(this.host);
        textView3.setText(Lang.tr(this.host, "Kelola tab aktif di RAM & cookie login"));
        textView3.setTextColor(this.theme.textMuted);
        textView3.setTextSize(12.5f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(3);
        textView3.setLayoutParams(layoutParams2);
        linearLayout.addView(textView3);
        return linearLayout;
    }

    private View buildRamCard(List<Integer> list) {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(16), dp(14), dp(16), dp(14));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(20), dp(1)));
        LinearLayout linearLayout2 = new LinearLayout(this.host);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        LinearLayout linearLayout3 = new LinearLayout(this.host);
        linearLayout3.setOrientation(1);
        linearLayout3.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView = new TextView(this.host);
        textView.setText(Lang.tr(this.host, "Tab Aktif di RAM"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(15.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout3.addView(textView);
        TextView textView2 = new TextView(this.host);
        textView2.setText(Lang.tr(this.host, list.size() + " WebView terbuka"));
        textView2.setTextColor(this.theme.textMuted);
        textView2.setTextSize(12.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.topMargin = dp(2);
        textView2.setLayoutParams(layoutParams);
        linearLayout3.addView(textView2);
        linearLayout2.addView(linearLayout3);
        if (!list.isEmpty()) {
            TextView textView3 = new TextView(this.host);
            textView3.setText(Lang.tr(this.host, "Bebaskan"));
            textView3.setTextColor(this.theme.pillSolidText);
            textView3.setTextSize(12.5f);
            textView3.setTypeface(Typeface.DEFAULT_BOLD);
            textView3.setGravity(17);
            textView3.setPadding(dp(14), dp(7), dp(14), dp(7));
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setShape(0);
            gradientDrawable.setCornerRadius(dp(18));
            gradientDrawable.setColor(this.theme.pillSolidBg);
            textView3.setBackground(gradientDrawable);
            textView3.setOnClickListener(view -> {
                BaseAccountActivity.requestCloseSlot(this.host, 0);
                this.handler.postDelayed(this::buildList, 700L);
            });
            linearLayout2.addView(textView3);
        }
        linearLayout.addView(linearLayout2);
        TextView textView4 = new TextView(this.host);
        textView4.setText(Lang.tr(this.host, "Menutup tab RAM melepaskan memori WebView tanpa menghapus cookie login akun."));
        textView4.setTextColor(this.theme.textMuted);
        textView4.setTextSize(12.0f);
        textView4.setLineSpacing(0.0f, 1.25f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(8);
        textView4.setLayoutParams(layoutParams2);
        linearLayout.addView(textView4);
        if (list.isEmpty()) {
            TextView textView5 = new TextView(this.host);
            textView5.setText(Lang.tr(this.host, "Tidak ada tab yang hangat saat ini. Tab yang kau tinggalkan tanpa menutup akan muncul di sini."));
            textView5.setTextColor(this.theme.textFaint);
            textView5.setTextSize(12.5f);
            textView5.setLineSpacing(0.0f, 1.25f);
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams3.topMargin = dp(SLOT_COUNT);
            textView5.setLayoutParams(layoutParams3);
            linearLayout.addView(textView5);
        }
        for (Integer slot : list) {
            View viewBuildWarmRow = buildWarmRow(slot);
            LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams4.topMargin = dp(SLOT_COUNT);
            viewBuildWarmRow.setLayoutParams(layoutParams4);
            linearLayout.addView(viewBuildWarmRow);
        }
        return linearLayout;
    }

    private View buildWarmRow(final int i) {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(12), dp(SLOT_COUNT), dp(12), dp(SLOT_COUNT));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(16), dp(1)));
        linearLayout.addView(avatarView(i, dp(44)));
        LinearLayout linearLayout2 = new LinearLayout(this.host);
        linearLayout2.setOrientation(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(12);
        linearLayout2.setLayoutParams(layoutParams);
        TextView textView = new TextView(this.host);
        textView.setText(slotName(i));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(15.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout2.addView(textView);
        TextView textView2 = new TextView(this.host);
        textView2.setText(Lang.tr(this.host, "Warm di RAM • " + formatDuration(SlotStore.warmSince(this.host, i))));
        textView2.setTextColor(this.theme.green);
        textView2.setTextSize(12.0f);
        textView2.setSingleLine(true);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.topMargin = dp(2);
        textView2.setLayoutParams(layoutParams2);
        linearLayout2.addView(textView2);
        linearLayout.addView(linearLayout2);
        View viewCircleButton = circleButton(0, this.theme.onAccent, this.theme.accent);
        viewCircleButton.setOnClickListener(view -> {
            Intent intent = new Intent(this.host, ACCOUNTS[i - 1]);
            intent.addFlags(268435456);
            this.host.startActivity(intent);
            NavAnim.push(this.host);
        });
        linearLayout.addView(viewCircleButton);
        View viewCircleButton2 = circleButton(1, this.theme.textMuted, -1);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(dp(40), dp(40));
        layoutParams3.leftMargin = dp(8);
        viewCircleButton2.setLayoutParams(layoutParams3);
        viewCircleButton2.setOnClickListener(view -> {
            BaseAccountActivity.requestCloseSlot(this.host, i);
            this.handler.postDelayed(this::buildList, 700L);
        });
        linearLayout.addView(viewCircleButton2);
        return linearLayout;
    }

    private View buildCookieRow(final int i) {
        LinearLayout linearLayout = new LinearLayout(this.host);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(14), dp(12), dp(14), dp(12));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(18), dp(1)));
        linearLayout.setOnClickListener(view -> {
            Intent intent = new Intent(this.host, ACCOUNTS[i - 1]);
            intent.addFlags(268435456);
            this.host.startActivity(intent);
            NavAnim.push(this.host);
        });
        LinearLayout linearLayout2 = new LinearLayout(this.host);
        linearLayout2.setGravity(17);
        linearLayout2.setBackground(CardDrawable.glass(this.theme, dp(14), dp(1)));
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        Glyph glyph = new Glyph(this.host, 2, this.theme.textPrimary);
        glyph.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        linearLayout2.addView(glyph);
        linearLayout.addView(linearLayout2);
        LinearLayout linearLayout3 = new LinearLayout(this.host);
        linearLayout3.setOrientation(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(12);
        linearLayout3.setLayoutParams(layoutParams);
        TextView textView = new TextView(this.host);
        textView.setText(slotName(i));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(15.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout3.addView(textView);
        TextView textView2 = new TextView(this.host);
        int iOpenCount = SlotStore.openCount(this.host, i);
        long jLastOpened = SlotStore.lastOpened(this.host, i);
        textView2.setText(Lang.tr(this.host, iOpenCount + "x dibuka" + (jLastOpened > 0 ? " • Dibuka " + formatOpened(jLastOpened) : "")));
        textView2.setTextColor(this.theme.textMuted);
        textView2.setTextSize(12.0f);
        textView2.setSingleLine(true);
        textView2.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.topMargin = dp(2);
        textView2.setLayoutParams(layoutParams2);
        linearLayout3.addView(textView2);
        linearLayout.addView(linearLayout3);
        return linearLayout;
    }

    private View circleButton(int i, int i2, int i3) {
        FrameLayout frameLayout = new FrameLayout(this.host);
        frameLayout.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        if (i3 >= 0) {
            gradientDrawable.setColor(i3);
        } else {
            gradientDrawable.setColor(this.theme.pillGlassFill);
            gradientDrawable.setStroke(dp(1), this.theme.pillGlassStroke);
        }
        frameLayout.setBackground(gradientDrawable);
        Glyph glyph = new Glyph(this.host, i, i2);
        int iDp = dp(18);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(iDp, iDp);
        layoutParams.gravity = 17;
        glyph.setLayoutParams(layoutParams);
        frameLayout.addView(glyph);
        frameLayout.setClickable(true);
        return frameLayout;
    }

    private ImageView avatarView(int i, int i2) {
        ImageView imageView = new ImageView(this.host);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(i2, i2));
        File fileDisplayAvatarFile = SlotStore.displayAvatarFile(this.host, i);
        Bitmap bitmapDecodeFile = fileDisplayAvatarFile == null ? null : BitmapFactory.decodeFile(fileDisplayAvatarFile.getAbsolutePath());
        if (bitmapDecodeFile != null) {
            imageView.setImageBitmap(circleBitmap(bitmapDecodeFile, i2));
        } else {
            imageView.setImageDrawable(new PlaceholderDrawable(i2, this.theme.dark));
        }
        return imageView;
    }

    private String slotName(int i) {
        return Lang.slotDisplay(this.host, this.host.getSharedPreferences(PREFS, 0).getString("name_" + i, null), i);
    }

    private String formatDuration(long j) {
        if (j <= 0) {
            return Lang.tr(this.host, "baru saja");
        }
        long mins = (System.currentTimeMillis() - j) / 60000;
        if (mins < 1) {
            return Lang.tr(this.host, "baru saja");
        }
        if (mins < 60) {
            return mins + "m";
        }
        long hours = mins / 60;
        if (hours >= 24) {
            return Lang.tr(this.host, (hours / 24) + " hari");
        }
        long rem = mins % 60;
        return Lang.tr(this.host, rem > 0 ? hours + "j " + rem + "m" : hours + "j");
    }

    private String formatOpened(long j) {
        Calendar calendar = Calendar.getInstance();
        Calendar calendar2 = Calendar.getInstance();
        calendar2.setTimeInMillis(j);
        if (calendar.get(1) == calendar2.get(1) && calendar.get(6) == calendar2.get(6)) {
            return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(j));
        }
        return new SimpleDateFormat("d MMM, HH:mm", Lang.locale(this.host)).format(new Date(j));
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

    private static final class Glyph extends View {
        static final int CLOSE = 1;
        static final int LOCK = 2;
        static final int OPEN = 0;
        private final int color;
        private final int kind;
        private final Paint paint;

        Glyph(Context context, int i, int i2) {
            super(context);
            this.paint = new Paint(CLOSE);
            this.kind = i;
            this.color = i2;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width > 0.0f && height > 0.0f) {
                this.paint.setColor(this.color);
                this.paint.setStrokeCap(Paint.Cap.ROUND);
                if (this.kind == CLOSE) {
                    this.paint.setStyle(Paint.Style.STROKE);
                    this.paint.setStrokeWidth(Math.max(1.8f, 0.1f * width));
                    float f = width * 0.24f;
                    float f2 = height * 0.24f;
                    float f3 = width * 0.76f;
                    float f4 = height * 0.76f;
                    canvas.drawLine(f, f2, f3, f4, this.paint);
                    canvas.drawLine(f3, f2, f, f4, this.paint);
                    return;
                }
                if (this.kind == 0) {
                    this.paint.setStyle(Paint.Style.STROKE);
                    this.paint.setStrokeWidth(Math.max(1.8f, 0.09f * width));
                    this.paint.setStrokeJoin(Paint.Join.ROUND);
                    Path path = new Path();
                    float f5 = width * 0.38f;
                    float f6 = height * 0.14f;
                    path.moveTo(f5, f6);
                    float f7 = width * 0.86f;
                    path.lineTo(f7, f6);
                    float f8 = height * 0.62f;
                    path.lineTo(f7, f8);
                    canvas.drawPath(path, this.paint);
                    canvas.drawLine(width * 0.84f, height * 0.16f, f5, f8, this.paint);
                    Path path2 = new Path();
                    float f9 = 0.86f * height;
                    path2.moveTo(0.62f * width, f9);
                    float f10 = width * 0.14f;
                    path2.lineTo(f10, f9);
                    path2.lineTo(f10, height * 0.38f);
                    canvas.drawPath(path2, this.paint);
                    return;
                }
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setStrokeWidth(Math.max(1.8f, width * 0.1f));
                canvas.drawArc(new RectF(0.28f * width, 0.1f * height, 0.72f * width, 0.52f * height), 180.0f, 180.0f, false, this.paint);
                this.paint.setStyle(Paint.Style.FILL);
                RectF rectF = new RectF(0.16f * width, 0.44f * height, 0.84f * width, height * 0.9f);
                float f11 = width * 0.08f;
                canvas.drawRoundRect(rectF, f11, f11, this.paint);
            }
        }
    }
}
