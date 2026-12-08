package pk.mesam.credits;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.Locale;
import java.util.regex.Pattern;

/** Reads Letswork "Checked In" / "Checked Out" notifications and queues them for the app. */
public class LetsworkListener extends NotificationListenerService {
    private static final Pattern CHECK = Pattern.compile("check(ed|ing)?[\\s-]?(in|out)\\b", Pattern.CASE_INSENSITIVE);
    private static final String CHANNEL = "auto_checkin";

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || sbn.getNotification() == null) return;
        String pkg = sbn.getPackageName();
        if (pkg == null || pkg.equals(getPackageName())) return;

        Bundle extras = sbn.getNotification().extras;
        if (extras == null) return;
        String title = str(extras.getCharSequence(Notification.EXTRA_TITLE));
        String text = str(extras.getCharSequence(Notification.EXTRA_BIG_TEXT));
        if (text.isEmpty()) text = str(extras.getCharSequence(Notification.EXTRA_TEXT));
        String all = (title + " " + text).trim();

        boolean fromLetswork = pkg.toLowerCase(Locale.ROOT).contains("letswork")
                || title.toLowerCase(Locale.ROOT).contains("letswork")
                || appLabel(pkg).toLowerCase(Locale.ROOT).contains("letswork");
        if (!fromLetswork || !CHECK.matcher(all).find()) return;

        if (!Store.addEvent(this, all, sbn.getPostTime())) return;
        MainActivity.onNewEvent();
        showSaved(text.isEmpty() ? title : text);
    }

    private String appLabel(String pkg) {
        try {
            PackageManager pm = getPackageManager();
            return String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)));
        } catch (Exception e) {
            return "";
        }
    }

    private static String str(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    private void showSaved(String text) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Auto check-in", NotificationManager.IMPORTANCE_DEFAULT));
        }
        Intent open = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pi = PendingIntent.getActivity(this, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        b.setSmallIcon(R.drawable.ic_stat)
                .setContentTitle("Saved in Credits")
                .setContentText(text)
                .setContentIntent(pi)
                .setAutoCancel(true);
        try {
            nm.notify(1001, b.build());
        } catch (SecurityException ignored) {
            // Notification permission not granted: the event is still saved.
        }
    }
}
