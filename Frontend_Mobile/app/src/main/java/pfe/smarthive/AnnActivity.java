package pfe.smarthive;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import pfe.smarthive.Annonce.adapter.AnnonceAdapter;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.Calendar.AgendaActivity;
import pfe.smarthive.Chatbot.ChatbotActivity;
import pfe.smarthive.Favorite.FavActivity;
import pfe.smarthive.model.Annonce;
import pfe.smarthive.Weather.WeatherActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnnActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private AnnonceAdapter annAdapter;
    private List<Annonce> annonList = new ArrayList<>();
    ImageView logout, imageView,back;
    TextView sear;
    private GestureDetector gestureDetector;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ann);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(getResources().getString(R.string.app_name));
        }

        sear = findViewById(R.id.idsear);
        logout = findViewById(R.id.logout);
        back = findViewById(R.id.back_arrow5);
        logout.setVisibility(View.GONE);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AnnActivity.this, MainActivity.class));
                finish();
            }
        });


        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this,2));
        annAdapter = new AnnonceAdapter(annonList);
        recyclerView.setAdapter(annAdapter);


        sear.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                fetchUpdatedAnnonceList(charSequence.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });

        gestureDetector = new GestureDetector(this, new SwipeGestureListener());

        recyclerView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return gestureDetector.onTouchEvent(event);
            }
        });

        fetchUpdatedAnnonceList(null);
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
                    startActivity(new Intent(AnnActivity.this, FavActivity.class));
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    return true;
                }
            }
            return false;
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(AnnActivity.this, MainActivity.class));
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == Activity.RESULT_OK && data != null) {

            selectedImageUri = data.getData();

            Glide.with(this).load(selectedImageUri).into(imageView);
        }
    }



    private void fetchUpdatedAnnonceList(String searchQuery) {
        Service service = new Apis().getService();
        Call<List<Annonce>> call;

        if (searchQuery != null && !searchQuery.isEmpty()) {
            call = service.getAnnouncementsByName(searchQuery);
        } else {
            call = service.getAllAnnonces();
        }

        call.enqueue(new Callback<List<Annonce>>() {
            @Override
            public void onResponse(Call<List<Annonce>> call, Response<List<Annonce>> response) {
                if (response.isSuccessful()) {
                    List<Annonce> annonces = response.body();
                    annonList.clear();
                    annonList.addAll(annonces);
                    annAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(AnnActivity.this, "Failed to fetch annonces", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Annonce>> call, Throwable t) {
                Toast.makeText(AnnActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    
}