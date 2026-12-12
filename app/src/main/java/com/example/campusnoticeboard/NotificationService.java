package com.example.campusnoticeboard;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

/**
 * Background Android Service that periodically posts a notification
 * reminding the user to check the Campus Notice Board for updates.
 *
 * A Handler with postDelayed() is used to repeat the task every
 * INTERVAL_MS milliseconds for as long as the service is running.
 */
public class NotificationService extends Service {

    private static final String CHANNEL_ID = "campus_notice_channel";
    private static final int NOTIFICATION_ID = 1001;

    // Interval between notifications (15 minutes). Reduce this value
    // (e.g. 15_000 for 15 seconds) while testing/taking screenshots.
    private static final long INTERVAL_MS = 15 * 60 * 1000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable notifyRunnable;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();

        notifyRunnable = new Runnable() {
            @Override
            public void run() {
                showNotification();
                handler.postDelayed(this, INTERVAL_MS);
            }
        };
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        handler.removeCallbacks(notifyRunnable);
        handler.post(notifyRunnable);
        return START_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null; // Not a bound service
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(notifyRunnable);
    }

    private void showNotification() {
        Intent contentIntent = new Intent(this, WelcomeActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, contentIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Campus Notice Board")
                .setContentText("Check the Campus Notice Board for new updates!")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, builder.build());
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Campus Notice Board Updates",
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Periodic reminders to check the Campus Notice Board");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
