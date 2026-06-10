package pfe.smarthive;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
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
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputLayout;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import pfe.smarthive.Annonce.adapter.AnnonceAdapter;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.Chatbot.ChatbotActivity;
import pfe.smarthive.Contactmsgs.ContactActivity;
import pfe.smarthive.model.Annonce;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.text.Editable;
import android.text.TextWatcher;


public class MainActivity2 extends AppCompatActivity {
    private RecyclerView recyclerView;
    private AnnonceAdapter annAdapter;
    private List<Annonce> annonList = new ArrayList<>();
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle drawerToggle;
    ImageView logout, imageView;
    NavigationView navigationView;
    EditText editTextTitle, editTextDescription,sear;
    MenuItem btnadd, profil, langue, prof,contc;
    BottomNavigationView btmnav;
    private Uri selectedImageUri;
    TextInputLayout timgeLayout;
    private GestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadLocale();
        setContentView(R.layout.activity_main2);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(getResources().getString(R.string.app_name));
        }

        sear = findViewById(R.id.idsear);
        logout = findViewById(R.id.logout);

        btmnav = findViewById(R.id.bottomNavigationView);
        btnadd = btmnav.getMenu().findItem(R.id.addIcon);
        profil = btmnav.getMenu().findItem(R.id.profil);
        langue = btmnav.getMenu().findItem(R.id.langue);
        contc = btmnav.getMenu().findItem(R.id.contc);
        prof = btmnav.getMenu().findItem(R.id.prof);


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
                        startActivity(new Intent(MainActivity2.this, WelcomeActivity.class));
                        finish();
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
                showAddAnnonceDialog();
                return true;
            }
        });

        profil.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                startActivity(new Intent(MainActivity2.this, GestAnnActivity.class));
                finish();
                return true;
            }
        });

        contc.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                startActivity(new Intent(MainActivity2.this, ContactActivity.class));
                finish();
                return true;
            }
        });

        prof.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                startActivity(new Intent(MainActivity2.this, ProfilActivity.class));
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

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        annAdapter = new AnnonceAdapter(annonList);
        recyclerView.setAdapter(annAdapter);



        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        setNavigationHeaderText();

        drawerToggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(MenuItem menuItem) {
                int itemId = menuItem.getItemId();

                if (itemId == R.id.nav_item1) {
                    startActivity(new Intent(MainActivity2.this, ProfilActivity.class));
                    finish();
                } else {
                    startActivity(new Intent(MainActivity2.this, AboutusActvity.class));
                    finish();
                }
                drawerLayout.closeDrawers();
                return true;
            }

        });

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


        gestureDetector = new GestureDetector(this, new MainActivity2.SwipeGestureListener());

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
                    startActivity(new Intent(MainActivity2.this, ProfilActivity.class));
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

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, 1);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == Activity.RESULT_OK && data != null) {

            selectedImageUri = data.getData();

            Glide.with(this).load(selectedImageUri).into(imageView);

            if (timgeLayout != null) {
                timgeLayout.setError(null);
            }
        }
    }

    private void showAddAnnonceDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        LayoutInflater inflater = LayoutInflater.from(this);
        View view = inflater.inflate(R.layout.dialog_add_announcement, null);
        builder.setView(view);

        imageView = view.findViewById(R.id.imageView);
        editTextTitle = view.findViewById(R.id.editTextTitle);
        editTextDescription = view.findViewById(R.id.editTextDescription);
        timgeLayout = view.findViewById(R.id.timge);

        Button btnOk = view.findViewById(R.id.btnOk);
        Button btnCancel = view.findViewById(R.id.btnCancel);
        final android.app.AlertDialog alertDialog = builder.create();

        ImageView pickImageButton = view.findViewById(R.id.imageView);
        pickImageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImagePicker();
            }
        });

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (selectedImageUri == null) {
                    Toast.makeText(MainActivity2.this, "Please pick an image", Toast.LENGTH_SHORT).show();
                    timgeLayout.setError("Image cannot be empty");
                    return;
                }

                if (editTextTitle.getText().toString().isEmpty() || editTextDescription.getText().toString().isEmpty()) {
                    Toast.makeText(MainActivity2.this, "Please provide all the required information", Toast.LENGTH_SHORT).show();
                    editTextTitle.setError("Title cannot be empty");
                    editTextDescription.setError("Description cannot be empty");
                    return;
                }

                File imageFile = convertImageToFile(selectedImageUri);

                if (imageFile == null) {
                    Toast.makeText(MainActivity2.this, "Failed to convert image", Toast.LENGTH_SHORT).show();
                    return;
                }
                RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), imageFile);
                MultipartBody.Part imagePart = MultipartBody.Part.createFormData("image", imageFile.getName(), requestFile);
                String title = editTextTitle.getText().toString();
                String description = editTextDescription.getText().toString();
                String currentDate = getCurrentDate();

                RequestBody titleRequestBody = RequestBody.create(MediaType.parse("text/plain"), title);
                RequestBody descriptionRequestBody = RequestBody.create(MediaType.parse("text/plain"), description);
                RequestBody date = RequestBody.create(MediaType.parse("text/plain"), currentDate);

                createNewAnnonce(imagePart, titleRequestBody, descriptionRequestBody,date);
                alertDialog.dismiss();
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

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }
    private void createNewAnnonce(MultipartBody.Part imagePart, RequestBody title, RequestBody description,RequestBody date) {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        long agriculteurId = sharedPreferences.getLong("agriculteur_Id", 0);

        Service service = new Apis().getService();
        Call<Annonce> call = service.createAnnonce(agriculteurId, title, description, date,imagePart);

        call.enqueue(new Callback<Annonce>(){
            @Override
            public void onResponse (Call < Annonce > call, Response < Annonce > response){
            if (response.isSuccessful()) {
                Annonce createdAnnonce = response.body();
                if (createdAnnonce != null) {
                    fetchUpdatedAnnonceList(null);
                    Toast.makeText(MainActivity2.this, "Announcement added successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e("API_RESPONSE", "Created Announcement is null");
                    Toast.makeText(MainActivity2.this, "Failed to add announcement", Toast.LENGTH_SHORT).show();
                }
            }
        }

            @Override
            public void onFailure (Call < Annonce > call, Throwable t){
            Log.e("API_RESPONSE", "Network error", t);
            Toast.makeText(MainActivity2.this, "Network error", Toast.LENGTH_SHORT).show();
        }
        });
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
                    Toast.makeText(MainActivity2.this, "Failed to fetch annonces", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Annonce>> call, Throwable t) {
                Toast.makeText(MainActivity2.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private File convertImageToFile(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            byte[] bytes = getBytes(inputStream);

            File tempFile = File.createTempFile("tempImage", null, getCacheDir());
            FileOutputStream fos = new FileOutputStream(tempFile);
            fos.write(bytes);
            fos.close();

            return tempFile;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }

    private void setNavigationHeaderText() {
        View headerView = navigationView.getHeaderView(0);
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);

        String agriculteurNom = sharedPreferences.getString("agriculteur_nom", "");
        TextView navtext = headerView.findViewById(R.id.namepre);
        ImageView image = headerView.findViewById(R.id.imgg3);
        if (agriculteurNom != null && agriculteurNom.length() > 0) {
            char firstChar = (agriculteurNom).charAt(0);
            Drawable drawable = getNameDrawable(firstChar);
            image.setImageDrawable(drawable);
        }
        navtext.setText("Welcome Mr\n" + agriculteurNom);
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

    private void changelanguageDialog() {
        final String[] litsitems = {"French", "Arabic", "English"};
        AlertDialog.Builder mBuilder = new AlertDialog.Builder(MainActivity2.this);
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
        getApplicationContext().getResources().updateConfiguration(config, getApplicationContext().getResources().getDisplayMetrics());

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
}