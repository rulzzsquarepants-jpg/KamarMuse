package id.fnatyx.musemulti;

import android.content.Context;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

/* JADX INFO: loaded from: classes.dex */
final class LauncherStore {
    static final int LAYOUT_GRID = 0;
    static final int LAYOUT_LIST = 1;

    private LauncherStore() {
    }

    private static File dir(Context context) {
        File file = new File(context.getFilesDir(), "launcher");
        file.mkdirs();
        return file;
    }

    static int layoutMode(Context context) {
        try {
            File file = new File(dir(context), "layout.txt");
            if (file.isFile()) {
                FileInputStream fileInputStream = new FileInputStream(file);
                int i = fileInputStream.read();
                fileInputStream.close();
                if (i == 49) {
                    return LAYOUT_LIST;
                }
                return LAYOUT_GRID;
            }
            return LAYOUT_GRID;
        } catch (Exception e) {
            return LAYOUT_GRID;
        }
    }

    static void setLayoutMode(Context context, int i) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(new File(dir(context), "layout.txt"));
            fileOutputStream.write(i == LAYOUT_LIST ? 49 : 48);
            fileOutputStream.close();
        } catch (Exception e) {
        }
    }

    static File wallpaperFile(Context context) {
        return new File(dir(context), "wallpaper.jpg");
    }

    static boolean hasWallpaper(Context context) {
        File fileWallpaperFile = wallpaperFile(context);
        return fileWallpaperFile.isFile() && fileWallpaperFile.length() > 0;
    }
}
