package com.nurvakitleri.app;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

public class PrayerAlarmReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "nur_vakitleri_alarm_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        int id = intent.getIntExtra("id", 2000);
        String title = intent.getStringExtra("title");
        String body = intent.getStringExtra("body");
        int hour = intent.getIntExtra("hour", -1);
        int minute = intent.getIntExtra("minute", -1);

        if (title == null || title.isEmpty()) title = "Nur Vakitleri";
        if (body == null || body.isEmpty()) body = "Namaz vakti geldi. Haydi ibadete!";

        showNotification(context, id, title, body);

        // Ertesi gün için alarmı otomatik yeniden kur
        if (hour >= 0 && minute >= 0) {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                AlarmScheduler.scheduleSingle(context, am, id, title, body, hour, minute);
            }
        }
    }

    private void showNotification(Context context, int id, String title, String body) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Namaz Vakti Alarmları",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("İnternetsiz ve arka planda çalışan namaz vakti bildirimleri");
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 400, 200, 400});
            nm.createNotificationChannel(channel);
        }

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                id,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(context, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(context);
            builder.setSound(soundUri);
            builder.setPriority(Notification.PRIORITY_HIGH);
        }

        builder.setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        nm.notify(id, builder.build());
    }
}
