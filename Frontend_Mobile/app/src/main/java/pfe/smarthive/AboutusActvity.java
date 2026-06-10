package pfe.smarthive;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ScrollView;

public class AboutusActvity extends AppCompatActivity {
    private ScrollView scrollView;
    private Handler handler;
    private Runnable runnable;
    long apiculteurApiId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aboutus);

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        apiculteurApiId = sharedPreferences.getLong("apiculteur_Id", 0);

        scrollView = findViewById(R.id.scroll);

        handler = new Handler();
        runnable = new Runnable() {
            @Override
            public void run() {
                int scrollAmount = 100;

                scrollView.smoothScrollBy(0, scrollAmount);

                handler.postDelayed(this, 800);
            }
        };

        handler.postDelayed(runnable, 1000);
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (apiculteurApiId != 0){
            startActivity(new Intent(AboutusActvity.this, MainActivity.class));
            finish();
        }
        else{
            startActivity(new Intent(AboutusActvity.this, MainActivity2.class));
            finish();
        }
    }
}
