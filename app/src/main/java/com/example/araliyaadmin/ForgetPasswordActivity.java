package com.example.araliyaadmin;

import android.os.AsyncTask;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.view.View;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ForgetPasswordActivity extends AppCompatActivity {

    private EditText emailEditText, otpEditText, newPasswordEditText, confirmPasswordEditText;
    private Button sendOtpButton, changePasswordButton;
    private ImageView toggleNewPasswordVisibility, toggleConfirmPasswordVisibility;

    private boolean isNewPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    private static final String SUPABASE_URL = "https://gcpaddkwnqmikrdesnvf.supabase.co";
    private static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdjcGFkZGt3bnFtaWtyZGVzbnZmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTUxOTk2NjEsImV4cCI6MjA3MDc3NTY2MX0.cki-AIVjOicQNJxiwoR-OHhHmHS2BfZENvCgqbw1-kA";

    // We will store the user's email to use it in the update password step
    private String userEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forget_password);

        initializeViews();
        setupPasswordToggles();
        setupClickListeners();

        // Initially hide OTP and password fields
        hidePasswordResetFields();
    }

    private void initializeViews() {
        emailEditText = findViewById(R.id.emailEditText);
        otpEditText = findViewById(R.id.otpEditText);
        newPasswordEditText = findViewById(R.id.newPasswordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        sendOtpButton = findViewById(R.id.sendOtpButton);
        changePasswordButton = findViewById(R.id.changePasswordButton);
        toggleNewPasswordVisibility = findViewById(R.id.toggleNewPasswordVisibility);
        toggleConfirmPasswordVisibility = findViewById(R.id.toggleConfirmPasswordVisibility);
    }

    private void setupPasswordToggles() {
        // New Password toggle
        toggleNewPasswordVisibility.setOnClickListener(v -> {
            if (isNewPasswordVisible) {
                // Hide new password
                newPasswordEditText.setTransformationMethod(PasswordTransformationMethod.getInstance());
                newPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                toggleNewPasswordVisibility.setImageResource(R.drawable.ic_eye_off);
                isNewPasswordVisible = false;
            } else {
                // Show new password
                newPasswordEditText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                newPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                toggleNewPasswordVisibility.setImageResource(R.drawable.ic_eye);
                isNewPasswordVisible = true;
            }
            // Move cursor to end of text
            newPasswordEditText.setSelection(newPasswordEditText.getText().length());
        });

        // Confirm Password toggle
        toggleConfirmPasswordVisibility.setOnClickListener(v -> {
            if (isConfirmPasswordVisible) {
                // Hide confirm password
                confirmPasswordEditText.setTransformationMethod(PasswordTransformationMethod.getInstance());
                confirmPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                toggleConfirmPasswordVisibility.setImageResource(R.drawable.ic_eye_off);
                isConfirmPasswordVisible = false;
            } else {
                // Show confirm password
                confirmPasswordEditText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                confirmPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                toggleConfirmPasswordVisibility.setImageResource(R.drawable.ic_eye);
                isConfirmPasswordVisible = true;
            }
            // Move cursor to end of text
            confirmPasswordEditText.setSelection(confirmPasswordEditText.getText().length());
        });
    }

    private void setupClickListeners() {
        sendOtpButton.setOnClickListener(v -> handleSendOtp());
        changePasswordButton.setOnClickListener(v -> handleChangePassword());
    }

    private void hidePasswordResetFields() {
        otpEditText.setVisibility(View.GONE);
        newPasswordEditText.setVisibility(View.GONE);
        confirmPasswordEditText.setVisibility(View.GONE);
        toggleNewPasswordVisibility.setVisibility(View.GONE);
        toggleConfirmPasswordVisibility.setVisibility(View.GONE);
        changePasswordButton.setVisibility(View.GONE);
    }

    private void showPasswordResetFields() {
        otpEditText.setVisibility(View.VISIBLE);
        newPasswordEditText.setVisibility(View.VISIBLE);
        confirmPasswordEditText.setVisibility(View.VISIBLE);
        toggleNewPasswordVisibility.setVisibility(View.VISIBLE);
        toggleConfirmPasswordVisibility.setVisibility(View.VISIBLE);
        changePasswordButton.setVisibility(View.VISIBLE);
    }

    private void handleSendOtp() {
        String email = emailEditText.getText().toString().trim();
        if (!validateEmail(email)) {
            return;
        }
        userEmail = email; // Save the email for later
        new SendResetEmailTask().execute(email);
    }

    private boolean validateEmail(String email) {
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email is required");
            emailEditText.requestFocus();
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Please enter a valid email address");
            emailEditText.requestFocus();
            return false;
        }
        return true;
    }

    private void handleChangePassword() {
        String enteredOtp = otpEditText.getText().toString().trim();
        String newPassword = newPasswordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (!validatePasswordReset(enteredOtp, newPassword, confirmPassword)) {
            return;
        }

        // Call the real UpdatePasswordTask with email, OTP, and new password
        new UpdatePasswordTask().execute(userEmail, enteredOtp, newPassword);
    }

    private boolean validatePasswordReset(String otp, String newPassword, String confirmPassword) {
        if (TextUtils.isEmpty(otp)) {
            otpEditText.setError("OTP is required");
            otpEditText.requestFocus();
            return false;
        }
        if (otp.length() != 6) {
            otpEditText.setError("OTP must be 6 digits");
            otpEditText.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(newPassword)) {
            newPasswordEditText.setError("New password is required");
            newPasswordEditText.requestFocus();
            return false;
        }
        if (newPassword.length() < 6) {
            newPasswordEditText.setError("Password must be at least 6 characters");
            newPasswordEditText.requestFocus();
            return false;
        }
        if (!newPassword.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Passwords do not match");
            confirmPasswordEditText.requestFocus();
            return false;
        }
        return true;
    }

    private class SendResetEmailTask extends AsyncTask<String, Void, String> {
        @Override
        protected void onPreExecute() {
            sendOtpButton.setEnabled(false);
            sendOtpButton.setText("SENDING...");
        }

        @Override
        protected String doInBackground(String... params) {
            try {
                String email = params[0];
                JSONObject payload = new JSONObject();
                payload.put("email", email);

                URL url = new URL(SUPABASE_URL + "/auth/v1/recover");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("apikey", SUPABASE_ANON_KEY);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);

                DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream());
                outputStream.writeBytes(payload.toString());
                outputStream.flush();
                outputStream.close();

                int responseCode = connection.getResponseCode();
                if (responseCode >= 200 && responseCode < 300) {
                    return "SUCCESS";
                } else {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    return "FAILED: " + response.toString();
                }
            } catch (Exception e) {
                e.printStackTrace();
                return "ERROR: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            sendOtpButton.setEnabled(true);
            sendOtpButton.setText("Send OTP");

            if (result.equals("SUCCESS")) {
                showPasswordResetFields();
                Toast.makeText(ForgetPasswordActivity.this,
                        "OTP has been sent to your email.",
                        Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(ForgetPasswordActivity.this,
                        "Failed to send OTP: " + result,
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private class UpdatePasswordTask extends AsyncTask<String, Void, String> {
        @Override
        protected void onPreExecute() {
            changePasswordButton.setEnabled(false);
            changePasswordButton.setText("UPDATING...");
        }

        @Override
        protected String doInBackground(String... params) {
            String email = params[0];
            String otp = params[1];
            String newPassword = params[2];
            String accessToken = null;

            try {
                // Step 1: Verify the OTP to get a temporary access token
                JSONObject verifyPayload = new JSONObject();
                verifyPayload.put("type", "recovery");
                verifyPayload.put("email", email);
                verifyPayload.put("token", otp);

                URL verifyUrl = new URL(SUPABASE_URL + "/auth/v1/verify");
                HttpURLConnection verifyConnection = (HttpURLConnection) verifyUrl.openConnection();
                verifyConnection.setRequestMethod("POST");
                verifyConnection.setRequestProperty("apikey", SUPABASE_ANON_KEY);
                verifyConnection.setRequestProperty("Content-Type", "application/json");
                verifyConnection.setDoOutput(true);

                DataOutputStream verifyOs = new DataOutputStream(verifyConnection.getOutputStream());
                verifyOs.writeBytes(verifyPayload.toString());
                verifyOs.flush();
                verifyOs.close();

                int verifyResponseCode = verifyConnection.getResponseCode();
                BufferedReader verifyReader;
                StringBuilder responseBuilder = new StringBuilder();

                if (verifyResponseCode >= 200 && verifyResponseCode < 300) {
                    verifyReader = new BufferedReader(new InputStreamReader(verifyConnection.getInputStream()));
                    String line;
                    while ((line = verifyReader.readLine()) != null) {
                        responseBuilder.append(line);
                    }
                    JSONObject jsonResponse = new JSONObject(responseBuilder.toString());
                    accessToken = jsonResponse.getString("access_token");
                } else {
                    verifyReader = new BufferedReader(new InputStreamReader(verifyConnection.getErrorStream()));
                    String line;
                    while ((line = verifyReader.readLine()) != null) {
                        responseBuilder.append(line);
                    }
                    verifyReader.close();
                    return "OTP Verification Failed: " + responseBuilder.toString();
                }
                verifyReader.close();

                if (accessToken == null) {
                    return "Failed to get access token. Invalid OTP?";
                }

                // Step 2: Update the password using the new access token
                JSONObject updatePayload = new JSONObject();
                updatePayload.put("password", newPassword);

                URL updateUrl = new URL(SUPABASE_URL + "/auth/v1/user");
                HttpURLConnection updateConnection = (HttpURLConnection) updateUrl.openConnection();
                updateConnection.setRequestMethod("PUT");
                updateConnection.setRequestProperty("apikey", SUPABASE_ANON_KEY);
                updateConnection.setRequestProperty("Authorization", "Bearer " + accessToken);
                updateConnection.setRequestProperty("Content-Type", "application/json");
                updateConnection.setDoOutput(true);

                DataOutputStream updateOs = new DataOutputStream(updateConnection.getOutputStream());
                updateOs.writeBytes(updatePayload.toString());
                updateOs.flush();
                updateOs.close();

                int updateResponseCode = updateConnection.getResponseCode();
                if (updateResponseCode >= 200 && updateResponseCode < 300) {
                    return "SUCCESS";
                } else {
                    BufferedReader errorReader = new BufferedReader(new InputStreamReader(updateConnection.getErrorStream()));
                    StringBuilder errorResponse = new StringBuilder();
                    String line;
                    while ((line = errorReader.readLine()) != null) {
                        errorResponse.append(line);
                    }
                    errorReader.close();
                    return "Password Update Failed: " + errorResponse.toString();
                }

            } catch (Exception e) {
                e.printStackTrace();
                return "ERROR: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            changePasswordButton.setEnabled(true);
            changePasswordButton.setText("Change Password");

            if (result.equals("SUCCESS")) {
                Toast.makeText(ForgetPasswordActivity.this,
                        "Password updated successfully!",
                        Toast.LENGTH_LONG).show();
                startActivity(new Intent(ForgetPasswordActivity.this, LoginActivity.class));
                finish();
            } else {
                Toast.makeText(ForgetPasswordActivity.this,
                        "Failed to update password: " + result,
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}