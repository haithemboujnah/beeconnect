package pfe.smarthive;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.Arrays;

import okhttp3.ResponseBody;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.model.Agriculteur;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class updateprofilagriActivity extends AppCompatActivity {

    EditText nameEditText,adresseEditText,contcEditText,emailEditText,passwordEditText;
    Button saveButton;
    Spinner typeSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_updateprofilagri);

        nameEditText = findViewById(R.id.editTextName);
        adresseEditText = findViewById(R.id.editTextAdresse);
        contcEditText = findViewById(R.id.editTextCont);
        emailEditText = findViewById(R.id.editTextEmail);
        passwordEditText = findViewById(R.id.editTextPassword);
        typeSpinner= findViewById(R.id.editTexttype);

        saveButton = findViewById(R.id.cirRegButton);

        typeSpinner.setPopupBackgroundResource(R.drawable.spinner_background);
        String[] typeOptions = {"Céréales", "Élevage", "Arboriculture","Cultures Biologiques", "Cultures Mixtes"};

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, R.layout.custom_spinner_dropdown_item3, typeOptions);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);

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
        startActivity(new Intent(updateprofilagriActivity.this, ProfilActivity.class));
        finish();
    }
    private void loadUserData() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);


        long userId = sharedPreferences.getLong("user_id", 0);
        String userEmail = sharedPreferences.getString("user_email", "");
        String userPassword = sharedPreferences.getString("user_password", "");
        String agriculteurNom = sharedPreferences.getString("agriculteur_nom", "");
        String agriculteurAdresse = sharedPreferences.getString("agriculteur_adresse", "");
        String agriculteurContc = sharedPreferences.getString("agriculteur_contc", "");
        String agriculteurType = sharedPreferences.getString("agriculteur_type", "");

        emailEditText.setText(userEmail);
        passwordEditText.setText(userPassword);
        nameEditText.setText(agriculteurNom);
        adresseEditText.setText(agriculteurAdresse);
        contcEditText.setText(agriculteurContc);
        int position = Arrays.asList(getResources().getStringArray(R.array.typeOptions)).indexOf(agriculteurType);
        typeSpinner.setSelection(position);

    }

    private void updateUserData() {

        String updatedName = nameEditText.getText().toString();
        String updatedAdresse = adresseEditText.getText().toString();
        String updatedContc = contcEditText.getText().toString();
        String updatedType = typeSpinner.getSelectedItem().toString();

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        long agriculteurApiId = sharedPreferences.getLong("agriculteur_Id", 0);

        Service apiService = new Apis().getService();
        Agriculteur updatedAgriculteur = new Agriculteur(agriculteurApiId, updatedName, updatedAdresse,updatedContc, updatedType);

        Call<ResponseBody> call = apiService.updateAgriculteurById(agriculteurApiId, updatedAgriculteur);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(updateprofilagriActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();

                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("agriculteur_nom", updatedName);
                    editor.putString("agriculteur_adresse", updatedAdresse);
                    editor.putString("agriculteur_contc", updatedContc);
                    editor.putString("agriculteur_type", updatedType);
                    editor.apply();

                    startActivity(new Intent(updateprofilagriActivity.this, ProfilActivity.class));
                    finish();
                } else {
                    Toast.makeText(updateprofilagriActivity.this, "Failed to update. Status code: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(updateprofilagriActivity.this, "Failed to update", Toast.LENGTH_SHORT).show();
            }

        });
    }

}