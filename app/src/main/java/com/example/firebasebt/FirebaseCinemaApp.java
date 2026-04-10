package com.example.firebasebt;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

public class FirebaseCinemaApp extends Application {

    public static final String CHANNEL_REMINDER = "channel_reminder";
    public static final String CHANNEL_PUSH = "channel_push";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannels();
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }

        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager == null) {
            return;
        }

        NotificationChannel reminderChannel = new NotificationChannel(
                CHANNEL_REMINDER,
                getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_HIGH
        );
        reminderChannel.setDescription(getString(R.string.reminder_channel_desc));

        NotificationChannel pushChannel = new NotificationChannel(
                CHANNEL_PUSH,
                getString(R.string.push_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
        );
        pushChannel.setDescription(getString(R.string.push_channel_desc));

        manager.createNotificationChannel(reminderChannel);
        manager.createNotificationChannel(pushChannel);
    }
}
