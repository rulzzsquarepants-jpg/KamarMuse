package id.fnatyx.musemulti;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.widget.ScrollView;

/* JADX INFO: loaded from: classes.dex */
final class GlassEdge {
    private GlassEdge() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int withAlpha(int i, int i2) {
        return Color.argb(i2, Color.red(i), Color.green(i), Color.blue(i));
    }

    static Drawable headerScrim(AppTheme appTheme) {
        return new HeaderScrimDrawable(appTheme.bg);
    }

    private static final class HeaderScrimDrawable extends Drawable {
        private final int baseColor;
        private ColorFilter colorFilter;
        private final Paint paint = new Paint(1);
        private final Paint maskPaint = new Paint();
        private int alpha = 255;

        HeaderScrimDrawable(int i) {
            this.baseColor = i;
            this.maskPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.width() <= 0 || bounds.height() <= 0) {
                return;
            }
            this.paint.setShader(new LinearGradient(0.0f, bounds.top, 0.0f, bounds.bottom, new int[]{GlassEdge.withAlpha(this.baseColor, 132), GlassEdge.withAlpha(this.baseColor, 96), GlassEdge.withAlpha(this.baseColor, 36), GlassEdge.withAlpha(this.baseColor, 0)}, new float[]{0.0f, 0.45f, 0.8f, 1.0f}, Shader.TileMode.CLAMP));
            this.paint.setAlpha(this.alpha);
            this.paint.setColorFilter(this.colorFilter);
            int iSaveLayer = canvas.saveLayer(bounds.left, bounds.top, bounds.right, bounds.bottom, null);
            canvas.drawRect(bounds, this.paint);
            this.maskPaint.setShader(new LinearGradient(bounds.left, 0.0f, bounds.right, 0.0f, new int[]{0, -16777216, -16777216, 0}, new float[]{0.0f, 0.22f, 0.78f, 1.0f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.maskPaint);
            canvas.restoreToCount(iSaveLayer);
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
            this.alpha = i;
            invalidateSelf();
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
            this.colorFilter = colorFilter;
            invalidateSelf();
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }
    }

    static GradientDrawable bottomScrim(AppTheme appTheme) {
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{withAlpha(appTheme.bg, 0), withAlpha(appTheme.bg, 64), withAlpha(appTheme.bg, 168), withAlpha(appTheme.bg, 216)});
    }

    static void scrollFade(ScrollView scrollView, float f) {
        scrollView.setVerticalFadingEdgeEnabled(true);
        scrollView.setFadingEdgeLength(Math.round(f * 56.0f));
        scrollView.setClipToPadding(false);
    }
}
