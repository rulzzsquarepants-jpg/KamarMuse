package id.fnatyx.musemulti;

import android.content.Context;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class SlotStore {
    private static final long WARM_FRESH_MS = 80000;

    private SlotStore() {
    }

    static File avatarFile(Context context, int i) {
        File file = new File(context.getFilesDir(), "avatars");
        file.mkdirs();
        return new File(file, "avatar_" + i + ".png");
    }

    static boolean hasAvatar(Context context, int i) {
        File fileAvatarFile = avatarFile(context, i);
        return fileAvatarFile.isFile() && fileAvatarFile.length() > 0;
    }

    static File customAvatarFile(Context context, int i) {
        File file = new File(context.getFilesDir(), "avatars");
        file.mkdirs();
        return new File(file, "custom_avatar_" + i + ".png");
    }

    static boolean hasCustomAvatar(Context context, int i) {
        File fileCustomAvatarFile = customAvatarFile(context, i);
        return fileCustomAvatarFile.isFile() && fileCustomAvatarFile.length() > 0;
    }

    static File displayAvatarFile(Context context, int i) {
        if (hasCustomAvatar(context, i)) {
            return customAvatarFile(context, i);
        }
        if (hasAvatar(context, i)) {
            return avatarFile(context, i);
        }
        return null;
    }

    static void deleteCustomAvatar(Context context, int i) {
        customAvatarFile(context, i).delete();
    }

    static boolean hasAccount(Context context, int i) {
        return marker(context, "hasaccount_" + i).isFile();
    }

    static boolean isLinked(Context context, int i) {
        return hasAccount(context, i) || hasAvatar(context, i) || lastOpened(context, i) > 0;
    }

    static List<Integer> linkedSlots(Context context, int i) {
        ArrayList<Integer> arrayList = new ArrayList<>();
        for (int i2 = 1; i2 <= i; i2++) {
            if (isLinked(context, i2)) {
                arrayList.add(i2);
            }
        }
        return arrayList;
    }

    static long lastOpened(Context context, int i) {
        File fileMarker = marker(context, "lastopen_" + i);
        if (fileMarker.isFile()) {
            return fileMarker.lastModified();
        }
        return 0L;
    }

    static void markHasAccount(Context context, int i) {
        touch(marker(context, "hasaccount_" + i));
    }

    static void markOpened(Context context, int i) {
        touch(marker(context, "lastopen_" + i));
    }

    static void clear(Context context, int i) {
        avatarFile(context, i).delete();
        customAvatarFile(context, i).delete();
        marker(context, "hasaccount_" + i).delete();
        marker(context, "lastopen_" + i).delete();
        warmFile(context, i).delete();
        marker(context, "opens_" + i).delete();
        usageFile(context, i).delete();
        probeLogFile(context, i).delete();
        probeShotFile(context, i).delete();
        probeTextFile(context, i).delete();
        accBaselineFile(context, i).delete();
        accSeenFile(context, i).delete();
        marker(context, "unread_" + i).delete();
    }

    static final class Usage {
        long at;
        String expiry;
        String extra;
        String plan;
        String reset;
        String weekly;

        Usage() {
        }
    }

    static File usageFile(Context context, int i) {
        File file = new File(context.getFilesDir(), "usage");
        file.mkdirs();
        return new File(file, "usage_" + i + ".txt");
    }

    static void saveUsage(Context context, int i, Usage usage) {
        StringBuilder sb = new StringBuilder();
        sb.append("at=").append(usage.at).append('\n');
        if (usage.plan != null) {
            sb.append("plan=").append(cleanValue(usage.plan)).append('\n');
        }
        if (usage.weekly != null) {
            sb.append("weekly=").append(cleanValue(usage.weekly)).append('\n');
        }
        if (usage.reset != null) {
            sb.append("reset=").append(cleanValue(usage.reset)).append('\n');
        }
        if (usage.extra != null) {
            sb.append("extra=").append(cleanValue(usage.extra)).append('\n');
        }
        if (usage.expiry != null) {
            sb.append("expiry=").append(cleanValue(usage.expiry)).append('\n');
        }
        File fileUsageFile = usageFile(context, i);
        File file = new File(fileUsageFile.getParent(), "usage_" + i + ".tmp");
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(sb.toString().getBytes("UTF-8"));
            fileOutputStream.close();
            file.renameTo(fileUsageFile);
        } catch (IOException e) {
            file.delete();
        }
    }

    static Usage readUsage(Context context, int i) {
        File fileUsageFile = usageFile(context, i);
        if (!fileUsageFile.isFile()) {
            return null;
        }
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(fileUsageFile), "UTF-8"))) {
            Usage usage = new Usage();
            boolean hasData = false;
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                int eq = line.indexOf('=');
                if (eq > 0) {
                    String key = line.substring(0, eq);
                    String val = line.substring(eq + 1).trim();
                    if (!val.isEmpty()) {
                        switch (key) {
                            case "at":
                                try {
                                    usage.at = Long.parseLong(val);
                                } catch (NumberFormatException e) {
                                    usage.at = 0L;
                                }
                                hasData = true;
                                break;
                            case "plan":
                                usage.plan = val;
                                hasData = true;
                                break;
                            case "weekly":
                                usage.weekly = val;
                                hasData = true;
                                break;
                            case "reset":
                                usage.reset = val;
                                hasData = true;
                                break;
                            case "extra":
                                usage.extra = val;
                                hasData = true;
                                break;
                            case "expiry":
                                usage.expiry = val;
                                hasData = true;
                                break;
                            default:
                                hasData = true;
                                break;
                        }
                    }
                }
            }
            return hasData ? usage : null;
        } catch (IOException e) {
            return null;
        }
    }

    static File warmFile(Context context, int i) {
        return marker(context, "warm_" + i);
    }

    static void markWarmStart(Context context, int i) {
        writeLong(warmFile(context, i), System.currentTimeMillis());
    }

    static void markWarmSince(Context context, int i) {
        File fileWarmFile = warmFile(context, i);
        if (fileWarmFile.isFile()) {
            writeLong(fileWarmFile, System.currentTimeMillis());
        }
    }

    static void touchWarm(Context context, int i) {
        File fileWarmFile = warmFile(context, i);
        if (fileWarmFile.isFile()) {
            fileWarmFile.setLastModified(System.currentTimeMillis());
        }
    }

    static void clearWarm(Context context, int i) {
        warmFile(context, i).delete();
    }

    static boolean isWarm(Context context, int i) {
        File fileWarmFile = warmFile(context, i);
        return fileWarmFile.isFile() && System.currentTimeMillis() - fileWarmFile.lastModified() < WARM_FRESH_MS;
    }

    static long warmSince(Context context, int i) {
        return readLong(warmFile(context, i));
    }

    static List<Integer> warmSlots(Context context, int i) {
        ArrayList<Integer> arrayList = new ArrayList<>();
        for (int i2 = 1; i2 <= i; i2++) {
            if (isWarm(context, i2)) {
                arrayList.add(i2);
            }
        }
        return arrayList;
    }

    static void recordOpen(Context context, int i) {
        File fileMarker = marker(context, "opens_" + i);
        writeLong(fileMarker, readLong(fileMarker) + 1);
        File fileDayFile = dayFile(context, dayKey(System.currentTimeMillis()));
        writeLong(fileDayFile, readLong(fileDayFile) + 1);
    }

    static int openCount(Context context, int i) {
        return (int) readLong(marker(context, "opens_" + i));
    }

    static int totalOpens(Context context, int i) {
        int iOpenCount = 0;
        for (int i2 = 1; i2 <= i; i2++) {
            iOpenCount += openCount(context, i2);
        }
        return iOpenCount;
    }

    static int[] opensLast7Days(Context context) {
        int[] iArr = new int[7];
        long now = System.currentTimeMillis();
        for (int i = 0; i < 7; i++) {
            iArr[i] = (int) readLong(dayFile(context, dayKey(now - (((long) (6 - i)) * 86400000L))));
        }
        return iArr;
    }

    private static File dayFile(Context context, String str) {
        File file = new File(context.getFilesDir(), "stats");
        file.mkdirs();
        return new File(file, "opens_" + str);
    }

    private static String dayKey(long j) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(j));
    }

    private static long readLong(File file) {
        if (!file.isFile()) {
            return 0L;
        }
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line = bufferedReader.readLine();
            return line != null ? Long.parseLong(line.trim()) : 0L;
        } catch (Exception e) {
            return 0L;
        }
    }

    private static void writeLong(File file, long j) {
        File file2 = new File(file.getParent(), file.getName() + ".tmp");
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            fileOutputStream.write(Long.toString(j).getBytes("UTF-8"));
            fileOutputStream.close();
            file2.renameTo(file);
        } catch (IOException e) {
            file2.delete();
        }
    }

    static boolean accNotifyEnabled(Context context) {
        return marker(context, "accnotify_on").isFile();
    }

    static void setAccNotifyEnabled(Context context, boolean z) {
        File fileMarker = marker(context, "accnotify_on");
        if (z) {
            touch(fileMarker);
        } else {
            fileMarker.delete();
        }
    }

    static File accBaselineFile(Context context, int i) {
        File file = new File(context.getFilesDir(), "accwatch");
        file.mkdirs();
        return new File(file, "baseline_" + i + ".txt");
    }

    static String readAccBaseline(Context context, int i) {
        File fileAccBaselineFile = accBaselineFile(context, i);
        if (!fileAccBaselineFile.isFile()) {
            return null;
        }
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(fileAccBaselineFile), "UTF-8"))) {
            StringBuilder sb = new StringBuilder();
            char[] cArr = new char[4096];
            int n;
            while ((n = bufferedReader.read(cArr)) != -1) {
                sb.append(cArr, 0, n);
            }
            String string = sb.toString();
            return string.isEmpty() ? null : string;
        } catch (IOException e) {
            return null;
        }
    }

    static void writeAccBaseline(Context context, int i, String str) {
        File fileAccBaselineFile = accBaselineFile(context, i);
        File file = new File(fileAccBaselineFile.getParent(), "baseline_" + i + ".tmp");
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(str.getBytes("UTF-8"));
            fileOutputStream.close();
            file.renameTo(fileAccBaselineFile);
        } catch (IOException e) {
            file.delete();
        }
    }

    static void clearAccBaselines(Context context, int i) {
        for (int i2 = 1; i2 <= i; i2++) {
            accBaselineFile(context, i2).delete();
        }
    }

    static File accSeenFile(Context context, int i) {
        File file = new File(context.getFilesDir(), "accwatch");
        file.mkdirs();
        return new File(file, "seen_" + i + ".txt");
    }

    static Map<String, String> readAccSeen(Context context, int i) {
        File fileAccSeenFile = accSeenFile(context, i);
        if (!fileAccSeenFile.isFile()) {
            return null;
        }
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(fileAccSeenFile), "UTF-8"))) {
            LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<>();
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                int tab = line.indexOf('\t');
                if (tab > 0) {
                    linkedHashMap.put(line.substring(0, tab), line.substring(tab + 1));
                }
            }
            return linkedHashMap;
        } catch (IOException e) {
            return null;
        }
    }

    static void writeAccSeen(Context context, int i, Map<String, String> map) {
        File fileAccSeenFile = accSeenFile(context, i);
        File file = new File(fileAccSeenFile.getParent(), "seen_" + i + ".tmp");
        try {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, String> entry : map.entrySet()) {
                sb.append(entry.getKey()).append('\t').append(cleanValue(entry.getValue())).append('\n');
            }
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(sb.toString().getBytes("UTF-8"));
            fileOutputStream.close();
            file.renameTo(fileAccSeenFile);
        } catch (IOException e) {
            file.delete();
        }
    }

    static int unreadCount(Context context, int i) {
        return (int) readLong(marker(context, "unread_" + i));
    }

    static void setUnreadCount(Context context, int i, int i2) {
        File fileMarker = marker(context, "unread_" + i);
        if (i2 <= 0) {
            fileMarker.delete();
        } else {
            writeLong(fileMarker, i2);
        }
    }

    static File probeLogFile(Context context, int i) {
        return probeFile(context, "probelog_" + i + ".txt");
    }

    static File probeShotFile(Context context, int i) {
        return probeFile(context, "probeshot_" + i + ".png");
    }

    static File probeTextFile(Context context, int i) {
        return probeFile(context, "probetext_" + i + ".txt");
    }

    private static File probeFile(Context context, String str) {
        File file = new File(context.getFilesDir(), "probe");
        file.mkdirs();
        return new File(file, str);
    }

    private static String cleanValue(String str) {
        return str.replace('\n', ' ').replace('\r', ' ').trim();
    }

    static void saveAvatarBytes(Context context, int i, byte[] bArr) {
        writeBytesAtomically(avatarFile(context, i), "avatar_" + i + ".tmp", bArr);
    }

    static boolean saveCustomAvatarBytes(Context context, int i, byte[] bArr) {
        return writeBytesAtomically(customAvatarFile(context, i), "custom_avatar_" + i + ".tmp", bArr);
    }

    private static boolean writeBytesAtomically(File file, String str, byte[] bArr) {
        File file2 = new File(file.getParent(), str);
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            fileOutputStream.write(bArr);
            fileOutputStream.close();
            if (!file2.renameTo(file)) {
                file2.delete();
                return false;
            }
            return true;
        } catch (IOException e) {
            file2.delete();
            return false;
        }
    }

    private static File marker(Context context, String str) {
        File file = new File(context.getFilesDir(), "slots");
        file.mkdirs();
        return new File(file, str);
    }

    private static void touch(File file) {
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
            file.setLastModified(System.currentTimeMillis());
        } catch (IOException e) {
        }
    }
}
