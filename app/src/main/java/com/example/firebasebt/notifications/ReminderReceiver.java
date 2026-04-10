package com.example.firebasebt.notifications;

import android.Manifest;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.firebasebt.FirebaseCinemaApp;
import com.example.firebasebt.MyTicketsActivity;
import com.example.firebasebt.R;

public class ReminderReceiver extends BroadcastReceiver {

    public static final String EXTRA_TICKET_ID = "extra_ticket_id";
    public static final String EXTRA_MOVIE_TITLE = "extra_movie_title";
    public static final String EXTRA_THEATER_NAME = "extra_theater_name";

    @Override
    public void onReceive(Context context, Intent intent) {
        String movieTitle = intent.getStringExtra(EXTRA_MOVIE_TITLE);
        String theaterName = intent.getStringExtra(EXTRA_THEATER_NAME);
        String ticketId = intent.getStringExtra(EXTRA_TICKET_ID);

        Intent openApp = new Intent(context, MyTicketsActivity.class);
        openApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPending = PendingIntent.getActivity(
                context,
                ticketId == null ? 1 : Math.abs(ticketId.hashCode()),
                openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, FirebaseCinemaApp.CHANNEL_REMINDER)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(context.getString(R.string.notification_title))
                .setContentText(context.getString(
                        R.string.notification_content,
                        movieTitle == null ? "Phim" : movieTitle,
                        theaterName == null ? "rap" : theaterName
                ))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(openPending);

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        NotificationManagerCompat.from(context)
                .notify(ticketId == null ? 1001 : Math.abs(ticketId.hashCode()), builder.build());
    }
}
