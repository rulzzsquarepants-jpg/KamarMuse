package id.fnatyx.musemulti;

import android.app.ActivityOptions;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import id.fnatyx.musemulti.free.R;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class BroadcastService extends Service {
    private static final Class<?>[] ACCOUNTS = {Acc1Activity.class, Acc2Activity.class, Acc3Activity.class, Acc4Activity.class, Acc5Activity.class, Acc6Activity.class, Acc7Activity.class, Acc8Activity.class, Acc9Activity.class, Acc10Activity.class};
    private static final long ACK_WAIT_MS = 700;
    private static final String CH_FG = "broadcast_fg";
    private static final int FG_ID = 2913;
    private static final long FRONT_WAIT_MS = 8000;
    private static final long HEARTBEAT_STALE_MS = 20000;
    private static final long POLL_MS = 500;
    private static final String PREFS = "broadcast_state";
    private static final long WATCHDOG_MS = 115000;
    private long attemptStart;
    private boolean awaitingAck;
    private boolean awaitingFront;
    private int failCount;
    private long jobId;
    private long launchStart;
    private String message;
    private int okCount;
    private boolean running;
    private int totalSelected;
    private PowerManager.WakeLock wakeLock;
    private boolean wakeRun;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ArrayDeque<Integer> queue = new ArrayDeque<>();
    private final Set<Integer> retriedSlots = new HashSet<>();
    private final List<String> failureSummaries = new ArrayList<>();
    private int currentSlot = -1;
    private final Runnable pollTick = new Runnable() {
        @Override
        public void run() {
            if (!BroadcastService.this.running || BroadcastService.this.currentSlot < 0) {
                return;
            }
            BroadcastStore.writeActiveJob(BroadcastService.this, BroadcastService.this.jobId);
            String result = BroadcastStore.readResult(BroadcastService.this, BroadcastService.this.jobId, BroadcastService.this.currentSlot);
            if (result != null) {
                BroadcastService.this.handleResult(result);
                return;
            }
            long now = System.currentTimeMillis();
            if (!BroadcastService.this.awaitingAck) {
                if (BroadcastService.this.awaitingFront) {
                    if (BroadcastStore.hasFrontAck(BroadcastService.this, BroadcastService.this.jobId, BroadcastService.this.currentSlot)) {
                        BroadcastService.this.awaitingFront = false;
                    } else if (now - BroadcastService.this.launchStart > FRONT_WAIT_MS) {
                        BroadcastService.this.awaitingFront = false;
                        BroadcastService.this.handleResult("FAIL\tslot tidak merespons");
                        return;
                    }
                } else if (now - BroadcastService.this.attemptStart > WATCHDOG_MS) {
                    BroadcastService.this.handleResult("FAIL\ttimeout");
                    return;
                }
            } else if (BroadcastStore.hasAck(BroadcastService.this, BroadcastService.this.jobId, BroadcastService.this.currentSlot) || now - BroadcastService.this.attemptStart > ACK_WAIT_MS) {
                BroadcastService.this.awaitingAck = false;
                BroadcastService.this.awaitingFront = true;
                BroadcastService.this.launchStart = now;
                BroadcastService.this.attemptStart = now;
                BroadcastService.this.launchCovered(BroadcastService.this.currentSlot);
            }
            BroadcastService.this.handler.postDelayed(this, POLL_MS);
        }
    };

    static final class Snapshot {
        int fail;
        long jobId;
        int ok;
        boolean running;
        int total;
        boolean wake;
        int current = -1;
        String failures = "";
        String result = "";

        Snapshot() {
        }
    }

    static boolean start(Context context, String str, List<Integer> list, boolean z) {
        if (str == null || str.trim().isEmpty() || list == null || list.isEmpty() || snapshot(context).running) {
            return false;
        }
        int size = list.size();
        int[] iArr = new int[size];
        for (int i = 0; i < list.size(); i++) {
            iArr[i] = list.get(i);
        }
        long now = System.currentTimeMillis();
        BroadcastStore.writeActiveJob(context, now);
        context.getSharedPreferences(PREFS, 0).edit()
                .putBoolean("running", true)
                .putBoolean("wake", z)
                .putLong("job", now)
                .putString("message", str)
                .putString("queue", "")
                .putString("retried", "")
                .putString("failures", "")
                .putInt("current", -1)
                .putInt("total", size)
                .putInt("ok", 0)
                .putInt("fail", 0)
                .putString("result", "")
                .apply();
        Intent intent = new Intent(context, BroadcastService.class);
        intent.putExtra("message", str);
        intent.putExtra("slots", iArr);
        intent.putExtra("wake", z);
        intent.putExtra("job", now);
        context.startForegroundService(intent);
        return true;
    }

    static Snapshot snapshot(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        Snapshot snapshot = new Snapshot();
        snapshot.running = sharedPreferences.getBoolean("running", false);
        if (snapshot.running) {
            boolean fresh = false;
            long[] activeJob = BroadcastStore.readActiveJob(context);
            long j = sharedPreferences.getLong("job", 0L);
            if (activeJob != null && activeJob[0] == j) {
                fresh = System.currentTimeMillis() - activeJob[1] < HEARTBEAT_STALE_MS;
            }
            if (!fresh) {
                clearPersistedRun(context);
                snapshot.running = false;
            }
        }
        snapshot.current = snapshot.running ? sharedPreferences.getInt("current", -1) : -1;
        snapshot.wake = sharedPreferences.getBoolean("wake", false);
        snapshot.jobId = sharedPreferences.getLong("job", 0L);
        snapshot.ok = sharedPreferences.getInt("ok", 0);
        snapshot.total = sharedPreferences.getInt("total", 0);
        snapshot.fail = sharedPreferences.getInt("fail", 0);
        snapshot.failures = sharedPreferences.getString("failures", "");
        snapshot.result = sharedPreferences.getString("result", "");
        return snapshot;
    }

    static void clearPersistedRun(Context context) {
        BroadcastStore.clearActiveJob(context);
        context.getSharedPreferences(PREFS, 0).edit()
                .putBoolean("running", false)
                .putString("message", "")
                .putString("queue", "")
                .putString("retried", "")
                .putString("failures", "")
                .putInt("current", -1)
                .apply();
    }

    static boolean isActiveJob(Context context, long j) {
        long[] activeJob;
        return j != 0 && (activeJob = BroadcastStore.readActiveJob(context)) != null && activeJob[0] == j && System.currentTimeMillis() - activeJob[1] < HEARTBEAT_STALE_MS;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (notificationManager != null) {
            NotificationChannel notificationChannel = new NotificationChannel(CH_FG, "Broadcast Musenatix Free", 2);
            notificationChannel.setDescription("Progres pengiriman Broadcast di background");
            notificationChannel.setShowBadge(false);
            notificationManager.createNotificationChannel(notificationChannel);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int i, int i2) {
        if (this.running) {
            return 2;
        }
        if (intent == null || !intent.hasExtra("message") || !isActiveJob(this, intent.getLongExtra("job", 0L))) {
            clearPersistedRun(this);
            stopSelf();
            return 2;
        }
        this.message = intent.getStringExtra("message");
        this.wakeRun = intent.getBooleanExtra("wake", false);
        this.jobId = intent.getLongExtra("job", System.currentTimeMillis());
        this.queue.clear();
        int[] intArrayExtra = intent.getIntArrayExtra("slots");
        if (intArrayExtra != null) {
            for (int slot : intArrayExtra) {
                this.queue.add(slot);
            }
        }
        this.retriedSlots.clear();
        this.failureSummaries.clear();
        this.totalSelected = this.queue.size();
        this.okCount = 0;
        this.failCount = 0;
        this.currentSlot = -1;
        if (this.totalSelected == 0 || this.message == null || this.message.trim().isEmpty()) {
            clearPersistedRun(this);
            stopSelf();
            return 2;
        }
        this.running = true;
        acquireWakeLock();
        startForegroundWith(progressNotification());
        saveState("");
        nextSlot();
        return 2;
    }

    @Override
    public void onDestroy() {
        this.handler.removeCallbacks(this.pollTick);
        releaseWakeLock();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void nextSlot() {
        if (!this.running) {
            return;
        }
        if (this.queue.isEmpty()) {
            finishRun();
        } else {
            this.currentSlot = this.queue.poll();
            attemptSlot(this.currentSlot);
        }
    }

    private void attemptSlot(int i) {
        this.currentSlot = i;
        BroadcastStore.clearResult(this, this.jobId, i);
        BroadcastStore.clearAck(this, this.jobId, i);
        BroadcastStore.clearFrontAck(this, this.jobId, i);
        BroadcastStore.clearClaim(this, this.jobId, i);
        this.attemptStart = System.currentTimeMillis();
        this.awaitingAck = true;
        this.awaitingFront = false;
        saveState("");
        Intent intent = new Intent(BaseAccountActivity.ACTION_BROADCAST_RUN);
        intent.putExtra(BaseAccountActivity.EXTRA_CLOSE_SLOT, i);
        intent.putExtra(BaseAccountActivity.EXTRA_BROADCAST_MESSAGE, this.message);
        intent.putExtra(BaseAccountActivity.EXTRA_BROADCAST_JOB, this.jobId);
        intent.setPackage(getPackageName());
        sendBroadcast(intent);
        this.handler.removeCallbacks(this.pollTick);
        this.handler.postDelayed(this.pollTick, POLL_MS);
    }

    private void launchCovered(int i) {
        Intent intent = new Intent(this, ACCOUNTS[i - 1]);
        intent.putExtra(BaseAccountActivity.EXTRA_BROADCAST_MESSAGE, this.message);
        intent.putExtra(BaseAccountActivity.EXTRA_BROADCAST_JOB, this.jobId);
        intent.putExtra(BaseAccountActivity.EXTRA_BROADCAST_HIDDEN, true);
        intent.addFlags(268500992);
        try {
            startActivity(intent, ActivityOptions.makeCustomAnimation(this, 0, 0).toBundle());
        } catch (Exception e) {
        }
    }

    private void handleResult(String str) {
        String reason;
        int tabIdx;
        final int slot = this.currentSlot;
        boolean ok = str != null && str.startsWith("OK");
        if (str == null || !str.startsWith("FAIL") || (tabIdx = str.indexOf('\t')) < 0 || tabIdx + 1 >= str.length()) {
            reason = "";
        } else {
            reason = str.substring(tabIdx + 1);
        }
        if (!ok && !"belum login".equals(reason) && !"slot tidak merespons".equals(reason) && !reason.startsWith("terkirim belum terverifikasi") && !reason.startsWith("timeout sesudah kirim") && this.retriedSlots.add(slot)) {
            this.currentSlot = -1;
            saveState("");
            this.handler.postDelayed(() -> {
                if (this.running) {
                    attemptSlot(slot);
                }
            }, 600L);
            return;
        }
        this.currentSlot = -1;
        if (ok) {
            this.okCount++;
        } else {
            this.failCount++;
            this.failureSummaries.add(slotName(slot) + (reason.isEmpty() ? "" : ": " + reason));
        }
        saveState("");
        updateNotification();
        this.handler.postDelayed(this::nextSlot, 350L);
    }

    private void finishRun() {
        this.running = false;
        this.currentSlot = -1;
        StringBuilder sb = new StringBuilder();
        sb.append(this.wakeRun ? "Bangunkan selesai: " : "Broadcast selesai: ");
        if (this.failCount == 0) {
            sb.append("semua ").append(this.totalSelected).append(" akun terkirim.");
        } else {
            sb.append(this.okCount).append(" terkirim, ").append(this.failCount).append(" gagal dari ").append(this.totalSelected).append(" akun");
            if (!this.failureSummaries.isEmpty()) {
                sb.append(" (");
                for (int i = 0; i < this.failureSummaries.size(); i++) {
                    if (i > 0) {
                        sb.append(", ");
                    }
                    sb.append(this.failureSummaries.get(i));
                }
                sb.append(")");
            }
            sb.append(".");
        }
        saveState(sb.toString());
        releaseWakeLock();
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (notificationManager != null) {
            notificationManager.notify(FG_ID, resultNotification(sb.toString()));
        }
        if (BroadcastStore.presenceAgeMs(this, this.jobId) < 3000) {
            Intent intent = new Intent(this, BroadcastActivity.class);
            intent.addFlags(805371904);
            try {
                startActivity(intent, ActivityOptions.makeCustomAnimation(this, 0, 0).toBundle());
            } catch (Exception e) {
            }
        }
        stopForeground(false);
        stopSelf();
    }

    private String slotName(int i) {
        return Lang.slotDisplay(this, getSharedPreferences("slot_names", 0).getString("name_" + i, null), i);
    }

    private void saveState(String str) {
        BroadcastStore.writeProgress(this, this.jobId, this.okCount, this.totalSelected);
        if (this.running) {
            BroadcastStore.writeActiveJob(this, this.jobId);
        } else {
            BroadcastStore.clearActiveJob(this);
        }
        StringBuilder sb = new StringBuilder();
        for (Integer slot : this.queue) {
            if (sb.length() > 0) sb.append(',');
            sb.append(slot);
        }
        StringBuilder sb2 = new StringBuilder();
        for (Integer slot : this.retriedSlots) {
            if (sb2.length() > 0) sb2.append(',');
            sb2.append(slot);
        }
        StringBuilder sb3 = new StringBuilder();
        for (String s : this.failureSummaries) {
            if (sb3.length() > 0) sb3.append('\n');
            sb3.append(s);
        }
        getSharedPreferences(PREFS, 0).edit()
                .putBoolean("running", this.running)
                .putBoolean("wake", this.wakeRun)
                .putLong("job", this.jobId)
                .putString("message", (!this.running || this.message == null) ? "" : this.message)
                .putString("queue", sb.toString())
                .putString("retried", sb2.toString())
                .putString("failures", sb3.toString())
                .putInt("current", this.currentSlot)
                .putInt("total", this.totalSelected)
                .putInt("ok", this.okCount)
                .putInt("fail", this.failCount)
                .putString("result", str)
                .apply();
    }

    private PendingIntent openBroadcastIntent() {
        Intent intent = new Intent(this, BroadcastActivity.class);
        intent.addFlags(805306368);
        return PendingIntent.getActivity(this, 0, intent, 201326592);
    }

    private Notification progressNotification() {
        return new Notification.Builder(this, CH_FG)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(Lang.tr(this, this.wakeRun ? "Bangunkan Semua" : "Broadcast"))
                .setContentText(this.okCount + Lang.t(this, " dari ", " of ") + this.totalSelected + Lang.t(this, " terkirim", " sent"))
                .setProgress(this.totalSelected, this.okCount, false)
                .setContentIntent(openBroadcastIntent())
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .build();
    }

    private Notification resultNotification(String str) {
        return new Notification.Builder(this, CH_FG)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(Lang.tr(this, this.wakeRun ? "Bangunkan Semua" : "Broadcast"))
                .setContentText(Lang.tr(this, str))
                .setStyle(new Notification.BigTextStyle().bigText(Lang.tr(this, str)))
                .setContentIntent(openBroadcastIntent())
                .setAutoCancel(true)
                .build();
    }

    private void startForegroundWith(Notification notification) {
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(FG_ID, notification, 1);
        } else {
            startForeground(FG_ID, notification);
        }
    }

    private void updateNotification() {
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (notificationManager != null && this.running) {
            notificationManager.notify(FG_ID, progressNotification());
        }
    }

    private void acquireWakeLock() {
        try {
            PowerManager powerManager = (PowerManager) getSystemService("power");
            if (powerManager != null) {
                this.wakeLock = powerManager.newWakeLock(1, "musenatix:broadcast");
                this.wakeLock.setReferenceCounted(false);
                this.wakeLock.acquire(900000L);
            }
        } catch (Exception e) {
        }
    }

    private void releaseWakeLock() {
        try {
            if (this.wakeLock != null && this.wakeLock.isHeld()) {
                this.wakeLock.release();
            }
        } catch (Exception e) {
        }
        this.wakeLock = null;
    }
}
