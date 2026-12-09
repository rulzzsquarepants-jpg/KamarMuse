package id.fnatyx.musemulti;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/* JADX INFO: loaded from: classes.dex */
final class AuroraBackground extends Drawable {
    private final boolean dimmed;
    private RadialGradient magentaGlow;
    private Rect paintedBounds;
    private RadialGradient tealGlow;
    private final AppTheme theme;
    private RadialGradient violetGlow;
    private final Paint basePaint = new Paint();
    private final Paint veilPaint = new Paint();
    private final Paint glowPaint = new Paint(1);

    AuroraBackground(AppTheme appTheme, boolean z) {
        this.theme = appTheme;
        this.dimmed = z;
        this.basePaint.setColor(appTheme.bg);
        this.veilPaint.setColor((appTheme.bg & 16777215) | ((appTheme.dark ? 180 : 166) << 24));
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.width() <= 0 || bounds.height() <= 0) {
            return;
        }
        if (this.paintedBounds == null || !this.paintedBounds.equals(bounds)) {
            buildShaders(bounds);
            this.paintedBounds = new Rect(bounds);
        }
        canvas.drawRect(bounds, this.basePaint);
        this.glowPaint.setShader(this.violetGlow);
        canvas.drawRect(bounds, this.glowPaint);
        this.glowPaint.setShader(this.tealGlow);
        canvas.drawRect(bounds, this.glowPaint);
        this.glowPaint.setShader(this.magentaGlow);
        canvas.drawRect(bounds, this.glowPaint);
        this.glowPaint.setShader(null);
        if (this.dimmed) {
            canvas.drawRect(bounds, this.veilPaint);
        }
    }

    private void buildShaders(Rect rect) {
        float fWidth = rect.width();
        float fHeight = rect.height();
        if (this.theme.isObsidianLime()) {
            this.violetGlow = new RadialGradient(rect.left + (0.08f * fWidth), rect.top, fWidth * 1.05f, new int[]{1087831871, 14090047}, new float[]{0.0f, 0.62f}, Shader.TileMode.CLAMP);
            this.tealGlow = new RadialGradient(rect.left + fWidth, rect.top + (0.26f * fHeight), fWidth * 1.02f, new int[]{859791890, 4153874}, new float[]{0.0f, 0.58f}, Shader.TileMode.CLAMP);
            this.magentaGlow = new RadialGradient(rect.left + (0.55f * fWidth), rect.top + (fHeight * 1.08f), fWidth * 1.18f, new int[]{651624255, 14090047}, new float[]{0.0f, 0.6f}, Shader.TileMode.CLAMP);
        } else if (this.theme.dark) {
            this.violetGlow = new RadialGradient(rect.left + (0.08f * fWidth), rect.top, fWidth * 1.12f, new int[]{-646164993, 8146431}, new float[]{0.0f, 0.62f}, Shader.TileMode.CLAMP);
            this.tealGlow = new RadialGradient(rect.left + fWidth, rect.top + (0.26f * fHeight), fWidth * 1.08f, new int[]{-1089559113, 959927}, new float[]{0.0f, 0.58f}, Shader.TileMode.CLAMP);
            this.magentaGlow = new RadialGradient(rect.left + (0.55f * fWidth), rect.top + (fHeight * 1.08f), fWidth * 1.28f, new int[]{-1931794569, 14362487}, new float[]{0.0f, 0.6f}, Shader.TileMode.CLAMP);
        } else {
            this.violetGlow = new RadialGradient(rect.left + (0.08f * fWidth), rect.top, fWidth * 1.12f, new int[]{1940360186, 10980346}, new float[]{0.0f, 0.62f}, Shader.TileMode.CLAMP);
            this.tealGlow = new RadialGradient(rect.left + fWidth, rect.top + (0.26f * fHeight), fWidth * 1.08f, new int[]{1496175807, 3003583}, new float[]{0.0f, 0.58f}, Shader.TileMode.CLAMP);
            this.magentaGlow = new RadialGradient(rect.left + (0.55f * fWidth), rect.top + (fHeight * 1.08f), fWidth * 1.28f, new int[]{1643410102, 16020150}, new float[]{0.0f, 0.6f}, Shader.TileMode.CLAMP);
        }
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int i) {
        this.basePaint.setAlpha(i);
        this.veilPaint.setAlpha(i);
        this.glowPaint.setAlpha(i);
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
        this.basePaint.setColorFilter(colorFilter);
        this.veilPaint.setColorFilter(colorFilter);
        this.glowPaint.setColorFilter(colorFilter);
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -1;
    }
}
