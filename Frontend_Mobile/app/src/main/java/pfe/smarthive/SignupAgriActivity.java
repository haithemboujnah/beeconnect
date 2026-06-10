package pfe.smarthive;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.Map;

import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.model.User;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignupAgriActivity extends AppCompatActivity {
    EditText nameEditText,adresseEditText,contcEditText, emailEditText, passwordEditText,typeEditText;
    ImageView signupButton;
    TextView loginTextView;
    Spinner typeSpinner;
    String nom,adresse,contc,type,email,password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup_agri);

        nameEditText = findViewById(R.id.editTextName);
        adresseEditText = findViewById(R.id.editTextAdresse);
        contcEditText = findViewById(R.id.editTextConct);
        emailEditText = findViewById(R.id.editTextEmail);
        passwordEditText = findViewById(R.id.editTextPassword);
        typeSpinner= findViewById(R.id.editTexttype);
        signupButton = findViewById(R.id.cirRegButton);
        loginTextView = findViewById(R.id.tv_login);


        typeSpinner.setPopupBackgroundResource(R.drawable.spinner_background);
        String[] typeOptions = {"Céréales", "Élevage", "Arboriculture","Cultures Biologiques", "Cultures Mixtes"};

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, R.layout.custom_spinner_dropdown_item, typeOptions);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);

        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkEmailExist();
            }
        });

        loginTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SignupAgriActivity.this, LoginActivity.class));
                finish();
            }
        });
    }

    private void checkEmailExist() {
         nom = nameEditText.getText().toString().trim();
         email = emailEditText.getText().toString().trim();
         password = passwordEditText.getText().toString().trim();
         adresse = adresseEditText.getText().toString().trim();
         contc= contcEditText.getText().toString().trim();
         type = typeSpinner.getSelectedItem().toString();

        if (nom.isEmpty() || email.isEmpty() || password.isEmpty() || adresse.isEmpty() || contc.isEmpty() ||type.isEmpty()) {
            Toast.makeText(this, "Please fill in all the fields", Toast.LENGTH_SHORT).show();

            if (nom.isEmpty()) {
                nameEditText.setError("Name cannot be empty");
            }

            if (adresse.isEmpty()) {
                adresseEditText.setError("Address cannot be empty");
            }

            if (contc.isEmpty()) {
                contcEditText.setError("Ligne de Contact cannot be empty");
            }

            if (email.isEmpty()) {
                emailEditText.setError("Email cannot be empty");
            }

            if (password.isEmpty()) {
                passwordEditText.setError("Password cannot be empty");
            }

            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Enter a valid email format : e.g, < exp@exp.com >", Toast.LENGTH_SHORT).show();
            emailEditText.setError("Enter a valid email address");
            return;
        }

        if (!isValidPassword(password)) {
            Toast.makeText(this, "Password must be at least 6 characters long", Toast.LENGTH_SHORT).show();
            passwordEditText.setError("Invalid password format");
            return;
        }

        Service service = new Apis().getService();
        Call<Void> call = service.checkEmailExistence(email);

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    performRegistration();
                } else if (response.code() == 409) {
                    emailEditText.setError("Email is already taken");
                    Toast.makeText(SignupAgriActivity.this, "Email already exists, please use a different email", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(SignupAgriActivity.this, "Failed to check email existence. Status code: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e("SignupActivity", "Error during email existence check: " + t.getMessage());
                Toast.makeText(SignupAgriActivity.this, "Failed to check email existence", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean isValidPassword(String password) {
        return password.length() >= 6;
    }
    private void performRegistration() {
        Log.d("",""+adresse+" " +contc);
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("nom", nom);
        requestMap.put("email", email);
        requestMap.put("password", password);
        requestMap.put("adresse", adresse);
        requestMap.put("lignedecontact", contc);
        requestMap.put("type", type);

        Service service = new Apis().getService();
        Call<User> call = service.signupAgriculteur(requestMap);

        call.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful()) {
                    User utilisateur = response.body();
                    if (utilisateur != null) {
                        Toast.makeText(SignupAgriActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(SignupAgriActivity.this, LoginActivity.class));
                        finish();
                    } else {
                        Toast.makeText(SignupAgriActivity.this, "Registration failed", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(SignupAgriActivity.this, "Failed to register. Status code: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Log.e("SignupAgriActivity", "Error during registration: " + t.getMessage());
                Toast.makeText(SignupAgriActivity.this, "Failed to register", Toast.LENGTH_SHORT).show();
            }
        });
    }
}