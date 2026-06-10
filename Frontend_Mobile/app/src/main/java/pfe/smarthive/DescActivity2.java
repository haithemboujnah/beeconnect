package pfe.smarthive;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import pfe.smarthive.Chatbot.ChatbotActivity;

public class DescActivity2 extends AppCompatActivity {
    ImageView back,im;
    TextView t,t2,t3;
    TextView title;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_desc);


        t = findViewById(R.id.annna);
        t2 = findViewById(R.id.annde);
        im = findViewById(R.id.annim);
        t3 = findViewById(R.id.annag);
        title = findViewById(R.id.title);

        String annImg = getIntent().getStringExtra("annImg");
        String annname = getIntent().getStringExtra("annname");
        String annDes = getIntent().getStringExtra("annDes");
        String annagr = getIntent().getStringExtra("annagr");
        Long annid = getIntent().getLongExtra("annid",0);

        Glide.with(this)
                .load("/data/user/0/pfe.smarthive/cache/"+annImg)
                .into(im);
        t.setText(annname);
        t2.setText(annDes);
        t3.setText(Html.fromHtml(" Nom de l'agriculteur : <u>M. " +annagr + "</u>"));
        title.setText("Ad N°"+annid+" Description");

        back= findViewById(R.id.back_arrow2);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DescActivity2.this, GestAnnActivity.class));
                finish();
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(DescActivity2.this, GestAnnActivity.class));
        finish();
    }
}