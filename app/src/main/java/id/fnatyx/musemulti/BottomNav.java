package id.fnatyx.musemulti;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

final class BottomNav extends FrameLayout {
    private static final int SLOT_COUNT = 10;
    static final int TAB_AKUN = 0;
    private static final int TAB_COUNT = 4;
    static final int TAB_MONITOR = 1;
    static final int TAB_PENGATURAN = 3;
    static final int TAB_SESI = 2;
    private int active;
    private final TextView[] badges;
    private final FrameLayout[] cells;
    private final ArgbEvaluator colorEvaluator;
    private final float density;
    private final NavGlyph[] glyphs;
    private final TextView[] labels;
    private final Listener listener;
    private final View pill;
    private ValueAnimator pillAnim;
    private boolean pillPlaced;
    private int renderedBadgeCount;
    private final LinearLayout row;
    private float swipePosition;
    private final AppTheme theme;

    interface Listener {
        void onTabSelected(int i);
    }

    BottomNav(Activity activity, AppTheme appTheme, float f, int i, Listener listener) {
        super(activity);
        this.cells = new FrameLayout[TAB_COUNT];
        this.glyphs = new NavGlyph[TAB_COUNT];
        this.labels = new TextView[TAB_COUNT];
        this.badges = new TextView[TAB_COUNT];
        this.renderedBadgeCount = -1;
        this.swipePosition = Float.NaN;
        this.colorEvaluator = new ArgbEvaluator();
        this.theme = appTheme;
        this.density = f;
        this.listener = listener;
        this.active = i;
        setPadding(dp(6), dp(6), dp(6), dp(6));
        setBackground(new CardDrawable(appTheme.pillGlassFill, dp(30), dp(TAB_MONITOR), appTheme.pillGlassStroke));
        setElevation(dp(14));
        setOutlineAmbientShadowColor(1073741824);
        setOutlineSpotShadowColor(1073741824);
        setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        this.pill = new View(activity);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(appTheme.pillSolidBg);
        gradientDrawable.setCornerRadius(dp(24));
        this.pill.setBackground(gradientDrawable);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(TAB_AKUN, TAB_AKUN);
        layoutParams.gravity = 8388659;
        layoutParams.topMargin = dp(TAB_PENGATURAN);
        this.pill.setLayoutParams(layoutParams);
        addView(this.pill);
        setClipChildren(false);
        this.row = new LinearLayout(activity);
        this.row.setClipChildren(false);
        this.row.setOrientation(TAB_AKUN);
        this.row.setLayoutParams(new FrameLayout.LayoutParams(-1, -2));
        addView(this.row);
        int[] iArr = {TAB_AKUN, TAB_MONITOR, TAB_SESI, TAB_COUNT};
        String[] strArr = {"Akun", "Monitor", "Sesi", "Pengaturan"};
        for (int i2 = TAB_AKUN; i2 < TAB_COUNT; i2 += TAB_MONITOR) {
            this.row.addView(buildCell(activity, i2, iArr[i2], strArr[i2]));
        }
        refreshBadges();
    }

