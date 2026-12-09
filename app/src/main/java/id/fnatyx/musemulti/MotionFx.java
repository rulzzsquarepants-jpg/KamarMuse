package id.fnatyx.musemulti;

import android.view.View;
import android.view.animation.OvershootInterpolator;

/* JADX INFO: loaded from: classes.dex */
final class MotionFx {
    private MotionFx() {
    }

    static void badgePop(View view) {
        if (view == null) {
            return;
        }
        view.animate().cancel();
        view.setScaleX(0.55f);
        view.setScaleY(0.55f);
        view.setAlpha(0.0f);
        view.animate().scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(220L).setInterpolator(new OvershootInterpolator(1.35f)).start();
    }

    static void textSwapIn(View view) {
        if (view == null) {
            return;
        }
        float f = view.getResources().getDisplayMetrics().density * 5.0f;
        view.animate().cancel();
        view.setAlpha(0.0f);
        view.setTranslationY(f);
        view.animate().alpha(1.0f).translationY(0.0f).setDuration(190L).setInterpolator(NavAnim.EMPHASIZED).start();
    }
}
