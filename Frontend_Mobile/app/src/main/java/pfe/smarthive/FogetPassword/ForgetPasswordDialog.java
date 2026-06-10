package pfe.smarthive.FogetPassword;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.util.Properties;
import java.util.Random;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.R;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class
ForgetPasswordDialog extends DialogFragment {
    EditText emailEditText,newPasswordEditText,newconfPasswordEditText;
    String resetCode;
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_forget_password, null);

         emailEditText = view.findViewById(R.id.editTextEmailForget);
         newPasswordEditText = view.findViewById(R.id.editTextNewPassword);
         newconfPasswordEditText = view.findViewById(R.id.editTextNewPasswordConf);
         Button sendCodeButton = view.findViewById(R.id.buttonSendCode);

        emailEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                emailEditText.setError(null);
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

        newPasswordEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                newPasswordEditText.setError(null);
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

        newconfPasswordEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                newconfPasswordEditText.setError(null);
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

        sendCodeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailEditText.getText().toString();
                String newPassword = newPasswordEditText.getText().toString();
                String newcPassword = newconfPasswordEditText.getText().toString();

                if (!email.isEmpty() && !newPassword.isEmpty() && newPassword.equals(newcPassword)) {
                    Service service = new Apis().getService();
                    Call<Void> call = service.checkEmailExistence(email);
                    call.enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.code() != 409) {
                                emailEditText.setError("Email doesn't exist");
                                Toast.makeText(getActivity(), "Email doesn't exist, please use an existing email", Toast.LENGTH_SHORT).show();
                            } else if (response.code() == 409) {
                                Toast.makeText(getActivity(), "Please wait a few seconds", Toast.LENGTH_SHORT).show();
                                new SendEmailTask().execute(email, newPassword);
                            } else  {
                                Toast.makeText(getActivity(), "Failed to check email existence. Status code: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Log.e("ForgetPasswordDialog", "Error during email existence check: " + t.getMessage());
                            Toast.makeText(getActivity(), "Failed to check email existence", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(getActivity(), "Please enter all fields correctly", Toast.LENGTH_SHORT).show();

                    if (email.isEmpty()) {
                        emailEditText.setError("Please enter your email");
                    }

                    if (newPassword.isEmpty()) {
                        newPasswordEditText.setError("Please enter a new password");
                    }

                    if (!newPassword.equals(newcPassword)) {
                        newconfPasswordEditText.setError("Passwords do not match");
                    }
                }
            }
        });


        builder.setView(view)
                .setTitle("Forget Password")
                .setPositiveButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dismiss();
                    }
                });

        return builder.create();
    }
    private class SendEmailTask extends AsyncTask<String, Void, Boolean> {
        @Override
        protected Boolean doInBackground(String... params) {
            String email = params[0];
            String newPassword = params[1];

            final String username = "alaaboujnah3@gmail.com";
            final String password = "aamvywymvwdaxkrf";

            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");

            // Create a Session with the authentication
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });

            try {
                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(username));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email));
                message.setSubject("Password Reset Code");
                resetCode = generateRandomCode();
                Log.d("cc",resetCode);
                String emailContent = "As requested, your password reset code is: <b>" + resetCode + "</b>. Please use this code to securely reset your password and regain access to your account. We recommend choosing a strong password to ensure the security of your account. If you have any further questions or concerns, feel free to contact our support team.<br/><br/>Best regards!";
                message.setContent(emailContent, "text/html");
                Transport.send(message);

                return true;
            } catch (MessagingException e) {
                e.printStackTrace();
                Log.e("SendEmailTask", "MessagingException: " + e.getMessage());
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if (result) {
                Toast.makeText(getActivity(), "Code sent successfully. Check your email.", Toast.LENGTH_SHORT).show();
                VerificationCodeDialog verificationCodeDialog = new VerificationCodeDialog();

                Bundle args = new Bundle();
                args.putString("generatedCode", resetCode);
                args.putString("email", emailEditText.getText().toString());
                args.putString("newPassword", newPasswordEditText.getText().toString());

                verificationCodeDialog.setArguments(args);
                verificationCodeDialog.show(getFragmentManager(), "VerificationCodeDialog");
            } else {
                Toast.makeText(getActivity(), "Failed to send code. Please try again.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String generateRandomCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}