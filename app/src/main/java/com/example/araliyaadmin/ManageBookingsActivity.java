package com.example.araliyaadmin;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.araliyaadmin.adapter.BookingsAdapter;
import com.example.araliyaadmin.model.Booking;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class ManageBookingsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BookingsAdapter adapter;
    private List<Booking> bookingList = new ArrayList<>();

    private static final String SUPABASE_URL = "https://gcpaddkwnqmikrdesnvf.supabase.co";
    private static final String SUPABASE_API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdjcGFkZGt3bnFtaWtyZGVzbnZmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTUxOTk2NjEsImV4cCI6MjA3MDc3NTY2MX0.cki-AIVjOicQNJxiwoR-OHhHmHS2BfZENvCgqbw1-kA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_bookings);

        recyclerView = findViewById(R.id.recyclerBookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new BookingsAdapter(bookingList);
        recyclerView.setAdapter(adapter);

        fetchBookings();
    }

    private void fetchBookings() {
        new Thread(() -> {
            OkHttpClient client = new OkHttpClient();

            Request request = new Request.Builder()
                    .url(SUPABASE_URL + "/rest/v1/booking?select=*")
                    .addHeader("apikey", SUPABASE_API_KEY)
                    .addHeader("Authorization", "Bearer " + SUPABASE_API_KEY)
                    .build();

            try {
                Response response = client.newCall(request).execute();
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    Log.d("Supabase", "Bookings: " + responseData);

                    // Manual JSON parsing to handle field name differences
                    List<Booking> bookings = parseBookingsFromJson(responseData);

                    runOnUiThread(() -> {
                        bookingList.clear();
                        bookingList.addAll(bookings);
                        adapter.notifyDataSetChanged();
                    });

                } else {
                    String errorBody = response.body() != null ? response.body().string() : "No response body";
                    Log.e("Supabase", "Error: " + response.code() + " | " + response.message() + " | " + errorBody);
                }
            } catch (IOException e) {
                e.printStackTrace();
                Log.e("Supabase", "Exception: " + e.getMessage());
            }
        }).start();
    }

    private List<Booking> parseBookingsFromJson(String jsonResponse) {
        List<Booking> bookings = new ArrayList<>();

        try {
            JSONArray jsonArray = new JSONArray(jsonResponse);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);

                Booking booking = new Booking();

                // Map database field names to model properties with null handling
                booking.setCustomerId(safeGetString(jsonObject, "customer_id"));
                booking.setUsername(safeGetString(jsonObject, "username"));
                booking.setHotel(safeGetString(jsonObject, "hotel"));
                booking.setRoomType(safeGetString(jsonObject, "room_type"));
                booking.setCheckIn(safeGetString(jsonObject, "check_in"));
                booking.setCheckOut(safeGetString(jsonObject, "check_out"));
                booking.setNumberOfGuest(safeGetString(jsonObject, "number_of_guest"));
                booking.setService(safeGetString(jsonObject, "service"));
                booking.setNationality(safeGetString(jsonObject, "nationality"));
                booking.setJourneyPlan(safeGetString(jsonObject, "journey_plan"));
                booking.setSpotJourney(safeGetString(jsonObject, "spot_journey"));
                booking.setIncludeBreakfast(safeGetString(jsonObject, "include_breakfast"));
                booking.setBreakfastPrice(safeGetString(jsonObject, "breakfastprice"));
                booking.setTotalPrice(safeGetString(jsonObject, "total_price"));

                bookings.add(booking);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("JSON_PARSING", "Error parsing JSON: " + e.getMessage());
        }

        return bookings;
    }

    private String safeGetString(JSONObject json, String key) {
        try {
            if (json.has(key) && !json.isNull(key)) {
                String value = json.getString(key);
                return (value != null && !value.isEmpty()) ? value : "null";
            }
        } catch (Exception e) {
            Log.e("JSON_PARSING", "Error getting value for key: " + key);
        }
        return "null";
    }
}