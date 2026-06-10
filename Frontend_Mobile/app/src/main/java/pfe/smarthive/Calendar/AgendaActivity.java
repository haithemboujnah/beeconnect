package pfe.smarthive.Calendar;

import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.text.HtmlCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import pfe.smarthive.Calendar.adapter.AgendaAdapter;
import pfe.smarthive.DetailsActivity;
import pfe.smarthive.MainActivity;
import pfe.smarthive.R;

public class AgendaActivity extends AppCompatActivity implements AgendaAdapter.OnItemClickListener {

    private ImageView back, corb;
    private CalendarView calendarView;
    private Set<String> selectedDatesSet;
    private AgendaAdapter agendaAdapter;
    private int dayCounter = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agenda);

        back = findViewById(R.id.back_arrow3);
        corb = findViewById(R.id.corb);
        calendarView = findViewById(R.id.calendarView);

        selectedDatesSet = loadSelectedDates();
        agendaAdapter = new AgendaAdapter(new ArrayList<>(selectedDatesSet), this);
        agendaAdapter.setOnItemClickListener(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(agendaAdapter);
        updateRecyclerView();
        back.setOnClickListener(v -> {
            startActivity(new Intent(AgendaActivity.this, MainActivity.class));
            finish();
        });

        corb.setOnClickListener(v -> {
            clearSharedPreferences();
            updateRecyclerView();
        });

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> showTimePicker(year, month, dayOfMonth));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(AgendaActivity.this, MainActivity.class));
        finish();
    }

    private Set<String> loadSelectedDates() {
        SharedPreferences sharedPreferences = getSharedPreferences("AgendaPreferences", MODE_PRIVATE);
        return sharedPreferences.getStringSet("selectedDates", new HashSet<>());
    }

    private void updateRecyclerView() {
        List<String> sortedDatesList = new ArrayList<>(selectedDatesSet);
        Collections.sort(sortedDatesList, new Comparator<String>() {
            @Override
            public int compare(String dateStr1, String dateStr2) {
                int dayCounter1 = extractc(dateStr1);
                int dayCounter2 = extractc(dateStr2);

                return Integer.compare(dayCounter1, dayCounter2);
            }

            private int extractc(String dateStr) {
                String[] parts = dateStr.split(":");
                if (parts.length >= 1) {
                    try {
                        String dayCounterStr = parts[0].replaceAll("[^0-9]", "");
                        return Integer.parseInt(dayCounterStr);
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }
                return 0;
            }
        });

        agendaAdapter.updateData(sortedDatesList);
    }

    private void showTimePicker(final int year, final int month, final int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    Calendar selectedDateTime = Calendar.getInstance();
                    selectedDateTime.set(year, month, dayOfMonth, hourOfDay, minute);

                    showDescriptionDialog(selectedDateTime);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );

        timePickerDialog.show();
    }

    private void sendNotification(Calendar notificationDate) {
        Calendar notifDateMinusOneDay = Calendar.getInstance();
        Calendar calendar = Calendar.getInstance();
        notifDateMinusOneDay.setTimeInMillis(notificationDate.getTimeInMillis());

        notifDateMinusOneDay.add(Calendar.DAY_OF_MONTH, -1);

        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH);
        int currentDayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        int year = notificationDate.get(Calendar.YEAR);
        int month = notificationDate.get(Calendar.MONTH);
        int dayOfMonth = notificationDate.get(Calendar.DAY_OF_MONTH);



        SimpleDateFormat logDateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm");

        Toast.makeText(this, "Notification will be sent on: " + logDateFormat.format(notifDateMinusOneDay.getTime()), Toast.LENGTH_SHORT).show();
        Log.d("Notification", "Notification will be sent on: " + logDateFormat.format(notifDateMinusOneDay.getTime()));

        if (NotificationManagerCompat.from(this).areNotificationsEnabled()) {
            Log.d("Notification", "Notification will be sent on: " + currentDayOfMonth + " " + dayOfMonth);
        if (currentDayOfMonth == dayOfMonth-1 && month == currentMonth && year == currentYear) {

                Intent intent = new Intent(this, AgendaActivity.class);
                PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle();
                inboxStyle.setBigContentTitle("Rappel!");

                SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm");
                String notificationContent = "N'oubliez pas de consulter vos notes pour le " + dateFormat.format(notificationDate.getTime()) + " dès demain !";

                CharSequence styledTitle;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    styledTitle = HtmlCompat.fromHtml("<font face=\"serif\" color=\"#FF0000\"><i><b>Rappel!</b></i></font>", HtmlCompat.FROM_HTML_MODE_LEGACY);
                } else {
                    styledTitle = HtmlCompat.fromHtml("<font face=\"serif\" color=\"#FF0000\"><i><b>Rappel!</b></i></font>", 0);
                }

                NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "2430507")
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(styledTitle)
                        .setContentText(notificationContent)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

                NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                notificationManager.notify(0, builder.build());


                Log.d("Notification", "Notification created successfully.");

        }
        } else {
            Toast.makeText(this, "Permission to show notifications is not granted", Toast.LENGTH_SHORT).show();
        }
    }



    private void showDescriptionDialog(Calendar selectedDateTime) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_description, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        AlertDialog descriptionDialog = builder.create();
        TextView tit = dialogView.findViewById(R.id.tvtv);
        tit.setPaintFlags(tit.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
        EditText editTextDescription = dialogView.findViewById(R.id.editTextDescription);
        Button buttonSave = dialogView.findViewById(R.id.buttonSave);

        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH);
        int currentDayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);

        int year = selectedDateTime.get(Calendar.YEAR);
        int month = selectedDateTime.get(Calendar.MONTH);
        int dayOfMonth = selectedDateTime.get(Calendar.DAY_OF_MONTH);


        buttonSave.setOnClickListener(v -> {
            String description = editTextDescription.getText().toString();
            if (TextUtils.isEmpty(description)) {
                editTextDescription.setError("Description cannot be empty");
            } else {
                saveSelectWithDescription(selectedDateTime, description);

                updateRecyclerView();

                if (year > currentYear || (year == currentYear && month > currentMonth) || (year == currentYear && month == currentMonth && dayOfMonth > currentDayOfMonth)) {

                    Calendar notificationDate = Calendar.getInstance();
                    notificationDate.set(year, month, dayOfMonth);

                    sendNotification(notificationDate);
                }

                descriptionDialog.dismiss();
            }
        });

        descriptionDialog.show();
    }


    private void initializeDayCounter() {
        SharedPreferences preferences = getSharedPreferences("AgendaPreferences", MODE_PRIVATE);
        dayCounter = preferences.getInt("dayCounter", 1);
    }

    private void saveSelectWithDescription(Calendar selectedDateTime, String description) {
        initializeDayCounter();

        String formattedDateTime = formatDate(selectedDateTime);
        formattedDateTime = "Day " + dayCounter + ": " + formattedDateTime;
        saveDescription(formattedDateTime, description);

        dayCounter++;
        selectedDatesSet.add(formattedDateTime);

        List<String> sortedDatesList = new ArrayList<>(selectedDatesSet);
        Collections.sort(sortedDatesList);
        SharedPreferences.Editor editor = getSharedPreferences("AgendaPreferences", MODE_PRIVATE).edit();
        editor.putInt("dayCounter", dayCounter);
        editor.putStringSet("selectedDates", selectedDatesSet);
        editor.apply();
    }

    private String formatDate(Calendar calendar) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        return dateFormat.format(calendar.getTime());
    }

    private void saveDescription(String selectedDateTime, String description) {
        SharedPreferences.Editor editor = getSharedPreferences("AgendaPreferences", MODE_PRIVATE).edit();
        editor.putString(selectedDateTime, description);
        editor.apply();
    }

    private void clearSharedPreferences() {
        SharedPreferences.Editor editor = getSharedPreferences("AgendaPreferences", MODE_PRIVATE).edit();
        editor.clear();
        editor.apply();
        selectedDatesSet.clear();
        dayCounter = 1;
    }

    @Override
    public void onItemClick(String selectedDate) {
        showDescriptionForDate(selectedDate);
    }


    private void showDescriptionForDate(String selectedDateTime) {
        SharedPreferences sharedPreferences = getSharedPreferences("AgendaPreferences", MODE_PRIVATE);
        String description = sharedPreferences.getString(selectedDateTime, "");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_descriptionshow, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        AlertDialog descriptionDialog = builder.create();

        TextView Title = dialogView.findViewById(R.id.textViewDialogTitle);
        TextView notes = dialogView.findViewById(R.id.textViewDialogDescription);
        Title.setPaintFlags(Title.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);

        Button buttonDialogOK = dialogView.findViewById(R.id.buttonDialogOK);

        String day = selectedDateTime.split(":")[0].replaceAll("[^0-9]", "").trim();

        Title.setText("Notes for Day " + day);
        notes.setText(description);

        buttonDialogOK.setOnClickListener(v -> descriptionDialog.dismiss());

        descriptionDialog.show();
    }

    @Override
    public void onItemLongPress(String selectedDate) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_delete_confirmation, null);
        builder.setView(dialogView);

        TextView titleTextView = dialogView.findViewById(R.id.dialogTitle);
        TextView messageTextView = dialogView.findViewById(R.id.dialogMessage);
        Button btnYes = dialogView.findViewById(R.id.btnYes);
        Button btnNo = dialogView.findViewById(R.id.btnNo);

        titleTextView.setText("Confirm Deletion");
        String[] parts = selectedDate.split(":");
        String dayNumber = parts[0].replaceAll("[^0-9]", "").trim();
        messageTextView.setText(this.getString(R.string.deleteask3)+ " " +dayNumber + " ?");

        final AlertDialog alertDialog = builder.create();

        btnYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteEntry(selectedDate);
                alertDialog.dismiss();
            }
        });

        btnNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
            }
        });

        alertDialog.show();
    }

    private void deleteEntry(String selectedDate) {
        SharedPreferences preferences = getSharedPreferences("AgendaPreferences", MODE_PRIVATE);
        Set<String> selectedDatesSet = preferences.getStringSet("selectedDates", new HashSet<>());
        selectedDatesSet.remove(selectedDate);

        SharedPreferences.Editor editor = preferences.edit();
        editor.putStringSet("selectedDates", selectedDatesSet);
        editor.apply();

        editor.remove(selectedDate);
        editor.apply();
        this.selectedDatesSet = selectedDatesSet;
        updateRecyclerView();
    }

}
