package id.fnatyx.musemulti;

import android.content.Context;
import android.net.Uri;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
final class DownloadLog {
    private static final Object LOCK = new Object();
    private static final int MAX_ENTRIES = 30;
    private static final String SEPARATOR = "\n-----\n";

    private DownloadLog() {
    }

    static File logFile(Context context) {
        File file = new File(context.getFilesDir(), "downloads");
        file.mkdirs();
        return new File(file, "download-log.txt");
    }

    static void record(Context context, int i, String str) {
        synchronized (LOCK) {
            try {
                String str2 = "[" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()) + "] Akun " + i + "\n" + str;
                List<String> entries = readEntries(context);
                entries.add(str2);
                while (entries.size() > MAX_ENTRIES) {
                    entries.remove(0);
                }
                writeEntries(context, entries);
            } catch (Exception e) {
            }
        }
    }

    static String readAll(Context context) {
        String string;
        synchronized (LOCK) {
            List<String> entries = readEntries(context);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < entries.size(); i++) {
                if (i > 0) {
                    sb.append(SEPARATOR);
                }
                sb.append(entries.get(i));
            }
            string = sb.toString();
        }
        return string;
    }

    private static List<String> readEntries(Context context) {
        int i;
        ArrayList arrayList = new ArrayList();
        File fileLogFile = logFile(context);
        if (!fileLogFile.isFile() || fileLogFile.length() == 0) {
            return arrayList;
        }
        try {
            StringBuilder sb = new StringBuilder();
            InputStreamReader inputStreamReader = new InputStreamReader(new FileInputStream(fileLogFile), "UTF-8");
            char[] cArr = new char[4096];
            do {
                int i2 = inputStreamReader.read(cArr);
                if (i2 == -1) {
                    break;
                }
                sb.append(cArr, 0, i2);
            } while (sb.length() <= 500000);
            inputStreamReader.close();
            for (String str : sb.toString().split(SEPARATOR, -1)) {
                String strTrim = str.trim();
                if (!strTrim.isEmpty()) {
                    arrayList.add(strTrim);
                }
            }
        } catch (Exception e) {
        }
        return arrayList;
    }

    private static void writeEntries(Context context, List<String> list) throws Exception {
        File fileLogFile = logFile(context);
        File file = new File(fileLogFile.getParentFile(), fileLogFile.getName() + ".tmp");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(SEPARATOR);
            }
            sb.append(list.get(i));
        }
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        fileOutputStream.write(sb.toString().getBytes("UTF-8"));
        fileOutputStream.close();
        file.renameTo(fileLogFile);
    }

    static String urlForLog(String str) {
        if (str == null || str.isEmpty()) {
            return "-";
        }
        try {
            if (str.startsWith("data:")) {
                int iIndexOf = str.indexOf(59);
                int iIndexOf2 = str.indexOf(44);
                if (iIndexOf < 0 || (iIndexOf2 >= 0 && iIndexOf2 < iIndexOf)) {
                    iIndexOf = iIndexOf2;
                }
                return iIndexOf > 5 ? str.substring(0, iIndexOf) : "data:";
            }
            if (str.startsWith("blob:")) {
                return "blob:" + urlForLog(str.substring(5));
            }
            Uri uri = Uri.parse(str);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null) {
                return "(tanpa skema)";
            }
            if (host == null) {
                return scheme + ":…";
            }
            String lastPathSegment = uri.getLastPathSegment();
            return scheme + "://" + host + (lastPathSegment != null ? "/" + lastPathSegment : "/");
        } catch (Exception e) {
            return "(url tidak terbaca)";
        }
    }

    static String bytes(long j) {
        return j < 0 ? "tidak diketahui" : j + " byte";
    }
}
