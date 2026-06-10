package pfe.smarthive;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.FogetPassword.ForgetPasswordDialog;
import pfe.smarthive.Grpmsgs.GroupChatActivity;
import pfe.smarthive.model.Agriculteur;
import pfe.smarthive.model.Apiculteur;
import pfe.smarthive.model.EmailAndPasswordRequest;
import pfe.smarthive.model.LoginResponse;
import pfe.smarthive.model.User;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class LoginActivity extends AppCompatActivity {
    private static final int MAX_LOGIN_ATTEMPTS = 3;
    private static final long LOCKOUT_DURATION = 3600000;
    EditText emailEditText, passwordEditText;
    ImageView loginButton;
    TextView textView, forg, rem;
    CheckBox checkBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailEditText = findViewById(R.id.editTextEmail);
        passwordEditText = findViewById(R.id.editTextPassword);
        loginButton = findViewById(R.id.buttonLogin);
        textView = findViewById(R.id.tv_regiter);
        rem = findViewById(R.id.rem);
        forg = findViewById(R.id.tv_forget);
        checkBox = findViewById(R.id.checkBox);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isLockedOut()) {
                    long remainingTime = getRemainingLockoutTime();
                    Toast.makeText(LoginActivity.this, "Too many failed attempts. Please try again in " + (remainingTime / 60000) + " minutes.", Toast.LENGTH_SHORT).show();
                } else {
                    performLogin();
                }
            }
        });

        textView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showRegistrationChoiceDialog();
            }
        });

        forg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showForgetPasswordDialog();
            }
        });

        checkBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
    }

    private void showRegistrationChoiceDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_registration_choice, null);
        builder.setView(dialogView);

        final AlertDialog dialog = builder.create();

        Button btnAgri = dialogView.findViewById(R.id.btnAgriculteur);
        Button btnApi = dialogView.findViewById(R.id.btnApiculteur);

        btnApi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startQRCodeScanning();
                dialog.dismiss();
            }
        });

        btnAgri.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, SignupAgriActivity.class));
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void startQRCodeScanning() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setOrientationLocked(true);
        integrator.setCaptureActivity(VerticalScannerActivity.class);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) {
                String QRCode = result.getContents();
                Log.d("QRCodeDebug", "Scanned QR Code: " + QRCode);

                String expectedQRCodeContent = "https://qrcodeveloper.com/code/X1HYEwbDn_NNpSfC";
                Log.d("QRCodeDebug", "Expected QR Code: " + expectedQRCodeContent);

                if (QRCode.equals(expectedQRCodeContent)) {
                    Toast.makeText(this, "QR Code Correct", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, SignupActivity.class));
                } else {
                    Toast.makeText(this, "Incorrect QR Code, you don't have access to sign up as an apiculteur.", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void showForgetPasswordDialog() {
        ForgetPasswordDialog forgetPasswordDialog = new ForgetPasswordDialog();
        forgetPasswordDialog.show(getSupportFragmentManager(), "ForgetPasswordDialog");
    }


    private void performLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        TextInputLayout emailTextInputLayout = findViewById(R.id.email);
        TextInputLayout passwordTextInputLayout = findViewById(R.id.password);

        emailEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                emailTextInputLayout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

        passwordEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                passwordTextInputLayout.setError(null);
                emailTextInputLayout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

        if (password.isEmpty()) {

            passwordTextInputLayout.setError("Password cannot be empty");
            if (email.isEmpty()) {
                emailTextInputLayout.setError("Email cannot be empty");
                Toast.makeText(this, "Email and password cannot be empty", Toast.LENGTH_SHORT).show();
            } else {
                passwordTextInputLayout.setError("Password cannot be empty");
                Toast.makeText(this, "Password cannot be empty", Toast.LENGTH_SHORT).show();
            }
            return;
        } else {
            emailTextInputLayout.setError(null);
            passwordTextInputLayout.setError(null);
        }


        Service service = new Apis().getService();
        Call<LoginResponse> call = service.loginUser(new EmailAndPasswordRequest(email, password));

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                Log.d("LoginActivity", "Response code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();

                    if (loginResponse.getUser() != null && !loginResponse.getUser().isEmpty()) {
                        storeLoginState(checkBox.isChecked());
                        User user = loginResponse.getUser().get(0);
                        storeUserAttributes(user);
                        Apiculteur apiculteur = user.getApiculteur();
                        Agriculteur agriculteur = user.getAgriculteur();

                        if (apiculteur != null) {
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        } else if (agriculteur != null) {
                            Intent intent = new Intent(LoginActivity.this, MainActivity2.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(LoginActivity.this, "Invalid user type", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        handleFailedLogin();
                        Toast.makeText(LoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    handleFailedLogin();
                    Toast.makeText(LoginActivity.this, "Failed to login. Status code: " + response.code(), Toast.LENGTH_SHORT).show();
                    emailTextInputLayout.setError("Email is Invalid");
                    passwordTextInputLayout.setError("Password is Invalid");
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Log.e("LoginActivity", "Error during login: " + t.getMessage());
                Toast.makeText(LoginActivity.this, "Failed to login", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void storeUserAttributes(User user) {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear().apply();
        editor.putLong("user_id", user.getId());
        editor.putString("user_email", user.getEmail());
        editor.putString("user_password", user.getPassword());

        Apiculteur apiculteur = user.getApiculteur();
        Agriculteur agriculteur = user.getAgriculteur();

        if (apiculteur != null) {
            editor.putLong("apiculteur_Id", apiculteur.getApiId());
            editor.putString("apiculteur_nom", apiculteur.getNom());
            editor.putString("apiculteur_prenom", apiculteur.getPrenom());
            editor.putString("apiculteur_numero", apiculteur.getnumero());
            editor.putBoolean("apiculteur_status", apiculteur.getStatus());

        } else if (agriculteur != null) {
            editor.putLong("agriculteur_Id", agriculteur.getAgriId());
            editor.putString("agriculteur_nom", agriculteur.getNom());
            editor.putString("agriculteur_adresse", agriculteur.getAdresse());
            editor.putString("agriculteur_contc", agriculteur.getLignedecontact());
            editor.putString("agriculteur_type", agriculteur.getType());
        }

        editor.apply();
    }


    private void storeLoginState(boolean isLoggedIn) {
        SharedPreferences sharedPreferences = getSharedPreferences("keep", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("is_logged_in", isLoggedIn);
        editor.apply();
    }

    @Override
    protected void onStart() {
        super.onStart();
        checkLoginState(this);
    }

    public static void checkLoginState(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        long userId = sharedPreferences.getLong("user_id", -1);
        String userEmail = sharedPreferences.getString("user_email", "");
        String userPassword = sharedPreferences.getString("user_password", "");
        long apiculteurId = sharedPreferences.getLong("apiculteur_Id", -1);
        long agriculteurId = sharedPreferences.getLong("agriculteur_Id", -1);

        SharedPreferences sharedPreferences2 = context.getSharedPreferences("keep", Context.MODE_PRIVATE);
        boolean isLoggedIn = sharedPreferences2.getBoolean("is_logged_in", false);

        if (isLoggedIn) {
            if (userId != -1 && !userEmail.isEmpty() && !userPassword.isEmpty()) {
                if (apiculteurId != -1) {
                    Intent intent = new Intent(context, MainActivity.class);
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

    private void handleFailedLogin() {
        int attemptsLeft = updateFailedAttempts();
        if (attemptsLeft > 0) {
            rem.setVisibility(View.VISIBLE);
            rem.setText("Invalid email or password. Attempts left: " + attemptsLeft);
            Toast.makeText(LoginActivity.this, "Invalid email or password. Attempts left: " + attemptsLeft, Toast.LENGTH_SHORT).show();
        } else {
            rem.setVisibility(View.VISIBLE);
            rem.setText("Too many failed attempts. Please try again in 1 hour.");
            Toast.makeText(LoginActivity.this, "Too many failed attempts. Please try again in 1 hour.", Toast.LENGTH_SHORT).show();
        }
    }


    private int updateFailedAttempts() {
        SharedPreferences sharedPreferences = getSharedPreferences("loginPrefs2", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        int failedAttempts = sharedPreferences.getInt("failed_attempts", 0);
        long lockoutTime = sharedPreferences.getLong("lockout_time", 0);

        Log.d("LoginDebug", "Current failed attempts: " + failedAttempts);
        Log.d("LoginDebug", "Current lockout time: " + lockoutTime);

        // Check if the lockout period has expired and reset attempts
        if (System.currentTimeMillis() - lockoutTime >= LOCKOUT_DURATION) {
            failedAttempts = 0;
        }

        // Increment failed attempts
        failedAttempts++;

        // Check if we are currently within the lockout period
        if (failedAttempts >= MAX_LOGIN_ATTEMPTS) {
            // Set lockout time
            editor.putLong("lockout_time", System.currentTimeMillis());
            // Reset attempts after lockout duration
            failedAttempts = 0;
        }

        // Store the updated failed attempts count
        editor.putInt("failed_attempts", failedAttempts);
        editor.apply();

        Log.d("LoginDebug", "Updated failed attempts: " + failedAttempts);

        return MAX_LOGIN_ATTEMPTS - failedAttempts;
    }



    private boolean isLockedOut() {
        SharedPreferences sharedPreferences = getSharedPreferences("loginPrefs2", Context.MODE_PRIVATE);
        int failedAttempts = sharedPreferences.getInt("failed_attempts", 0);
        long lockoutTime = sharedPreferences.getLong("lockout_time", 0);

        if (failedAttempts >= MAX_LOGIN_ATTEMPTS && System.currentTimeMillis() - lockoutTime < LOCKOUT_DURATION) {
            return true;
        }

        return false;
    }



    private long getRemainingLockoutTime() {
        SharedPreferences sharedPreferences = getSharedPreferences("loginPrefs2", Context.MODE_PRIVATE);
        long lockoutTime = sharedPreferences.getLong("lockout_time", 0);
        long remainingTime = LOCKOUT_DURATION - (System.currentTimeMillis() - lockoutTime);

        Log.d("LoginDebug", "Remaining lockout time: " + remainingTime);

        return remainingTime;
    }



}
