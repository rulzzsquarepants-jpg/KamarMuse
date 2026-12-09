package id.fnatyx.musemulti;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/* JADX INFO: loaded from: classes.dex */
final class CardDrawable extends Drawable {
    private final int fillColor;
    private final float radiusPx;
    private final int strokeColor;
    private final float strokePx;
    private final Paint paint = new Paint(1);
    private final RectF rect = new RectF();

    CardDrawable(int i, float f, float f2, int i2) {
        this.fillColor = i;
        this.radiusPx = f;
        this.strokePx = f2;
        this.strokeColor = i2;
    }

    static CardDrawable glass(AppTheme appTheme, float f, float f2) {
        return new CardDrawable(appTheme.glassFill, f, f2, appTheme.glassStroke);
    }

    static CardDrawable glassTile(AppTheme appTheme, float f, float f2) {
        return new CardDrawable(appTheme.tileGlassFill, f, f2, appTheme.tileGlassStroke);
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.width() <= 0 || bounds.height() <= 0) {
            return;
        }
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(this.fillColor);
        this.rect.set(bounds);
        canvas.drawRoundRect(this.rect, this.radiusPx, this.radiusPx, this.paint);
        if (this.strokePx > 0.0f) {
            float f = this.strokePx / 2.0f;
            this.rect.set(bounds.left + f, bounds.top + f, bounds.right - f, bounds.bottom - f);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(this.strokePx);
            this.paint.setColor(this.strokeColor);
            float fMax = Math.max(0.0f, this.radiusPx - f);
            canvas.drawRoundRect(this.rect, fMax, fMax, this.paint);
        }
    }

    @Override // android.graphics.drawable.Drawable
    public void getOutline(Outline outline) {
        outline.setRoundRect(getBounds(), this.radiusPx);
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
}
