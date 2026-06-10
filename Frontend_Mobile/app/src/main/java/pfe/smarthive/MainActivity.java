package pfe.smarthive;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.text.HtmlCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.app.Activity;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.Calendar.AgendaActivity;
import pfe.smarthive.Chatbot.ChatbotActivity;
import pfe.smarthive.Grpmsgs.GroupChatActivity;
import pfe.smarthive.Notif.HistoryAdapter;
import pfe.smarthive.Notif.Notification;
import pfe.smarthive.Notif.NotificationsAdapter;
import pfe.smarthive.Ruche.adapter.HivesAdapter;
import pfe.smarthive.gps.GpsActivity;
import pfe.smarthive.model.Feed;
import pfe.smarthive.model.Ruche;
import pfe.smarthive.Weather.WeatherActivity;
import pfe.smarthive.model.ThingSpeakResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private static final String CHANNEL_ID = "2430507";
    private RecyclerView recyclerView;
    private HivesAdapter hiveAdapter;
    private NotificationsAdapter notiadapter;
    private List <Ruche> hiveList = new ArrayList<>();
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle drawerToggle;
    private List<Notification> notifications = new ArrayList<>();
    ImageView logout,notif;
    MenuItem btnadd,agenda,weather,langue,chat;
    NavigationView navigationView;
    BottomNavigationView btmnav;
    private String RucheName,RucheDate,RucheType,RucheEtat;
    private GestureDetector gestureDetector;
    Double sweight, stemperature, shumidity;
    String sposition;
    int smouvement,sflamme;
    long apId;

    public MainActivity() {
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadLocale();
        setContentView(R.layout.activity_main);

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        apId = sharedPreferences.getLong("apiculteur_Id", 0);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(getResources().getString(R.string.app_name));
        }

        fetchDataFromAPI();

        logout= findViewById(R.id.logout);
        notif= findViewById(R.id.notif);

        btmnav = findViewById(R.id.bottomNavigationView);
        btnadd = btmnav.getMenu().findItem(R.id.addIcon);
         agenda = btmnav.getMenu().findItem(R.id.agenda);
         weather = btmnav.getMenu().findItem(R.id.weather);
         langue = btmnav.getMenu().findItem(R.id.langue);
         chat = btmnav.getMenu().findItem(R.id.chat);

        MenuItem menuItem = btmnav.getMenu().findItem(R.id.addIcon);
        if (menuItem != null) {
            menuItem.setChecked(true);
        }

        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                storeLoginState(false);
                Animation animFadeOut = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.fade_out);
                animFadeOut.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {}

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        startActivity(new Intent(MainActivity.this, WelcomeActivity.class));
                        finish();
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {}
                });

                v.startAnimation(animFadeOut);
            }
        });

        notif.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Animation animFadeOut = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.fade_out);
                animFadeOut.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {}

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        if (hasRuches(apId)) {
                            List<Notification> notifications = getNotificationsFromSharedPreferences();
                            showNotificationDialog(notifications);
                        } else {
                            List<Notification> notifications = new ArrayList<>();
                            notifications.add(new Notification("Votre ruche est en bon état", getCurrentTime()));
                            showNotificationDialog(notifications);
                        }
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {}
                });

                v.startAnimation(animFadeOut);
            }
        });


        btnadd.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                showAddRucheNameDialog();
                return true;
            }
        });

        agenda.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                startActivity(new Intent(MainActivity.this, AgendaActivity.class));
                finish();
                return true;
            }
        });

        weather.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                startActivity(new Intent(MainActivity.this, WeatherActivity.class));
                finish();
                return true;
            }
        });

        chat.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                startActivity(new Intent(MainActivity.this, GroupChatActivity.class));
                finish();
                return true;
            }
        });

        langue.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                changelanguageDialog();
                return true;
            }
        });

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        hiveAdapter = new HivesAdapter(hiveList,this);
        recyclerView.setAdapter(hiveAdapter);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        setNavigationHeaderText();

        drawerToggle = new ActionBarDrawerToggle( this, drawerLayout, R.string.drawer_open, R.string.drawer_close );
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(MenuItem menuItem) {
                int itemId = menuItem.getItemId();

                if (itemId == R.id.nav_item1) {
                    startActivity(new Intent(MainActivity.this, GpsActivity.class));
                    finish();
                } else if (itemId == R.id.nav_item2) {
                    startActivity(new Intent(MainActivity.this, AnnActivity.class));
                    finish();
                } else if (itemId == R.id.nav_item3) {
                    startActivity(new Intent(MainActivity.this, ChatbotActivity.class));
                    finish();
                } else if (itemId == R.id.nav_item4) {
                    startActivity(new Intent(MainActivity.this, ProfilActivity.class));
                    finish();
                } else {
                    startActivity(new Intent(MainActivity.this, AboutusActvity.class));
                    finish();
                }
                drawerLayout.closeDrawers();
                return true;
            }

        });

        gestureDetector = new GestureDetector(this, new SwipeGestureListener());

        recyclerView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return gestureDetector.onTouchEvent(event);
            }
        });

        fetchUpdatedRuchesList();
    }

    private class SwipeGestureListener extends GestureDetector.SimpleOnGestureListener {
        private static final int SWIPE_THRESHOLD = 100;
        private static final int SWIPE_VELOCITY_THRESHOLD = 100;

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            if (e1 == null || e2 == null) {
                return false;
            }

            float diffX = e2.getX() - e1.getX();
            float diffY = e2.getY() - e1.getY();

            Log.d("SwipeDebug", "diffX: " + diffX + ", diffY: " + diffY + ", velocityX: " + velocityX + ", velocityY: " + velocityY);

            if (Math.abs(diffX) > Math.abs(diffY)) {
                if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                    startActivity(new Intent(MainActivity.this, ProfilActivity.class));
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    return true;
                }
            }
            return false;
        }
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event);
    }

    public void startQRCodeScanning(Long rucheId, String rucheName) {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setOrientationLocked(true);
        integrator.setCaptureActivity(VerticalScannerActivity.class);
        integrator.setBeepEnabled(false);
        integrator.setBarcodeImageEnabled(false);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        integrator.setPrompt("Scan QR code");
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        Log.e("",""+result.getContents());
        if (result != null) {
            if (result.getContents() != null) {
                String scannedQRCodeContent = result.getContents();
                Log.d("QRCodeDebug", "Scanned QR Code: " + scannedQRCodeContent);

                //String expectedQRCodeContent = "https://qrcodeveloper.com/code/X1HYEwbDn_NNpSfC";
                String expectedQRCodeContent = "https://me-qr.com/iZ9bhIOG";
                Log.d("QRCodeDebug", "Expected QR Code: " + expectedQRCodeContent);

                if (scannedQRCodeContent.equals(expectedQRCodeContent)) {
                   // Toast.makeText(this, "Scan successful! Retrieving hive information...", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(MainActivity.this, DetailsActivity.class);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "You don't have access to get the hive information.", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void storeLoginState(boolean isLoggedIn) {
        SharedPreferences sharedPreferences = getSharedPreferences("keep", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("is_logged_in", isLoggedIn);
        editor.apply();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setNavigationHeaderText() {
        View headerView = navigationView.getHeaderView(0);
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        String apiculteurNom = sharedPreferences.getString("apiculteur_nom", "");
        String apiculteurPrenom = sharedPreferences.getString("apiculteur_prenom", "");
        ImageView image = headerView.findViewById(R.id.imgg3);
        TextView navtext = headerView.findViewById(R.id.namepre);

        char firstChar = (apiculteurNom + apiculteurPrenom).charAt(0);
        Drawable drawable = getNameDrawable(firstChar);
        image.setImageDrawable(drawable);

        navtext.setText("Welcome Mr\n" + apiculteurNom + " " + apiculteurPrenom);
    }

    private Drawable getNameDrawable(char firstChar) {
        int drawableResource;
        switch (firstChar % 8) {
            case 0:
                drawableResource = R.drawable.name_bg1;
                break;
            case 1:
                drawableResource = R.drawable.name_bg2;
                break;
            case 2:
                drawableResource = R.drawable.name_bg3;
                break;
            case 3:
                drawableResource = R.drawable.name_bg4;
                break;
            case 4:
                drawableResource = R.drawable.name_bg5;
                break;
            case 5:
                drawableResource = R.drawable.name_bg6;
                break;
            case 6:
                drawableResource = R.drawable.name_bg7;
                break;
            case 7:
                drawableResource = R.drawable.name_bg8;
                break;
            default:
                drawableResource = R.drawable.name_bg1;
                break;
        }
        Drawable background = ContextCompat.getDrawable(this, drawableResource);

        Bitmap bitmap = Bitmap.createBitmap(background.getIntrinsicWidth(), background.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        background.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        background.draw(canvas);

        Paint paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setTextSize(100);
        paint.setAntiAlias(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(String.valueOf(firstChar), paint.getTextSize() - 36, paint.getTextSize() + 5, paint);

        return new BitmapDrawable(getResources(), bitmap);
    }
    private void showAddRucheNameDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_add_hive, null);
        builder.setView(dialogView);

        final EditText HName = dialogView.findViewById(R.id.addTextHiveName);
        final EditText HDate = dialogView.findViewById(R.id.addTextHiveDate);

        final Spinner HEtat = dialogView.findViewById(R.id.addTextHiveEtat);
        HEtat.setPopupBackgroundResource(R.drawable.spinner_background);
        String[] etatOptions = {this.getString(R.string.active), this.getString(R.string.under_maintenance)};
        ArrayAdapter<String> etatAdapter = new ArrayAdapter<>(this, R.layout.custom_spinner_dropdown_item2, etatOptions);
        etatAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        HEtat.setAdapter(etatAdapter);

        Button btnOk = dialogView.findViewById(R.id.btnOk);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        final android.app.AlertDialog alertDialog = builder.create();

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RucheName = HName.getText().toString();
                RucheDate = HDate.getText().toString();
                RucheEtat = HEtat.getSelectedItem().toString();
                if (!TextUtils.isEmpty(RucheName)) {
                    createNewRuche();
                    alertDialog.dismiss();
                } else {
                    Toast.makeText(MainActivity.this, "Please enter a valid name", Toast.LENGTH_SHORT).show();
                    HName.setError("HiveName cannot be empty");
                }
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
            }
        });

        alertDialog.show();
    }
    private void createNewRuche() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        long apiculteurId = sharedPreferences.getLong("apiculteur_Id", 0);
        Ruche newRuche = new Ruche(RucheName,RucheDate,RucheEtat);

        Service service = new Apis().getService();
        Call<Ruche> call = service.createRuche(newRuche, apiculteurId);
        call.enqueue(new Callback<Ruche>() {
            @Override
            public void onResponse(Call<Ruche> call, Response<Ruche> response) {
                if (response.isSuccessful()) {
                    Ruche createdRuche = response.body();
                    Toast.makeText(MainActivity.this, "Ruche added successfully", Toast.LENGTH_SHORT).show();
                    fetchUpdatedRuchesList();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to add Ruche", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Ruche> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchUpdatedRuchesList() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        long apiculteurId = sharedPreferences.getLong("apiculteur_Id", 0);

        Service service = new Apis().getService();
        Call<List<Ruche>> call = service.getRuchesByApiculteurId(apiculteurId);
        call.enqueue(new Callback<List<Ruche>>() {
            @Override
            public void onResponse(Call<List<Ruche>> call, Response<List<Ruche>> response) {
                if (response.isSuccessful()) {
                    List<Ruche> updatedRuches = response.body();
                    hiveList.clear();
                    hiveList.addAll(updatedRuches);
                    hiveAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to fetch updated ruches", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Ruche>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void changelanguageDialog() {
        final String[] litsitems = {"French", "Arabic","English"};
        AlertDialog.Builder mBuilder = new AlertDialog.Builder(MainActivity.this);
        mBuilder.setTitle("Choose the language");
        mBuilder.setSingleChoiceItems(litsitems, -1, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        setLocale("fr");
                        break;
                    case 1:
                        setLocale("ar");
                        break;
                    case 2:
                        setLocale("en");
                        break;
                }
                dialog.dismiss();
            }
        });
        AlertDialog mDialog = mBuilder.create();
        mDialog.show();
    }

    private void setLocale(String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.locale = locale;
        getBaseContext().getResources().updateConfiguration(config, getBaseContext().getResources().getDisplayMetrics());

        SharedPreferences.Editor editor = getSharedPreferences("LanguagePrefs", MODE_PRIVATE).edit();
        editor.putString("my language", language);
        editor.apply();
        recreate();
    }

    public void loadLocale() {
        SharedPreferences prefs = getSharedPreferences("LanguagePrefs", Activity.MODE_PRIVATE);
        String language = prefs.getString("my language", "");
        setLocale(language);
    }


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
                sposition = "Unknown";
            }

            if (sweight <= 0) {
                notifications.add(new Notification("- La ruche a été volée!", getCurrentTime()));
                Log.d("aberr", "La ruche a été volée!");
            }
            if (sweight <= 5000 && sweight>10) {
                notifications.add(new Notification("- La ruche est vide de miel!", getCurrentTime()));
                Log.d("aberr", "La ruche est vide de miel!");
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
            if (smouvement == 0) {
                notifications.add(new Notification("- Aucun mouvement d'abeille détecté!", getCurrentTime()));
                Log.d("aberr", "Aucun mouvement d'abeille détecté!");
            }

            if (hasRuches(apId)){
                if (!notifications.isEmpty()) {
                    sendNotification(notifications);
                    addNotificationsToApi(notifications);
                }
                saveNotificationsInSharedPreferences(notifications);
            }
        }
        return notifications;
    }

    private void saveNotificationsInSharedPreferences(List<Notification> notifications) {
        Gson gson = new Gson();
        String jsonNotifications = gson.toJson(notifications);

        SharedPreferences sharedPreferences = getSharedPreferences("feednotifs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.putString("notifications", jsonNotifications);
        editor.apply();
    }

    private List<Notification> getNotificationsFromSharedPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences("feednotifs", Context.MODE_PRIVATE);
        String jsonNotifications = sharedPreferences.getString("notifications", "");

        Gson gson = new Gson();
        Type type = new TypeToken<List<Notification>>() {}.getType();
        List<Notification> notifications = gson.fromJson(jsonNotifications, type);

        return notifications != null ? notifications : new ArrayList<>();
    }

    private void addNotificationsToApi(List<Notification> notifications) {
        for (Notification notification : notifications) {
            addNotificationToApi(notification);
        }
    }

    private String getCurrentTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
        return dateFormat.format(new Date());
    }

    private void fetchDataFromAPI() {
        Service service = new Apis().getService2();
        Call<ThingSpeakResponse> call = service.getChannelFeeds(CHANNEL_ID, "FXKYACMXBB45GJNM",1);
        call.enqueue(new Callback<ThingSpeakResponse>() {
            @Override
            public void onResponse(Call<ThingSpeakResponse> call, Response<ThingSpeakResponse> response) {
                if (response.isSuccessful()) {
                    ThingSpeakResponse thingSpeakResponse = response.body();
                    if (thingSpeakResponse != null) {
                        List<Feed> feeds = thingSpeakResponse.getFeeds();
                        if (feeds != null || !feeds.isEmpty()) {
                            Feed feed = feeds.get(0);
                            updateSensorValuesRandomly(feed);

                            sweight = feed.getWeight();
                            stemperature = feed.getTemperature();
                            smouvement = feed.getMouvement();
                            shumidity = feed.getHumidity();
                            sflamme = feed.getFlamme();
                            sposition = feed.getPosition();
                        }
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Failed to fetch data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ThingSpeakResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendNotification(List<Notification> notifications) {
        if (NotificationManagerCompat.from(this).areNotificationsEnabled()) {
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
                addNotificationToApi(notification);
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

        } else {
            Toast.makeText(this, "Permission to show notifications is not granted", Toast.LENGTH_SHORT).show();
        }
    }


    private void showNotificationDialog(List<Notification> notifications) {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_notifications, null);
        builder.setView(dialogView);

        TextView dialogTitle = dialogView.findViewById(R.id.dialog_title);
        RecyclerView recyclerViewNotifications = dialogView.findViewById(R.id.recyclerViewNotifications);
        Button btnOk = dialogView.findViewById(R.id.btn_ok);
        TextView mark = dialogView.findViewById(R.id.mark);
        mark.setText(Html.fromHtml("<u>Marquer tout comme lu</u>"));
        TextView show = dialogView.findViewById(R.id.show);
        show.setText(Html.fromHtml("<u>Afficher plus</u>"));
        ImageView move = dialogView.findViewById(R.id.move);

        boolean hasNewNotifications = !notifications.isEmpty();

        if (hasRuches(apId)) {
            notif.setImageResource(hasNewNotifications ? R.drawable.notification2 : R.drawable.notification);
        } else {
            notif.setImageResource(hasNewNotifications ? R.drawable.notification : R.drawable.notification);
        }

        dialogTitle.setText("Notifications");
        LinearLayoutManager layoutManager = new LinearLayoutManager(MainActivity.this);
        recyclerViewNotifications.setLayoutManager(layoutManager);
        notiadapter = new NotificationsAdapter(notifications);
        recyclerViewNotifications.setAdapter(notiadapter);
        notiadapter.attachSwipeToDismiss(recyclerViewNotifications);


        mark.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                notiadapter.changeItems();
                notif.setImageResource(R.drawable.notification);
            }
        });

        show.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showNotificationHistoryDialog();
            }
        });


        move.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, DetailsActivity.class);
                startActivity(intent);
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
    }
    private boolean hasRuches(long apId) {
        return !hiveList.isEmpty();
    }

    private void addNotificationToApi(Notification notification) {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        long apiculteurId = sharedPreferences.getLong("apiculteur_Id", 0);

        Service service = new Apis().getService();
        Call<Notification> call = service.createNotificationByApiculteurId(apiculteurId,notification);
        call.enqueue(new Callback<Notification>() {
            @Override
            public void onResponse(Call<Notification> call, Response<Notification> response) {
                if (response.isSuccessful()) {

                } else {
                    Toast.makeText(MainActivity.this, "Failed to add notification", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Notification> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showNotificationHistoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_notification_history, null);
        builder.setView(dialogView);

        TextView countTextView = dialogView.findViewById(R.id.count);

        RecyclerView recyclerViewHistoryNotifications = dialogView.findViewById(R.id.recyclerViewHistoryNotifications);
        recyclerViewHistoryNotifications.setLayoutManager(new LinearLayoutManager(this));

        AlertDialog historyDialog = builder.create();
        historyDialog.show();

        Button btnOk = dialogView.findViewById(R.id.btn_ok);


        fetchNotificationCount(new NotificationCountCallback() {
            @Override
            public void onCountReceived(long count) {
                countTextView.setText(Html.fromHtml("<u>You have " + count + " notifications</u>"));
                historyDialog.show();
            }

            @Override
            public void onFetchFailure(String errorMessage) {
                Toast.makeText(MainActivity.this, "Failed to fetch notifications: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });

        fetchNotifications(new NotificationsFetchCallback() {
            @Override
            public void onFetchSuccess(List<Notification> notifications) {
                HistoryAdapter historyAdapter = new HistoryAdapter(notifications);
                recyclerViewHistoryNotifications.setAdapter(historyAdapter);
            }

            @Override
            public void onFetchFailure(String errorMessage) {
                Toast.makeText(MainActivity.this, "Failed to fetch notifications: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                historyDialog.dismiss();
            }
        });
    }


    interface NotificationCountCallback {
        void onCountReceived(long count);
        void onFetchFailure(String errorMessage);
    }

    interface NotificationsFetchCallback {
        void onFetchSuccess(List<Notification> notifications);
        void onFetchFailure(String errorMessage);
    }

    private void fetchNotifications(final NotificationsFetchCallback callback) {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        long apiculteurId = sharedPreferences.getLong("apiculteur_Id", 0);

        Service service = new Apis().getService();
        Call<List<Notification>> call = service.getNotificationsByApiculteurId(apiculteurId);
        call.enqueue(new Callback<List<Notification>>() {
            @Override
            public void onResponse(Call<List<Notification>> call, Response<List<Notification>> response) {
                if (response.isSuccessful()) {
                    List<Notification> notifications = response.body();
                    callback.onFetchSuccess(notifications);
                } else {
                    callback.onFetchFailure("Failed to fetch notifications");
                }
            }

            @Override
            public void onFailure(Call<List<Notification>> call, Throwable t) {
                callback.onFetchFailure(t.getMessage());
            }
        });
    }

    private void fetchNotificationCount(NotificationCountCallback callback) {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        long apiculteurId = sharedPreferences.getLong("apiculteur_Id", 0);

        Service service = new Apis().getService();
        Call<Long> call = service.countNotificationsByApiculteurId(apiculteurId);
        call.enqueue(new Callback<Long>() {
            @Override
            public void onResponse(Call<Long> call, Response<Long> response) {
                if (response.isSuccessful()) {
                    long count = response.body();
                    callback.onCountReceived(count);
                } else {
                    callback.onFetchFailure("Unsuccessful response");
                }
            }

            @Override
            public void onFailure(Call<Long> call, Throwable t) {
                callback.onFetchFailure(t.getMessage());
            }
        });
    }

}