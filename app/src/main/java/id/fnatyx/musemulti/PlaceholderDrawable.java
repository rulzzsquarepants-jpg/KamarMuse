package id.fnatyx.musemulti;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/* JADX INFO: loaded from: classes.dex */
final class PlaceholderDrawable extends Drawable {
    private static final int DASH_COUNT = 14;
    private static final int VIOLET = -9683735;
    private static final int WHITE_ON_DARK = -1493172225;
    private final int color;
    private final Paint paint;
    private final int sizeHint;

    PlaceholderDrawable(int i) {
        this(i, false);
    }

    PlaceholderDrawable(int i, boolean z) {
        this.paint = new Paint(1);
        this.sizeHint = i;
        this.color = z ? WHITE_ON_DARK : VIOLET;
        this.paint.setColor(this.color);
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        float fMin = Math.min(bounds.width(), bounds.height());
        if (fMin <= 0.0f) {
            return;
        }
        float fWidth = bounds.left + ((bounds.width() - fMin) / 2.0f);
        float fHeight = bounds.top + ((bounds.height() - fMin) / 2.0f);
        float f = fMin / 2.0f;
        float f2 = fWidth + f;
        float f3 = fHeight + f;
        float f4 = 0.03f * fMin;
        float f5 = (fMin - f4) / 2.0f;
        float f6 = ((float) (((double) f5) * 6.283185307179586d)) / 14.0f;
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(f4);
        this.paint.setStrokeCap(Paint.Cap.ROUND);
        this.paint.setPathEffect(new DashPathEffect(new float[]{0.55f * f6, f6 * 0.45f}, 0.0f));
        canvas.drawCircle(f2, f3, f5, this.paint);
        this.paint.setPathEffect(null);
        float f7 = 0.06f * fMin;
        float f8 = fMin * 0.19f;
        this.paint.setStrokeWidth(f7);
        canvas.drawLine(f2 - f8, f3, f2 + f8, f3, this.paint);
        canvas.drawLine(f2, f3 - f8, f2, f3 + f8, this.paint);
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int i) {
        this.paint.setAlpha(i);
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
        this.paint.setColorFilter(colorFilter);
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -3;
    }

    @Override // android.graphics.drawable.Drawable
    public int getIntrinsicWidth() {
        return this.sizeHint;
    }

    @Override // android.graphics.drawable.Drawable
    public int getIntrinsicHeight() {
        return this.sizeHint;
    }
}
