package com.example.araliyaadmin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONObject;

import java.io.IOException;

public class SignInActivity extends AppCompatActivity {

    private EditText emailEditText, passwordEditText;
    private Button signInBtn;
    private OkHttpClient client;

    private Toast currentToast;

    // Admin email
    private static final String ADMIN_EMAIL = "prasaththilina98@gmail.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);

        emailEditText = findViewById(R.id.emailInput);
        passwordEditText = findViewById(R.id.passwordInput);
        signInBtn = findViewById(R.id.signInBtn);

        client = new OkHttpClient();

        signInBtn.setOnClickListener(v -> handleAdminLogin());
    }

    private void handleAdminLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if(email.isEmpty() || password.isEmpty()) {
            showToast("Please fill in all fields");
            return;
        }

        if(!email.equalsIgnoreCase(ADMIN_EMAIL)) {
            showToast("Only admin can log in to this app");
            return;
        }

        loginAdmin(email, password);
    }

    private void loginAdmin(String email, String password) {
        String loginJson = "{ \"email\": \"" + email + "\", \"password\": \"" + password + "\" }";
        RequestBody loginBody = RequestBody.create(loginJson, MediaType.parse("application/json"));

        Request loginRequest = new Request.Builder()
                .url(SupabaseClientManager.getSupabaseUrl() + "/auth/v1/token?grant_type=password")
                .post(loginBody)
                .addHeader("apikey", SupabaseClientManager.getSupabaseKey())
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(loginRequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                showToast("Network error: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respData = response.body().string();

                if(response.isSuccessful()) {
                    showToast("Login successful!");
                    Intent intent = new Intent(SignInActivity.this, DashboardActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    if(respData.contains("invalid_credentials")) {
                        signupAdmin(email, password);
                    } else {
                        showToast("Login failed: " + respData);
                    }
                }
            }
        });
    }

    private void signupAdmin(String email, String password) {
        String signupJson = "{ \"email\": \"" + email + "\", \"password\": \"" + password + "\" }";
        RequestBody signupBody = RequestBody.create(signupJson, MediaType.parse("application/json"));

        Request signupRequest = new Request.Builder()
                .url(SupabaseClientManager.getSupabaseUrl() + "/auth/v1/signup")
                .post(signupBody)
                .addHeader("apikey", SupabaseClientManager.getSupabaseKey())
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(signupRequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                showToast("Signup failed: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respData = response.body().string();

                if(response.isSuccessful()) {
                    showToast("Admin registered successfully. Logging in...");
                    loginAdmin(email, password);
                } else {
                    showToast("Signup failed: " + respData);
                }
            }
        });
    }

    private void showToast(String message) {
        runOnUiThread(() -> {
            if(currentToast != null) currentToast.cancel();
            currentToast = Toast.makeText(SignInActivity.this, message, Toast.LENGTH_SHORT);
            currentToast.show();
        });
    }
}
