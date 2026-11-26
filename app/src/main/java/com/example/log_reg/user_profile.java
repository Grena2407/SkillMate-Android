package com.example.log_reg;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.StorageReference;

import com.bumptech.glide.Glide;

public class user_profile extends AppCompatActivity {

    private TextView username,useremail,testgiventext,accuracytext,solvedquestion,easytext,mediumtext,hardtext;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private ImageButton btnEditProfile;
    private ImageView userImageView;
    // Add to class variables
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private Uri imageUri;
    private String userId;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize UI elements (Make sure these IDs exist in your XML)
        username = findViewById(R.id.userName);
        useremail = findViewById(R.id.userEmail);
        testgiventext = findViewById(R.id.testsGiven);
        accuracytext = findViewById(R.id.accuracy);
        solvedquestion = findViewById(R.id.questionsSolved);
        userImageView = findViewById(R.id.userImage);
        easytext = findViewById(R.id.easySolvedCount);
        mediumtext = findViewById(R.id.mediumSolvedCount);
        hardtext = findViewById(R.id.hardSolvedCount);


        // Check current user
        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {
            // Fetch user details from Firestore to show profile
            userId = user.getUid();

            db.collection("users").document(userId).get()
                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                        @Override
                        public void onComplete(@NonNull com.google.android.gms.tasks.Task<DocumentSnapshot> task) {
                            if (task.isSuccessful()) {
                                DocumentSnapshot document = task.getResult();
                                if (document.exists()) {
                                    String fullName = document.getString("fullName");
                                    String email = document.getString("email");
                                    Long quizzesTaken = document.getLong("quizzesTaken");
                                    Long totalScore = document.getLong("totalScore");
                                    Long totalPossible = document.getLong("totalPossibleScore");
                                    Long solvedQuestions = document.getLong("totalSolved");
                                    Long easySolved = document.getLong("easySolved");
                                    Long mediumSolved = document.getLong("mediumSolved");
                                    Long hardSolved = document.getLong("hardSolved");



                                    // Display the name
                                    username.setText(fullName);
                                    useremail.setText(email);

                                    //display testgiven
                                    if (quizzesTaken != null) {
                                        testgiventext.setText(String.valueOf(quizzesTaken));
                                    } else {
                                        // If the field doesn't exist (user hasn't taken a quiz yet), show 0
                                        testgiventext.setText("0");
                                    }

                                    // Calculate Percentage
                                    if (totalScore != null && totalPossible != null && totalPossible > 0) {
                                        // Formula: (Total Score / Total Possible) * 100
                                        double accuracy = ((double) totalScore / totalPossible) * 100;

                                        // Format to 1 decimal place (e.g., "85.5%")
                                        String accuracyText = String.format(java.util.Locale.getDefault(), "%.1f%%", accuracy);
                                        accuracytext.setText(accuracyText);
                                    } else {
                                        // If no quizzes taken or total possible is 0
                                        accuracytext.setText("0%");
                                    }

                                    //solved question show
                                    if(solvedQuestions != null){
                                        solvedquestion.setText(String.valueOf(solvedQuestions));
                                    } else {
                                        solvedquestion.setText("0");
                                    }

                                    //easysolved count
                                    if(easySolved != null){
                                        easytext.setText(String.valueOf(easySolved));
                                    } else {
                                        easytext.setText("0");
                                    }

                                    //mediumsolved count
                                    if(mediumSolved != null){
                                        mediumtext.setText(String.valueOf(mediumSolved));
                                    } else {
                                        mediumtext.setText("0");
                                    }

                                    //hardsolved count
                                    if(hardSolved != null){
                                        hardtext.setText(String.valueOf(hardSolved));
                                    } else {
                                        hardtext.setText("0");
                                    }

                                    // CHECK FOR BASE64 IMAGE
                                    String base64Image = document.getString("imageBase64");

                                    if (base64Image != null && !base64Image.isEmpty()) {
                                        // Decode Base64 string back to bytes
                                        byte[] decodedString = android.util.Base64.decode(base64Image, android.util.Base64.DEFAULT);
                                        // Convert bytes to Bitmap
                                        android.graphics.Bitmap decodedByte = android.graphics.BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                                        // Set Bitmap to ImageView
                                        userImageView.setImageBitmap(decodedByte);
                                    }
                                    // Fallback: Check for old URL if you had one before
                                    else {
                                        String imageUrl = document.getString("imageUrl");
                                        if (imageUrl != null && !imageUrl.isEmpty()) {
                                            Glide.with(user_profile.this).load(imageUrl).into(userImageView);
                                        }
                                    }

                                } else {
                                    username.setText("user");
                                    useremail.setText("user@gmail.com");
                                }
                            } else {
                                Toast.makeText(user_profile.this, "Error fetching profile", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        }
        else {
            // If no user is logged in, send them back to start
            Intent intent = new Intent(user_profile.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

//       ---------image upload-----------


        // Setup Image Picker
        // Setup Image Picker
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        imageUri = result.getData().getData();
                        userImageView.setImageURI(imageUri); // Show locally immediately

                        // CHANGE THIS LINE:
                        storeImageToFirestore(imageUri); // Call the new Base64 method
                    }
                }
        );


        // Inside showEditProfileDialog...
        // Add a click listener to the ImageView or a "Change Photo" button
                userImageView.setOnClickListener(v -> {
//                    Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
//                    imagePickerLauncher.launch(intent);
                    Intent intent = new Intent();
                    intent.setType("image/*");
                    intent.setAction(Intent.ACTION_GET_CONTENT);
                    imagePickerLauncher.launch(Intent.createChooser(intent, "Select Picture"));
                });



    }



    private void storeImageToFirestore(Uri uri) {
        if (uri != null && userId != null) {
            try {
                // 1. Convert URI to Bitmap
                android.graphics.Bitmap originalBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);

                // --- NEW STEP: RESIZE IMAGE ---
                // We reduce the image to a thumbnail size (e.g., 200 width)
                // This significantly reduces the Base64 string length.
                int width = 1024; // Target width
                int height = (int) (originalBitmap.getHeight() * ((float) width / originalBitmap.getWidth())); // Maintain aspect ratio
                android.graphics.Bitmap resizedBitmap = android.graphics.Bitmap.createScaledBitmap(originalBitmap, width, height, true);
                // -----------------------------

                // 2. Compress the RESIZED image
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();

                // Quality 50 is fine for a thumbnail
                resizedBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 50, baos);
                byte[] imageBytes = baos.toByteArray();

                // 3. Convert byte array to Base64 String
                String base64Image = android.util.Base64.encodeToString(imageBytes, android.util.Base64.DEFAULT);

                // 4. Update Database
                db.collection("users").document(userId)
                        .update("imageBase64", base64Image)
                        .addOnSuccessListener(aVoid -> Toast.makeText(this, "Profile Pic Updated", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());

            } catch (java.io.IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
        }
    }




}