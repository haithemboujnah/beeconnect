package pfe.smarthive;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Html;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

public class ProfilActivity extends AppCompatActivity {
    TextView nameEditText, nomEditText, emailEditText2, contcEditText,prenomEditText, numeroEditText, emailEditText, passwordEditText,tv,tv2,tv3;
    Button editButton;
    long apiculteurApiId;
    private GestureDetector gestureDetector;
    LinearLayout ttv2,txtx;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        nameEditText = findViewById(R.id.ttv);
        nomEditText = findViewById(R.id.ttvc1);
        prenomEditText = findViewById(R.id.ttv1);
        numeroEditText = findViewById(R.id.ttvc2);
        emailEditText = findViewById(R.id.ttvc3);
        passwordEditText = findViewById(R.id.ttvc4);
        emailEditText2 = findViewById(R.id.ttv2);
        editButton = findViewById(R.id.btnt);
        tv = findViewById(R.id.ttv4);
        tv2 = findViewById(R.id.ttv9);
        tv3 = findViewById(R.id.ttv6);
        contcEditText= findViewById(R.id.ttvx);

        loadUserData();

        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (apiculteurApiId != 0){
                    startActivity(new Intent(ProfilActivity.this, updateprofilActivity.class));
                    finish();
                }
                else{
                    startActivity(new Intent(ProfilActivity.this, updateprofilagriActivity.class));
                    finish();
                }
            }
        });

        gestureDetector = new GestureDetector(this, new ProfilActivity.SwipeGestureListener());

        ScrollView scrollView = findViewById(R.id.scrollView);
        scrollView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return gestureDetector.onTouchEvent(event);
            }
        });

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (apiculteurApiId != 0){
            startActivity(new Intent(ProfilActivity.this, MainActivity.class));
            finish();
        }
        else{
            startActivity(new Intent(ProfilActivity.this, MainActivity2.class));
            finish();
        }
    }

    private void loadUserData() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);

        long userId = sharedPreferences.getLong("user_id", 0);
        String userEmail = sharedPreferences.getString("user_email", "");
        String userPassword = sharedPreferences.getString("user_password", "");

        apiculteurApiId = sharedPreferences.getLong("apiculteur_Id", 0);
        String apiculteurNom = sharedPreferences.getString("apiculteur_nom", "");
        String apiculteurPrenom = sharedPreferences.getString("apiculteur_prenom", "");
        String apiculteurNumero = sharedPreferences.getString("apiculteur_numero", "");


        String agriculteurNom = sharedPreferences.getString("agriculteur_nom", "");
        String agriculteurAdresse = sharedPreferences.getString("agriculteur_adresse", "");
        String agriculteurContc = sharedPreferences.getString("agriculteur_contc", "");
        String agriculteurType = sharedPreferences.getString("agriculteur_type", "");

        if (apiculteurApiId != 0){
            emailEditText.setText(userEmail);
            emailEditText2.setText(Html.fromHtml("<u>" + userEmail + "</u>"));
            passwordEditText.setText(maskPassword());
            nameEditText.setText(apiculteurNom + " " + apiculteurPrenom);
            nomEditText.setText(apiculteurNom);
            prenomEditText.setText(apiculteurPrenom);
            numeroEditText.setText(apiculteurNumero);

            txtx = findViewById(R.id.txtx);
            ttv2 = findViewById(R.id.txtx2);
            View view11 = findViewById(R.id.view8);
            txtx.setVisibility(View.GONE);
            view11.setVisibility(View.GONE);

            ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) ttv2.getLayoutParams();
            params.height = 980;
            ttv2.setLayoutParams(params);




            ImageView image = findViewById(R.id.imagg2);
            Drawable drawable = getNameDrawable(apiculteurNom.charAt(0));
            image.setImageDrawable(drawable);
        }else {
            emailEditText.setText(userEmail);
            emailEditText2.setText(Html.fromHtml("<u>" + userEmail + "</u>"));
            passwordEditText.setText(maskPassword());
            nameEditText.setText(agriculteurNom);
            nomEditText.setText(agriculteurNom);
            numeroEditText.setText(agriculteurType);
            prenomEditText.setText(agriculteurAdresse);
            contcEditText.setText(agriculteurContc);
            tv.setText(R.string.login_name2_hint);
            tv2.setText(R.string.login_adresse_hint);
            tv3.setText(R.string.login_type_hint);

            ImageView image = findViewById(R.id.imagg2);
            Drawable drawable = getNameDrawable(agriculteurNom.charAt(0));
            image.setImageDrawable(drawable);
        }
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
                    if (apiculteurApiId != 0) {
                        startActivity(new Intent(ProfilActivity.this, MainActivity.class));
                    }else{startActivity(new Intent(ProfilActivity.this, MainActivity2.class));}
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


    private Drawable getNameDrawable(char firstChar) {
        int backgroundResourceId = getBackgroundResource(firstChar);
        Drawable background = ContextCompat.getDrawable(this, backgroundResourceId);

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

    private int getBackgroundResource(char character) {
        int drawableResource;
        switch (character % 8) {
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
        return drawableResource;
    }


    private String maskPassword() {
        StringBuilder maskedPassword = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            maskedPassword.append("•");
        }
        return maskedPassword.toString();
    }
}
