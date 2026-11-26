package com.example.log_reg;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.commons.codec.binary.Base64;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity_index extends AppCompatActivity {

    private TextView welcomeText, emailText;
    private Button logoutButton, viewAllUsersButton;
    private ImageView userProfileIcon;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_index);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });



        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize UI elements (Make sure these IDs exist in your XML)
//        welcomeText = findViewById(R.id.textView_welcome);
        // If you don't have this ID in activity_main_index.xml, create a TextView for it

        logoutButton = findViewById(R.id.button_logout);
        userProfileIcon = findViewById(R.id.user_profile_icon);
//        viewAllUsersButton = findViewById(R.id.button_viewAllUsers);

        // Check current user
        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {
            // Fetch user details from Firestore to show profile
            String userId = user.getUid();

            db.collection("users").document(userId).get()
                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                        @Override
                        public void onComplete(@NonNull com.google.android.gms.tasks.Task<DocumentSnapshot> task) {
                            if (task.isSuccessful()) {
                                DocumentSnapshot document = task.getResult();        // --- START FIX ---

                                // 1. You need to check if the document actually exists
                                if (document != null && document.exists()) {

                                    // 2. Fetch and set the user's name
                                    welcomeText = findViewById(R.id.welcome_title); // Make sure this ID is in your XML
                                    String fullName = document.getString("fullName");
                                    if (fullName != null && !fullName.isEmpty()) {
                                        welcomeText.setText("Hello, " + fullName.split(" ")[0]);
                                    }

                                    // 3. Image loading logic (your code is correct, it just needs to be inside the if-block)
                                    String base64Image = document.getString("imageBase64");
                                    if (base64Image != null && !base64Image.isEmpty()) {
                                        // Use the correct Android Base64 class, not the crashlytics one
                                        byte[] decodedString = android.util.Base64.decode(base64Image, android.util.Base64.DEFAULT);
                                        Glide.with(MainActivity_index.this) // Use MainActivity_index.this for clarity
                                                .asBitmap()
                                                .load(decodedString)
                                                .circleCrop()
                                                .into(userProfileIcon);
                                    } else {
                                        String imageUrl = document.getString("imageUrl");
                                        if (imageUrl != null && !imageUrl.isEmpty()) {
                                            Glide.with(MainActivity_index.this)
                                                    .load(imageUrl)
                                                    .circleCrop()
                                                    .into(userProfileIcon);
                                        } else {
                                            userProfileIcon.setImageResource(R.drawable.user_profile_icon); // Default icon
                                        }
                                    }
                                } else {
                                    // Handle case where document doesn't exist (e.g., new user, data not set)
                                    Toast.makeText(MainActivity_index.this, "Profile data not found.", Toast.LENGTH_SHORT).show();
                                }

                                // --- END FIX ---

                            } else {
                                Toast.makeText(MainActivity_index.this, "Error fetching profile", Toast.LENGTH_SHORT).show();
                            }
                        }

                    });

        } else {
            // If no user is logged in, send them back to start
            Intent intent = new Intent(MainActivity_index.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Sign out from Firebase
                mAuth.signOut();

                Toast.makeText(MainActivity_index.this, "Logged out successfully", Toast.LENGTH_SHORT).show();

                // Redirect to the landing page (MainActivity)
                Intent intent = new Intent(MainActivity_index.this, MainActivity.class);
                // Clear the back stack so user can't go back to home page
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

    }

    public void openuserdetail(View v) {
        Intent intent = new Intent(MainActivity_index.this, activity_coding_question_list.class);
        startActivity(intent);
    }

    public void openUserProfile(View v) {
        Intent intent = new Intent(MainActivity_index.this, user_profile.class);
        startActivity(intent);
    }

    public void openaptitude(View v) {
        Intent intent = new Intent(MainActivity_index.this, aptitude_category.class);
        startActivity(intent);
    }

    public void openquiz(View v) {
        Intent intent = new Intent(MainActivity_index.this, quiz_selection.class);
        startActivity(intent);
    }

    public void openexperience(View v) {
        Intent intent = new Intent(MainActivity_index.this, activity_experience.class);
        startActivity(intent);
    }

//    public void opendesign(View v) {
//        Intent intent = new Intent(MainActivity_index.this, design_check.class);
//        startActivity(intent);
//    }
}