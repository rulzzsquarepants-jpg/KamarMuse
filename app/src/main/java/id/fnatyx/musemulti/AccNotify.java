package id.fnatyx.musemulti;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import id.fnatyx.musemulti.free.R;

/* JADX INFO: loaded from: classes.dex */
final class AccNotify {
    private static final Class<?>[] ACCOUNTS = {Acc1Activity.class, Acc2Activity.class, Acc3Activity.class, Acc4Activity.class, Acc5Activity.class, Acc6Activity.class, Acc7Activity.class, Acc8Activity.class, Acc9Activity.class, Acc10Activity.class};
    private static final String CH_ACC = "acc_msgs";

    private AccNotify() {
    }

    static void ensureChannel(Context context) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
        if (notificationManager == null || notificationManager.getNotificationChannel(CH_ACC) != null) {
            return;
        }
        NotificationChannel notificationChannel = new NotificationChannel(CH_ACC, Lang.tr(context, "Akun Muse"), 4);
        notificationChannel.setDescription(Lang.tr(context, "Pesan baru di salah satu akun Muse"));
        notificationManager.createNotificationChannel(notificationChannel);
    }

    static void post(Context context, int i, String str, String str2) {
        String strTr;
        ensureChannel(context);
        if (str2 != null && !str2.isEmpty()) {
            strTr = Lang.t(context, "Pesan baru: ", "New message: ") + str2;
        } else {
            strTr = Lang.tr(context, "Ada pesan baru di akun ini");
        }
        Intent intent = new Intent(context, ACCOUNTS[i - 1]);
        intent.addFlags(805306368);
        Notification notificationBuild = new Notification.Builder(context, CH_ACC).setSmallIcon(R.mipmap.ic_launcher).setContentTitle(str).setContentText(strTr).setStyle(new Notification.BigTextStyle().bigText(strTr)).setContentIntent(PendingIntent.getActivity(context, 44224 + i, intent, 201326592)).setAutoCancel(true).build();
        NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
        if (notificationManager != null) {
            notificationManager.notify(i + 707584, notificationBuild);
        }
    }
}
