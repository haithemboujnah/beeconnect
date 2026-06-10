package pfe.smarthive.gps;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.BuildConfig;

import org.osmdroid.config.Configuration;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.util.GeoPoint;

import pfe.smarthive.DetailsActivity;
import pfe.smarthive.R;

public class GpsActivity extends AppCompatActivity {

    private MapView mapView;
    ImageView back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gps);

        back = findViewById(R.id.back);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(GpsActivity.this, DetailsActivity.class));
                finish();
            }
        });

        Configuration.getInstance().setUserAgentValue(BuildConfig.APPLICATION_ID);

        mapView = findViewById(R.id.map);
        mapView.setMultiTouchControls(true);

        double latitude = getIntent().getDoubleExtra("latitude", 36.729562681738564);
        double longitude = getIntent().getDoubleExtra("longitude", 9.20286342190508);
        if (latitude == 0.0) {
            latitude = 36.729562681738564;
        }
        if (longitude == 0.0) {
            longitude = 9.20286342190508;
        }
        Log.d("...............",""+latitude+","+longitude);
        GeoPoint startPoint = new GeoPoint(latitude, longitude);
        mapView.getController().setZoom(15.0);
        mapView.getController().setCenter(startPoint);

        Drawable customMarker = getResources().getDrawable(R.drawable.box);


        Marker marker = new Marker(mapView);
        marker.setPosition(startPoint);
        marker.setIcon(customMarker);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle(this.getString(R.string.gps) + " "  + latitude + "," +  longitude);
        mapView.getOverlays().add(marker);
    }

    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(GpsActivity.this, DetailsActivity.class));
        finish();
    }
}
