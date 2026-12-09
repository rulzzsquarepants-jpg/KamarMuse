package id.fnatyx.musemulti;

import android.app.Activity;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import id.fnatyx.musemulti.free.R;

/* JADX INFO: loaded from: classes.dex */
final class NavAnim {
    static final Interpolator EMPHASIZED = new PathInterpolator(0.2f, 0.0f, 0.0f, 1.0f);
    static final long PUSH_MS = 300;
    static final long TAB_MS = 250;

    private NavAnim() {
    }

    static void push(Activity activity) {
        activity.overridePendingTransition(R.anim.push_in, R.anim.push_out);
    }

    static void pop(Activity activity) {
        activity.overridePendingTransition(R.anim.pop_in, R.anim.pop_out);
    }
}
