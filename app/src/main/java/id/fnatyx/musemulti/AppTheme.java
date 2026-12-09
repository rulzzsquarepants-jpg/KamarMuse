package id.fnatyx.musemulti;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.util.DisplayMetrics;
import android.view.ContextThemeWrapper;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Switch;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

final class AppTheme {
    private static final int MAX_DENSITY_DPI = 400;
    static final int MODE_DARK = 1;
    static final int MODE_LIGHT = 0;
    static final int MODE_SYSTEM = 2;
    static final int STYLE_AURORA = 0;
    static final int STYLE_OBSIDIAN_LIME = 1;
    static final int VIOLET = -9683735;
    static final int VIOLET_END = -7643914;
    final int accent;
    final int accentEnd;
    final int activityBg;
    final int amber;
    final int avatarRing;
    final int barTrack;
    final int bg;
    final int cardBg;
    final int cardStroke;
    final int checkOffStroke;
    final int chipKerjaBg;
    final int chipMenungguBg;
    final int chipSantaiBg;
    final int credit;
    final boolean dark;
    final int dot;
    final int glassFill;
    final int glassStroke;
    final int glow;
    final int green;
    final int hairline;
    final int inputStroke;
    final int onAccent;
    final int onAccentFill;
    final int onAccentMuted;
    final int onAccentStroke;
    final int pillGlassFill;
    final int pillGlassStroke;
    final int pillSolidBg;
    final int pillSolidText;
    final int red;
    final int ringStroke;
    final int sheetFill;
    final int sheetStroke;
    final int style;
    final int subtitle;
    final int switchOff;
    final int textFaint;
    final int textMuted;
    final int textPrimary;
    final int tileGlassFill;
    final int tileGlassStroke;
    final int violetSoft;
    final int wordmarkAccent;