    private View buildCell(Activity activity, final int i, int i2, String str) {
        boolean z = (i == this.active);
        AppTheme appTheme = this.theme;
        int i3 = z ? appTheme.pillSolidText : appTheme.textMuted;
        FrameLayout frameLayout = new FrameLayout(activity);
        frameLayout.setLayoutParams(new LinearLayout.LayoutParams(TAB_AKUN, -2, 1.0f));
        frameLayout.setClipChildren(false);
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(TAB_MONITOR);
        linearLayout.setGravity(TAB_MONITOR);
        linearLayout.setPadding(TAB_AKUN, dp(7), TAB_AKUN, dp(7));
        linearLayout.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        linearLayout.setClickable(true);
        linearLayout.setOnClickListener(view -> {
            if (i != this.active && this.listener != null) {
                this.listener.onTabSelected(i);
            }
        });
        NavGlyph navGlyph = new NavGlyph(activity, i2, i3);
        navGlyph.setLayoutParams(new LinearLayout.LayoutParams(dp(22), dp(22)));
        linearLayout.addView(navGlyph);
        TextView textView = new TextView(activity);
        textView.setText(Lang.tr(activity, str));
        textView.setTextColor(i3);
        textView.setTextSize(11.0f);
        if (z) {
            textView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        textView.setSingleLine(true);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.topMargin = dp(TAB_SESI);
        textView.setLayoutParams(layoutParams);
        linearLayout.addView(textView);
        frameLayout.addView(linearLayout);
        if (i == TAB_SESI) {
            TextView textView2 = new TextView(activity);
            textView2.setTextColor(this.theme.onAccent);
            textView2.setTextSize(9.0f);
            textView2.setTypeface(Typeface.DEFAULT_BOLD);
            textView2.setGravity(17);
            textView2.setIncludeFontPadding(false);
            textView2.setSingleLine(true);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setShape(TAB_MONITOR);
            gradientDrawable.setColor(this.theme.accent);
            textView2.setBackground(gradientDrawable);
            int iDp = dp(16);
            FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(iDp, iDp);
            layoutParams2.gravity = 49;
            layoutParams2.leftMargin = dp(11);
            layoutParams2.topMargin = dp(TAB_PENGATURAN);
            textView2.setLayoutParams(layoutParams2);
            textView2.setVisibility(8);
            frameLayout.addView(textView2);
            this.badges[i] = textView2;
        }
        this.cells[i] = frameLayout;
        this.glyphs[i] = navGlyph;
        this.labels[i] = textView;
        return frameLayout;
    }

    @Override
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        if (this.cells[TAB_AKUN] == null || this.cells[TAB_AKUN].getWidth() <= 0) {
            return;
        }
        if (!Float.isNaN(this.swipePosition)) {
            setSwipeProgress(this.swipePosition);
        } else if (this.pillAnim == null) {
            seatPill(this.active);
        }
        this.pillPlaced = true;
    }

    private int pillWidth() {
        int iDp = dp(22);
        for (int i = TAB_AKUN; i < TAB_COUNT; i += TAB_MONITOR) {
            TextView textView = this.labels[i];
            Paint paint = new Paint(textView.getPaint());
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            int iCeil = (int) Math.ceil(paint.measureText(textView.getText().toString()));
            if (iCeil > iDp) {
                iDp = iCeil;
            }
        }
        int iDp2 = iDp + dp(32);
        int width = this.cells[TAB_AKUN].getWidth() - dp(TAB_COUNT);
        if (width > 0 && iDp2 > width) {
            return width;
        }
        return iDp2;
    }

    private int pillHeight() {
        return this.cells[TAB_AKUN].getHeight() - dp(6);
    }

    private void seatPill(int i) {
        if (this.cells[i].getWidth() <= 0) {
            return;
        }
        ensurePillSize();
        this.pill.setX(pillXFor(i));
    }

    private void ensurePillSize() {
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.pill.getLayoutParams();
        int iPillWidth = pillWidth();
        int iPillHeight = pillHeight();
        if (layoutParams.width != iPillWidth || layoutParams.height != iPillHeight) {
            layoutParams.width = iPillWidth;
            layoutParams.height = iPillHeight;
            this.pill.setLayoutParams(layoutParams);
        }
    }

    private float pillXFor(int i) {
        return this.row.getLeft() + this.cells[i].getLeft() + ((this.cells[i].getWidth() - pillWidth()) / 2.0f);
    }

    int getActive() {
        return this.active;
    }

