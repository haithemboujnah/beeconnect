package pfe.smarthive;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import okhttp3.ResponseBody;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.model.Agriculteur;
import pfe.smarthive.model.Apiculteur;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class updateprofilActivity extends AppCompatActivity {

    EditText nameEditText,prenomEditText,numeroEditText,emailEditText,passwordEditText;
    Button saveButton;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_updateprofil);

        nameEditText = findViewById(R.id.editTextName);
        prenomEditText = findViewById(R.id.editTextPrenom);
        numeroEditText= findViewById(R.id.editTextnumero);
        emailEditText = findViewById(R.id.editTextEmail);
        passwordEditText = findViewById(R.id.editTextPassword);
        saveButton = findViewById(R.id.cirRegButton);

        loadUserData();

        findViewById(R.id.editTextEmail).setEnabled(false);
        findViewById(R.id.editTextPassword).setEnabled(false);
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateUserData();
            }
        });

        loadUserData();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(updateprofilActivity.this, ProfilActivity.class));
        finish();
    }
    private void loadUserData() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);


        long userId = sharedPreferences.getLong("user_id", 0);
        String userEmail = sharedPreferences.getString("user_email", "");
        String userPassword = sharedPreferences.getString("user_password", "");

        long apiculteurApiId = sharedPreferences.getLong("apiculteur_Id", 0);
        String apiculteurNom = sharedPreferences.getString("apiculteur_nom", "");
        String apiculteurPrenom = sharedPreferences.getString("apiculteur_prenom", "");
        String apiculteurNumero = sharedPreferences.getString("apiculteur_numero", "");

        emailEditText.setText(userEmail);
        passwordEditText.setText(userPassword);
        nameEditText.setText(apiculteurNom);
        prenomEditText.setText(apiculteurPrenom);
        numeroEditText.setText(apiculteurNumero);

    }

    private void updateUserData() {

        String updatedName = nameEditText.getText().toString();
        String updatedPrenom = prenomEditText.getText().toString();
        String updatedNumero = numeroEditText.getText().toString();

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        long apiculteurApiId = sharedPreferences.getLong("apiculteur_Id", 0);

        Service apiService = new Apis().getService();
            Apiculteur updatedApiculteur = new Apiculteur(apiculteurApiId, updatedName, updatedPrenom, updatedNumero,false);

            Call<ResponseBody> call = apiService.updateApiculteurById(apiculteurApiId, updatedApiculteur);
            call.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(updateprofilActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();

                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("apiculteur_nom", updatedName);
                        editor.putString("apiculteur_prenom", updatedPrenom);
                        editor.putString("apiculteur_numero", updatedNumero);
                        editor.apply();

                        startActivity(new Intent(updateprofilActivity.this, ProfilActivity.class));
                        finish();
                    } else {
                        Toast.makeText(updateprofilActivity.this, "Failed to update. Status code: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    Toast.makeText(updateprofilActivity.this, "Failed to update", Toast.LENGTH_SHORT).show();
                }
            });
    }

}