package pfe.smarthive;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class WelcomeActivity extends AppCompatActivity {

    private Button loginButton;
    private Button registerButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        LoginActivity.checkLoginState(this);

        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(WelcomeActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });

        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showRegistrationChoiceDialog();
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

        btnAgri.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(WelcomeActivity.this, SignupAgriActivity.class));
                dialog.dismiss();
            }
        });

        btnApi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startQRCodeScanning();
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
                String scannedQRCodeContent = result.getContents();
                Log.d("QRCodeDebug", "Scanned QR Code: " + scannedQRCodeContent);

                String expectedQRCodeContent = "https://qrcodeveloper.com/code/X1HYEwbDn_NNpSfC";
                Log.d("QRCodeDebug", "Expected QR Code: " + expectedQRCodeContent);

                if (scannedQRCodeContent.equals(expectedQRCodeContent)) {
                    Toast.makeText(this, "QR Code Correct", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(WelcomeActivity.this, SignupActivity.class));
                } else {
                    Toast.makeText(this, "Incorrect QR Code, you don't have access to this page.", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

}
