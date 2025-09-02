package com.example.araliyaadmin.utils;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.webkit.MimeTypeMap;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseImageUploader {

    private static final String TAG = "SupabaseUploader";

    private final String supabaseUrl;
    private final String apiKey; // anon key
    private final String serviceRoleKey; // service role key
    private final String bucketName;
    private final OkHttpClient client;

    private String accessToken; // for authenticated user uploads

    public interface UploadCallback {
        void onUploadSuccess(String publicUrl);
        void onUploadFailure(Exception e);
    }

    public interface AuthCallback {
        void onAuthSuccess(String accessToken);
        void onAuthFailure(Exception e);
    }

    public SupabaseImageUploader(String supabaseUrl, String apiKey, String serviceRoleKey, String bucketName) {
        this.supabaseUrl = "https://gcpaddkwnqmikrdesnvf.supabase.co";
        this.apiKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdjcGFkZGt3bnFtaWtyZGVzbnZmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTUxOTk2NjEsImV4cCI6MjA3MDc3NTY2MX0.cki-AIVjOicQNJxiwoR-OHhHmHS2BfZENvCgqbw1-kA";
        this.serviceRoleKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdjcGFkZGt3bnFtaWtyZGVzbnZmIiwicm9sZSI6InNlcnZpY2Vfcm9sZSIsImlhdCI6MTc1NTE5OTY2MSwiZXhwIjoyMDcwNzc1NjYxfQ.24k3XnglqkGec6SHdYTHT3KMb0q2Ewaomb5Nur7lOwU";
        this.bucketName = "rooms";
        this.client = new OkHttpClient();
    }

    // Authenticate user (for user uploads)
    public void authenticateUser(String email, String password, AuthCallback callback) {
        new Thread(() -> {
            try {
                JSONObject authData = new JSONObject();
                authData.put("email", email);
                authData.put("password", password);

                RequestBody requestBody = RequestBody.create(
                        authData.toString(),
                        MediaType.get("application/json")
                );

                Request request = new Request.Builder()
                        .url(supabaseUrl + "/auth/v1/token?grant_type=password")
                        .post(requestBody)
                        .addHeader("apikey", apiKey)
                        .addHeader("Content-Type", "application/json")
                        .build();

                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        callback.onAuthFailure(e);
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        String responseBody = response.body() != null ? response.body().string() : "";
                        if (response.isSuccessful()) {
                            try {
                                JSONObject jsonResponse = new JSONObject(responseBody);
                                accessToken = jsonResponse.getString("access_token");
                                callback.onAuthSuccess(accessToken);
                            } catch (Exception e) {
                                callback.onAuthFailure(e);
                            }
                        } else {
                            callback.onAuthFailure(new Exception("Auth failed: " + response.code() + " - " + responseBody));
                        }
                    }
                });

            } catch (Exception e) {
                callback.onAuthFailure(e);
            }
        }).start();
    }

    /**
     * Upload image to Supabase storage
     * @param useServiceRole true = admin upload using service role key
     *                       false = user upload using accessToken (authenticated)
     */
    public void uploadImage(Context context, Uri imageUri, String fileName, boolean useServiceRole, UploadCallback callback) {
        new Thread(() -> {
            try {
                File imageFile = uriToFile(context, imageUri, fileName);
                if (!imageFile.exists() || imageFile.length() == 0)
                    throw new Exception("File does not exist or is empty");

                String mimeType = getMimeType(context, imageUri);
                if (mimeType == null) mimeType = "image/jpeg";
                MediaType mediaType = MediaType.get(mimeType);

                Log.d(TAG, "Uploading file: " + fileName + ", MIME: " + mimeType + ", size: " + imageFile.length());

                RequestBody requestBody = RequestBody.create(imageFile, mediaType);

                Request.Builder requestBuilder = new Request.Builder()
                        .url(supabaseUrl + "/storage/v1/object/" + bucketName + "/" + fileName)
                        .post(requestBody)
                        .addHeader("apikey", apiKey);

                // Determine authorization
                if (useServiceRole) {
                    requestBuilder.addHeader("Authorization", "Bearer " + serviceRoleKey);
                } else if (accessToken != null) {
                    requestBuilder.addHeader("Authorization", "Bearer " + accessToken);
                } else {
                    callback.onUploadFailure(new Exception("No valid authentication for user upload"));
                    cleanupFile(imageFile);
                    return;
                }

                Request request = requestBuilder.build();

                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        Log.e(TAG, "Upload failed", e);
                        callback.onUploadFailure(e);
                        cleanupFile(imageFile);
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        cleanupFile(imageFile);
                        String responseBody = response.body() != null ? response.body().string() : "";
                        if (response.isSuccessful()) {
                            String publicUrl = supabaseUrl + "/storage/v1/object/public/" + bucketName + "/" + fileName;
                            Log.d(TAG, "Upload successful: " + publicUrl);
                            callback.onUploadSuccess(publicUrl);
                        } else {
                            Log.e(TAG, "Upload failed: " + response.code() + " - " + responseBody);
                            callback.onUploadFailure(new Exception("Upload failed: " + response.code() + " - " + responseBody));
                        }
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error preparing upload", e);
                callback.onUploadFailure(e);
            }
        }).start();
    }

    // Helper methods
    private String getMimeType(Context context, Uri uri) {
        String mimeType = context.getContentResolver().getType(uri);
        if (mimeType == null) {
            String extension = MimeTypeMap.getFileExtensionFromUrl(uri.toString());
            if (extension != null) {
                mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.toLowerCase());
            }
        }
        return mimeType;
    }

    private File uriToFile(Context context, Uri uri, String fileName) throws IOException {
        File tempFile = new File(context.getCacheDir(), fileName);
        try (InputStream inputStream = context.getContentResolver().openInputStream(uri);
             FileOutputStream outputStream = new FileOutputStream(tempFile)) {
            if (inputStream == null) throw new IOException("Cannot open input stream from URI");
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            return tempFile;
        } catch (Exception e) {
            if (tempFile.exists()) tempFile.delete();
            throw e;
        }
    }

    private void cleanupFile(File file) {
        if (file != null && file.exists()) {
            boolean deleted = file.delete();
            Log.d(TAG, "Temp file deleted: " + deleted);
        }
    }

    public void setAccessToken(String token) {
        this.accessToken = token;
    }
}
