package id.fnatyx.musemulti;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import id.fnatyx.musemulti.free.R;

/* JADX INFO: loaded from: classes.dex */
public final class KeepAliveService extends Service {
    private static final String CHANNEL = "keep_alive";
    private static final String KEY_ENABLED = "enabled";
    private static final int NOTIF_ID = 7601;
    private static final String PREFS = "keep_alive";

    static boolean isEnabled(Context context) {
        return context.getSharedPreferences("keep_alive", 0).getBoolean(KEY_ENABLED, false);
    }

    static void setEnabled(Context context, boolean z) {
        context.getSharedPreferences("keep_alive", 0).edit().putBoolean(KEY_ENABLED, z).apply();
        if (z) {
            start(context);
        } else {
            context.stopService(new Intent(context, (Class<?>) KeepAliveService.class));
        }
    }

    static void ensureRunning(Context context) {
        if (isEnabled(context)) {
            start(context);
        }
    }

    private static void start(Context context) {
        try {
            context.startForegroundService(new Intent(context, (Class<?>) KeepAliveService.class));
        } catch (Exception e) {
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (notificationManager != null) {
            NotificationChannel notificationChannel = new NotificationChannel("keep_alive", "Jaga slot tetap hidup", 2);
            notificationChannel.setDescription("Menjaga slot hangat Musenatix Free tetap hidup");
            notificationChannel.setShowBadge(false);
            notificationManager.createNotificationChannel(notificationChannel);
        }
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        if (!isEnabled(this)) {
            stopSelf();
            return 2;
        }
        Notification notificationBuildNotification = buildNotification();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, notificationBuildNotification, 1073741824);
            return 1;
        }
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIF_ID, notificationBuildNotification, 0);
            return 1;
        }
        startForeground(NOTIF_ID, notificationBuildNotification);
        return 1;
    }

    @Override // android.app.Service
    public void onDestroy() {
        stopForeground(true);
        super.onDestroy();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    private Notification buildNotification() {
        Intent intent = new Intent(this, (Class<?>) MainActivity.class);
        intent.addFlags(805306368);
        return new Notification.Builder(this, "keep_alive").setSmallIcon(R.mipmap.ic_launcher).setContentTitle(Lang.tr(this, "Musenatix Free menjaga slot tetap hidup")).setContentText(Lang.tr(this, "Slot hangat dijaga agar tidak ditutup Android. Ketuk untuk membuka.")).setContentIntent(PendingIntent.getActivity(this, 0, intent, 201326592)).setOngoing(true).setOnlyAlertOnce(true).build();
    }
}
