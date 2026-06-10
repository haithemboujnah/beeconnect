package pfe.smarthive;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.text.HtmlCompat;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Handler;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.Graphs.HumidityActivity;
import pfe.smarthive.Graphs.TemperatureActivity;
import pfe.smarthive.Graphs.WeightActivity;
import pfe.smarthive.gps.GpsActivity;
import pfe.smarthive.History.HistoriqueActivity;
import pfe.smarthive.Notif.Notification;

import pfe.smarthive.model.Capteur;
import pfe.smarthive.model.Feed;
import pfe.smarthive.model.ThingSpeakResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailsActivity extends AppCompatActivity {
    private static final String CHANNEL_ID = "2430507";
    private static final String API_KEY = "YW3LOF0PXRFLYC21";

    private static final long NOTIFICATION_INTERVAL = 300000;
    ImageView back;
    TextView t, weight, temperature, mouvement, humidity, flamme, position;
    Double sweight, stemperature, shumidity;
    String sposition, temp,mouvementtt,flammeee;
    int smouvement,sflamme;

    Long ruId;
    Capteur newCapteur;
    TextView map;
    double latitude,longitude;
    private static final int SWIPE_THRESHOLD = 100;
    private float x1, x2;
    private Handler handler = new Handler();
    private long lastNotificationTime = 0;
    private Handler refreshHandler = new Handler();
    private static final long REFRESH_INTERVAL = 1000;

    private Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            fetchDataFromAPI();
            refreshHandler.postDelayed(this, REFRESH_INTERVAL);
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        refreshHandler.postDelayed(refreshRunnable, REFRESH_INTERVAL);
    }

    @Override
    protected void onPause() {
        super.onPause();
        refreshHandler.removeCallbacks(refreshRunnable);
    }
    private Runnable sensorUpdater = new Runnable() {
        @Override
        public void run() {

            newCapteur.setWeight(sweight);
            newCapteur.setTemperature(stemperature);
            newCapteur.setMouvement(smouvement);
            newCapteur.setHumidity(shumidity);
            newCapteur.setFlamme(sflamme);
            newCapteur.setPosition(sposition);

            addSensorToAPI(ruId, newCapteur);

            fetchDataFromAPI();

            handler.postDelayed(this, 150000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.loading_layout);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                setContentView(R.layout.activity_details);
                initializeViewsAndData();
            }
        }, 1000);
    }


    private void initializeViewsAndData() {
        t = findViewById(R.id.title);
        weight = findViewById(R.id.weightTextView2);
        temperature = findViewById(R.id.temperatureTextView2);
        mouvement = findViewById(R.id.mouvementTextView2);
        humidity = findViewById(R.id.humidityTextView2);
        flamme = findViewById(R.id.flammeTextView2);
        position = findViewById(R.id.positionTextView2);

        SharedPreferences sharedPreferences = getSharedPreferences("infff", Context.MODE_PRIVATE);
        ruId = sharedPreferences.getLong("rucheId", 0);
        String hiveName = sharedPreferences.getString("rucheName", "");

        t.setText(hiveName + " Infos");

        back = findViewById(R.id.back_arrow2);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DetailsActivity.this, MainActivity.class));
                finish();
            }
        });

        LinearLayout tempgr = findViewById(R.id.tempgr);
        tempgr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DetailsActivity.this, TemperatureActivity.class));
                finish();
            }
        });

        LinearLayout humgr = findViewById(R.id.humgr);
        humgr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DetailsActivity.this, HumidityActivity.class));
                finish();
            }
        });

        LinearLayout weiggr = findViewById(R.id.weiggr);
        weiggr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DetailsActivity.this, WeightActivity.class));
                finish();
            }
        });

        map = findViewById(R.id.map);
        map.setText(Html.fromHtml("<u>Voir la position sur la carte</u>"));
        map.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(DetailsActivity.this, GpsActivity.class);
                i.putExtra("latitude", latitude);
                i.putExtra("longitude", longitude);
                startActivity(i);
                finish();
            }
        });

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        temp = "" + sdf.format(new Date());
        newCapteur = new Capteur(sweight, stemperature, smouvement, shumidity, sflamme, sposition, temp);


        fetchDataFromAPI();

        RelativeLayout rv = findViewById(R.id.rev);
        rv.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        x1 = event.getX();
                        break;
                    case MotionEvent.ACTION_UP:
                        x2 = event.getX();
                        float deltaX = x2 - x1;
                        if (Math.abs(deltaX) > SWIPE_THRESHOLD) {
                            if (deltaX < 0) {
                                startActivity(new Intent(DetailsActivity.this, HistoriqueActivity.class));
                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                            }
                        }
                        break;
                }
                return true;
            }
        });

        handler.postDelayed(sensorUpdater, 150000);
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(DetailsActivity.this, MainActivity.class));
        finish();
    }

    private void addSensorToAPI(Long rucheId, Capteur capteur) {
        Service service = new Apis().getService();
        Call<Capteur> call = service.addCapteurByRucheId(rucheId, capteur);
        call.enqueue(new Callback<Capteur>() {
            @Override
            public void onResponse(Call<Capteur> call, Response<Capteur> response) {
                if (response.isSuccessful()) {
                    //Toast.makeText(DetailsActivity.this, "Added successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(DetailsActivity.this, "Failed to add data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Capteur> call, Throwable t) {
                Log.e("API_CALL", "Error adding sensor", t);
                Toast.makeText(DetailsActivity.this, "Network error. Retrying...", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchDataFromAPI() {
        Service service = new Apis().getService2();
        Call<ThingSpeakResponse> call = service.getChannelFeeds("2430507", "YW3LOF0PXRFLYC21",1);
        call.enqueue(new Callback<ThingSpeakResponse>() {
            @Override
            public void onResponse(Call<ThingSpeakResponse> call, Response<ThingSpeakResponse> response) {
                if (response.isSuccessful()) {
                    ThingSpeakResponse thingSpeakResponse = response.body();
                    if (thingSpeakResponse != null) {
                        List<Feed> feeds = thingSpeakResponse.getFeeds();
                        if (feeds != null && !feeds.isEmpty()) {
                            Feed feed = feeds.get(0);
                            Log.d("API_RESPONSE_FEED", "Feed: " + feed);
                            updateUI(feed);
                            updateSensorValuesRandomly(feed);

                            SharedPreferences sharedP1 = getSharedPreferences("temperatureData", Context.MODE_PRIVATE);
                            SharedPreferences.Editor edi1 = sharedP1.edit();
                            stemperature = feed.getTemperature();
                            temperature.setText((String.format("%.2f", stemperature) + "°C"));

                            if (stemperature != null) {
                                Set<String> temperatures = sharedP1.getStringSet("temperatures", new HashSet<>());
                                temperatures.add(String.valueOf(stemperature));

                                edi1.putStringSet("temperatures", temperatures);
                                edi1.apply();
                            }

                            SharedPreferences sharedP2 = getSharedPreferences("humidityData", Context.MODE_PRIVATE);
                            SharedPreferences.Editor edi2 = sharedP2.edit();
                            shumidity = feed.getHumidity();
                            humidity.setText(String.format("%.2f", shumidity) + "%");
                            if (shumidity != null) {
                                Set<String> humidities = sharedP2.getStringSet("humidities", new HashSet<>());
                                humidities.add(String.valueOf(shumidity));

                                edi2.putStringSet("humidities", humidities);
                                edi2.apply();
                            }

                            SharedPreferences sharedP3 = getSharedPreferences("weightData", Context.MODE_PRIVATE);
                            SharedPreferences.Editor edi3 = sharedP3.edit();
                            sweight = feed.getWeight();
                            if (sweight != null) {
                                if (sweight < 0.0) {
                                    sweight = 0.0;
                                }
                            }
                            weight.setText(String.format("%.2f", sweight) + " KG");
                            if (sweight != null) {
                                Set<String> weights = sharedP3.getStringSet("weights", new HashSet<>());
                                weights.add(String.valueOf(sweight));

                                edi3.putStringSet("weights", weights);
                                edi3.apply();
                            }

                            smouvement = feed.getMouvement();
                            if (smouvement == 1) {
                                mouvementtt = "detected";
                            } else if (smouvement == 0) {
                                mouvementtt = "not detected";
                            }

                            mouvement.setText(String.valueOf(mouvementtt));


                            sflamme = feed.getFlamme();
                            Log.d ("",""+sflamme);
                            if (sflamme > 2000) {
                                flammeee = "detected";
                            } else {
                                flammeee = "not detected";
                            }


                            flamme.setText(String.valueOf(flammeee));

                            boolean valuesChanged = false;

                            if (feed.getTemperature() != null && !feed.getTemperature().equals(stemperature)) {
                                stemperature = feed.getTemperature();
                                temperature.setText(String.format("%.2f", stemperature) + "°C");
                                valuesChanged = true;
                            }

                            if (feed.getHumidity() != null && !feed.getHumidity().equals(shumidity)) {
                                shumidity = feed.getHumidity();
                                humidity.setText(String.format("%.2f", shumidity) + "%");
                                valuesChanged = true;
                            }

                            sposition = feed.getPosition();
                            Log.d("pos",""+sposition);
                            position.setText(sposition);

                            if (sposition != null) {
                                String[] latLong2 = sposition.split(",");
                                if (latLong2.length == 2) {
                                    try {
                                        latitude = Double.parseDouble(latLong2[0].trim());
                                        longitude = Double.parseDouble(latLong2[1].trim());
                                        Log.d("",""+latitude);
                                        Log.d("",""+longitude);
                                    } catch (NumberFormatException e) {
                                        Log.e("Position Parsing", "Error parsing latitude and longitude", e);
                                    }
                                } else {
                                    Log.e("Position Parsing", "Position string format is incorrect");
                                }
                            } else {
                                Log.e("Position Parsing", "Position is null");
                            }


                            if (valuesChanged) {
                                stemperature = feed.getTemperature();
                                shumidity = feed.getHumidity();
                                sweight = feed.getWeight();


                                smouvement = feed.getMouvement();
                                if (smouvement == 1) {
                                    mouvementtt = "detected";
                                } else if (smouvement == 0) {
                                    mouvementtt = "not detected";
                                }

                                sflamme = feed.getFlamme();
                                if (sflamme > 2000) {
                                    flammeee = "detected";
                                } else {
                                    flammeee = "not detected";
                                }

                                sposition = feed.getPosition();

                                temperature.setText((String.format("%.2f", stemperature) + "°C"));
                                humidity.setText(String.format("%.2f", shumidity) + "%");
                                weight.setText(String.format("%.2f", sweight) + " KG");
                                mouvement.setText(String.valueOf(mouvementtt));
                                flamme.setText(String.valueOf(flammeee));
                                position.setText(sposition);

                                String[] latLong = sposition.split(",");
                                if (latLong.length == 2) {
                                    try {
                                        latitude = Double.parseDouble(latLong[0].trim());
                                        longitude = Double.parseDouble(latLong[1].trim());
                                    } catch (NumberFormatException e) {
                                        Log.e("Position Parsing", "Error parsing latitude and longitude", e);
                                    }
                                } else {
                                    Log.e("Position Parsing", "Position string format is incorrect");
                                }
                            }
                        }
                    }
                } else {
                    Toast.makeText(DetailsActivity.this, "Failed to fetch data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ThingSpeakResponse> call, Throwable t) {
                Toast.makeText(DetailsActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void updateUI(Feed feed) {
        if (feed != null) {
            stemperature = feed.getTemperature();
            shumidity = feed.getHumidity();
            sweight = feed.getWeight();
            smouvement = feed.getMouvement();
            sflamme = feed.getFlamme();
            sposition = feed.getPosition();

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (stemperature != null) {
                        temperature.setText(String.format("%.2f", stemperature) + "°C");
                    }
                    if (shumidity != null) {
                        humidity.setText(String.format("%.2f", shumidity) + "%");
                    }
                    if (sweight != null) {
                        weight.setText(String.format("%.2f", sweight) + " KG");
                    }
                    mouvement.setText(smouvement == 1 ? "detected" : "not detected");
                    flamme.setText(sflamme > 2000 ? "detected" : "not detected");
                    if (sposition != null) {
                        position.setText(sposition);
                        String[] latLong = sposition.split(",");
                        if (latLong.length == 2) {
                            try {
                                latitude = Double.parseDouble(latLong[0].trim());
                                longitude = Double.parseDouble(latLong[1].trim());
                            } catch (NumberFormatException e) {
                                Log.e("Position Parsing", "Error parsing latitude and longitude", e);
                            }
                        } else {
                            Log.e("Position Parsing", "Position string format is incorrect");
                        }
                    } else {
                        position.setText("Unknown");
                    }
                }
            });
        }}

    private List<Notification> updateSensorValuesRandomly(Feed feed) {
        List<Notification> notifications = new ArrayList<>();
        if (feed != null) {
            if (feed.getWeight() != null) {
                sweight = feed.getWeight();
            } else {
                sweight = 0.0;
            }
            if (feed.getTemperature() != null) {
                stemperature = feed.getTemperature();
            } else {
                stemperature = 0.0;
            }
            if (feed.getMouvement() != -1) {
                smouvement = feed.getMouvement();
            } else {
                smouvement = 0;
            }
            if (feed.getHumidity() != null) {
                shumidity = feed.getHumidity();
            } else {
                shumidity = 0.0;
            }
            if (feed.getFlamme() != -1) {
                sflamme = feed.getFlamme();
            } else {
                sflamme = 0;
            }
            if (feed.getPosition() != null) {
                sposition = feed.getPosition();
            } else {
                sposition = "0.0,0.0";
            }

            if (sweight <= 0) {
                notifications.add(new Notification("- La ruche a été volée!", getCurrentTime()));
                Log.d("aberr", "La ruche a été volée!");
            }
            if (sweight <= 5000 && sweight>10) {
                notifications.add(new Notification("- La ruche est vide de miel!", getCurrentTime()));
                Log.d("aberr", "La ruche est vide!");
            }
            if (sweight >= 50000) {
                notifications.add(new Notification("- La ruche est pleine de miel!", getCurrentTime()));
                Log.d("aberr", "La ruche est pleine de miel!");
            }

            if (stemperature > 35) {
                notifications.add(new Notification("- Température anormale détectée - " + String.format("%.2f", stemperature) + "°C", getCurrentTime()));
                Log.d("aberr", "Température anormale détectée: " + stemperature);
            }
            if (shumidity < 40 || shumidity > 75) {
                notifications.add(new Notification("- Humidité anormale détectée - " + String.format("%.2f", shumidity) + "%", getCurrentTime()));
                Log.d("aberr", "Humidité anormale détectée: " + shumidity);
            }
            if (sflamme>2000) {
                notifications.add(new Notification("- Flamme détectée dans la ruche!", getCurrentTime()));
                Log.d("aberr", "Flamme détectée!");
            }
            if (smouvement==0) {
                notifications.add(new Notification("- Aucun mouvement d'abeille détecté!", getCurrentTime()));
                Log.d("aberr", "Aucun mouvement d'abeille détecté!");
            }

            if ((sweight <= 0 || (sweight <= 5000 && sweight>10) || sweight >= 50000) || (stemperature > 35) || (shumidity < 40 || shumidity > 75) || (sflamme>2000) || (smouvement==0)) {
                sendNotification(notifications);
            }
        } return notifications;
    }

    private String getCurrentTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
        return dateFormat.format(new Date());
    }
    private void sendNotification(List<Notification> notifications) {
        if (NotificationManagerCompat.from(this).areNotificationsEnabled()) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastNotificationTime >= NOTIFICATION_INTERVAL) {
                Log.d("00",""+lastNotificationTime);
                Log.d("00",""+currentTime);
            Intent intent = new Intent(this, DetailsActivity.class);
            PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle();
            inboxStyle.setBigContentTitle("Alert!");

            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm");
            SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm");

            for (Notification notification : notifications) {
                String timeString = null;
                try {
                    Date date = inputFormat.parse(notification.getDate());
                    timeString = outputFormat.format(date);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                inboxStyle.addLine(notification.getMessage() + "   |" + timeString);
            }

            CharSequence styledTitle;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                styledTitle = HtmlCompat.fromHtml("<font face=\"serif\" color=\"#FF0000\"><i><b>Alert!</b></i></font>", HtmlCompat.FROM_HTML_MODE_LEGACY);
            } else {
                styledTitle = HtmlCompat.fromHtml("<font face=\"serif\" color=\"#FF0000\"><i><b>Alert!</b></i></font>", 0);
            }

            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle(styledTitle)
                    .setStyle(inboxStyle)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true);

            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            notificationManager.notify(0, builder.build());
                lastNotificationTime = currentTime;
            }
        } else {
            Toast.makeText(this, "Permission to show notifications is not granted", Toast.LENGTH_SHORT).show();
        }
    }

}
