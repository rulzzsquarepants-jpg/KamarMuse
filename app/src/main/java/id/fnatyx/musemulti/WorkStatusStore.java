package id.fnatyx.musemulti;

import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/* JADX INFO: loaded from: classes.dex */
final class WorkStatusStore {
    private static final long PROBE_FRESH_MS = 75000;

    private WorkStatusStore() {
    }

    private static File probeFile(Context context, int i) {
        File file = new File(context.getFilesDir(), "activity");
        file.mkdirs();
        return new File(file, "probe_" + i + ".txt");
    }

    static void markProbeRunning(Context context, int i) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(probeFile(context, i));
            fileOutputStream.write(Long.toString(System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8));
            fileOutputStream.close();
        } catch (Exception e) {
        }
    }

    static void clearProbeRunning(Context context, int i) {
        probeFile(context, i).delete();
    }

    static boolean probeRunning(Context context, int i) {
        File fileProbeFile = probeFile(context, i);
        if (!fileProbeFile.isFile() || fileProbeFile.length() == 0) {
            return false;
        }
        try {
            long jCurrentTimeMillis = System.currentTimeMillis() - Long.parseLong(new String(Files.readAllBytes(fileProbeFile.toPath()), StandardCharsets.UTF_8).trim());
            return jCurrentTimeMillis >= 0 && jCurrentTimeMillis < PROBE_FRESH_MS;
        } catch (Exception e) {
            return false;
        }
    }
}
