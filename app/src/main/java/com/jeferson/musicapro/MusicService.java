package com.jeferson.musicapro;

import android.app.*;
import android.content.*;
import android.os.*;

public class MusicService extends Service {
    private PowerManager.WakeLock wakeLock;
    public static String currentTitle = "JEFERSON MUSIC PRO";
    public static String currentArtist = "Tocando em segundo plano";

    @Override
    public void onCreate() {
        super.onCreate();
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "JefersonMusica::WakeLock");
        wakeLock.acquire();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel("music_ch", "Player de Música", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
        startForeground(1, buildNotification());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            String act = intent.getAction();
            if ("UPDATE".equals(act)) {
                currentTitle = intent.getStringExtra("title");
                currentArtist = intent.getStringExtra("artist");
                NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                nm.notify(1, buildNotification());
            } else if (MainActivity.instance != null) {
                MainActivity.instance.runJsCommand(act);
            }
        }
        return START_STICKY;
    }

    private Notification buildNotification() {
        Intent openIntent = new Intent(this, MainActivity.class);
        PendingIntent pOpen = PendingIntent.getActivity(this, 0, openIntent, PendingIntent.FLAG_IMMUTABLE);

        PendingIntent pPrev = PendingIntent.getService(this, 1, new Intent(this, MusicService.class).setAction("PREV"), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent pPlay = PendingIntent.getService(this, 2, new Intent(this, MusicService.class).setAction("PLAY"), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent pNext = PendingIntent.getService(this, 3, new Intent(this, MusicService.class).setAction("NEXT"), PendingIntent.FLAG_IMMUTABLE);

        return new Notification.Builder(this, "music_ch")
                .setContentTitle(currentTitle)
                .setContentText(currentArtist)
                .setSmallIcon(R.drawable.icon)
                .setContentIntent(pOpen)
                .addAction(android.R.drawable.ic_media_previous, "Anterior", pPrev)
                .addAction(android.R.drawable.ic_media_play, "Play/Pause", pPlay)
                .addAction(android.R.drawable.ic_media_next, "Próxima", pNext)
                .setOngoing(true)
                .build();
    }

    @Override
    public void onDestroy() {
        if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
