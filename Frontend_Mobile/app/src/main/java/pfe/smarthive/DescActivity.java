package pfe.smarthive;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import pfe.smarthive.Chatbot.ChatbotActivity;
import pfe.smarthive.Contactmsgs.ContactActivity;

public class DescActivity extends AppCompatActivity {
    ImageView back,im;
    TextView t,t2,t3;
    Button contc;
    long apiculteurId,agriculteurId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_desc);

        t = findViewById(R.id.annna);
        t2 = findViewById(R.id.annde);
        im = findViewById(R.id.annim);
        t3 = findViewById(R.id.annag);
        contc = findViewById(R.id.contc);

        String annImg = getIntent().getStringExtra("annImg");
        String annname = getIntent().getStringExtra("annname");
        String annDes = getIntent().getStringExtra("annDes");
        String annagr = getIntent().getStringExtra("annagr");
        String numero = getIntent().getStringExtra("numero");
        long annagrid = getIntent().getLongExtra("annagrid",0);
        Glide.with(this)
                .load("/data/user/0/pfe.smarthive/cache/"+annImg)
                .into(im);
        t.setText(annname);
        t2.setText(annDes);
        t3.setText(Html.fromHtml(" Nom de l'agriculteur : <u>M. " +annagr + "</u>"));

        back= findViewById(R.id.back_arrow2);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkonBackPressed(DescActivity.this);
            }
        });


        SharedPreferences sharedPreferences = this.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        apiculteurId = sharedPreferences.getLong("apiculteur_Id", -1);
        agriculteurId = sharedPreferences.getLong("agriculteur_Id", -1);
        if (agriculteurId != -1) {
            contc.setVisibility(View.GONE);
        }

        contc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                    Intent i = new Intent(DescActivity.this, ContactActivity.class);
                    i.putExtra("name", annagr);
                    i.putExtra("numero", numero);
                    i.putExtra("id", annagrid);
                    startActivity(i);
                    finish();
                }
            });
            if (agriculteurId != -1) {
            contc.setVisibility(View.GONE);
        }

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        checkonBackPressed(this);
    }

    public void checkonBackPressed(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        long userId = sharedPreferences.getLong("user_id", -1);
        String userEmail = sharedPreferences.getString("user_email", "");
        String userPassword = sharedPreferences.getString("user_password", "");
         apiculteurId = sharedPreferences.getLong("apiculteur_Id", -1);
         agriculteurId = sharedPreferences.getLong("agriculteur_Id", -1);

        SharedPreferences sharedPreferences2 = context.getSharedPreferences("keep", Context.MODE_PRIVATE);
        boolean isLoggedIn = sharedPreferences2.getBoolean("is_logged_in", false);

        if (isLoggedIn) {
            if (userId != -1 && !userEmail.isEmpty() && !userPassword.isEmpty()) {
                if (apiculteurId != -1) {
                    Intent intent = new Intent(context, AnnActivity.class);
                    context.startActivity(intent);
                    ((AppCompatActivity) context).finish();
                } else if (agriculteurId != -1) {
                    Intent intent = new Intent(context, MainActivity2.class);
                    context.startActivity(intent);
                    ((AppCompatActivity) context).finish();
                }
            }
        }
    }
}