    private AppTheme(boolean z, int i) {
        this.style = i;
        this.dark = i == 1 || z;
        if (i == 1) {
            this.bg = -16118776;
            this.glow = -14932970;
            this.cardBg = -14933994;
            this.cardStroke = 869728063;
            this.glassFill = -652468202;
            this.glassStroke = 869728063;
            this.inputStroke = 1087831871;
            this.textPrimary = -657173;
            this.textMuted = -3681608;
            this.textFaint = -7694978;
            this.subtitle = -3681608;
            this.hairline = 785841983;
            this.avatarRing = 1507262271;
            this.violetSoft = -2687169;
            this.credit = -1714234174;
            this.dot = -1193869505;
            this.ringStroke = 869728063;
            this.green = -2687169;
            this.amber = -675766;
            this.red = -495247;
            this.activityBg = -16118776;
            this.barTrack = 869728063;
            this.switchOff = -12959182;
            this.checkOffStroke = -10063780;
            this.chipKerjaBg = 1294611992;
            this.chipMenungguBg = 1295658004;
            this.chipSantaiBg = 1293822744;
            this.pillSolidBg = -2687169;
            this.pillSolidText = -16118776;
            this.pillGlassFill = -434364394;
            this.pillGlassStroke = 1087831871;
            this.tileGlassFill = this.glassFill;
            this.tileGlassStroke = this.glassStroke;
            this.wordmarkAccent = -2687169;
            this.accent = -2687169;
            this.accentEnd = -4659666;
            this.onAccent = -16118776;
            this.onAccentMuted = -653652984;
            this.onAccentFill = 604638216;
            this.onAccentStroke = 1074400264;
            this.sheetFill = -434759150;
            this.sheetStroke = 1087831871;
            return;
        }
        if (z) {
            this.bg = -15462369;
            this.glow = -14016184;
            this.cardBg = -14344648;
            this.cardStroke = 956301311;
            this.glassFill = 570425343;
            this.glassStroke = 956301311;
            this.inputStroke = 956301311;
            this.textPrimary = -1;
            this.textMuted = -1191182337;
            this.textFaint = -2130706433;
            this.subtitle = -1191182337;
            this.hairline = 788529151;
            this.avatarRing = 1308622847;
            this.violetSoft = -4743937;
            this.credit = -2130706433;
            this.dot = -1929379841;
            this.ringStroke = 956301311;
            this.green = -11870592;
            this.amber = -675766;
            this.red = -495247;
            this.activityBg = -15462369;
            this.barTrack = 872415231;
            this.switchOff = 1090519039;
            this.checkOffStroke = 1728053247;
            this.chipKerjaBg = 1294869586;
            this.chipMenungguBg = 1295658004;
            this.chipSantaiBg = 1293365277;
            this.pillSolidBg = -1;
            this.pillSolidText = -14871488;
            this.pillGlassFill = 620756991;
            this.pillGlassStroke = 1308622847;
            this.tileGlassFill = this.glassFill;
            this.tileGlassStroke = this.glassStroke;
            this.wordmarkAccent = -5796870;
            this.accent = VIOLET;
            this.accentEnd = VIOLET_END;
            this.onAccent = -1;
            this.onAccentMuted = -637534209;
            this.onAccentFill = 620756991;
            this.onAccentStroke = 1509949439;
            this.sheetFill = -869587902;
            this.sheetStroke = 1509949439;
            return;
        }
        this.bg = -724486;
        this.glow = -1054977;
        this.cardBg = -1;
        this.cardStroke = -2501908;
        this.inputStroke = -2501908;
        this.glassFill = -1493172225;
        this.glassStroke = -2501908;
        this.textPrimary = -14410950;
        this.textMuted = -9542780;
        this.textFaint = -6647632;
        this.subtitle = -8753516;
        this.hairline = -2501908;
        this.avatarRing = -1448714;
        this.violetSoft = -8626986;
        this.credit = -6647632;
        this.dot = -4608300;
        this.ringStroke = -2501908;
        this.green = -14705323;
        this.amber = -2525434;
        this.red = -2349530;
        this.activityBg = -724486;
        this.barTrack = -1843470;
        this.switchOff = -3159836;
        this.checkOffStroke = -4608300;
        this.chipKerjaBg = -922882;
        this.chipMenungguBg = -134173;
        this.chipSantaiBg = -1181714;
        this.pillSolidBg = -14871488;
        this.pillSolidText = -1;
        this.pillGlassFill = -1711276033;
        this.pillGlassStroke = -3160342;
        this.tileGlassFill = 1207959551;
        this.tileGlassStroke = -2501908;
        this.wordmarkAccent = VIOLET;
        this.accent = VIOLET;
        this.accentEnd = VIOLET_END;
        this.onAccent = -1;
        this.onAccentMuted = -637534209;
        this.onAccentFill = 620756991;
        this.onAccentStroke = 1509949439;
        this.sheetFill = -419430401;
        this.sheetStroke = -2501908;
    }

    boolean isObsidianLime() {
        return this.style == 1;
    }

    static AppTheme of(Context context) {
        return new AppTheme(isDark(context), getStyle(context));
    }

    void styleNotificationSwitch(Switch r6) {
        int[][] iArr = {new int[]{-16842910}, new int[]{android.R.attr.state_checked}, new int[0]};
        r6.setThumbTintList(new ColorStateList(iArr, new int[]{-6381922, -1, -9079435}));
        r6.setTrackTintList(new ColorStateList(iArr, new int[]{-10395295, this.accent, -12434878}));
    }

    static Context pinnedContext(Context context) {
        try {
            Resources resources = context.getResources();
            DisplayMetrics displayMetrics = resources.getDisplayMetrics();
            Configuration configuration = new Configuration(resources.getConfiguration());
            configuration.fontScale = 1.0f;
            configuration.densityDpi = Math.min(configuration.densityDpi > 0 ? configuration.densityDpi : MAX_DENSITY_DPI, MAX_DENSITY_DPI);
            float f = configuration.densityDpi / 160.0f;
            configuration.screenWidthDp = Math.round(displayMetrics.widthPixels / f);
            configuration.screenHeightDp = Math.round(displayMetrics.heightPixels / f);
            configuration.smallestScreenWidthDp = Math.min(configuration.screenWidthDp, configuration.screenHeightDp);
            return context.createConfigurationContext(configuration);
        } catch (Exception e) {
            return context;
        }
    }

    private static File modeFile(Context context) {
        File file = new File(context.getFilesDir(), "theme");
        file.mkdirs();
        return new File(file, "mode.txt");
    }