    void setSwipeProgress(float f) {
        if (this.cells[TAB_AKUN] == null || this.cells[TAB_AKUN].getWidth() <= 0) {
            return;
        }
        if (this.pillAnim != null) {
            this.pillAnim.cancel();
            this.pillAnim = null;
        }
        this.swipePosition = Math.max(0.0f, Math.min(3.0f, f));
        ensurePillSize();
        int iFloor = (int) Math.floor(this.swipePosition);
        int iMin = Math.min(TAB_PENGATURAN, iFloor + TAB_MONITOR);
        float f2 = this.swipePosition - iFloor;
        float fPillXFor = pillXFor(iFloor);
        this.pill.setX(fPillXFor + ((pillXFor(iMin) - fPillXFor) * f2));
        int iRound = Math.round(this.swipePosition);
        for (int i = TAB_AKUN; i < TAB_COUNT; i++) {
            applyColors(i, ((Integer) this.colorEvaluator.evaluate(Math.max(0.0f, 1.0f - Math.abs(this.swipePosition - i)), Integer.valueOf(this.theme.textMuted), Integer.valueOf(this.theme.pillSolidText))).intValue());
            this.labels[i].setTypeface(i == iRound ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        }
        this.pillPlaced = true;
    }

    void finishSwipe(int i) {
        this.swipePosition = Float.NaN;
        if (this.pillAnim != null) {
            this.pillAnim.cancel();
            this.pillAnim = null;
        }
        this.active = i;
        seatPill(i);
        for (int i2 = TAB_AKUN; i2 < TAB_COUNT; i2++) {
            applyColors(i2, i2 == i ? this.theme.pillSolidText : this.theme.textMuted);
            this.labels[i2].setTypeface(i2 == i ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        }
    }

    void setActive(final int i, boolean z) {
        this.swipePosition = Float.NaN;
        if (i == this.active) {
            return;
        }
        final int i2 = this.active;
        this.active = i;
        this.labels[i2].setTypeface(Typeface.DEFAULT);
        this.labels[i].setTypeface(Typeface.DEFAULT_BOLD);
        if (this.pillAnim != null) {
            this.pillAnim.cancel();
            this.pillAnim = null;
        }
        final int i3 = this.theme.pillSolidText;
        final int i4 = this.theme.textMuted;
        if (!z || !this.pillPlaced || this.cells[i].getWidth() <= 0) {
            seatPill(i);
            applyColors(i2, i4);
            applyColors(i, i3);
            return;
        }
        final float x = this.pill.getX();
        final float fPillXFor = pillXFor(i);
        final ArgbEvaluator argbEvaluator = new ArgbEvaluator();
        this.pillAnim = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.pillAnim.setDuration(250L);
        this.pillAnim.setInterpolator(NavAnim.EMPHASIZED);
        this.pillAnim.addUpdateListener(valueAnimator -> {
            float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
            this.pill.setX(x + ((fPillXFor - x) * fFloatValue));
            applyColors(i2, ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(i3), Integer.valueOf(i4))).intValue());
            applyColors(i, ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(i4), Integer.valueOf(i3))).intValue());
        });
        this.pillAnim.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animator) {
                BottomNav.this.pillAnim = null;
            }

            @Override
            public void onAnimationCancel(Animator animator) {
                BottomNav.this.pillAnim = null;
            }
        });
        this.pillAnim.start();
    }

    private void applyColors(int i, int i2) {
        this.glyphs[i].setColor(i2);
        this.labels[i].setTextColor(i2);
    }

    void refreshBadges() {
        setBadge(TAB_SESI, SlotStore.warmSlots(getContext(), SLOT_COUNT).size());
    }

    private void setBadge(int i, int i2) {
        TextView textView = this.badges[i];
        if (textView == null) {
            return;
        }
        boolean z = (this.renderedBadgeCount >= 0 && this.renderedBadgeCount != i2);
        this.renderedBadgeCount = i2;
        if (i2 <= 0) {
            textView.setVisibility(8);
            return;
        }
        textView.setText(i2 > 99 ? "99" : Integer.toString(i2));
        textView.setVisibility(TAB_AKUN);
        if (z) {
            MotionFx.badgePop(textView);
        }
    }

    private int dp(int i) {
        return Math.round(i * this.density);
    }

    private static final class NavGlyph extends View {
        static final int CHIP = 2;
        static final int GEAR = 4;
        static final int PEOPLE = 0;
        static final int PULSE = 1;
        private final Path cog;
        private float cogSize;
        private int color;
        private final int kind;
        private final Paint paint;

        NavGlyph(Context context, int i, int i2) {
            super(context);
            this.paint = new Paint(PULSE);
            this.cog = new Path();
            this.cogSize = -1.0f;
            this.kind = i;
            this.color = i2;
        }

        void setColor(int i) {
            if (this.color != i) {
                this.color = i;
                invalidate();
            }
        }

        private float u(float f) {
            return f / 24.0f;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width <= 0.0f || height <= 0.0f) {
                return;
            }
            float fU = u(width);
            this.paint.setColor(this.color);
            this.paint.setStyle(Paint.Style.STROKE);
            float f = fU * 2.0f;
            this.paint.setStrokeWidth(f);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setStrokeJoin(Paint.Join.ROUND);
            if (this.kind == 0) {
                canvas.drawCircle(12.0f * fU, 7.0f * fU, 4.0f * fU, this.paint);
                Path path = new Path();
                float f2 = 19.0f * fU;
                float f3 = 21.0f * fU;
                path.moveTo(f2, f3);
                path.lineTo(f2, f2);
                float f4 = 15.0f * fU;
                float f5 = 23.0f * fU;
                path.arcTo(new RectF(11.0f * fU, f4, f2, f5), 0.0f, -90.0f);
                path.lineTo(9.0f * fU, f4);
                float f6 = 5.0f * fU;
                path.arcTo(new RectF(f6, f4, fU * 13.0f, f5), 270.0f, -90.0f);
                path.lineTo(f6, f3);
                canvas.drawPath(path, this.paint);
                return;
            }
            if (this.kind != PULSE) {
                if (this.kind == GEAR) {
                    if (this.cogSize != width) {
                        this.cogSize = width;
                        buildCog(width / 2.0f, height / 2.0f, (width * 0.92f) / 24.0f);
                    }
                    canvas.drawPath(this.cog, this.paint);
                    return;
                }
                float f7 = 4.0f * fU;
                float f8 = fU * 20.0f;
                canvas.drawRoundRect(new RectF(f7, f7, f8, f8), f, f, this.paint);
                float f9 = 9.0f * fU;
                float f10 = 15.0f * fU;
                canvas.drawRect(f9, f9, f10, f10, this.paint);
                canvas.drawLine(f9, f, f9, f7, this.paint);
                canvas.drawLine(f10, f, f10, f7, this.paint);
                float f11 = fU * 22.0f;
                canvas.drawLine(f9, f8, f9, f11, this.paint);
                canvas.drawLine(f10, f8, f10, f11, this.paint);
                canvas.drawLine(f, f9, f7, f9, this.paint);
                canvas.drawLine(f, f10, f7, f10, this.paint);
                canvas.drawLine(f8, f9, f11, f9, this.paint);
                canvas.drawLine(f8, f10, f11, f10, this.paint);
                return;
            }
            Path path2 = new Path();
            float f12 = 12.0f * fU;
            path2.moveTo(22.0f * fU, f12);
            path2.lineTo(18.0f * fU, f12);
            path2.lineTo(15.0f * fU, 21.0f * fU);
            path2.lineTo(9.0f * fU, 3.0f * fU);
            path2.lineTo(fU * 6.0f, f12);
            path2.lineTo(f, f12);
            canvas.drawPath(path2, this.paint);
        }

        private void buildCog(float f, float f2, float f3) {
            double d;
            this.cog.reset();
            float f4 = 9.4f * f3;
            float f5 = 7.3f * f3;
            float f6 = 3.6f * f3;
            double radians = Math.toRadians(9.0d);
            double radians2 = Math.toRadians(15.0d);
            for (int i = PEOPLE; i <= 360; i++) {
                double d2 = ((double) i) * (6.283185307179586d / 360.0d);
                double dAbs = Math.abs(((d2 + 0.39269908169872414d) % 0.7853981633974483d) - 0.39269908169872414d);
                if (dAbs <= radians) {
                    d = f4;
                } else if (dAbs <= radians2) {
                    d = f4 + ((f5 - f4) * ((dAbs - radians) / (radians2 - radians)));
                } else {
                    d = f5;
                }
                double d3 = d2 - 1.5707963267948966d;
                float fCos = ((float) (Math.cos(d3) * d)) + f;
                float fSin = ((float) (d * Math.sin(d3))) + f2;
                if (i == 0) {
                    this.cog.moveTo(fCos, fSin);
                } else {
                    this.cog.lineTo(fCos, fSin);
                }
            }
            this.cog.close();
            this.cog.addCircle(f, f2, f6, Path.Direction.CW);
        }
    }
}
