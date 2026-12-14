package com.jeferson.musicapro;
import android.app.*;
import android.content.Intent;
import android.os.*;
public class MusicService extends Service {
    private PowerManager.WakeLock wakeLock;
    @Override
    public void onCreate() {
        super.onCreate();
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "JefersonMusica::WakeLock");
        wakeLock.acquire();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel("music_ch", "Segundo Plano", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
        Notification notif = new Notification.Builder(this, "music_ch").setContentTitle("Jeferson Música PRO").setContentText("Tocando em segundo plano").setSmallIcon(R.drawable.icon).build();
        startForeground(1, notif);
    }
    @Override
    public void onDestroy() { if (wakeLock != null && wakeLock.isHeld()) wakeLock.release(); super.onDestroy(); }
    @Override
    public IBinder onBind(Intent intent) { return null; }
}
