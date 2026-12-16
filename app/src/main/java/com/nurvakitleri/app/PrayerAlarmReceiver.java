package com.nurvakitleri.app;

import android.app.AlarmManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class PrayerAlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");
        String body = intent.getStringExtra("body");
        int id = intent.getIntExtra("id", 2000);
        int hour = intent.getIntExtra("hour", -1);
        int minute = intent.getIntExtra("minute", -1);

        if (title == null || title.isEmpty()) title = "Nur Vakitleri • Ezan Vakti";
        if (body == null || body.isEmpty()) body = "Namaz vakti geldi, ezan okunuyor...";

        // Arka planda ve internetsiz tam Ezan okuyan ForegroundService'i başlat
        Intent serviceIntent = new Intent(context, EzanForegroundService.class);
        serviceIntent.putExtra("title", title);
        serviceIntent.putExtra("body", body);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }

        // Ertesi gün için alarmı otomatik yeniden kur
        if (hour >= 0 && minute >= 0) {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                AlarmScheduler.scheduleSingle(context, am, id, title, body, hour, minute);
            }
        }
    }
}
