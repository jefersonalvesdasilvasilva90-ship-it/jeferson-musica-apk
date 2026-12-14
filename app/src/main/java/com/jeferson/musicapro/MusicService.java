package com.jeferson.musicapro;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.session.MediaSession;
import android.os.*;
import java.net.URL;

public class MusicService extends Service {
    private PowerManager.WakeLock wakeLock;
    private MediaSession mediaSession;
    public static String currentTitle = "JEFERSON MUSIC PRO";
    public static String currentArtist = "Escolha uma música";
    public static Bitmap currentArt = null;

    @Override
    public void onCreate() {
        super.onCreate();
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "JefersonMusica::WakeLock");
        wakeLock.acquire();

        mediaSession = new MediaSession(this, "JefersonMusicSession");
        mediaSession.setActive(true);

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
                String artUrl = intent.getStringExtra("art");
                updateNotification();
                if (artUrl != null && artUrl.startsWith("http")) {
                    new Thread(() -> {
                        try {
                            Bitmap bmp = BitmapFactory.decodeStream(new URL(artUrl).openStream());
                            if (bmp != null) {
                                currentArt = bmp;
                                updateNotification();
                            }
                        } catch (Exception ignored) {}
                    }).start();
                }
            } else if (MainActivity.instance != null) {
                MainActivity.instance.runJsCommand(act);
            }
        }
        return START_STICKY;
    }

    private void updateNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(1, buildNotification());
    }

    private Notification buildNotification() {
        Intent openIntent = new Intent(this, MainActivity.class);
        PendingIntent pOpen = PendingIntent.getActivity(this, 0, openIntent, PendingIntent.FLAG_IMMUTABLE);

        PendingIntent pPrev = PendingIntent.getService(this, 1, new Intent(this, MusicService.class).setAction("PREV"), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent pPlay = PendingIntent.getService(this, 2, new Intent(this, MusicService.class).setAction("PLAY"), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent pNext = PendingIntent.getService(this, 3, new Intent(this, MusicService.class).setAction("NEXT"), PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = new Notification.Builder(this, "music_ch")
                .setContentTitle(currentTitle)
                .setContentText(currentArtist)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentIntent(pOpen)
                .addAction(android.R.drawable.ic_media_previous, "Anterior", pPrev)
                .addAction(android.R.drawable.ic_media_pause, "Play/Pause", pPlay)
                .addAction(android.R.drawable.ic_media_next, "Próxima", pNext)
                .setStyle(new Notification.MediaStyle()
                        .setMediaSession(mediaSession.getSessionToken())
                        .setShowActionsInCompactView(0, 1, 2))
                .setOngoing(true);

        if (currentArt != null) {
            builder.setLargeIcon(currentArt);
        } else {
            builder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.drawable.icon));
        }

        return builder.build();
    }

    @Override
    public void onDestroy() {
        if (mediaSession != null) mediaSession.release();
        if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
