package com.timesync;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.HashMap;

public class ProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private TextView userNameText, userEmailText, taskCountText, completedCountText, pendingCountText;
    private ImageView profileImageView;
    private Button logoutButton, editProfileButton;

    private FirebaseAuth auth;
    private FirebaseUser currentUser;
    private DatabaseReference userRef, taskRef;
    private StorageReference storageRef;

    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize Toolbar with Back Arrow
        Toolbar toolbar = findViewById(R.id.profileToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // show back arrow
            getSupportActionBar().setTitle("Profile");
        }

        // Handle Back Arrow Click
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        userNameText = findViewById(R.id.userNameText);
        userEmailText = findViewById(R.id.userEmailText);
        taskCountText = findViewById(R.id.taskCountText);
        completedCountText = findViewById(R.id.completedCountText);
        pendingCountText = findViewById(R.id.pendingCountText); // New TextView for pending tasks
        profileImageView = findViewById(R.id.profileImageView);
        logoutButton = findViewById(R.id.logoutButton);
        editProfileButton = findViewById(R.id.editProfileButton);

        auth = FirebaseAuth.getInstance();
        currentUser = auth.getCurrentUser();
        storageRef = FirebaseStorage.getInstance().getReference("profile_pictures");

        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String userId = currentUser.getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);
        taskRef = FirebaseDatabase.getInstance().getReference("tasks").child(userId);

        loadUserInfo();
        loadTaskStats();  // Initial load of task stats

        logoutButton.setOnClickListener(v -> {
            auth.signOut();
            Toast.makeText(ProfileActivity.this, "Logged out", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        });

        editProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        profileImageView.setOnClickListener(v -> openImagePicker());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTaskStats();  // Refresh task stats every time the profile page comes into the foreground
    }

    private void loadUserInfo() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String fullName = snapshot.child("name").getValue(String.class);
                    String email = currentUser.getEmail();
                    String profileImageUrl = snapshot.child("profileImage").getValue(String.class);

                    userNameText.setText(fullName != null ? fullName : "N/A");
                    userEmailText.setText(email != null ? email : "N/A");

                    // Load profile image using Glide
                    if (profileImageUrl != null) {
                        Glide.with(ProfileActivity.this)
                                .load(profileImageUrl)
                                .placeholder(R.drawable.ic_profile)
                                .circleCrop()
                                .into(profileImageView);
                    } else {
                        profileImageView.setImageResource(R.drawable.ic_profile);
                    }
                } else {
                    Toast.makeText(ProfileActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProfileActivity.this, "Failed to load user info", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTaskStats() {
        taskRef.addValueEventListener(new ValueEventListener() {  // Use ValueEventListener for real-time updates
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalTasks = 0;
                int completedTasks = 0;

                for (DataSnapshot taskSnapshot : snapshot.getChildren()) {
                    totalTasks++;
                    Boolean completed = taskSnapshot.child("completed").getValue(Boolean.class);
                    if (Boolean.TRUE.equals(completed)) {
                        completedTasks++;
                    }
                }

                int pendingTasks = totalTasks - completedTasks; // Calculate pending tasks

                Log.d("ProfileActivity", "Total Tasks: " + totalTasks);
                Log.d("ProfileActivity", "Completed Tasks: " + completedTasks);
                Log.d("ProfileActivity", "Pending Tasks: " + pendingTasks);

                taskCountText.setText("Total Tasks: " + totalTasks);
                completedCountText.setText("Completed: " + completedTasks);
                pendingCountText.setText("Pending: " + pendingTasks); // Update pending tasks text
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProfileActivity.this, "Failed to load task stats", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            Log.d("ProfileActivity", "Selected Image URI: " + selectedImageUri);

            // Save image locally
            saveImageToLocalStorage(selectedImageUri, "profile_picture.jpg");

            // Display the saved image locally
            Bitmap profilePicture = loadImageFromLocalStorage("profile_picture.jpg");
            if (profilePicture != null) {
                profileImageView.setImageBitmap(profilePicture);
            }
        } else {
            Log.e("ProfileActivity", "Image selection failed or data is null");
            Toast.makeText(this, "Failed to select image", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveImageToLocalStorage(Uri imageUri, String fileName) {
        try (InputStream inputStream = getContentResolver().openInputStream(imageUri);
             FileOutputStream outputStream = new FileOutputStream(new File(getFilesDir(), fileName))) {

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            Log.d("ProfileActivity", "Image saved locally: " + fileName);
        } catch (Exception e) {
            Log.e("ProfileActivity", "Failed to save image locally", e);
        }
    }

    private Bitmap loadImageFromLocalStorage(String fileName) {
        File imageFile = new File(getFilesDir(), fileName);
        if (imageFile.exists()) {
            return BitmapFactory.decodeFile(imageFile.getAbsolutePath());
        } else {
            Log.d("ProfileActivity", "Image file not found locally");
            return null;
        }
    }

    private void deleteImageFromLocalStorage(String fileName) {
        File imageFile = new File(getFilesDir(), fileName);
        if (imageFile.exists() && imageFile.delete()) {
            Log.d("ProfileActivity", "Image deleted: " + fileName);
        } else {
            Log.d("ProfileActivity", "Image file not found or failed to delete");
        }
    }
}