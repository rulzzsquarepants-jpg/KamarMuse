package id.fnatyx.musemulti;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class PremiumIntroActivity extends Activity {
    private boolean createdDark;
    private int createdStyle;
    private float density;
    private AppTheme theme;
    private WebView webView;

    @Override
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(AppTheme.pinnedContext(context));
    }

    @Override
    public void finish() {
        super.finish();
        NavAnim.pop(this);
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.density = getResources().getDisplayMetrics().density;
        this.theme = AppTheme.of(this);
        this.createdDark = this.theme.dark;
        this.createdStyle = this.theme.style;
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(new AuroraBackground(this.theme, true));
        root.setFitsSystemWindows(true);
        setContentView(root);

        AppTheme.applyChrome(this);
        AppTheme.applyHighRefresh(getWindow());

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(16);
        topBar.setPadding(dp(16), dp(12), dp(16), dp(10));

        TextView backBtn = new TextView(this);
        backBtn.setText("‹");
        backBtn.setTextColor(this.theme.textPrimary);
        backBtn.setTextSize(22.0f);
        backBtn.setGravity(17);
        backBtn.setPadding(0, 0, 0, dp(3));
        GradientDrawable backBg = new GradientDrawable();
        backBg.setShape(GradientDrawable.OVAL);
        backBg.setColor(this.theme.pillGlassFill);
        backBg.setStroke(dp(1), this.theme.pillGlassStroke);
        backBtn.setBackground(backBg);
        backBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        backBtn.setOnClickListener(view -> finish());
        topBar.addView(backBtn);

        TextView title = new TextView(this);
        title.setText(Lang.tr(this, "MUSE TALK"));
        title.setTextColor(this.theme.textPrimary);
        title.setTextSize(16.0f);
        title.setTypeface(Typeface.create(Typeface.DEFAULT, 600, false));
        title.setLetterSpacing(0.14f);
        title.setSingleLine(true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        titleLp.leftMargin = dp(12);
        title.setLayoutParams(titleLp);
        topBar.addView(title);

        TextView reloadBtn = new TextView(this);
        reloadBtn.setText("↻");
        reloadBtn.setTextColor(this.theme.textPrimary);
        reloadBtn.setTextSize(18.0f);
        reloadBtn.setGravity(17);
        GradientDrawable reloadBg = new GradientDrawable();
        reloadBg.setShape(GradientDrawable.OVAL);
        reloadBg.setColor(this.theme.pillGlassFill);
        reloadBg.setStroke(dp(1), this.theme.pillGlassStroke);
        reloadBtn.setBackground(reloadBg);
        reloadBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        reloadBtn.setOnClickListener(view -> {
            if (this.webView != null) {
                this.webView.reload();
            }
        });
        topBar.addView(reloadBtn);

        root.addView(topBar);

        this.webView = new WebView(this);
        this.webView.setBackgroundColor(Color.TRANSPARENT);
        this.webView.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1.0f));
        WebSettings settings = this.webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);

        this.webView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void copyText(String text) {
                runOnUiThread(() -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("musetalk", text));
                        Toast.makeText(PremiumIntroActivity.this, Lang.tr(PremiumIntroActivity.this, "Disalin"), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }, "KamarMuseBridge");

        this.webView.setWebChromeClient(new WebChromeClient());
        this.webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri != null && "file".equals(uri.getScheme())) {
                    return false;
                }
                if (uri != null && ("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                        return true;
                    } catch (Exception ignored) {
                    }
                }
                return false;
            }
        });

        root.addView(this.webView);
        this.webView.loadUrl("file:///android_asset/musetalk/index.html");
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppTheme current = AppTheme.of(this);
        if (current.dark != this.createdDark || current.style != this.createdStyle) {
            recreate();
            return;
        }
        if (this.webView != null) {
            this.webView.onResume();
        }
    }

    @Override
    protected void onPause() {
        if (this.webView != null) {
            this.webView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (this.webView != null) {
            this.webView.destroy();
            this.webView = null;
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (this.webView != null && this.webView.canGoBack()) {
            this.webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private int dp(int i) {
        return Math.round(i * this.density);
    }
}