    static int getMode(Context context) {
        try {
            File fileModeFile = modeFile(context);
            if (fileModeFile.isFile()) {
                FileInputStream fileInputStream = new FileInputStream(fileModeFile);
                int i = fileInputStream.read();
                fileInputStream.close();
                if (i >= 48 && i <= 50) {
                    return i - 48;
                }
                return MODE_SYSTEM;
            }
            return MODE_SYSTEM;
        } catch (Exception e) {
            return MODE_SYSTEM;
        }
    }

    static void setMode(Context context, int i) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(modeFile(context));
            fileOutputStream.write(i + 48);
            fileOutputStream.close();
        } catch (Exception e) {
        }
    }

    private static File styleFile(Context context) {
        File file = new File(context.getFilesDir(), "theme");
        file.mkdirs();
        return new File(file, "style.txt");
    }

    static int getStyle(Context context) {
        try {
            File fileStyleFile = styleFile(context);
            if (fileStyleFile.isFile()) {
                FileInputStream fileInputStream = new FileInputStream(fileStyleFile);
                int i = fileInputStream.read();
                fileInputStream.close();
                if (i == 49) {
                    return 1;
                }
                return 0;
            }
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }

    static void setStyle(Context context, int i) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(styleFile(context));
            fileOutputStream.write(i + 48);
            fileOutputStream.close();
        } catch (Exception e) {
        }
    }

    static String styleLabel(int i) {
        return i == 1 ? "Obsidian Lime" : "Aurora";
    }

    static boolean isDark(Context context) {
        int mode;
        if (getStyle(context) == 1 || (mode = getMode(context)) == 1) {
            return true;
        }
        return mode != 0 && (context.getResources().getConfiguration().uiMode & 48) == 32;
    }

    static String modeLabel(int i) {
        switch (i) {
            case 0:
                return "Terang";
            case 1:
                return "Gelap";
            default:
                return "Ikuti sistem";
        }
    }

    static int nextMode(int i) {
        switch (i) {
            case 0:
                return 1;
            case 1:
            default:
                return MODE_SYSTEM;
            case MODE_SYSTEM:
                return 0;
        }
    }

    static void applyChrome(Activity activity) {
        int i;
        AppTheme appThemeOf = of(activity);
        Window window = activity.getWindow();
        window.clearFlags(512);
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.layoutInDisplayCutoutMode = 0;
        window.setAttributes(attributes);
        window.setBackgroundDrawable(new ColorDrawable(appThemeOf.bg));
        window.setStatusBarColor(appThemeOf.bg);
        window.setNavigationBarColor(appThemeOf.bg);
        int systemUiVisibility = activity.getWindow().getDecorView().getSystemUiVisibility() & (-1025) & (-513) & (-257);
        if (appThemeOf.dark) {
            i = systemUiVisibility & (-8193) & (-17);
        } else {
            i = systemUiVisibility | 8192 | 16;
        }
        activity.getWindow().getDecorView().setSystemUiVisibility(i);
    }

    static Context dialogContext(Activity activity) {
        int i = isDark(activity) ? android.R.style.Theme_Material_Dialog : android.R.style.Theme_Material_Light_Dialog;
        return new ContextThemeWrapper(activity, i);
    }

    static void applyHighRefresh(Window window) {
        if (window == null) {
            return;
        }
        try {
            Display defaultDisplay = window.getWindowManager().getDefaultDisplay();
            if (defaultDisplay == null) {
                return;
            }
            Display.Mode mode = defaultDisplay.getMode();
            Display.Mode mode2 = mode;
            for (Display.Mode mode3 : defaultDisplay.getSupportedModes()) {
                if (mode3.getPhysicalWidth() == mode.getPhysicalWidth() && mode3.getPhysicalHeight() == mode.getPhysicalHeight() && mode3.getRefreshRate() > mode2.getRefreshRate()) {
                    mode2 = mode3;
                }
            }
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.preferredDisplayModeId = mode2.getModeId();
            attributes.preferredRefreshRate = mode2.getRefreshRate();
            window.setAttributes(attributes);
        } catch (Exception e) {
        }
    }
}
