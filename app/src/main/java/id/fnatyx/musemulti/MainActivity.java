package id.fnatyx.musemulti;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import id.fnatyx.musemulti.free.R;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int AVATAR_RING = -593430;
    private static final int CARD_STROKE = -923168;
    private static final int CREAM = -329742;
    private static final int DOT = -2569022;
    private static final int GAP = 9;
    private static final int GLOW = -1054977;
    private static final int HAIRLINE = -2504459;
    private static final int MAX_CONTENT_DP = 840;
    private static final String PREFS = "slot_names";
    private static final int REQ_PICK_CUSTOM_AVATAR = 1873;
    private static final int SIDE_PAD = 16;
    private static final String STATE_AVATAR_SLOT = "avatar_slot";
    private static final String STATE_TAB = "tab";
    private static final int SUBTITLE = -6255747;
    private static final int TEXT_DARK = -13950176;
    private static final int TEXT_MUTED = -6648959;
    private static final int VIOLET = -9683735;
    private static final int VIOLET_SOFT = -8626986;
    private View akunHeader;
    private FrameLayout akunRoot;
    private View bottomFade;
    private BottomNav bottomNav;
    private boolean compact;
    private LinearLayout content;
    private boolean createdDark;
    private int createdStyle;
    private float density;
    private MonitorTab monitorTab;
    private LinearLayout navHolder;
    private TabPage[] pages;
    private SharedPreferences prefs;
    private FrameLayout rootLayout;
    private ScrollView scrollView;
    private SesiTab sesiTab;
    private SettingsTab settingsTab;
    private boolean swipeDragging;
    private float swipeDx;
    private Runnable tabAnimEndAction;
    private int tabAnimGeneration;
    private boolean tabAnimating;
    private ValueAnimator tabAnimator;
    private SwipeTabFrame tabFrame;
    private AppTheme theme;
    private Bitmap wallpaperBmp;
    private static final Class<?>[] ACCOUNTS = {Acc1Activity.class, Acc2Activity.class, Acc3Activity.class, Acc4Activity.class, Acc5Activity.class, Acc6Activity.class, Acc7Activity.class, Acc8Activity.class, Acc9Activity.class, Acc10Activity.class};
    private static final int CARD_BG = -1;
    private static int sRestoreTab = CARD_BG;
    private int pendingAvatarIdx = CARD_BG;
    private int currentTab = 0;
    private int swipeTarget = CARD_BG;
    private int swipePrepared = CARD_BG;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String lastUnreadSig = "";
    private final Runnable unreadPoll = new Runnable() {
        @Override
        public void run() {
            if (MainActivity.this.currentTab == 0 && !MainActivity.this.isFinishing() && !MainActivity.this.unreadSig().equals(MainActivity.this.lastUnreadSig)) {
                MainActivity.this.rebuildAkunContent();
            }
            MainActivity.this.handler.postDelayed(this, 20000L);
        }
    };
    private String lastWorkSig = "";
    private int broadcastCurrentSlot = CARD_BG;
    private int renderedTalkUnread = CARD_BG;
    private final int[] renderedSlotUnread = new int[ACCOUNTS.length];
    private final boolean[] slotUnreadPrimed = new boolean[ACCOUNTS.length];
    private final String[] renderedStatusLabels = new String[ACCOUNTS.length];
    private final boolean[] statusLabelPrimed = new boolean[ACCOUNTS.length];
    private long lastTalkDocRefreshAt = 0;
    private final Runnable workPoll = new Runnable() {
        @Override
        public void run() {
            if (MainActivity.this.currentTab == 0 && !MainActivity.this.isFinishing()) {
                if (!MainActivity.this.tabAnimating && !MainActivity.this.swipeDragging && !MainActivity.this.workSig().equals(MainActivity.this.lastWorkSig)) {
                    MainActivity.this.rebuildAkunContent();
                }
            }
            MainActivity.this.handler.postDelayed(this, 2000L);
        }
    };
    private long wallpaperStamp = -1;

    @Override
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(AppTheme.pinnedContext(context));
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.prefs = getSharedPreferences(PREFS, 0);
        this.density = getResources().getDisplayMetrics().density;
        this.theme = AppTheme.of(this);
        this.createdDark = this.theme.dark;
        this.createdStyle = this.theme.style;
        this.rootLayout = new FrameLayout(this);
        this.rootLayout.setBackground(makeBackground());
        this.tabFrame = new SwipeTabFrame(this, new SwipeTabFrame.Listener() {
            @Override
            public boolean canSwipe() {
                return MainActivity.this.canSwipeTabs();
            }

            @Override
            public void onSwipeDrag(float f) {
                MainActivity.this.handleSwipeDrag(f);
            }

            @Override
            public void onSwipeEnd(float f, float f2) {
                MainActivity.this.handleSwipeEnd(f, f2);
            }

            @Override
            public void onSwipeCancel() {
                MainActivity.this.handleSwipeCancel();
            }
        });
        this.tabFrame.setLayoutParams(new FrameLayout.LayoutParams(CARD_BG, CARD_BG));
        this.rootLayout.addView(this.tabFrame);
        this.scrollView = new ScrollView(this);
        this.scrollView.setVerticalScrollBarEnabled(false);
        this.scrollView.setHorizontalScrollBarEnabled(false);
        this.scrollView.setFillViewport(true);
        GlassEdge.scrollFade(this.scrollView, this.density);
        this.scrollView.setLayoutParams(new FrameLayout.LayoutParams(CARD_BG, CARD_BG));
        this.content = new LinearLayout(this);
        this.content.setOrientation(1);
        this.scrollView.addView(this.content);
        this.akunRoot = new FrameLayout(this);
        this.akunRoot.setLayoutParams(new FrameLayout.LayoutParams(CARD_BG, CARD_BG));
        this.akunRoot.addView(this.scrollView);
        this.tabFrame.addView(this.akunRoot);
        this.monitorTab = new MonitorTab(this, this.theme, this.density);
        this.sesiTab = new SesiTab(this, this.theme, this.density);
        this.settingsTab = new SettingsTab(this, this.theme, this.density);
        this.pages = new TabPage[4];
        this.pages[0] = new TabPage() {
            @Override
            public View view() {
                return MainActivity.this.akunRoot;
            }

            @Override
            public void onShow() {
                MainActivity.this.showAkunPage();
            }

            @Override
            public void onHide() {
            }
        };
        this.pages[1] = this.monitorTab;
        this.pages[2] = this.sesiTab;
        this.pages[3] = this.settingsTab;
        for (int i2 = 1; i2 < this.pages.length; i2++) {
            View view = this.pages[i2].view();
            view.setLayoutParams(new FrameLayout.LayoutParams(CARD_BG, CARD_BG));
            view.setVisibility(8);
            this.tabFrame.addView(view);
        }
        if (bundle != null) {
            this.pendingAvatarIdx = bundle.getInt(STATE_AVATAR_SLOT, CARD_BG);
        }
        int initialTab;
        if (sRestoreTab >= 0) {
            initialTab = sRestoreTab;
            sRestoreTab = CARD_BG;
        } else if (bundle == null) {
            initialTab = 0;
        } else {
            initialTab = bundle.getInt(STATE_TAB, 0);
        }
        if (initialTab < 0 || initialTab >= this.pages.length) {
            initialTab = 0;
        }
        this.currentTab = initialTab;
        if (this.currentTab != 0) {
            this.akunRoot.setVisibility(8);
            this.pages[this.currentTab].view().setVisibility(0);
        }
        clearPageBackgrounds();
        this.bottomFade = new View(this);
        this.bottomFade.setBackground(GlassEdge.bottomScrim(this.theme));
        this.bottomFade.setClickable(false);
        this.bottomFade.setFocusable(false);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(CARD_BG, dp(148));
        layoutParams.gravity = 80;
        this.bottomFade.setLayoutParams(layoutParams);
        this.rootLayout.addView(this.bottomFade);
        this.navHolder = new LinearLayout(this);
        this.navHolder.setOrientation(1);
        this.navHolder.setPadding(dp(SIDE_PAD), dp(8), dp(SIDE_PAD), dp(12));
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(CARD_BG, -2);
        layoutParams2.gravity = 80;
        this.navHolder.setLayoutParams(layoutParams2);
        this.rootLayout.addView(this.navHolder);
        this.bottomNav = new BottomNav(this, this.theme, this.density, this.currentTab, this::selectTab);
        this.navHolder.addView(this.bottomNav);
        setContentView(this.rootLayout);
        AppTheme.applyChrome(this);
        AppTheme.applyHighRefresh(getWindow());
        buildContent();
        this.handler.postDelayed(this.unreadPoll, 20000L);
        this.handler.postDelayed(this.workPoll, 2000L);
    }

    @Override
    protected void onDestroy() {
        this.handler.removeCallbacks(this.unreadPoll);
        this.handler.removeCallbacks(this.workPoll);
        cancelTabAnimatorOnly();
        super.onDestroy();
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppTheme.applyChrome(this);
        AppTheme appThemeOf = AppTheme.of(this);
        if (appThemeOf.dark != this.createdDark || appThemeOf.style != this.createdStyle) {
            sRestoreTab = this.currentTab;
            recreate();
            return;
        }
        this.pages[this.currentTab].onShow();
        if (this.bottomNav != null) {
            this.bottomNav.refreshBadges();
        }
        this.handler.removeCallbacks(this.workPoll);
        this.handler.postDelayed(this.workPoll, 2000L);
        KeepAliveService.ensureRunning(this);
    }

    @Override
    protected void onPause() {
        if (this.swipeDragging) {
            cancelSwipeImmediately();
        }
        if (this.tabAnimating) {
            finishTabTransitionImmediately();
        }
        if (this.pages != null) {
            this.pages[this.currentTab].onHide();
        }
        this.handler.removeCallbacks(this.workPoll);
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putInt(STATE_TAB, this.currentTab);
        bundle.putInt(STATE_AVATAR_SLOT, this.pendingAvatarIdx);
    }

    @Override
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 1859 && this.monitorTab != null) {
            this.monitorTab.onAccNotifyPermissionResult(iArr);
        }
        if (i == 43 && this.settingsTab != null) {
            this.settingsTab.onKeepAlivePermissionResult(iArr);
        }
    }

    @Override
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == REQ_PICK_CUSTOM_AVATAR) {
            int i3 = this.pendingAvatarIdx;
            this.pendingAvatarIdx = CARD_BG;
            if (i2 == RESULT_OK && intent != null && intent.getData() != null && i3 >= 0) {
                saveCustomAvatarFromUri(i3, intent.getData());
                return;
            }
            return;
        }
        if (this.settingsTab != null) {
            this.settingsTab.onActivityResult(i, i2, intent);
        }
    }

    @Override
    public void onBackPressed() {
        if (this.swipeDragging) {
            return;
        }
        if (this.currentTab != 0) {
            selectTab(0);
        } else {
            super.onBackPressed();
        }
    }

    private void selectTab(final int i) {
        if (this.pages == null || i < 0 || i >= this.pages.length || this.swipeDragging) {
            return;
        }
        if (this.tabAnimating) {
            finishTabTransitionImmediately();
        }
        if (i == this.currentTab) {
            return;
        }
        final int prev = this.currentTab;
        this.currentTab = i;
        this.pages[prev].onHide();
        this.pages[i].onShow();
        final int width = this.tabFrame.getWidth();
        if (width <= 0) {
            resetPageView(this.pages[prev].view(), false);
            resetPageView(this.pages[i].view(), true);
            this.bottomNav.finishSwipe(i);
            return;
        }
        final int dir = i > prev ? 1 : -1;
        setPageLayer(this.pages[prev].view(), true);
        setPageLayer(this.pages[i].view(), true);
        positionPages(prev, i, 0.0f, prev);
        ValueAnimator anim = ValueAnimator.ofFloat(0.0f, 1.0f);
        anim.setDuration(340L);
        anim.setInterpolator(NavAnim.EMPHASIZED);
        anim.addUpdateListener(valueAnimator -> {
            float v = ((Float) valueAnimator.getAnimatedValue()).floatValue();
            positionPages(prev, i, (-dir) * width * v, prev + ((i - prev) * v));
        });
        startTabAnimator(anim, () -> {
            resetPageView(this.pages[prev].view(), false);
            resetPageView(this.pages[i].view(), true);
            this.bottomNav.finishSwipe(i);
        });
    }

    private boolean canSwipeTabs() {
        return this.pages != null && this.bottomNav != null && !this.tabAnimating && this.tabFrame != null && this.tabFrame.getWidth() > 0;
    }

    private void handleSwipeDrag(float f) {
        if (!canSwipeTabs()) {
            return;
        }
        if (!this.swipeDragging) {
            this.swipeDragging = true;
            setPageLayer(this.pages[this.currentTab].view(), true);
        }
        this.swipeDx = f;
        int next;
        if (f < 0.0f) {
            next = this.currentTab + 1;
        } else {
            next = f > 0.0f ? this.currentTab - 1 : -1;
        }
        if (next < 0 || next >= this.pages.length) {
            this.swipeTarget = -1;
            unprepareSwipeTarget();
            positionPages(this.currentTab, -1, f * 0.35f, this.currentTab);
        } else {
            this.swipeTarget = next;
            prepareSwipeTarget(next);
            positionPages(this.currentTab, next, f, this.currentTab - (f / this.tabFrame.getWidth()));
        }
    }

    private void handleSwipeEnd(float f, float f2) {
        if (!this.swipeDragging) {
            return;
        }
        this.swipeDragging = false;
        this.swipeDx = f;
        int from = this.currentTab;
        int to = this.swipeTarget;
        float width = this.tabFrame.getWidth();
        boolean commit = false;
        if (to >= 0 && to < this.pages.length && width > 0.0f) {
            float vel = to > from ? -f2 : f2;
            commit = Math.abs(f) >= 0.28f * width || vel > dp(650);
        }
        float endX = commit ? (-(to - from)) * width : 0.0f;
        float frac = width > 0.0f ? Math.abs(endX - f) / width : 0.0f;
        long dur = Math.max(180L, Math.min(340L, Math.round((frac * 180.0f) + 180.0f)));
        settleSwipe(from, to, f, endX, dur, commit);
    }

    private void handleSwipeCancel() {
        if (!this.swipeDragging) {
            return;
        }
        this.swipeDragging = false;
        settleSwipe(this.currentTab, this.swipeTarget, this.swipeDx, 0.0f, 240L, false);
    }

    private void settleSwipe(final int i, final int i2, float f, float f2, long j, final boolean z) {
        if (Math.abs(f2 - f) < 1.0f) {
            finishSwipeSettle(i, i2, z);
            return;
        }
        ValueAnimator anim = ValueAnimator.ofFloat(f, f2);
        anim.setDuration(j);
        anim.setInterpolator(NavAnim.EMPHASIZED);
        anim.addUpdateListener(valueAnimator -> {
            float v = ((Float) valueAnimator.getAnimatedValue()).floatValue();
            float width = this.tabFrame.getWidth();
            positionPages(i, i2, v, width <= 0.0f ? i : i - (v / width));
        });
        startTabAnimator(anim, () -> finishSwipeSettle(i, i2, z));
    }

    private void finishSwipeSettle(int i, int i2, boolean z) {
        this.swipeTarget = -1;
        this.swipeDx = 0.0f;
        if (!z || i2 < 0 || i2 >= this.pages.length) {
            resetPageView(this.pages[i].view(), true);
            unprepareSwipeTarget();
            this.bottomNav.finishSwipe(i);
        } else {
            this.pages[i].onHide();
            this.currentTab = i2;
            this.swipePrepared = -1;
            resetPageView(this.pages[i].view(), false);
            resetPageView(this.pages[i2].view(), true);
            this.bottomNav.finishSwipe(i2);
        }
    }

    private void cancelSwipeImmediately() {
        this.swipeDragging = false;
        this.swipeTarget = -1;
        this.swipeDx = 0.0f;
        resetPageView(this.pages[this.currentTab].view(), true);
        unprepareSwipeTarget();
        if (this.bottomNav != null) {
            this.bottomNav.finishSwipe(this.currentTab);
        }
    }

    private void prepareSwipeTarget(int i) {
        if (this.swipePrepared == i) {
            return;
        }
        unprepareSwipeTarget();
        this.swipePrepared = i;
        View view = this.pages[i].view();
        view.setVisibility(0);
        view.setAlpha(1.0f);
        setPageLayer(view, true);
        this.pages[i].onShow();
    }

    private void unprepareSwipeTarget() {
        if (this.swipePrepared < 0) {
            return;
        }
        int i = this.swipePrepared;
        this.swipePrepared = -1;
        if (i != this.currentTab) {
            this.pages[i].onHide();
            resetPageView(this.pages[i].view(), false);
        }
    }

    private void positionPages(int i, int i2, float f, float f2) {
        View view = this.pages[i].view();
        view.setVisibility(0);
        view.setAlpha(1.0f);
        view.setTranslationX(f);
        if (i2 >= 0 && i2 != i) {
            View view2 = this.pages[i2].view();
            int dir = i2 > i ? 1 : -1;
            view2.setVisibility(0);
            view2.setAlpha(1.0f);
            view2.setTranslationX(f + (dir * this.tabFrame.getWidth()));
        }
        if (this.bottomNav != null) {
            this.bottomNav.setSwipeProgress(f2);
        }
    }

    private void resetPageView(View view, boolean z) {
        view.setVisibility(z ? 0 : 8);
        view.setAlpha(1.0f);
        view.setTranslationX(0.0f);
        setPageLayer(view, false);
    }

    private void setPageLayer(View view, boolean z) {
        view.setLayerType(z ? 2 : 0, null);
    }

    private void startTabAnimator(ValueAnimator valueAnimator, Runnable runnable) {
        cancelTabAnimatorOnly();
        final int gen = ++this.tabAnimGeneration;
        this.tabAnimator = valueAnimator;
        this.tabAnimEndAction = runnable;
        this.tabAnimating = true;
        valueAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animator) {
                if (gen == MainActivity.this.tabAnimGeneration) {
                    MainActivity.this.tabAnimating = false;
                    MainActivity.this.tabAnimator = null;
                    Runnable end = MainActivity.this.tabAnimEndAction;
                    MainActivity.this.tabAnimEndAction = null;
                    if (end != null) {
                        end.run();
                    }
                }
            }

            @Override
            public void onAnimationCancel(Animator animator) {
                if (gen == MainActivity.this.tabAnimGeneration) {
                    MainActivity.this.tabAnimating = false;
                    MainActivity.this.tabAnimator = null;
                }
            }
        });
        valueAnimator.start();
    }

    private void finishTabTransitionImmediately() {
        Runnable runnable = this.tabAnimEndAction;
        cancelTabAnimatorOnly();
        if (runnable != null) {
            runnable.run();
        }
    }

    private void cancelTabAnimatorOnly() {
        this.tabAnimGeneration++;
        this.tabAnimEndAction = null;
        this.tabAnimating = false;
        if (this.tabAnimator != null) {
            ValueAnimator a = this.tabAnimator;
            this.tabAnimator = null;
            a.cancel();
        }
    }

    private void showAkunPage() {
        rebuildAkunContent();
    }

    private void rebuildAkunContent() {
        final int scrollY = this.scrollView != null ? this.scrollView.getScrollY() : 0;
        buildContent();
        if (scrollY > 0) {
            this.scrollView.post(() -> this.scrollView.scrollTo(0, scrollY));
        }
    }

    void onSettingsThemeChanged() {
        sRestoreTab = 3;
        recreate();
    }

    void refreshHostBackground() {
        this.theme = AppTheme.of(this);
        if (this.rootLayout != null) {
            this.rootLayout.setBackground(makeBackground());
        }
        clearPageBackgrounds();
    }

    private void clearPageBackgrounds() {
        if (this.pages == null) {
            return;
        }
        for (TabPage tabPage : this.pages) {
            if (tabPage != null) {
                tabPage.view().setBackground(null);
            }
        }
    }

    private void buildContent() {
        this.theme = AppTheme.of(this);
        this.lastUnreadSig = unreadSig();
        this.broadcastCurrentSlot = BroadcastService.snapshot(this).current;
        this.lastWorkSig = workSig();
        if (this.rootLayout != null) {
            this.rootLayout.setBackground(makeBackground());
        }
        if (this.bottomFade != null) {
            this.bottomFade.setBackground(GlassEdge.bottomScrim(this.theme));
        }
        clearPageBackgrounds();
        if (this.bottomNav != null) {
            this.bottomNav.refreshBadges();
        }
        Configuration configuration = getResources().getConfiguration();
        int screenW = configuration.screenWidthDp;
        this.compact = (configuration.orientation == 2) || configuration.screenHeightDp < 500;
        int widthPx = getResources().getDisplayMetrics().widthPixels;
        int sidePadPx = dp(SIDE_PAD);
        int maxContentPx = dp(MAX_CONTENT_DP);
        if (widthPx > (dp(SIDE_PAD) * 2) + maxContentPx) {
            sidePadPx = (widthPx - maxContentPx) / 2;
        }
        int cols = screenW >= 600 ? 3 : 2;
        int gapPx = dp(GAP);
        int cardW = ((widthPx - (sidePadPx * 2)) - ((cols - 1) * gapPx)) / cols;
        int avatarPx = dp(cols == 3 ? 42 : 44);
        this.content.setPadding(sidePadPx, dp(this.compact ? 132 : 160), sidePadPx, dp(118));
        this.content.removeAllViews();
        refreshAkunHeader(sidePadPx);
        this.content.addView(buildActionRow());
        ArrayList<Integer> linked = new ArrayList<>();
        for (int i = 0; i < ACCOUNTS.length; i++) {
            if (SlotStore.isLinked(this, i + 1)) {
                linked.add(i);
            }
        }
        boolean hasFreeSlot = linked.size() < ACCOUNTS.length;
        if (LauncherStore.layoutMode(this) == 1) {
            for (Integer idx : linked) {
                this.content.addView(buildListRow(idx));
            }
            if (hasFreeSlot) {
                this.content.addView(buildAddListRow());
            }
            addSpacer();
        } else {
            ArrayList<Integer> items = new ArrayList<>(linked);
            if (hasFreeSlot) {
                items.add(-1);
            }
            for (int i = 0; i < items.size(); i += cols) {
                this.content.addView(buildCardRow(items.subList(i, Math.min(i + cols, items.size())), cols, cardW, gapPx, avatarPx));
            }
            addSpacer();
        }
        View footer = Brand.brandRow(this, Brand.footerLabel(this), view -> Brand.showAbout(this));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(CARD_BG, -2);
        layoutParams.topMargin = dp(10);
        footer.setLayoutParams(layoutParams);
        this.content.addView(footer);
    }

    private void addSpacer() {
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(CARD_BG, 0, 1.0f));
        this.content.addView(view);
    }

    private void refreshAkunHeader(int i) {
        if (this.akunRoot == null) {
            return;
        }
        if (this.akunHeader != null) {
            this.akunRoot.removeView(this.akunHeader);
        }
        View viewBuildHeader = buildHeader();
        viewBuildHeader.setPadding(i, dp(this.compact ? 14 : 24), i, dp(26));
        viewBuildHeader.setBackground(GlassEdge.headerScrim(this.theme));
        viewBuildHeader.setClickable(false);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(CARD_BG, -2);
        layoutParams.gravity = 48;
        viewBuildHeader.setLayoutParams(layoutParams);
        this.akunHeader = viewBuildHeader;
        this.akunRoot.addView(viewBuildHeader);
    }

    private View buildHeader() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        int tileDp = this.compact ? 46 : 54;
        int radiusDp = this.compact ? 14 : SIDE_PAD;
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackground(CardDrawable.glassTile(this.theme, dp(radiusDp), dp(1)));
        int tilePx = dp(tileDp);
        frameLayout.setLayoutParams(new LinearLayout.LayoutParams(tilePx, tilePx));
        ImageView imageView = new ImageView(this);
        Bitmap bitmapGlyphBitmap = Brand.glyphBitmap(this, this.theme.dark);
        if (bitmapGlyphBitmap != null) {
            imageView.setImageBitmap(bitmapGlyphBitmap);
        }
        int pad = dp(this.compact ? 8 : 10);
        imageView.setPadding(pad, pad, pad, pad);
        frameLayout.addView(imageView, new FrameLayout.LayoutParams(CARD_BG, CARD_BG));
        linearLayout.addView(frameLayout);
        frameLayout.setOnLongClickListener(view -> {
            Brand.showAbout(this);
            return true;
        });
        TextView textView = new TextView(this);
        textView.setText(Brand.wordmark(this.theme));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(this.compact ? 17.0f : 20.0f);
        textView.setTypeface(Typeface.create(Typeface.DEFAULT, 600, false));
        textView.setLetterSpacing(0.2f);
        textView.setGravity(17);
        textView.setSingleLine(true);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.topMargin = dp(this.compact ? 8 : 11);
        textView.setLayoutParams(layoutParams);
        linearLayout.addView(textView);
        TextView textView2 = new TextView(this);
        textView2.setText(Lang.tr(this, "SEMUA AKUNMU, SATU TEMPAT"));
        textView2.setTextColor(this.theme.subtitle);
        textView2.setTextSize(this.compact ? 9.0f : 10.0f);
        textView2.setTypeface(Typeface.DEFAULT_BOLD);
        textView2.setLetterSpacing(0.3f);
        textView2.setGravity(17);
        textView2.setSingleLine(true);
        textView2.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.topMargin = dp(5);
        textView2.setLayoutParams(layoutParams2);
        linearLayout.addView(textView2);
        return linearLayout;
    }

    private View buildActionRow() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(CARD_BG, dp(48));
        layoutParams.setMargins(0, dp(22), 0, dp(14));
        linearLayout.setLayoutParams(layoutParams);
        LinearLayout bcBtn = buildActionButton(true, 0, "Broadcast");
        bcBtn.setOnClickListener(view -> {
            startActivity(new Intent(this, BroadcastActivity.class));
            NavAnim.push(this);
        });
        linearLayout.addView(bcBtn);
        FrameLayout frameLayout = new FrameLayout(this);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, CARD_BG, 1.0f);
        layoutParams2.leftMargin = dp(10);
        frameLayout.setLayoutParams(layoutParams2);
        LinearLayout talkBtn = buildActionButton(false, 4, "Muse Talk");
        talkBtn.setLayoutParams(new FrameLayout.LayoutParams(CARD_BG, CARD_BG));
        talkBtn.setOnClickListener(view -> {
            startActivity(new Intent(this, PremiumIntroActivity.class));
            NavAnim.push(this);
        });
        frameLayout.addView(talkBtn);
        linearLayout.addView(frameLayout);
        return linearLayout;
    }

    private LinearLayout buildActionButton(boolean z, int i, String str) {
        int fg;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(17);
        linearLayout.setClickable(true);
        if (z) {
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(this.theme.pillSolidBg);
            gradientDrawable.setCornerRadius(dp(24));
            linearLayout.setBackground(gradientDrawable);
            linearLayout.setElevation(dp(4));
            linearLayout.setOutlineAmbientShadowColor(1073741824);
            linearLayout.setOutlineSpotShadowColor(1073741824);
            fg = this.theme.pillSolidText;
        } else {
            linearLayout.setBackground(new CardDrawable(this.theme.pillGlassFill, dp(24), dp(1), this.theme.pillGlassStroke));
            fg = this.theme.textPrimary;
        }
        linearLayout.setLayoutParams(new LinearLayout.LayoutParams(0, CARD_BG, 1.0f));
        GlyphView glyphView = new GlyphView(this, i, fg);
        glyphView.setLayoutParams(new LinearLayout.LayoutParams(dp(15), dp(15)));
        linearLayout.addView(glyphView);
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextColor(fg);
        textView.setTextSize(14.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = dp(7);
        textView.setLayoutParams(layoutParams);
        linearLayout.addView(textView);
        return linearLayout;
    }

    private Bitmap wallpaperBitmap() {
        File fileWallpaperFile = LauncherStore.wallpaperFile(this);
        if (!fileWallpaperFile.isFile() || fileWallpaperFile.length() == 0) {
            this.wallpaperBmp = null;
            this.wallpaperStamp = -1L;
            return null;
        }
        long jLastModified = fileWallpaperFile.lastModified();
        if (this.wallpaperBmp == null || jLastModified != this.wallpaperStamp) {
            this.wallpaperBmp = BitmapFactory.decodeFile(fileWallpaperFile.getAbsolutePath());
            this.wallpaperStamp = jLastModified;
        }
        return this.wallpaperBmp;
    }

    private View buildAddListRow() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(SIDE_PAD);
        linearLayout.setPadding(dp(14), dp(12), dp(14), dp(12));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(20), dp(1)));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(CARD_BG, -2);
        layoutParams.bottomMargin = dp(10);
        linearLayout.setLayoutParams(layoutParams);
        linearLayout.setOnClickListener(view -> openFirstUnused());
        int iDp = dp(44);
        ImageView imageView = new ImageView(this);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(iDp, iDp));
        imageView.setImageDrawable(new AddAccountDrawable(iDp, this.theme, this.density));
        linearLayout.addView(imageView);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams2.leftMargin = dp(12);
        linearLayout2.setLayoutParams(layoutParams2);
        TextView textView = new TextView(this);
        textView.setText(Lang.tr(this, "Tambahkan Akun"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(15.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout2.addView(textView);
        TextView textView2 = new TextView(this);
        textView2.setText(Lang.tr(this, "Ketuk untuk masuk akun baru"));
        textView2.setTextColor(this.theme.textMuted);
        textView2.setTextSize(12.0f);
        textView2.setSingleLine(true);
        textView2.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(CARD_BG, -2);
        layoutParams3.topMargin = dp(2);
        textView2.setLayoutParams(layoutParams3);
        linearLayout2.addView(textView2);
        linearLayout.addView(linearLayout2);
        return linearLayout;
    }

    private String activeWorkLabel(int i) {
        int slot = i + 1;
        if (this.broadcastCurrentSlot == slot) {
            return "Sedang Broadcast";
        }
        if (WorkStatusStore.probeRunning(this, slot)) {
            return "Sinkron Monitor";
        }
        return null;
    }

    private static boolean isWorkingLabel(String str) {
        return str != null && !"Aktif baru-baru ini".equals(str);
    }

    private String workSig() {
        this.broadcastCurrentSlot = BroadcastService.snapshot(this).current;
        StringBuilder sb = new StringBuilder();
        sb.append(this.broadcastCurrentSlot).append('|');
        for (int i = 0; i < ACCOUNTS.length; i++) {
            String label = activeWorkLabel(i);
            sb.append(label == null ? "-" : label).append(',');
        }
        return sb.toString();
    }

    private View buildStatusRow(int i, boolean linked, boolean center, float textSp) {
        String label = linked ? activeWorkLabel(i) : null;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(center ? 17 : SIDE_PAD);
        int state = label == null ? 0 : (isWorkingLabel(label) ? 2 : 1);
        WorkIndicatorView indicator = new WorkIndicatorView(this, state, this.theme);
        int iDp = dp(center ? 13 : 15);
        indicator.setLayoutParams(new LinearLayout.LayoutParams(iDp, iDp));
        linearLayout.addView(indicator);
        TextView textView = new TextView(this);
        if (label != null) {
            textView.setText(Lang.tr(this, label));
            textView.setTextColor(this.theme.green);
            if (isWorkingLabel(label)) {
                textView.setTypeface(Typeface.DEFAULT_BOLD);
            }
        } else if (linked) {
            textView.setText(Lang.tr(this, "Diam, terakhir " + formatLastOpened(SlotStore.lastOpened(this, i + 1))));
            textView.setTextColor(this.theme.textMuted);
        } else {
            textView.setText(Lang.tr(this, "Belum masuk"));
            textView.setTextColor(this.theme.textMuted);
        }
        textView.setTextSize(textSp);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(center ? -2 : 0, -2, center ? 0.0f : 1.0f);
        layoutParams.leftMargin = dp(5);
        textView.setLayoutParams(layoutParams);
        String textStr = textView.getText().toString();
        boolean changed = this.statusLabelPrimed[i] && !textStr.equals(this.renderedStatusLabels[i]);
        this.renderedStatusLabels[i] = textStr;
        this.statusLabelPrimed[i] = true;
        linearLayout.addView(textView);
        if (changed) {
            MotionFx.textSwapIn(textView);
        }
        return linearLayout;
    }

    private String unreadSig() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= ACCOUNTS.length; i++) {
            sb.append(SlotStore.unreadCount(this, i)).append(',');
        }
        return sb.toString();
    }

    private View avatarWithBadge(ImageView imageView, int slot, int sizePx) {
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setLayoutParams(new LinearLayout.LayoutParams(sizePx, sizePx));
        imageView.setLayoutParams(new FrameLayout.LayoutParams(sizePx, sizePx));
        frameLayout.addView(imageView);
        int unread = SlotStore.unreadCount(this, slot);
        int idx = slot - 1;
        boolean pop = this.slotUnreadPrimed[idx] && this.renderedSlotUnread[idx] != unread;
        this.renderedSlotUnread[idx] = unread;
        this.slotUnreadPrimed[idx] = true;
        if (unread > 0) {
            TextView textView = new TextView(this);
            textView.setText(unread > GAP ? "9+" : Integer.toString(unread));
            textView.setTextColor(this.theme.onAccent);
            textView.setTextSize(9.0f);
            textView.setIncludeFontPadding(false);
            textView.setTypeface(Typeface.DEFAULT_BOLD);
            textView.setGravity(17);
            textView.setSingleLine(true);
            textView.setMinWidth(dp(SIDE_PAD));
            textView.setPadding(dp(4), 0, dp(4), 0);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setShape(0);
            gradientDrawable.setCornerRadius(dp(8));
            gradientDrawable.setColor(this.theme.accent);
            textView.setBackground(gradientDrawable);
            FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, dp(SIDE_PAD));
            layoutParams.gravity = 8388661;
            textView.setLayoutParams(layoutParams);
            frameLayout.addView(textView);
            if (pop) {
                MotionFx.badgePop(textView);
            }
        }
        return frameLayout;
    }

    private View buildListRow(final int i) {
        int slot = i + 1;
        boolean linked = SlotStore.isLinked(this, slot);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(SIDE_PAD);
        linearLayout.setPadding(dp(14), dp(12), dp(14), dp(12));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(20), dp(1)));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(CARD_BG, -2);
        layoutParams.bottomMargin = dp(10);
        linearLayout.setLayoutParams(layoutParams);
        linearLayout.setOnClickListener(view -> openAccount(i, false));
        int avatarPx = dp(44);
        ImageView imageView = new ImageView(this);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(avatarPx, avatarPx));
        File avatarFile = SlotStore.displayAvatarFile(this, slot);
        Bitmap bmp = avatarFile == null ? null : BitmapFactory.decodeFile(avatarFile.getAbsolutePath());
        if (bmp != null) {
            imageView.setImageBitmap(circleBitmapWithRing(bmp, avatarPx));
        } else {
            imageView.setImageDrawable(new PlaceholderDrawable(avatarPx, this.theme.dark));
        }
        if (linked) {
            imageView.setContentDescription(Lang.tr(this, "Ganti avatar " + displaySlotName(i)));
            imageView.setOnClickListener(view -> showAvatarMenu(i));
        }
        linearLayout.addView(avatarWithBadge(imageView, slot, avatarPx));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams2.leftMargin = dp(10);
        linearLayout2.setLayoutParams(layoutParams2);
        TextView textView = new TextView(this);
        textView.setText(displaySlotName(i));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(15.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout2.addView(textView);
        View statusRow = buildStatusRow(i, linked, false, 12.0f);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(CARD_BG, -2);
        layoutParams3.topMargin = dp(2);
        statusRow.setLayoutParams(layoutParams3);
        linearLayout2.addView(statusRow);
        linearLayout.addView(linearLayout2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(SIDE_PAD);
        if (linked) {
            linearLayout3.addView(actionText(Lang.tr(this, "Edit"), this.theme.textPrimary, view -> editName(i)));
            TextView dotView = new TextView(this);
            dotView.setText("•");
            dotView.setTextColor(this.theme.dot);
            dotView.setTextSize(11.5f);
            dotView.setPadding(dp(6), 0, dp(6), 0);
            linearLayout3.addView(dotView);
            linearLayout3.addView(actionText(Lang.tr(this, "Reset"), this.theme.red, view -> confirmReset(i)));
        } else {
            linearLayout3.addView(actionText(Lang.tr(this, "Ketuk untuk masuk"), this.theme.textPrimary, view -> openAccount(i, false)));
        }
        linearLayout.addView(linearLayout3);
        return linearLayout;
    }

    private View buildCardRow(List<Integer> list, int cols, int cardW, int gapPx, int avatarPx) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(CARD_BG, -2);
        layoutParams.bottomMargin = gapPx;
        linearLayout.setLayoutParams(layoutParams);
        int size = list.size();
        ArrayList<View> views = new ArrayList<>();
        int wSpec = View.MeasureSpec.makeMeasureSpec(cardW, View.MeasureSpec.EXACTLY);
        int hSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int maxH = 0;
        for (int idx = 0; idx < size; idx++) {
            int slotIdx = list.get(idx);
            View card = slotIdx >= 0 ? buildCard(slotIdx, avatarPx) : buildAddCard(avatarPx);
            card.measure(wSpec, hSpec);
            maxH = Math.max(maxH, card.getMeasuredHeight());
            views.add(card);
        }
        for (int idx = 0; idx < views.size(); idx++) {
            View v = views.get(idx);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) v.getLayoutParams();
            lp.height = maxH;
            if (idx > 0) {
                lp.leftMargin = gapPx;
            }
            v.setLayoutParams(lp);
            linearLayout.addView(v);
        }
        while (size < cols) {
            View spacer = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, maxH, 1.0f);
            lp.leftMargin = gapPx;
            spacer.setLayoutParams(lp);
            spacer.setVisibility(4);
            linearLayout.addView(spacer);
            size++;
        }
        return linearLayout;
    }

    private View buildCard(final int i, int avatarPx) {
        int slot = i + 1;
        boolean linked = SlotStore.isLinked(this, slot);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        linearLayout.setPadding(dp(10), dp(12), dp(10), dp(GAP));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(20), dp(1)));
        linearLayout.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.setOnClickListener(view -> openAccount(i, false));
        ImageView imageView = new ImageView(this);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(avatarPx, avatarPx));
        File avatarFile = SlotStore.displayAvatarFile(this, slot);
        Bitmap bmp = avatarFile == null ? null : BitmapFactory.decodeFile(avatarFile.getAbsolutePath());
        if (bmp != null) {
            imageView.setImageBitmap(circleBitmapWithRing(bmp, avatarPx));
        } else {
            imageView.setImageDrawable(new PlaceholderDrawable(avatarPx, this.theme.dark));
        }
        if (linked) {
            imageView.setContentDescription(Lang.tr(this, "Ganti avatar " + displaySlotName(i)));
            imageView.setOnClickListener(view -> showAvatarMenu(i));
        }
        linearLayout.addView(avatarWithBadge(imageView, slot, avatarPx));
        TextView textView = new TextView(this);
        textView.setText(displaySlotName(i));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(13.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(17);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(CARD_BG, -2);
        layoutParams.topMargin = dp(6);
        textView.setLayoutParams(layoutParams);
        linearLayout.addView(textView);
        View statusRow = buildStatusRow(i, linked, true, 10.0f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(CARD_BG, -2);
        layoutParams2.topMargin = dp(2);
        statusRow.setLayoutParams(layoutParams2);
        linearLayout.addView(statusRow);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(17);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(CARD_BG, dp(20));
        layoutParams3.topMargin = dp(6);
        linearLayout2.setLayoutParams(layoutParams3);
        if (linked) {
            linearLayout2.addView(actionText(Lang.tr(this, "Edit"), this.theme.textPrimary, view -> editName(i)));
            TextView dotView = new TextView(this);
            dotView.setText("•");
            dotView.setTextColor(this.theme.dot);
            dotView.setTextSize(11.5f);
            dotView.setPadding(dp(6), 0, dp(6), 0);
            linearLayout2.addView(dotView);
            linearLayout2.addView(actionText(Lang.tr(this, "Reset"), this.theme.red, view -> confirmReset(i)));
        } else {
            linearLayout2.addView(actionText(Lang.tr(this, "Ketuk untuk masuk"), this.theme.textPrimary, view -> openAccount(i, false)));
        }
        linearLayout.addView(linearLayout2);
        return linearLayout;
    }

    private View buildAddCard(int avatarPx) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(dp(10), dp(12), dp(10), dp(12));
        linearLayout.setBackground(CardDrawable.glass(this.theme, dp(20), dp(1)));
        linearLayout.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.setOnClickListener(view -> openFirstUnused());
        ImageView imageView = new ImageView(this);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(avatarPx, avatarPx));
        imageView.setImageDrawable(new AddAccountDrawable(avatarPx, this.theme, this.density));
        linearLayout.addView(imageView);
        TextView textView = new TextView(this);
        textView.setText(Lang.tr(this, "Tambahkan Akun"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(13.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(17);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(CARD_BG, -2);
        layoutParams.topMargin = dp(6);
        textView.setLayoutParams(layoutParams);
        linearLayout.addView(textView);
        return linearLayout;
    }

    private String displaySlotName(int i) {
        int slot = i + 1;
        return Lang.slotDisplay(this, getSharedPreferences(PREFS, 0).getString("name_" + slot, null), slot);
    }

    private TextView actionText(String str, int color, View.OnClickListener listener) {
        TextView textView = new TextView(this);
        textView.setText(Lang.tr(this, str));
        textView.setTextColor(color);
        textView.setTextSize(11.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        textView.setPadding(dp(4), dp(4), dp(4), dp(4));
        textView.setOnClickListener(listener);
        return textView;
    }

    private String slotName(int i) {
        int slot = i + 1;
        return this.prefs.getString("name_" + slot, "Akun " + slot);
    }

    private LinearLayout glassDialogBox() {
        return FormStyle.box(this, this.theme, false);
    }

    private TextView glassDialogTitle(String str) {
        return FormStyle.title(this, this.theme, str);
    }

    private TextView glassDialogText(String str) {
        TextView textView = new TextView(this);
        textView.setText(Lang.tr(this, str));
        textView.setTextColor(this.theme.textMuted);
        textView.setTextSize(12.5f);
        textView.setLineSpacing(0.0f, 1.25f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(CARD_BG, -2);
        layoutParams.bottomMargin = dp(2);
        textView.setLayoutParams(layoutParams);
        return textView;
    }

    private TextView glassPillButton(String str, boolean primary, View.OnClickListener listener) {
        TextView textView = new TextView(this);
        textView.setText(Lang.tr(this, str));
        textView.setTextSize(13.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(17);
        textView.setSingleLine(true);
        if (primary) {
            GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{this.theme.accent, this.theme.accentEnd});
            gradientDrawable.setCornerRadius(dp(20));
            textView.setBackground(gradientDrawable);
            textView.setTextColor(this.theme.onAccent);
        } else {
            textView.setBackground(new CardDrawable(this.theme.pillGlassFill, dp(20), dp(1), this.theme.pillGlassStroke));
            textView.setTextColor(this.theme.textPrimary);
        }
        textView.setOnClickListener(listener);
        textView.setLayoutParams(new LinearLayout.LayoutParams(0, dp(40), 1.0f));
        return textView;
    }

    private LinearLayout glassButtonRow(TextView left, TextView right) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(CARD_BG, -2);
        layoutParams.topMargin = dp(8);
        linearLayout.setLayoutParams(layoutParams);
        linearLayout.addView(left);
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) right.getLayoutParams();
        lp.leftMargin = dp(8);
        right.setLayoutParams(lp);
        linearLayout.addView(right);
        return linearLayout;
    }

    private AlertDialog showGlassDialog(LinearLayout linearLayout) {
        AlertDialog dialog = new AlertDialog.Builder(AppTheme.dialogContext(this)).setView(linearLayout).create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
            WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
            attributes.windowAnimations = R.style.SheetScaleAnim;
            dialog.getWindow().setAttributes(attributes);
        }
        dialog.show();
        AppTheme.applyHighRefresh(dialog.getWindow());
        return dialog;
    }

    private void editName(final int i) {
        LinearLayout box = glassDialogBox();
        int slot = i + 1;
        box.addView(glassDialogTitle(Lang.tr(this, "Nama Slot " + slot)));
        final EditText input = FormStyle.input(this, this.theme, "", slotName(i));
        input.setSelectAllOnFocus(true);
        box.addView(input);
        final AlertDialog[] holder = new AlertDialog[1];
        TextView avatarBtn = glassPillButton(Lang.tr(this, SlotStore.hasCustomAvatar(this, slot) ? "Ganti Custom Avatar" : "Pasang Custom Avatar"), false, view -> {
            if (holder[0] != null) holder[0].dismiss();
            openCustomAvatarPicker(i);
        });
        avatarBtn.setLayoutParams(fullWidthPillLp(dp(0)));
        box.addView(avatarBtn);
        if (SlotStore.hasCustomAvatar(this, slot)) {
            TextView removeBtn = glassPillButton(Lang.tr(this, "Hapus Custom Avatar"), false, view -> {
                if (holder[0] != null) holder[0].dismiss();
                removeCustomAvatar(i);
            });
            removeBtn.setLayoutParams(fullWidthPillLp(dp(8)));
            box.addView(removeBtn);
        }
        box.addView(glassButtonRow(
                glassPillButton(Lang.tr(this, "Batal"), false, view -> {
                    if (holder[0] != null) holder[0].dismiss();
                }),
                glassPillButton(Lang.tr(this, "Simpan"), true, view -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        name = "Akun " + (i + 1);
                    }
                    this.prefs.edit().putString("name_" + (i + 1), name).apply();
                    if (holder[0] != null) holder[0].dismiss();
                    buildContent();
                })
        ));
        holder[0] = showGlassDialog(box);
        input.requestFocus();
    }

    private LinearLayout.LayoutParams fullWidthPillLp(int topMargin) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(CARD_BG, dp(40));
        layoutParams.topMargin = topMargin;
        return layoutParams;
    }

    private void showAvatarMenu(final int i) {
        LinearLayout box = glassDialogBox();
        box.addView(glassDialogTitle(Lang.tr(this, "Avatar " + displaySlotName(i))));
        int slot = i + 1;
        String desc = SlotStore.hasCustomAvatar(this, slot)
                ? "Slot ini memakai custom avatar. Avatar otomatis akun tidak akan menimpanya."
                : "Pasang gambar dari galeri sebagai avatar slot ini. Gambar dipotong persegi di tengah.";
        box.addView(glassDialogText(Lang.tr(this, desc)));
        final AlertDialog[] holder = new AlertDialog[1];
        TextView pickBtn = glassPillButton(Lang.tr(this, "Ganti dari Galeri"), true, view -> {
            if (holder[0] != null) holder[0].dismiss();
            openCustomAvatarPicker(i);
        });
        pickBtn.setLayoutParams(fullWidthPillLp(dp(8)));
        box.addView(pickBtn);
        if (SlotStore.hasCustomAvatar(this, slot)) {
            TextView delBtn = glassPillButton(Lang.tr(this, "Hapus Custom Avatar"), false, view -> {
                if (holder[0] != null) holder[0].dismiss();
                removeCustomAvatar(i);
            });
            delBtn.setLayoutParams(fullWidthPillLp(dp(8)));
            box.addView(delBtn);
        }
        TextView cancelBtn = glassPillButton(Lang.tr(this, "Batal"), false, view -> {
            if (holder[0] != null) holder[0].dismiss();
        });
        cancelBtn.setLayoutParams(fullWidthPillLp(dp(8)));
        box.addView(cancelBtn);
        holder[0] = showGlassDialog(box);
    }

    private void openCustomAvatarPicker(int i) {
        this.pendingAvatarIdx = i;
        try {
            Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType("image/*");
            startActivityForResult(intent, REQ_PICK_CUSTOM_AVATAR);
        } catch (Exception e) {
            this.pendingAvatarIdx = CARD_BG;
            Toast.makeText(this, Lang.tr(this, "Tidak ada pemilih foto"), 0).show();
        }
    }

    private void removeCustomAvatar(int i) {
        SlotStore.deleteCustomAvatar(this, i + 1);
        Toast.makeText(this, Lang.tr(this, "Custom avatar dihapus"), 0).show();
        buildContent();
    }

    private void saveCustomAvatarFromUri(final int i, final Uri uri) {
        new Thread(() -> {
            boolean saved = false;
            try {
                Bitmap bmp = decodePickedBitmap(uri, 512);
                if (bmp != null) {
                    int side = Math.min(bmp.getWidth(), bmp.getHeight());
                    Bitmap sq = Bitmap.createBitmap(bmp, (bmp.getWidth() - side) / 2, (bmp.getHeight() - side) / 2, side, side);
                    if (side > 256) {
                        sq = Bitmap.createScaledBitmap(sq, 256, 256, true);
                    }
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    if (sq.compress(Bitmap.CompressFormat.PNG, 100, baos)) {
                        saved = SlotStore.saveCustomAvatarBytes(this, i + 1, baos.toByteArray());
                    }
                }
            } catch (Exception e) {
            }
            final boolean ok = saved;
            runOnUiThread(() -> {
                if (ok) {
                    Toast.makeText(this, Lang.tr(this, "Custom avatar dipasang"), 0).show();
                    buildContent();
                } else {
                    Toast.makeText(this, Lang.tr(this, "Gambar gagal diproses"), 0).show();
                }
            });
        }, "custom-avatar").start();
    }

    private Bitmap decodePickedBitmap(Uri uri, int maxSide) throws Exception {
        ContentResolver cr = getContentResolver();
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream is = cr.openInputStream(uri)) {
            if (is == null) return null;
            BitmapFactory.decodeStream(is, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        int sample = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap bmp;
        try (InputStream is2 = cr.openInputStream(uri)) {
            if (is2 == null) return null;
            bmp = BitmapFactory.decodeStream(is2, null, opts);
        }
        if (bmp == null) return null;
        try (InputStream is3 = cr.openInputStream(uri)) {
            if (is3 != null) {
                int ori = new ExifInterface(is3).getAttributeInt("Orientation", 1);
                Matrix m = new Matrix();
                switch (ori) {
                    case 2: m.postScale(-1.0f, 1.0f); break;
                    case 3: m.postRotate(180.0f); break;
                    case 4: m.postScale(1.0f, -1.0f); break;
                    case 5: m.postRotate(90.0f); m.postScale(-1.0f, 1.0f); break;
                    case 6: m.postRotate(90.0f); break;
                    case 7: m.postRotate(270.0f); m.postScale(-1.0f, 1.0f); break;
                    case 8: m.postRotate(270.0f); break;
                }
                if (!m.isIdentity()) {
                    Bitmap rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
                    if (rotated != bmp) {
                        bmp.recycle();
                        return rotated;
                    }
                }
            }
        } catch (Exception e) {
        }
        return bmp;
    }

    private void confirmReset(final int i) {
        LinearLayout box = glassDialogBox();
        box.addView(glassDialogTitle(Lang.tr(this, "Reset " + displaySlotName(i) + "?")));
        box.addView(glassDialogText(Lang.tr(this, "Semua data login, cookie, dan penyimpanan slot ini akan dihapus. Slot lain tidak terpengaruh.")));
        final AlertDialog[] holder = new AlertDialog[1];
        box.addView(glassButtonRow(
                glassPillButton(Lang.tr(this, "Batal"), false, view -> {
                    if (holder[0] != null) holder[0].dismiss();
                }),
                glassPillButton(Lang.tr(this, "Reset"), true, view -> {
                    if (holder[0] != null) holder[0].dismiss();
                    SlotStore.clear(this, i + 1);
                    buildContent();
                    openAccount(i, true);
                })
        ));
        holder[0] = showGlassDialog(box);
    }

    private void openFirstUnused() {
        for (int i = 0; i < ACCOUNTS.length; i++) {
            if (!SlotStore.isLinked(this, i + 1)) {
                openAccount(i, false);
                return;
            }
        }
    }

    private void openAccount(int i, boolean reset) {
        if (!reset) {
            SlotStore.setUnreadCount(this, i + 1, 0);
        }
        Intent intent = new Intent(this, ACCOUNTS[i]);
        if (reset) {
            intent.putExtra(BaseAccountActivity.EXTRA_RESET, true);
            intent.addFlags(268468224);
            Toast.makeText(this, Lang.tr(this, "Slot " + (i + 1) + " direset"), 0).show();
        }
        startActivity(intent);
        NavAnim.push(this);
    }

    private String formatLastOpened(long j) {
        if (j <= 0) {
            return Lang.tr(this, "baru saja");
        }
        Calendar calendar = Calendar.getInstance();
        Calendar calendar2 = Calendar.getInstance();
        calendar2.setTimeInMillis(j);
        if (calendar.get(1) == calendar2.get(1) && calendar.get(6) == calendar2.get(6)) {
            return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(j));
        }
        calendar.add(6, -1);
        if (calendar.get(1) == calendar2.get(1) && calendar.get(6) == calendar2.get(6)) {
            return Lang.tr(this, "kemarin");
        }
        return new SimpleDateFormat("d MMM yyyy", Lang.locale(this)).format(new Date(j));
    }

    private Drawable makeBackground() {
        Bitmap bmp = wallpaperBitmap();
        if (bmp != null) {
            BitmapDrawable bd = new BitmapDrawable(getResources(), bmp);
            bd.setGravity(119);
            return new LayerDrawable(new Drawable[]{bd, new ColorDrawable((this.theme.bg & 16777215) | Integer.MIN_VALUE)});
        }
        return new AuroraBackground(this.theme, false);
    }

    private Bitmap circleBitmapWithRing(Bitmap bitmap, int i) {
        Bitmap out = Bitmap.createBitmap(i, i, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(1);
        paint.setColor(this.theme.avatarRing);
        float f = i / 2.0f;
        canvas.drawCircle(f, f, f, paint);
        int inner = i - (Math.max(2, i / 28) * 2);
        paint.setShader(new BitmapShader(centerCrop(bitmap, inner), Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        paint.setAlpha(255);
        canvas.drawCircle(f, f, inner / 2.0f, paint);
        return out;
    }

    private Bitmap centerCrop(Bitmap bitmap, int i) {
        float f = i;
        float scale = Math.max(f / bitmap.getWidth(), f / bitmap.getHeight());
        int w = Math.round(bitmap.getWidth() * scale);
        int h = Math.round(bitmap.getHeight() * scale);
        Bitmap scaled = Bitmap.createScaledBitmap(bitmap, w, h, true);
        int x = Math.max(0, (w - i) / 2);
        int y = Math.max(0, (h - i) / 2);
        return Bitmap.createBitmap(scaled, x, y, Math.min(i, w - x), Math.min(i, h - y));
    }

    private static class WorkIndicatorView extends View {
        private final int green;
        private final int grey;
        private final Paint paint;
        private float phase;
        private ValueAnimator pulse;
        private final int state;

        WorkIndicatorView(Context context, int i, AppTheme appTheme) {
            super(context);
            this.paint = new Paint(1);
            this.state = i;
            this.green = appTheme.green;
            this.grey = appTheme.dot;
            String desc = i == 2 ? "Akun sedang bekerja" : (i == 1 ? "Akun aktif baru-baru ini" : "Akun diam");
            setContentDescription(Lang.tr(context, desc));
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            startPulse();
        }

        @Override
        protected void onDetachedFromWindow() {
            stopPulse();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onWindowVisibilityChanged(int i) {
            super.onWindowVisibilityChanged(i);
            if (i == 0) {
                startPulse();
            } else {
                stopPulse();
            }
        }

        private void startPulse() {
            if (this.state != 2 || this.pulse != null) {
                return;
            }
            this.pulse = ValueAnimator.ofFloat(0.0f, 1.0f);
            this.pulse.setDuration(950L);
            this.pulse.setRepeatCount(-1);
            this.pulse.setRepeatMode(2);
            this.pulse.addUpdateListener(valueAnimator -> {
                this.phase = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                invalidate();
            });
            this.pulse.start();
        }

        private void stopPulse() {
            if (this.pulse != null) {
                this.pulse.cancel();
                this.pulse = null;
            }
            this.phase = 0.0f;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width <= 0.0f || height <= 0.0f) {
                return;
            }
            float cx = width / 2.0f;
            float cy = height / 2.0f;
            float r = Math.min(width, height) / 2.0f;
            if (this.state != 2) {
                this.paint.setStyle(Paint.Style.FILL);
                this.paint.setColor(this.state == 1 ? this.green : this.grey);
                canvas.drawCircle(cx, cy, r * 0.42f, this.paint);
                return;
            }
            float ringR = ((this.phase * 0.18f) + 0.78f) * r;
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(Math.max(1.6f, 0.2f * r));
            this.paint.setColor(this.green);
            this.paint.setAlpha(Math.round(255.0f - (this.phase * 90.0f)));
            canvas.drawCircle(cx, cy, ringR, this.paint);
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setAlpha(255);
            canvas.drawCircle(cx, cy, r * 0.3f, this.paint);
        }
    }

    private static class GlyphView extends View {
        static final int BUBBLE = 3;
        static final int LOCK = 4;
        static final int PLAY = 0;
        static final int PLUS = 2;
        static final int PULSE = 1;
        private final int color;
        private final int kind;
        private final Paint paint;

        GlyphView(Context context, int i, int i2) {
            super(context);
            this.paint = new Paint(PULSE);
            this.kind = i;
            this.color = i2;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width <= 0.0f || height <= 0.0f) return;
            this.paint.setColor(this.color);
            Path path = new Path();
            if (this.kind == LOCK) {
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setStrokeWidth(Math.max(1.8f, 0.09f * width));
                this.paint.setStrokeCap(Paint.Cap.ROUND);
                float f = width * 0.3f;
                float f2 = width * 0.7f;
                canvas.drawArc(new RectF(f, height * 0.1f, f2, 0.56f * height), 180.0f, 180.0f, false, this.paint);
                float f3 = 0.33f * height;
                float f4 = 0.46f * height;
                canvas.drawLine(f, f3, f, f4, this.paint);
                canvas.drawLine(f2, f3, f2, f4, this.paint);
                this.paint.setStyle(Paint.Style.FILL);
                RectF rectF = new RectF(0.18f * width, 0.44f * height, 0.82f * width, height * 0.9f);
                float f5 = width * 0.1f;
                canvas.drawRoundRect(rectF, f5, f5, this.paint);
                return;
            }
            if (this.kind == PLUS) {
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setStrokeWidth(Math.max(2.0f, width * 0.14f));
                this.paint.setStrokeCap(Paint.Cap.ROUND);
                float f6 = height * 0.5f;
                canvas.drawLine(width * 0.1f, f6, width * 0.9f, f6, this.paint);
                float f7 = width * 0.5f;
                canvas.drawLine(f7, height * 0.1f, f7, height * 0.9f, this.paint);
                return;
            }
            if (this.kind == 0) {
                this.paint.setStyle(Paint.Style.FILL);
                float f8 = 0.24f * width;
                path.moveTo(f8, height * 0.14f);
                path.lineTo(width * 0.86f, height * 0.5f);
                path.lineTo(f8, height * 0.86f);
                path.close();
                canvas.drawPath(path, this.paint);
                return;
            }
            if (this.kind != BUBBLE) {
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setStrokeWidth(Math.max(1.8f, 0.09f * width));
                this.paint.setStrokeCap(Paint.Cap.ROUND);
                this.paint.setStrokeJoin(Paint.Join.ROUND);
                float f9 = 0.52f * height;
                path.moveTo(0.04f * width, f9);
                path.lineTo(0.3f * width, f9);
                path.lineTo(0.42f * width, 0.24f * height);
                path.lineTo(0.56f * width, height * 0.78f);
                path.lineTo(0.66f * width, f9);
                path.lineTo(width * 0.96f, f9);
                canvas.drawPath(path, this.paint);
                return;
            }
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(Math.max(1.6f, 0.075f * width));
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setStrokeJoin(Paint.Join.ROUND);
            float f10 = 0.12f * width;
            float f11 = width * 0.88f;
            float f12 = height * 0.14f;
            float f13 = 0.64f * height;
            float f14 = 0.13f * width;
            float f15 = f10 + f14;
            path.moveTo(f15, f12);
            path.lineTo(f11 - f14, f12);
            float f16 = 2.0f * f14;
            float f17 = f11 - f16;
            float f18 = f12 + f16;
            path.arcTo(new RectF(f17, f12, f11, f18), -90.0f, 90.0f);
            path.lineTo(f11, f13 - f14);
            float f19 = f13 - f16;
            path.arcTo(new RectF(f17, f19, f11, f13), 0.0f, 90.0f);
            path.lineTo(0.46f * width, f13);
            path.lineTo(0.27f * width, 0.88f * height);
            path.lineTo(0.33f * width, f13);
            path.lineTo(f15, f13);
            float f20 = f16 + f10;
            path.arcTo(new RectF(f10, f19, f20, f13), 90.0f, 90.0f);
            path.lineTo(f10, f14 + f12);
            path.arcTo(new RectF(f10, f12, f20, f18), 180.0f, 90.0f);
            path.close();
            canvas.drawPath(path, this.paint);
            this.paint.setStyle(Paint.Style.FILL);
            float f21 = height * 0.39f;
            float f22 = 0.045f * width;
            canvas.drawCircle(0.38f * width, f21, f22, this.paint);
            canvas.drawCircle(width * 0.62f, f21, f22, this.paint);
        }
    }

    private int dp(int i) {
        return Math.round(i * this.density);
    }
}
