package id.fnatyx.musemulti;

import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/* JADX INFO: loaded from: classes.dex */
final class BroadcastStore {
    private BroadcastStore() {
    }

    static File resultFile(Context context, long j, int i) {
        File file = new File(context.getFilesDir(), "broadcast");
        file.mkdirs();
        return new File(file, "result_" + j + "_" + i + ".txt");
    }

    static void writeResult(Context context, long j, int i, boolean z, String str) {
        String string;
        File fileResultFile = resultFile(context, j, i);
        File file = new File(fileResultFile.getParent(), fileResultFile.getName() + ".tmp");
        if (z) {
            string = "OK";
        } else {
            StringBuilder sbAppend = new StringBuilder().append("FAIL\t");
            if (str == null) {
                str = "";
            }
            string = sbAppend.append(str).toString();
        }
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(string.getBytes(StandardCharsets.UTF_8));
            fileOutputStream.close();
            file.renameTo(fileResultFile);
        } catch (IOException e) {
            file.delete();
        }
    }

    static String readResult(Context context, long j, int i) {
        File fileResultFile = resultFile(context, j, i);
        if (!fileResultFile.isFile() || fileResultFile.length() == 0) {
            return null;
        }
        try {
            String strTrim = new String(Files.readAllBytes(fileResultFile.toPath()), StandardCharsets.UTF_8).trim();
            if (strTrim.isEmpty()) {
                return null;
            }
            return strTrim;
        } catch (IOException e) {
            return null;
        }
    }

    static void clearResult(Context context, long j, int i) {
        resultFile(context, j, i).delete();
    }

    static File ackFile(Context context, long j, int i) {
        File file = new File(context.getFilesDir(), "broadcast");
        file.mkdirs();
        return new File(file, "ack_" + j + "_" + i + ".txt");
    }

    static void writeAck(Context context, long j, int i) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(ackFile(context, j, i));
            fileOutputStream.write("ACK".getBytes(StandardCharsets.UTF_8));
            fileOutputStream.close();
        } catch (IOException e) {
        }
    }

    static boolean hasAck(Context context, long j, int i) {
        File fileAckFile = ackFile(context, j, i);
        return fileAckFile.isFile() && fileAckFile.length() > 0;
    }

    static void clearAck(Context context, long j, int i) {
        ackFile(context, j, i).delete();
    }

    static File frontAckFile(Context context, long j, int i) {
        File file = new File(context.getFilesDir(), "broadcast");
        file.mkdirs();
        return new File(file, "front_" + j + "_" + i + ".txt");
    }

    static void writeFrontAck(Context context, long j, int i) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(frontAckFile(context, j, i));
            fileOutputStream.write("FRONT".getBytes(StandardCharsets.UTF_8));
            fileOutputStream.close();
        } catch (IOException e) {
        }
    }

    static boolean hasFrontAck(Context context, long j, int i) {
        File fileFrontAckFile = frontAckFile(context, j, i);
        return fileFrontAckFile.isFile() && fileFrontAckFile.length() > 0;
    }

    static void clearFrontAck(Context context, long j, int i) {
        frontAckFile(context, j, i).delete();
    }

    static File progressFile(Context context, long j) {
        File file = new File(context.getFilesDir(), "broadcast");
        file.mkdirs();
        return new File(file, "progress_" + j + ".txt");
    }

    static void writeProgress(Context context, long j, int i, int i2) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(progressFile(context, j));
            fileOutputStream.write((i + " " + i2).getBytes(StandardCharsets.UTF_8));
            fileOutputStream.close();
        } catch (IOException e) {
        }
    }

    static int[] readProgress(Context context, long j) {
        File fileProgressFile = progressFile(context, j);
        if (!fileProgressFile.isFile() || fileProgressFile.length() == 0) {
            return null;
        }
        try {
            String[] strArrSplit = new String(Files.readAllBytes(fileProgressFile.toPath()), StandardCharsets.UTF_8).trim().split(" ");
            if (strArrSplit.length == 2) {
                return new int[]{Integer.parseInt(strArrSplit[0]), Integer.parseInt(strArrSplit[1])};
            }
        } catch (Exception e) {
        }
        return null;
    }

    static File presenceFile(Context context, long j) {
        File file = new File(context.getFilesDir(), "broadcast");
        file.mkdirs();
        return new File(file, "presence_" + j + ".txt");
    }

    static void writePresence(Context context, long j) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(presenceFile(context, j));
            fileOutputStream.write(Long.toString(System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8));
            fileOutputStream.close();
        } catch (IOException e) {
        }
    }

    static long presenceAgeMs(Context context, long j) {
        File filePresenceFile = presenceFile(context, j);
        if (!filePresenceFile.isFile() || filePresenceFile.length() == 0) {
            return Long.MAX_VALUE;
        }
        try {
            return Math.max(0L, System.currentTimeMillis() - Long.parseLong(new String(Files.readAllBytes(filePresenceFile.toPath()), StandardCharsets.UTF_8).trim()));
        } catch (Exception e) {
            return Long.MAX_VALUE;
        }
    }

    static File activeJobFile(Context context) {
        File file = new File(context.getFilesDir(), "broadcast");
        file.mkdirs();
        return new File(file, "active_job.txt");
    }

    static void writeActiveJob(Context context, long j) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(activeJobFile(context));
            fileOutputStream.write((j + " " + System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8));
            fileOutputStream.close();
        } catch (IOException e) {
        }
    }

    static long[] readActiveJob(Context context) {
        File fileActiveJobFile = activeJobFile(context);
        if (!fileActiveJobFile.isFile() || fileActiveJobFile.length() == 0) {
            return null;
        }
        try {
            String[] strArrSplit = new String(Files.readAllBytes(fileActiveJobFile.toPath()), StandardCharsets.UTF_8).trim().split(" ");
            if (strArrSplit.length == 2) {
                return new long[]{Long.parseLong(strArrSplit[0]), Long.parseLong(strArrSplit[1])};
            }
        } catch (Exception e) {
        }
        return null;
    }

    static void clearActiveJob(Context context) {
        activeJobFile(context).delete();
    }

    static File claimFile(Context context, long j, int i) {
        File file = new File(context.getFilesDir(), "broadcast");
        file.mkdirs();
        return new File(file, "claim_" + j + "_" + i + ".txt");
    }

    static boolean claimAttempt(Context context, long j, int i) {
        try {
            return claimFile(context, j, i).createNewFile();
        } catch (IOException e) {
            return false;
        }
    }

    static void clearClaim(Context context, long j, int i) {
        claimFile(context, j, i).delete();
    }
}
