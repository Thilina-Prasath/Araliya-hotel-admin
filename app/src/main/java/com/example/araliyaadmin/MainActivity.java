package com.example.araliyaadmin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.araliyaadmin.utils.SupabaseImageUploader;

public class MainActivity extends AppCompatActivity {

    private SupabaseImageUploader imageUploader;
    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize the uploader with your credentials
        imageUploader = new SupabaseImageUploader(
                "https://gcpaddkwnqmikrdesnvf.supabase.co",
                "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdjcGFkZGt3bnFtaWtyZGVzbnZmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTUxOTk2NjEsImV4cCI6MjA3MDc3NTY2MX0.cki-AIVjOicQNJxiwoR-OHhHmHS2BfZENvCgqbw1-kA",
                "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdjcGFkZGt3bnFtaWtyZGVzbnZmIiwicm9sZSI6InNlcnZpY2Vfcm9sZSIsImlhdCI6MTc1NTE5OTY2MSwiZXhwIjoyMDcwNzc1NjYxfQ.24k3XnglqkGec6SHdYTHT3KMb0q2Ewaomb5Nur7lOwU",
                "rooms"
        );

        // Button to select image
        Button selectImageBtn = findViewById(R.id.selectImageBtn);
        selectImageBtn.setOnClickListener(v -> selectImage());
    }

    private void selectImage() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK
                && data != null && data.getData() != null) {

            Uri imageUri = data.getData();
            uploadImage(imageUri);
        }
    }

    private void uploadImage(Uri imageUri) {
        // Generate unique filename
        String fileName = "image_" + System.currentTimeMillis() + ".jpg";

        // Upload using Service Role Key (admin upload)
        imageUploader.uploadImage(this, imageUri, fileName, true, new SupabaseImageUploader.UploadCallback() {
            @Override
            public void onUploadSuccess(String publicUrl) {
                runOnUiThread(() -> {
                    Log.d("Upload", "Image uploaded successfully: " + publicUrl);
                    Toast.makeText(MainActivity.this, "Upload successful!", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onUploadFailure(Exception e) {
                runOnUiThread(() -> {
                    Log.e("Upload", "Upload failed: " + e.getMessage());
                    Toast.makeText(MainActivity.this, "Upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}
