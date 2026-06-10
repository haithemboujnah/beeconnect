package pfe.smarthive.Favorite;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import pfe.smarthive.AnnActivity;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.MainActivity;
import pfe.smarthive.ProfilActivity;
import pfe.smarthive.R;
import pfe.smarthive.model.Annonce;
import pfe.smarthive.model.AnnonceFav;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FavActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private FavoriteAdapter favoriteAdapter;
    private List<AnnonceFav> favoriteList = new ArrayList<>();
    ImageView back;
    private GestureDetector gestureDetector;
    Long apiculteurId;
    SharedPreferences sh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fav);

        recyclerView = findViewById(R.id.recyrView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        favoriteAdapter = new FavoriteAdapter(favoriteList);
        recyclerView.setAdapter(favoriteAdapter);

        back = findViewById(R.id.back_arrow5);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(FavActivity.this, AnnActivity.class));
                finish();
            }
        });

        sh = this.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        apiculteurId = sh.getLong("apiculteur_Id", -1);

        gestureDetector = new GestureDetector(this, new SwipeGestureListener());
        ScrollView sview = findViewById(R.id.sview);
        sview.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return gestureDetector.onTouchEvent(event);
            }
        });

        getFavoriteAnnouncements (apiculteurId);
    }

    public void getFavoriteAnnouncements(Long apiculteurId) {
        Service service = new Apis().getService();
        Call<List<AnnonceFav>> call = service.findByApiculteurId(apiculteurId);
        call.enqueue(new Callback<List<AnnonceFav>>() {
            @Override
            public void onResponse(Call<List<AnnonceFav>> call, Response<List<AnnonceFav>> response) {
                if (response.isSuccessful()) {
                    List<AnnonceFav> favorites = response.body();
                    if (favorites != null) {
                        favoriteList.clear();
                        favoriteList.addAll(favorites);
                        favoriteAdapter.notifyDataSetChanged();
                    }
                } else {
                    Toast.makeText(FavActivity.this, "Failed to fetch favorite announcements", Toast.LENGTH_SHORT).show();
                    Log.e("ApiError", "Failed to fetch favorite announcements: " + response.message());

                }
            }

            @Override
            public void onFailure(Call<List<AnnonceFav>> call, Throwable t) {
                Log.e("ApiError", "Error fetching favorite announcements", t);
                Toast.makeText(FavActivity.this, "Error fetching favorite announcements", Toast.LENGTH_SHORT).show();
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
                    startActivity(new Intent(FavActivity.this, AnnActivity.class));
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                    return true;
                }
            }
            return false;
        }
    }

}
