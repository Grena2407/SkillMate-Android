package com.example.log_reg;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// Import Firebase Auth classes
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class MainActivity_sign extends AppCompatActivity {

    private EditText inputfullname, inputemail, inputpassword, inputrepassword;
    // 1. Declare a FirebaseAuth instance
    private FirebaseAuth mAuth;
    private static final String TAG = "SignUpActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_sign);

        // 2. Initialize the FirebaseAuth instance
        mAuth = FirebaseAuth.getInstance();

        inputfullname = findViewById(R.id.input_full_name_sign);
        inputemail = findViewById(R.id.input_email_sign);
        inputpassword = findViewById(R.id.input_password_sign);
        inputrepassword = findViewById(R.id.input_password_sign2);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void openhome(View v) {
        Intent intent = new Intent(MainActivity_sign.this, MainActivity.class);
        startActivity(intent);
    }
    public void openlog(View v) {
        Intent intent = new Intent(MainActivity_sign.this, MainActivity_log.class);
        startActivity(intent);
    }

    public void checkreg(View v) {
        String fullname = inputfullname.getText().toString().trim();
        String email = inputemail.getText().toString().trim();
        String password = inputpassword.getText().toString().trim();
        String repassword = inputrepassword.getText().toString().trim();


        if (TextUtils.isEmpty(fullname)) {
            inputfullname.setError("Full name is required");
            inputfullname.requestFocus();
            return;
        }

        if (!fullname.matches("[a-zA-Z\\s]+")) {
            inputfullname.setError("Please enter a valid name (letters and spaces only)");
            inputfullname.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            inputemail.setError("Email is required");
            inputemail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            inputemail.setError("Please enter a valid email address");
            inputemail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            inputpassword.setError("Password is required");
            inputpassword.requestFocus();
            return;
        }

        String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{6,}$";

        if (!password.matches(passwordPattern)) {
            inputpassword.setError("Password must be at least 6 characters and include an uppercase letter, a number, and a special character (@$!%*?&)");
            inputpassword.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(repassword)) {
            inputrepassword.setError("Re-enter Password is required");
            inputrepassword.requestFocus();
            return;
        }

        if (!password.equals(repassword)) {
            inputrepassword.setError("Passwords do not match");
            inputrepassword.requestFocus();
            // Clear both password fields for better UX
            inputpassword.setText("");
            inputrepassword.setText("");
            return;
        }

        // --- All fields are valid, start Firebase Registration ---

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Registration success
                            Log.d(TAG, "createUserWithEmail:success");
                            FirebaseUser firebaseUser = mAuth.getCurrentUser();

                            if (firebaseUser != null) {
                                // Store the full name in the user's profile (Auth side) 
                                // so we can retrieve it later after email verification.
                                UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                        .setDisplayName(fullname)
                                        .build();

                                firebaseUser.updateProfile(profileUpdates)
                                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> profileTask) {
                                                if (profileTask.isSuccessful()) {
                                                    Log.d(TAG, "User profile updated with display name.");
                                                    
                                                    // Send verification email
                                                    firebaseUser.sendEmailVerification().addOnCompleteListener(emailTask -> {
                                                        if (emailTask.isSuccessful()) {
                                                            Toast.makeText(MainActivity_sign.this, "Registration successful. Please verify your email.", Toast.LENGTH_LONG).show();
                                                        } else {
                                                            Toast.makeText(MainActivity_sign.this, "Failed to send verification email.", Toast.LENGTH_SHORT).show();
                                                        }
                                                        
                                                        // Redirect to login screen
                                                        Intent intent = new Intent(MainActivity_sign.this, MainActivity_log.class);
                                                        startActivity(intent);
                                                        finish();
                                                    });
                                                }
                                            }
                                        });
                            }
                        } else {
                            // Handle registration failure
                            Log.w(TAG, "createUserWithEmail:failure", task.getException());
                            Toast.makeText(MainActivity_sign.this, "Registration Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });

    }
}
