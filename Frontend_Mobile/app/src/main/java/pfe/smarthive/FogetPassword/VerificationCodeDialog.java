package pfe.smarthive.FogetPassword;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.R;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerificationCodeDialog extends DialogFragment {
    private String Code, email, newPassword;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_verification_code, null);

        EditText codeEditText = view.findViewById(R.id.editTextCode);
        Button verifyCodeButton = view.findViewById(R.id.buttonVerifyCode);

        Bundle args = getArguments();
        if (args != null) {
            email = args.getString("email", "");
            newPassword = args.getString("newPassword", "");
            Code = args.getString("generatedCode", "");
        }

        verifyCodeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String enteredCode = codeEditText.getText().toString();

                if (enteredCode.equals(Code)) {
                    updatePassword(email, newPassword);
                    Toast.makeText(getActivity(), "Code verified successfully", Toast.LENGTH_SHORT).show();
                    dismiss();
                } else {
                    Toast.makeText(getActivity(), "Incorrect code. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setView(view);
        return builder.create();
    }

    private void updatePassword(String em, String ps) {
        Service apiService = new Apis().getService();

        Call<String> call = apiService.updatePasswordByEmail(em, ps);

        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getActivity(), "Password updated successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getActivity(), "Failed to update password. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                Toast.makeText(getActivity(), "Network error. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
