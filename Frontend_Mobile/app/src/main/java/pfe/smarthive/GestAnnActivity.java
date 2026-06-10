package pfe.smarthive;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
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
import pfe.smarthive.Annonce.adapter.MyAnnonceAdapter;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.model.Annonce;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GestAnnActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private MyAnnonceAdapter annAdapter;
    private List<Annonce> annonList = new ArrayList<>();
    ImageView logout, imageView,back;
    EditText editTextTitle, editTextDescription;
    MenuItem btnadd;
    BottomNavigationView btmnav;
    private Uri selectedImageUri;
    TextInputLayout timgeLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gest_ann);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(getResources().getString(R.string.app_name));
        }

        btmnav = findViewById(R.id.bottomNavigationView);
        btnadd = btmnav.getMenu().findItem(R.id.addIcon);
        logout = findViewById(R.id.logout);
        back = findViewById(R.id.back_arrow5);
        logout.setVisibility(View.GONE);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(GestAnnActivity.this, MainActivity2.class));
                finish();
            }
        });

        btnadd.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                showAddAnnonceDialog();
                return true;
            }
        });


        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        annAdapter = new MyAnnonceAdapter(annonList,this,this);
        recyclerView.setAdapter(annAdapter);

        annAdapter.setGestAnnActivity(this);

        fetchUpdatedAnnonceList();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(GestAnnActivity.this, MainActivity2.class));
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == Activity.RESULT_OK && data != null) {

            selectedImageUri = data.getData();

            if (selectedImageUri != null) {
                Glide.with(this).load(selectedImageUri).into(imageView);
            }

            if (timgeLayout != null) {
                timgeLayout.setError(null);
            }
        }
    }


    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, 1);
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

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImagePicker();
            }
        });

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (selectedImageUri == null) {
                    Toast.makeText(GestAnnActivity.this, "Please pick an image", Toast.LENGTH_SHORT).show();
                    timgeLayout.setError("Image cannot be empty");
                    return;
                }

                if (editTextTitle.getText().toString().isEmpty() || editTextDescription.getText().toString().isEmpty()) {
                    Toast.makeText(GestAnnActivity.this, "Please provide all the required information", Toast.LENGTH_SHORT).show();
                    editTextTitle.setError("Title cannot be empty");
                    editTextDescription.setError("Description cannot be empty");
                    return;
                }

                File imageFile = convertImageToFile(selectedImageUri);

                if (imageFile == null) {
                    Toast.makeText(GestAnnActivity.this, "Failed to convert image", Toast.LENGTH_SHORT).show();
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
        Call<Annonce> call = service.createAnnonce(agriculteurId, title, description,date, imagePart);

        call.enqueue(new Callback<Annonce>(){
            @Override
            public void onResponse (Call < Annonce > call, Response < Annonce > response){
                if (response.isSuccessful()) {
                    Annonce createdAnnonce = response.body();
                    if (createdAnnonce != null) {
                        fetchUpdatedAnnonceList();
                        Toast.makeText(GestAnnActivity.this, "Announcement added successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e("API_RESPONSE", "Created Announcement is null");
                        Toast.makeText(GestAnnActivity.this, "Failed to add announcement", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure (Call < Annonce > call, Throwable t){
                Log.e("API_RESPONSE", "Network error", t);
                Toast.makeText(GestAnnActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void fetchUpdatedAnnonceList() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        long agriculteurId = sharedPreferences.getLong("agriculteur_Id", 0);

        Service service = new Apis().getService();
        Call<List<Annonce>> call = service.getAnnoncesByAgriculteurId(agriculteurId);
        call.enqueue(new Callback<List<Annonce>>() {
            @Override
            public void onResponse(Call<List<Annonce>> call, Response<List<Annonce>> response) {
                if (response.isSuccessful()) {
                    List<Annonce> annonces = response.body();
                    annonList.clear();
                    annonList.addAll(annonces);
                    annAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(GestAnnActivity.this, "Failed to fetch annonces", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Annonce>> call, Throwable t) {
                Toast.makeText(GestAnnActivity.this, "Network error", Toast.LENGTH_SHORT).show();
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



    public void showupdateAnnonceDialog(final long annonceId, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = LayoutInflater.from(this);
        View view = inflater.inflate(R.layout.dialog_edit_announcement, null);

         imageView = view.findViewById(R.id.imageView2);
         EditText Atitle = view.findViewById(R.id.editTextTitle);
         EditText Adesc = view.findViewById(R.id.editTextDescription);

        Annonce annonce = annonList.get(position);
        String imageUrl = "/data/user/0/pfe.smarthive/cache/" + annonce.getImage();
        Glide.with(this)
                .load(imageUrl)
                .into(imageView);

        Atitle.setText(annonce.getTitle());
        Adesc.setText(annonce.getDescription());

        builder.setView(view);
        final AlertDialog alertDialog = builder.create();

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImagePicker();
            }
        });

        Button btnOk = view.findViewById(R.id.btnOk);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (selectedImageUri == null) {
                    Toast.makeText(GestAnnActivity.this, "Please pick an image", Toast.LENGTH_SHORT).show();
                    return;
                }

                String title = Atitle.getText().toString();
                String description = Adesc.getText().toString();

                RequestBody titleRequestBody = RequestBody.create(MediaType.parse("text/plain"), title);
                RequestBody descriptionRequestBody = RequestBody.create(MediaType.parse("text/plain"), description);

                File imageFile = convertImageToFile(selectedImageUri);
                if (imageFile == null) {
                    Toast.makeText(GestAnnActivity.this, "Failed to convert image", Toast.LENGTH_SHORT).show();
                    return;
                }
                RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), imageFile);
                MultipartBody.Part imagePart = MultipartBody.Part.createFormData("image", imageFile.getName(), requestFile);

                updateAnnonce(annonceId, titleRequestBody, descriptionRequestBody, imagePart, position);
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

    private void updateAnnonce(long annonceId, RequestBody title, RequestBody description, MultipartBody.Part imagePart, final int position) {

        Service service = new Apis().getService();
        Call<Annonce> call = service.updateAnnonce(annonceId, title, description, imagePart);
        call.enqueue(new Callback<Annonce>() {
            @Override
            public void onResponse(Call<Annonce> call, Response<Annonce> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(GestAnnActivity.this, "Annonce updated successfully", Toast.LENGTH_SHORT).show();
                    annonList.set(position, response.body());
                    annAdapter.notifyItemChanged(position);
                } else {
                    Toast.makeText(GestAnnActivity.this, "Failed to update Annonce", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Annonce> call, Throwable t) {
                Log.e("NetworkError", "Error: " + t.getMessage());
                Toast.makeText(GestAnnActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

}