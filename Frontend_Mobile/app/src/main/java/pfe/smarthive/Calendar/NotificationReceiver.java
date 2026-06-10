package pfe.smarthive.Calendar;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.text.HtmlCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;

import pfe.smarthive.R;

public class NotificationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d("Notification", "Received broadcast");
        String description = intent.getStringExtra("description");
        if (description != null) {
            Log.d("Notification", "Description: " + description);
            sendNotification(context, intent);
        } else {
            Log.e("Notification", "Description is null");
            Toast.makeText(context, "Description is null", Toast.LENGTH_SHORT).show();
        }
    }


    private void sendNotification(Context context, Intent intent) {
        String description = intent.getStringExtra("description");
        if (description != null) {
            Calendar notificationDate = Calendar.getInstance();


            if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                Intent notificationIntent = new Intent(context, AgendaActivity.class);
                PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                notificationDate.add(Calendar.DAY_OF_MONTH, 1);
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm");
                String notificationContent = "N'oubliez pas de consulter vos notes pour le " + dateFormat.format(notificationDate.getTime()) + " dès demain !";
                Log.d("Notification", "Notification will be sent on: " + dateFormat.format(notificationDate.getTime()));
                CharSequence styledTitle;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    styledTitle = HtmlCompat.fromHtml("<font face=\"serif\" color=\"#FF0000\"><i><b>Rappel!</b></i></font>", HtmlCompat.FROM_HTML_MODE_LEGACY);
                } else {
                    styledTitle = HtmlCompat.fromHtml("<font face=\"serif\" color=\"#FF0000\"><i><b>Rappel!</b></i></font>", 0);
                }

                NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "1")
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(styledTitle)
                        .setContentText(notificationContent)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

                NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                notificationManager.notify(0, builder.build());
            } else {
                Toast.makeText(context, "Permission to show notifications is not granted", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, "Description is null", Toast.LENGTH_SHORT).show();
        }
    }
}
