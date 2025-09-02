package com.example.araliyaadmin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.io.IOException;
import java.time.LocalDate;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Request;
import okhttp3.Response;

public class DashboardActivity extends AppCompatActivity {

    LinearLayout manageRoomsBtn, manageBookingsBtn;

    TextView totalRoomsText, activeBookingsText;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        manageRoomsBtn = findViewById(R.id.manageRoomsBtn);
        manageBookingsBtn = findViewById(R.id.manageBookingsBtn);

        totalRoomsText = findViewById(R.id.totalRoomsText);
        activeBookingsText = findViewById(R.id.activeBookingsText);

        // Button click listeners
        manageRoomsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ManageRoomsActivity.class);
            startActivity(intent);
        });

        manageBookingsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ManageBookingsActivity.class);
            startActivity(intent);
        });

        // Fetch data
        fetchTotalRooms();
        fetchActiveBookings();
    }

    private void fetchTotalRooms() {
        String url = SupabaseClientManager.getSupabaseUrl() + "/rest/v1/rooms?select=id";

        Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", SupabaseClientManager.getSupabaseKey())
                .addHeader("Authorization", "Bearer " + SupabaseClientManager.getSupabaseKey())
                .build();

        SupabaseClientManager.getClient().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> totalRoomsText.setText("Err"));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        JSONArray arr = new JSONArray(response.body().string());
                        int count = arr.length();
                        runOnUiThread(() -> totalRoomsText.setText(String.valueOf(count)));
                    } catch (Exception e) {
                        runOnUiThread(() -> totalRoomsText.setText("Err"));
                    }
                }
            }
        });
    }

    private void fetchActiveBookings() {
        String today = LocalDate.now().toString();

        String url = SupabaseClientManager.getSupabaseUrl() +
                "/rest/v1/booking?select=booking_id&check_in=lte." + today + "&check_out=gte." + today;

        Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", SupabaseClientManager.getSupabaseKey())
                .addHeader("Authorization", "Bearer " + SupabaseClientManager.getSupabaseKey())
                .build();

        SupabaseClientManager.getClient().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> activeBookingsText.setText("Err"));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        JSONArray arr = new JSONArray(response.body().string());
                        int count = arr.length();
                        runOnUiThread(() -> activeBookingsText.setText(String.valueOf(count)));
                    } catch (Exception e) {
                        runOnUiThread(() -> activeBookingsText.setText("Err"));
                    }
                }
            }
        });
    }
}
