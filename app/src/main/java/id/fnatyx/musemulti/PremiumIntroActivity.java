package id.fnatyx.musemulti;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class PremiumIntroActivity extends Activity {
    private AppTheme theme;

    private int dp(float f) {
        return Math.round(f * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.theme = AppTheme.of(this);
        final ScrollView scrollView = new ScrollView(this);
        scrollView.setBackground(new AuroraBackground(this.theme, false));
        scrollView.setVerticalScrollBarEnabled(false);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(24.0f), dp(28.0f), dp(24.0f), dp(36.0f));
        scrollView.addView(linearLayout, new FrameLayout.LayoutParams(-1, -2));
        TextView textView = new TextView(this);
        textView.setText("‹  " + Lang.tr(this, "Kembali"));
        textView.setTextColor(this.theme.textMuted);
        textView.setTextSize(14.0f);
        textView.setPadding(0, dp(6.0f), dp(12.0f), dp(6.0f));
        textView.setOnClickListener(view -> finish());
        linearLayout.addView(textView);
        LockView lockView = new LockView(this, this.theme.textPrimary);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(54.0f), dp(54.0f));
        layoutParams.topMargin = dp(34.0f);
        layoutParams.gravity = 1;
        linearLayout.addView(lockView, layoutParams);
        linearLayout.addView(centered("MUSE TALK", 26.0f, this.theme.textPrimary, true, 18));
        TextView textViewCentered = centered(Lang.t(this, "Mohon maaf bosku, fitur Muse Talk belum tersedia di versi gratis. Tenang, aku sudah sediakan repo GitHub-nya di bawah supaya kalian bisa membuatnya sendiri. Buat yang nggak mau ribet, langsung checkout versi Pro saja. Pembeli luar Indonesia bisa hubungi aku lewat Threads atau Instagram untuk pembayaran PayPal.", "Sorry, Muse Talk is not available in the free version. You can build it yourself from the GitHub repo below, or get the Pro version. International buyers can contact me on Threads or Instagram for PayPal payment."), 15.0f, this.theme.textMuted, false, 20);
        textViewCentered.setLineSpacing(dp(4.0f), 1.0f);
        linearLayout.addView(textViewCentered);
        final LinearLayout linearLayoutFeatureList = featureList();
        linearLayoutFeatureList.setVisibility(8);
        TextView textViewButton = button(Lang.tr(this, "Fitur Versi Pro"), false, null, 30);
        textViewButton.setOnClickListener(view -> {
            boolean show = linearLayoutFeatureList.getVisibility() != 0;
            linearLayoutFeatureList.setVisibility(show ? 0 : 8);
            if (show) {
                scrollView.post(() -> scrollView.smoothScrollTo(0, linearLayoutFeatureList.getTop()));
            }
        });
        linearLayout.addView(textViewButton);
        linearLayout.addView(linearLayoutFeatureList);
        linearLayout.addView(button(Lang.t(this, "Checkout Pro (Indonesia)", "Checkout Pro (Indonesia)"), true, "http://lynk.id/fnatyx/654ykvgqxe2n", 12));
        TextView textViewButton2 = button(Lang.t(this, "Checkout Pro (Internasional)", "Checkout Pro (International)"), false, null, 12);
        textViewButton2.setOnClickListener(view -> showContactSheet());
        linearLayout.addView(textViewButton2);
        TextView textViewCentered2 = centered(Lang.tr(this, "Lihat Repo GitHub"), 14.0f, this.theme.textMuted, false, 18);
        textViewCentered2.setPaintFlags(textViewCentered2.getPaintFlags() | 8);
        textViewCentered2.setPadding(0, dp(6.0f), 0, dp(6.0f));
        textViewCentered2.setOnClickListener(view -> startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://github.com/fnatyx/musetalk-bridge"))));
        linearLayout.addView(textViewCentered2);
        setContentView(scrollView);
    }

    private void showContactSheet() {
        final Dialog dialog = new Dialog(this);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(20.0f), dp(20.0f), dp(20.0f), dp(14.0f));
        linearLayout.setBackground(new CardDrawable(this.theme.sheetFill, dp(28.0f), dp(1.0f), this.theme.sheetStroke));
        TextView textView = new TextView(this);
        textView.setText(Lang.t(this, "Hubungi lewat mana?", "Contact via"));
        textView.setTextColor(this.theme.textPrimary);
        textView.setTextSize(18.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout.addView(textView);
        TextView textView2 = new TextView(this);
        textView2.setText(Lang.t(this, "Pilih aplikasi buat DM @fnatix", "Choose an app to DM @fnatix"));
        textView2.setTextColor(this.theme.textMuted);
        textView2.setTextSize(13.5f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(4.0f);
        layoutParams.bottomMargin = dp(16.0f);
        textView2.setLayoutParams(layoutParams);
        linearLayout.addView(textView2);
        String[][] strArr = {
                {"Threads", "https://www.threads.com/@fnatix"},
                {"Instagram", "https://www.instagram.com/fnatix"}
        };
        for (final String[] entry : strArr) {
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.setPadding(dp(16.0f), dp(14.0f), dp(16.0f), dp(14.0f));
            linearLayout2.setBackground(new CardDrawable(this.theme.pillGlassFill, dp(20.0f), dp(1.0f), this.theme.pillGlassStroke));
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams2.bottomMargin = dp(10.0f);
            linearLayout2.setLayoutParams(layoutParams2);
            TextView textView3 = new TextView(this);
            textView3.setText(entry[0] + "\n@fnatix");
            textView3.setTextColor(this.theme.textPrimary);
            textView3.setTextSize(15.0f);
            textView3.setTypeface(Typeface.DEFAULT_BOLD);
            textView3.setLineSpacing(dp(2.0f), 1.0f);
            textView3.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout2.addView(textView3);
            TextView textView4 = new TextView(this);
            textView4.setText("›");
            textView4.setTextColor(this.theme.textMuted);
            textView4.setTextSize(24.0f);
            linearLayout2.addView(textView4);
            linearLayout2.setOnClickListener(view -> {
                dialog.dismiss();
                startActivity(new Intent("android.intent.action.VIEW", Uri.parse(entry[1])));
            });
            linearLayout.addView(linearLayout2);
        }
        TextView textView5 = new TextView(this);
        textView5.setText(Lang.t(this, "Batal", "Cancel"));
        textView5.setTextColor(this.theme.textMuted);
        textView5.setTextSize(14.5f);
        textView5.setGravity(17);
        textView5.setPadding(0, dp(8.0f), 0, dp(8.0f));
        textView5.setOnClickListener(view -> dialog.dismiss());
        linearLayout.addView(textView5);
        dialog.setContentView(linearLayout);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.width = getResources().getDisplayMetrics().widthPixels - dp(32.0f);
            attributes.gravity = 80;
            attributes.y = dp(16.0f);
            window.setAttributes(attributes);
            window.setWindowAnimations(android.R.style.Animation_Dialog);
        }
        dialog.show();
    }

    private TextView centered(String str, float f, int i, boolean z, int i2) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(f);
        textView.setTextColor(i);
        textView.setGravity(17);
        if (z) {
            textView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(i2);
        textView.setLayoutParams(layoutParams);
        return textView;
    }

    private TextView button(String str, boolean z, final String str2, int i) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(15.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(17);
        textView.setClickable(true);
        if (z) {
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(this.theme.pillSolidBg);
            gradientDrawable.setCornerRadius(dp(24.0f));
            textView.setBackground(gradientDrawable);
            textView.setTextColor(this.theme.pillSolidText);
        } else {
            textView.setBackground(new CardDrawable(this.theme.pillGlassFill, dp(24.0f), dp(1.0f), this.theme.pillGlassStroke));
            textView.setTextColor(this.theme.textPrimary);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(48.0f));
        layoutParams.topMargin = dp(i);
        textView.setLayoutParams(layoutParams);
        if (str2 != null) {
            textView.setOnClickListener(view -> startActivity(new Intent("android.intent.action.VIEW", Uri.parse(str2))));
        }
        return textView;
    }

    private LinearLayout featureList() {
        String[][] strArr = {
                {"Muse Talk tim", "Chat langsung dengan semua Muse kamu dalam satu ruangan."},
                {"Ruangan divisi", "Ruangan terpisah per divisi, plus Transfer Skill dan Stok."},
                {"Mention @nama", "Sebut anggota dengan @nama, tampil bold dan berwarna."},
                {"Polling", "Buat polling dan kumpulkan suara anggota tim."},
                {"Approval Izin", "Kartu minta izin dengan tombol Setuju dan Tolak."},
                {"Stok Konten", "Papan stok konten dari menunggu ACC sampai sudah tayang."},
                {"Transfer Skill", "Kirim paket skill ke tim lengkap dengan tombol unduh."},
                {"Daftar Skill", "Semua skill yang pernah dikirim terkumpul rapi."},
                {"Statistik aktivitas tim", "Lihat anggota paling aktif dan ringkasan 7 hari."},
                {"Proxy manual", "Proxy sendiri per akun, atau satu proxy untuk semua akun."},
                {"VPN dan Cek IP", "Cek status VPN dan IP keluar langsung dari aplikasi."},
                {"Update langsung dari aplikasi", "Unduh versi terbaru tanpa keluar dari Musenatix."}
        };
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(new CardDrawable(this.theme.pillGlassFill, dp(20.0f), dp(1.0f), this.theme.pillGlassStroke));
        linearLayout.setPadding(dp(18.0f), dp(8.0f), dp(18.0f), dp(14.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(12.0f);
        linearLayout.setLayoutParams(layoutParams);
        for (String[] item : strArr) {
            TextView textView = new TextView(this);
            textView.setText("✓  " + Lang.tr(this, item[0]));
            textView.setTextColor(this.theme.textPrimary);
            textView.setTextSize(14.5f);
            textView.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams2.topMargin = dp(10.0f);
            textView.setLayoutParams(layoutParams2);
            linearLayout.addView(textView);
            TextView textView2 = new TextView(this);
            textView2.setText(Lang.tr(this, item[1]));
            textView2.setTextColor(this.theme.textMuted);
            textView2.setTextSize(13.0f);
            textView2.setLineSpacing(dp(3.0f), 1.0f);
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams3.leftMargin = dp(22.0f);
            layoutParams3.topMargin = dp(2.0f);
            textView2.setLayoutParams(layoutParams3);
            linearLayout.addView(textView2);
        }
        return linearLayout;
    }

    private static class LockView extends View {
        private final int color;
        private final Paint paint;

        LockView(Context context, int i) {
            super(context);
            this.paint = new Paint(1);
            this.color = i;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            this.paint.setColor(this.color);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(Math.max(2.5f, 0.07f * width));
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            float f = 0.28f * width;
            float f2 = width * 0.72f;
            canvas.drawArc(new RectF(f, 0.08f * height, f2, 0.58f * height), 180.0f, 180.0f, false, this.paint);
            float f3 = 0.33f * height;
            float f4 = 0.48f * height;
            canvas.drawLine(f, f3, f, f4, this.paint);
            canvas.drawLine(f2, f3, f2, f4, this.paint);
            this.paint.setStyle(Paint.Style.FILL);
            float f5 = 0.1f * width;
            canvas.drawRoundRect(new RectF(0.16f * width, 0.44f * height, 0.84f * width, 0.92f * height), f5, f5, this.paint);
            this.paint.setColor(-15462369);
            float f6 = height * 0.64f;
            canvas.drawCircle(0.5f * width, f6, 0.055f * width, this.paint);
            canvas.drawRect(width * 0.485f, f6, width * 0.515f, height * 0.78f, this.paint);
        }
    }
}
