package pfe.smarthive.History;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.DetailsActivity;
import pfe.smarthive.MainActivity;
import pfe.smarthive.MainActivity2;
import pfe.smarthive.ProfilActivity;
import pfe.smarthive.R;
import pfe.smarthive.model.Capteur;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoriqueActivity extends AppCompatActivity {
    ImageView back;
    Long ruId;
    TextView t;
    private RecyclerView recyclerView;
    private CapteurAdapter capteurAdapter;
    private GestureDetector gestureDetector;
    private static final int SWIPE_THRESHOLD = 100;
    private float x1, x2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historique);

        recyclerView = findViewById(R.id.recyclerVieww);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        capteurAdapter = new CapteurAdapter();
        recyclerView.setAdapter(capteurAdapter);

        SharedPreferences sharedPreferences = getSharedPreferences("infff", Context.MODE_PRIVATE);
        ruId = sharedPreferences.getLong("rucheId", 0);

        t = findViewById(R.id.title);
        t.setText("History of Hive Id " +ruId);

        back= findViewById(R.id.back_arrow2);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HistoriqueActivity.this, DetailsActivity.class));
                finish();
            }
        });

        fetchCapteurs();

        View.OnTouchListener touchListener = new View.OnTouchListener() {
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
                            if (deltaX > 0) {
                                startActivity(new Intent(HistoriqueActivity.this, DetailsActivity.class));
                                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                            }
                        }
                        break;
                }
                return true;
            }
        };

        RelativeLayout rv = findViewById(R.id.revi);

        rv.setOnTouchListener(touchListener);
        gestureDetector = new GestureDetector(this, new HistoriqueActivity.SwipeGestureListener());
        recyclerView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return gestureDetector.onTouchEvent(event);
            }
        });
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
                if (diffX > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                        startActivity(new Intent(HistoriqueActivity.this, DetailsActivity.class));
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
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

    private void fetchCapteurs() {
        Service service = new Apis().getService();
        Call<List<Capteur>> call = service.getCapteursByRucheId(ruId);
        call.enqueue(new Callback<List<Capteur>>() {
            @Override
            public void onResponse(Call<List<Capteur>> call, Response<List<Capteur>> response) {
                if (response.isSuccessful()) {
                    List<Capteur> capteurs = response.body();
                    if (capteurs != null && !capteurs.isEmpty()) {
                        capteurAdapter.setCapteurs(capteurs);
                    } else {
                        Toast.makeText(HistoriqueActivity.this, "No data available", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMessage = "Failed to fetch data. Error code: " + response.code();
                    Log.e("API Error", errorMessage);
                    Toast.makeText(HistoriqueActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Capteur>> call, Throwable t) {
                String errorMessage = "Failed to fetch data: " + t.getMessage();
                Log.e("Network Error", errorMessage);
                Toast.makeText(HistoriqueActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
}