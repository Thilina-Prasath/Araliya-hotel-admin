package com.example.araliyaadmin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.araliyaadmin.adapter.RoomsAdapter;
import com.example.araliyaadmin.model.Room;
import com.example.araliyaadmin.utils.SupabaseImageUploader;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ManageRoomsActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1001;

    private EditText etRoomName, etRoomDescription, etRoomPrice, etRoombreackfastPrice;
    private Button btnPickImage, btnAddRoom;
    private ImageView imageViewRoom;
    private RecyclerView recyclerViewRooms;

    private Uri selectedImageUri;
    private SupabaseImageUploader uploader;
    private RoomsAdapter roomsAdapter;
    private List<Room> roomList = new ArrayList<>();

    private OkHttpClient client = new OkHttpClient();
    private Gson gson = new Gson();

    private static final String SUPABASE_URL = "https://gcpaddkwnqmikrdesnvf.supabase.co";
    private static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdjcGFkZGt3bnFtaWtyZGVzbnZmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTUxOTk2NjEsImV4cCI6MjA3MDc3NTY2MX0.cki-AIVjOicQNJxiwoR-OHhHmHS2BfZENvCgqbw1-kA";
    private static final String SUPABASE_SERVICE_ROLE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdjcGFkZGt3bnFtaWtyZGVzbnZmIiwicm9sZSI6InNlcnZpY2Vfcm9sZSIsImlhdCI6MTc1NTE5OTY2MSwiZXhwIjoyMDcwNzc1NjYxfQ.24k3XnglqkGec6SHdYTHT3KMb0q2Ewaomb5Nur7lOwU";

    private int editingPosition = -1;
    private Room editingRoom = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_rooms);

        etRoomName = findViewById(R.id.etRoomName);
        etRoomDescription = findViewById(R.id.etRoomDescription);
        etRoomPrice = findViewById(R.id.etRoomPrice);
        etRoombreackfastPrice = findViewById(R.id.etRoombreackfastPrice);
        btnPickImage = findViewById(R.id.btnPickImage);
        btnAddRoom = findViewById(R.id.btnAddRoom);
        imageViewRoom = findViewById(R.id.imageViewRoom);
        recyclerViewRooms = findViewById(R.id.recyclerViewRooms);

        recyclerViewRooms.setLayoutManager(new LinearLayoutManager(this));

        roomsAdapter = new RoomsAdapter(roomList, new RoomsAdapter.RoomEditDeleteListener() {
            @Override
            public void onEditRoom(Room room, int position) {
                startEditRoom(room, position);
            }

            @Override
            public void onDeleteRoom(Room room, int position) {
                deleteRoom(room, position);
            }
        });

        recyclerViewRooms.setAdapter(roomsAdapter);

        uploader = new SupabaseImageUploader(
                SUPABASE_URL,
                SUPABASE_ANON_KEY,
                SUPABASE_SERVICE_ROLE_KEY,
                "rooms"
        );

        btnPickImage.setOnClickListener(v -> openImagePicker());

        btnAddRoom.setOnClickListener(v -> {
            String name = etRoomName.getText().toString().trim();
            String description = etRoomDescription.getText().toString().trim();
            String priceStr = etRoomPrice.getText().toString().trim();
            String breakfastStr = etRoombreackfastPrice.getText().toString().trim();

            if (name.isEmpty() || description.isEmpty() || priceStr.isEmpty() || breakfastStr.isEmpty() ||
                    (selectedImageUri == null && editingRoom == null)) {
                Toast.makeText(this, "Please fill all fields and select an image", Toast.LENGTH_SHORT).show();
                return;
            }

            double price, breakfastPrice;
            try {
                price = Double.parseDouble(priceStr);
                breakfastPrice = Double.parseDouble(breakfastStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid price values", Toast.LENGTH_SHORT).show();
                return;
            }

            if (editingRoom != null) {
                // Edit flow
                if (selectedImageUri != null) {
                    uploadRoomImage(name, description, price, breakfastPrice, editingRoom.getId(), editingPosition);
                } else {
                    updateRoomInDatabase(editingRoom.getId(), name, description, price, breakfastPrice, editingRoom.getImageUrl(), editingPosition);
                }
            } else {
                // Add flow
                uploadRoomImage(name, description, price, breakfastPrice, null, -1);
            }
        });

        loadRooms();
    }

    private void startEditRoom(Room room, int position) {
        editingRoom = room;
        editingPosition = position;
        etRoomName.setText(room.getName());
        etRoomDescription.setText(room.getDescription());
        etRoomPrice.setText(String.valueOf(room.getPrice()));
        etRoombreackfastPrice.setText(String.valueOf(room.getBreakfastprice()));
        Toast.makeText(this, "Edit the room and press Add", Toast.LENGTH_SHORT).show();
    }

    private void deleteRoom(Room room, int position) {
        new Thread(() -> {
            try {
                Request request = new Request.Builder()
                        .url(SUPABASE_URL + "/rest/v1/rooms?id=eq." + room.getId())
                        .delete()
                        .addHeader("apikey", SUPABASE_ANON_KEY)
                        .addHeader("Authorization", "Bearer " + SUPABASE_ANON_KEY)
                        .addHeader("Content-Type", "application/json")
                        .build();

                Response response = client.newCall(request).execute();
                String responseBody = response.body().string();

                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        roomList.remove(position);
                        roomsAdapter.notifyItemRemoved(position);
                        Toast.makeText(this, "Room deleted!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to delete: " + responseBody, Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                Log.e("ManageRoomsActivity", "Delete error", e);
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void openImagePicker() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Room Image"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            imageViewRoom.setImageURI(selectedImageUri);
        }
    }

    // ===== Upload Room Image =====
    private void uploadRoomImage(String name, String description, double price, double breakfastPrice,
                                 String roomId, int position) {
        String fileName = System.currentTimeMillis() + "_" + name + ".jpg";
        uploader.uploadImage(this, selectedImageUri, fileName, true, new SupabaseImageUploader.UploadCallback() {
            @Override
            public void onUploadSuccess(String publicUrl) {
                runOnUiThread(() -> {
                    if (roomId != null) {
                        updateRoomInDatabase(roomId, name, description, price, breakfastPrice, publicUrl, position);
                    } else {
                        addRoomToDatabase(name, description, price, breakfastPrice, publicUrl);
                    }
                });
            }

            @Override
            public void onUploadFailure(Exception e) {
                runOnUiThread(() -> Toast.makeText(ManageRoomsActivity.this, "Upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    // ===== Add Room =====
    private void addRoomToDatabase(String name, String description, double price, double breakfastPrice, String imageUrl) {
        new Thread(() -> {
            try {
                String id = String.valueOf(System.currentTimeMillis());
                Room newRoom = new Room(id, name, description, price, breakfastPrice, imageUrl);

                MediaType mediaType = MediaType.parse("application/json");
                String json = gson.toJson(newRoom);
                RequestBody body = RequestBody.create(mediaType, json);

                Request request = new Request.Builder()
                        .url(SUPABASE_URL + "/rest/v1/rooms")
                        .post(body)
                        .addHeader("Content-Type", "application/json")
                        .addHeader("apikey", SUPABASE_ANON_KEY)
                        .addHeader("Authorization", "Bearer " + SUPABASE_ANON_KEY)
                        .build();

                Response response = client.newCall(request).execute();
                String responseBody = response.body().string();

                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        roomList.add(newRoom);
                        roomsAdapter.notifyItemInserted(roomList.size() - 1);
                        clearFields();
                        Toast.makeText(this, "Room added!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to save room: " + responseBody, Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                Log.e("ManageRoomsActivity", "Add error", e);
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    // ===== Update Room =====
    private void updateRoomInDatabase(String id, String name, String description, double price, double breakfastPrice,
                                      String imageUrl, int position) {
        new Thread(() -> {
            try {
                Room updatedRoom = new Room(id, name, description, price, breakfastPrice, imageUrl);

                MediaType mediaType = MediaType.parse("application/json");
                String json = gson.toJson(updatedRoom);
                RequestBody body = RequestBody.create(mediaType, json);

                Request request = new Request.Builder()
                        .url(SUPABASE_URL + "/rest/v1/rooms?id=eq." + id)
                        .patch(body)
                        .addHeader("Content-Type", "application/json")
                        .addHeader("apikey", SUPABASE_ANON_KEY)
                        .addHeader("Authorization", "Bearer " + SUPABASE_ANON_KEY)
                        .build();

                Response response = client.newCall(request).execute();
                String responseBody = response.body().string();

                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        roomList.set(position, updatedRoom);
                        roomsAdapter.notifyItemChanged(position);
                        clearFields();
                        Toast.makeText(this, "Room updated!", Toast.LENGTH_SHORT).show();
                        editingRoom = null;
                        editingPosition = -1;
                    } else {
                        Toast.makeText(this, "Failed to update room: " + responseBody, Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                Log.e("ManageRoomsActivity", "Update error", e);
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    // ===== Load Rooms =====
    private void loadRooms() {
        new Thread(() -> {
            try {
                Request request = new Request.Builder()
                        .url(SUPABASE_URL + "/rest/v1/rooms?select=*")
                        .get()
                        .addHeader("apikey", SUPABASE_ANON_KEY)
                        .addHeader("Authorization", "Bearer " + SUPABASE_ANON_KEY)
                        .build();

                Response response = client.newCall(request).execute();
                String responseBody = response.body().string();

                if (response.isSuccessful()) {
                    Type listType = new TypeToken<List<Room>>() {}.getType();
                    List<Room> fetchedRooms = gson.fromJson(responseBody, listType);

                    runOnUiThread(() -> {
                        roomList.clear();
                        roomList.addAll(fetchedRooms);
                        roomsAdapter.notifyDataSetChanged();
                    });
                } else {
                    Log.e("ManageRoomsActivity", "Load rooms failed: " + responseBody);
                }

            } catch (Exception e) {
                Log.e("ManageRoomsActivity", "Error loading rooms", e);
            }
        }).start();
    }

    private void clearFields() {
        etRoomName.setText("");
        etRoomDescription.setText("");
        etRoomPrice.setText("");
        etRoombreackfastPrice.setText("");
        imageViewRoom.setImageResource(android.R.drawable.ic_menu_gallery);
        selectedImageUri = null;
        editingRoom = null;
        editingPosition = -1;
    }
}


