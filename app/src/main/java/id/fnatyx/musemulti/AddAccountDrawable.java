package id.fnatyx.musemulti;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/* JADX INFO: loaded from: classes.dex */
final class AddAccountDrawable extends Drawable {
    private static final int VIOLET = -9683735;
    private final float density;
    private final int fillColor;
    private final int glyphColor;
    private final Paint paint = new Paint(1);
    private final int sizeHint;
    private final int strokeColor;

    AddAccountDrawable(int i, AppTheme appTheme, float f) {
        int i2;
        this.sizeHint = i;
        this.density = f;
        this.fillColor = appTheme.pillGlassFill;
        this.strokeColor = appTheme.pillGlassStroke;
        if (appTheme.isObsidianLime()) {
            i2 = appTheme.accent;
        } else {
            i2 = appTheme.dark ? -1 : VIOLET;
        }
        this.glyphColor = (i2 & 16777215) | (-872415232);
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        float fMin = Math.min(bounds.width(), bounds.height());
        if (fMin <= 0.0f) {
            return;
        }
        float fWidth = bounds.left + (bounds.width() / 2.0f);
        float fHeight = (bounds.height() / 2.0f) + bounds.top;
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(Math.max(1.0f, this.density * 1.2f));
        this.paint.setStrokeCap(Paint.Cap.ROUND);
        this.paint.setStrokeJoin(Paint.Join.ROUND);
        this.paint.setColor(this.glyphColor);
        canvas.drawCircle(fWidth, fHeight, 0.36f * fMin, this.paint);
        float f = fMin * 0.13f;
        canvas.drawLine(fWidth, fHeight - f, fWidth, fHeight + f, this.paint);
        canvas.drawLine(fWidth - f, fHeight, fWidth + f, fHeight, this.paint);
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
