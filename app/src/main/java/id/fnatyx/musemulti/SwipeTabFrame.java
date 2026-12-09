package id.fnatyx.musemulti;

import android.content.Context;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.SeekBar;

/* JADX INFO: loaded from: classes.dex */
final class SwipeTabFrame extends FrameLayout {
    private int activePointerId;
    private boolean directionLockedOut;
    private float downX;
    private float downY;
    private boolean dragging;
    private final float edgeGuardPx;
    private boolean gestureBlocked;
    private float lastDx;
    private final Listener listener;
    private float releaseVelocityX;
    private final int touchSlop;
    private boolean tracking;
    private VelocityTracker velocityTracker;

    interface Listener {
        boolean canSwipe();

        void onSwipeCancel();

        void onSwipeDrag(float f);

        void onSwipeEnd(float f, float f2);
    }

    SwipeTabFrame(Context context, Listener listener) {
        super(context);
        this.activePointerId = -1;
        this.listener = listener;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        this.edgeGuardPx = getResources().getDisplayMetrics().density * 20.0f;
        setClipChildren(true);
        setClipToPadding(false);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            recycleVelocityTracker();
            this.velocityTracker = VelocityTracker.obtain();
        }
        if (this.velocityTracker != null) {
            this.velocityTracker.addMovement(motionEvent);
            if (actionMasked == 1 && this.activePointerId != -1) {
                this.velocityTracker.computeCurrentVelocity(1000);
                this.releaseVelocityX = this.velocityTracker.getXVelocity(this.activePointerId);
            }
        }
        boolean zDispatchTouchEvent = super.dispatchTouchEvent(motionEvent);
        if (actionMasked == 1 || actionMasked == 3) {
            recycleVelocityTracker();
        }
        return zDispatchTouchEvent;
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (this.gestureBlocked) {
            if (actionMasked == 1 || actionMasked == 3) {
                resetGesture();
            }
            return true;
        }
        switch (actionMasked) {
            case 0:
                beginTracking(motionEvent);
                return false;
            case 1:
            case 3:
                resetGesture();
                return false;
            case 2:
                if (this.dragging) {
                    return true;
                }
                return maybeStartDrag(motionEvent);
            case 4:
            default:
                return false;
            case 5:
                if (this.dragging) {
                    cancelDrag();
                    this.gestureBlocked = true;
                    return true;
                }
                resetGesture();
                this.gestureBlocked = true;
                return true;
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (this.gestureBlocked) {
            if (actionMasked == 1 || actionMasked == 3) {
                resetGesture();
            }
            return true;
        }
        switch (actionMasked) {
            case 0:
                if (!this.tracking) {
                    beginTracking(motionEvent);
                }
                break;
            case 1:
                if (this.dragging) {
                    updateDrag(motionEvent);
                    float f = this.lastDx;
                    float f2 = this.releaseVelocityX;
                    resetGesture();
                    this.listener.onSwipeEnd(f, f2);
                } else {
                    resetGesture();
                }
                break;
            case 2:
                if (this.dragging || maybeStartDrag(motionEvent)) {
                    updateDrag(motionEvent);
                }
                break;
            case 3:
                if (this.dragging) {
                    cancelDrag();
                } else {
                    resetGesture();
                }
                break;
            case 5:
                if (this.dragging) {
                    cancelDrag();
                }
                this.gestureBlocked = true;
                break;
        }
        return true;
    }

    private void beginTracking(MotionEvent motionEvent) {
        resetGesture();
        if (this.listener == null || !this.listener.canSwipe()) {
            return;
        }
        float x = motionEvent.getX();
        if (x < this.edgeGuardPx || x > getWidth() - this.edgeGuardPx || startsOnProtectedControl(motionEvent.getRawX(), motionEvent.getRawY())) {
            return;
        }
        this.tracking = true;
        this.activePointerId = motionEvent.getPointerId(0);
        this.downX = x;
        this.downY = motionEvent.getY();
        this.lastDx = 0.0f;
        this.releaseVelocityX = 0.0f;
    }

    private boolean maybeStartDrag(MotionEvent motionEvent) {
        if (!this.tracking || this.directionLockedOut) {
            return false;
        }
        int iFindPointerIndex = motionEvent.findPointerIndex(this.activePointerId);
        if (iFindPointerIndex < 0) {
            resetGesture();
            return false;
        }
        float x = motionEvent.getX(iFindPointerIndex) - this.downX;
        float y = motionEvent.getY(iFindPointerIndex) - this.downY;
        float fAbs = Math.abs(x);
        float fAbs2 = Math.abs(y);
        if (fAbs <= this.touchSlop && fAbs2 <= this.touchSlop) {
            return false;
        }
        if (fAbs2 > this.touchSlop && fAbs2 >= fAbs) {
            this.directionLockedOut = true;
            return false;
        }
        if (fAbs <= this.touchSlop || fAbs < fAbs2 * 1.35f) {
            return false;
        }
        this.dragging = true;
        if (getParent() != null) {
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        return true;
    }

    private void updateDrag(MotionEvent motionEvent) {
        int iFindPointerIndex = motionEvent.findPointerIndex(this.activePointerId);
        if (iFindPointerIndex < 0) {
            return;
        }
        this.lastDx = motionEvent.getX(iFindPointerIndex) - this.downX;
        this.listener.onSwipeDrag(this.lastDx);
    }

    private void cancelDrag() {
        resetGesture();
        this.listener.onSwipeCancel();
    }

    private void resetGesture() {
        this.tracking = false;
        this.dragging = false;
        this.directionLockedOut = false;
        this.gestureBlocked = false;
        this.activePointerId = -1;
        this.lastDx = 0.0f;
        this.releaseVelocityX = 0.0f;
    }

    private void recycleVelocityTracker() {
        if (this.velocityTracker != null) {
            this.velocityTracker.recycle();
            this.velocityTracker = null;
        }
    }

    private boolean startsOnProtectedControl(float f, float f2) {
        for (int i = 0; i < getChildCount(); i++) {
            View childAt = getChildAt(i);
            if (childAt.getVisibility() == 0 && isProtectedAt(childAt, f, f2)) {
                return true;
            }
        }
        return false;
    }

    private boolean isProtectedAt(View view, float f, float f2) {
        if (view.getVisibility() != 0) {
            return false;
        }
        if ((view instanceof CompoundButton) || (view instanceof EditText) || (view instanceof SeekBar) || (view instanceof HorizontalScrollView) || (view instanceof WebView)) {
            Rect rect = new Rect();
            return view.getGlobalVisibleRect(rect) && rect.contains(Math.round(f), Math.round(f2));
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                if (isProtectedAt(viewGroup.getChildAt(i), f, f2)) {
                    return true;
                }
            }
        }
        return false;
    }
}
