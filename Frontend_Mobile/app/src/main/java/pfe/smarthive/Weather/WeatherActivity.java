package pfe.smarthive.Weather;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.android.volley.Response;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.squareup.picasso.Picasso;
import android.Manifest;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import pfe.smarthive.MainActivity;
import pfe.smarthive.R;
import pfe.smarthive.updateprofilActivity;

public class WeatherActivity extends AppCompatActivity {
    private TextView cityNameTv,temperatureTV,conditionTV,windTV,cloudTV,humidityTV;
    private TextInputEditText CityEdit;
    private ImageView backIV,iconIV,searchIv,back;
    private LocationManager locationManager;
    private String cityName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        cityNameTv = findViewById(R.id.idTVCityName);
        temperatureTV = findViewById(R.id.idTVTemperature);
        conditionTV = findViewById(R.id.idTVCondition);
        CityEdit = findViewById(R.id.idETCity);
        backIV = findViewById(R.id.IdIVBack);
        iconIV = findViewById(R.id.idIVIcon);
        searchIv = findViewById(R.id.idTVSearch);
        windTV =findViewById(R.id.idTVWindTextMetric);
        cloudTV=findViewById(R.id.idTVCloudTextMetric);
        humidityTV=findViewById(R.id.idTVCHumidTextMetric);

        //ta3tik location eli nty mawjoud feha
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if(ActivityCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)!= PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this,Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED){
            ActivityCompat.requestPermissions(WeatherActivity.this,new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},1);
        }

        Location location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        cityName = getCityName(location.getLongitude(),location.getLatitude());
        getWeatherInfo(cityName);

        setTimeBasedBackground();

        searchIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String city = CityEdit.getText().toString().trim();
                TextInputLayout idTILCity = findViewById(R.id.idTILCity);
                if (city.isEmpty()) {
                    Toast.makeText(WeatherActivity.this, "Please enter city name", Toast.LENGTH_SHORT).show();
                    idTILCity.setError("Please enter city name!");
                } else {
                    cityNameTv.setText(city);
                    getWeatherInfo(city);
                    idTILCity.setError(null);
                }
            }
        });

        back= findViewById(R.id.back_arrow4);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(WeatherActivity.this, MainActivity.class));
                finish();
            }
        });

        //auto search
        final Handler handler = new Handler();
        final Runnable searchRunnable = new Runnable() {
            @Override
            public void run() {
                String city = CityEdit.getText().toString().trim();
                TextInputLayout idTILCity = findViewById(R.id.idTILCity);
                if (!city.isEmpty()) {
                    cityNameTv.setText(city);
                    getWeatherInfo(city);
                    idTILCity.setError(null);
                }
            }
        };

        CityEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                handler.removeCallbacks(searchRunnable);
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                handler.removeCallbacks(searchRunnable);
            }

            @Override
            public void afterTextChanged(Editable editable) {
                handler.postDelayed(searchRunnable, 1000);
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(WeatherActivity.this, MainActivity.class));
        finish();
    }

    private void setTimeBasedBackground() {
        Date currentTime = Calendar.getInstance().getTime();
        SimpleDateFormat sdf = new SimpleDateFormat("HH", Locale.getDefault());
        String currentHourString = sdf.format(currentTime);
        int currentHour = Integer.parseInt(currentHourString);

        if (currentHour >= 18 || currentHour < 6) {
            backIV.setImageResource(R.drawable.night);
        } else {
            backIV.setImageResource(R.drawable.day);
        }
    }


    private String getCityName(double longitude, double latitude){
        String cityName = "Not Found";
        Geocoder gcd = new Geocoder(getBaseContext(), Locale.getDefault());
        try{
            List<Address> addresses = gcd.getFromLocation(latitude,longitude,10);
            for (Address adr: addresses){
                if(adr!=null){
                    String city = adr.getLocality();
                    if(city!=null &&  !city.equals("")){
                        cityName = city;
                    }
                }
            }
        }catch(IOException e){
            e.printStackTrace();
        }
        return cityName;
    }

    private void getWeatherInfo(String cityName) {
        String baseUrl = "https://api.openweathermap.org/data/2.5/weather";
        String apiKey = "89852f15bebd043e42effdd09d6aef37";
        String url = baseUrl + "?q=" + cityName + "&appid=" + apiKey + "&units=metric";
        cityNameTv.setText(cityName);
        RequestQueue requestQueue = Volley.newRequestQueue(WeatherActivity.this);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {

                try {
                    JSONObject mainObject = response.getJSONObject("main");
                    String temperature = mainObject.getString("temp");
                    temperatureTV.setText(temperature + "°C");

                    JSONArray weatherArray = response.getJSONArray("weather");
                    if (weatherArray.length() > 0) {
                        JSONObject weatherObject = weatherArray.getJSONObject(0);
                        conditionTV.setText(weatherObject.getString("main") +
                                " (" + weatherObject.getString("description") + ")");

                        JSONObject windObject = response.getJSONObject("wind");
                        windTV.setText(windObject.getDouble("speed") + " m/s");

                        JSONObject cloudObject = response.getJSONObject("clouds");
                        cloudTV.setText(cloudObject.getInt("all") + "%");

                        humidityTV.setText(mainObject.getDouble("humidity") + "%");

                        cityNameTv.setText(response.getString("name"));

                        //icon mte3 discription
                        String iconCode = weatherObject.getString("icon");
                        String iconUrl = "https://openweathermap.org/img/w/" + iconCode + ".png";
                        Picasso.get().load(iconUrl).into(iconIV);
                        
                        int bgResource;
                        
                        Date currentTime = Calendar.getInstance().getTime();
                        SimpleDateFormat sdf = new SimpleDateFormat("HH", Locale.getDefault());
                        int currentHour = Integer.parseInt(sdf.format(currentTime));

                        //suffixes mte3 l'api
                        switch (iconCode) {
                            case "01d": bgResource = R.drawable.sunny; break;
                            case "01n": bgResource = R.drawable.nigth2; break;
                            case "02d": bgResource = R.drawable.fewclouds; break;
                            case "02n": bgResource = R.drawable.fewcloudsnight; break;
                            case "03d": bgResource = R.drawable.scatteredcloudday; break;
                            case "03n": bgResource = R.drawable.scatteredcloudnight; break;
                            case "04d": bgResource = R.drawable.clouds; break;
                            case "04n": bgResource = R.drawable.cloudsnight; break;
                            case "50d": bgResource = R.drawable.haze; break;
                            case "50n": bgResource = R.drawable.hazenight; break;
                            case "13d": bgResource = R.drawable.rainday; break;
                            case "13n": bgResource = R.drawable.rainnight; break;
                            case "14d": bgResource = R.drawable.thunderday; break;
                            case "14n": bgResource = R.drawable.thundernight; break;
                            case "10d": bgResource = R.drawable.rainclearday; break;
                            case "10n": bgResource = R.drawable.rainclearnight; break;
                            default:
                                if (currentHour >= 18 || currentHour < 6) {
                                    bgResource = R.drawable.night;
                                } else {
                                    bgResource = R.drawable.day;
                                }
                                break;
                        }

                        backIV.setImageResource(bgResource);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(WeatherActivity.this, "Enter a valid city name..", Toast.LENGTH_SHORT).show();
                TextInputLayout idTILCity = findViewById(R.id.idTILCity);
                idTILCity.setError("Enter a valid city name.");

            }
        });
        requestQueue.add(jsonObjectRequest);
    }
}