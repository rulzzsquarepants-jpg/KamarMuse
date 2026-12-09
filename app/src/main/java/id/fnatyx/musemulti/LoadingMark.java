package id.fnatyx.musemulti;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.PathInterpolator;

/* JADX INFO: loaded from: classes.dex */
final class LoadingMark extends View {
    private static final long TURN_MS = 1050;
    private ValueAnimator animator;
    private final RectF oval;
    private final Paint paint;
    private float phase;

    LoadingMark(Context context) {
        super(context);
        this.paint = new Paint(1);
        this.oval = new RectF();
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        syncAnimator();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        stopAnimator();
        super.onDetachedFromWindow();
    }

    @Override // android.view.View
    protected void onVisibilityChanged(View view, int i) {
        super.onVisibilityChanged(view, i);
        syncAnimator();
    }

    private void syncAnimator() {
        if (isAttachedToWindow() && getVisibility() == 0) {
            startAnimator();
        } else {
            stopAnimator();
        }
    }

    private void startAnimator() {
        if (this.animator != null) {
            return;
        }
        this.animator = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.animator.setDuration(TURN_MS);
        this.animator.setRepeatCount(-1);
        this.animator.setInterpolator(new PathInterpolator(0.42f, 0.0f, 0.58f, 1.0f));
        this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: id.fnatyx.musemulti.LoadingMark$$ExternalSyntheticLambda0
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.m38lambda$startAnimator$0$idfnatyxmusemultiLoadingMark(valueAnimator);
            }
        });
        this.animator.start();
    }

    /* JADX INFO: renamed from: lambda$startAnimator$0$id-fnatyx-musemulti-LoadingMark, reason: not valid java name */
    /* synthetic */ void m38lambda$startAnimator$0$idfnatyxmusemultiLoadingMark(ValueAnimator valueAnimator) {
        this.phase = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        invalidate();
    }

    private void stopAnimator() {
        if (this.animator != null) {
            this.animator.cancel();
            this.animator = null;
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        if (width <= 0.0f || height <= 0.0f) {
            return;
        }
        float f = getResources().getDisplayMetrics().density;
        float f2 = width / 2.0f;
        float f3 = height / 2.0f;
        float fMin = Math.min(width, height) / 2.0f;
        AppTheme appThemeOf = AppTheme.of(getContext());
        double dSin = Math.sin(((double) this.phase) * 3.141592653589793d * 2.0d);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(appThemeOf.accent);
        this.paint.setAlpha((int) ((((dSin * 0.5d) + 0.5d) * 22.0d) + 30.0d));
        canvas.drawCircle(f2, f3, ((float) ((0.1d * dSin) + 0.8d)) * fMin, this.paint);
        float fMax = Math.max(2.0f, f * 2.4f);
        float f4 = fMin - fMax;
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(fMax);
        this.paint.setStrokeCap(Paint.Cap.ROUND);
        this.oval.set(f2 - f4, f3 - f4, f2 + f4, f3 + f4);
        this.paint.setColor(appThemeOf.accent);
        this.paint.setAlpha(42);
        canvas.drawCircle(f2, f3, f4, this.paint);
        this.paint.setAlpha(255);
        canvas.drawArc(this.oval, (this.phase * 360.0f) - 90.0f, 110.0f, false, this.paint);
        Bitmap bitmapGlyphBitmap = Brand.glyphBitmap(getContext(), appThemeOf.dark);
        if (bitmapGlyphBitmap != null) {
            float f5 = (fMin * 1.02f) / 2.0f;
            RectF rectF = new RectF(f2 - f5, f3 - f5, f2 + f5, f3 + f5);
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setAlpha(255);
            canvas.drawBitmap(bitmapGlyphBitmap, (Rect) null, rectF, this.paint);
        }
    }
}
