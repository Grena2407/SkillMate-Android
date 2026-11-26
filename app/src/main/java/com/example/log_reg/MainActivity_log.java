package com.example.log_reg;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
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

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class MainActivity_log extends AppCompatActivity {

    private EditText inputEmail, inputPassword;
    private FirebaseAuth mAuth;
    private static final String TAG = "LoginActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_log);

        mAuth = FirebaseAuth.getInstance();
        inputEmail = findViewById(R.id.input_email);
        inputPassword = findViewById(R.id.input_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void openhome(View v) {
        Intent intent = new Intent(MainActivity_log.this, MainActivity.class);
        startActivity(intent);
    }

    public void opensign(View v) {
        Intent intent = new Intent(MainActivity_log.this, MainActivity_sign.class);
        startActivity(intent);
    }

    public void showForgotPasswordDialog(View v) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Reset Password");
        builder.setMessage("Enter your email to receive a password reset link.");

        final EditText emailInput = new EditText(this);
        emailInput.setHint("Email Address");
        builder.setView(emailInput);

        builder.setPositiveButton("Send Link", (dialog, which) -> {
            String email = emailInput.getText().toString().trim();
            if (TextUtils.isEmpty(email)) {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show();
            } else {
                checkEmailAndSendResetLink(email);
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void checkEmailAndSendResetLink(String email) {
        mAuth.fetchSignInMethodsForEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        boolean isNewUser = task.getResult().getSignInMethods().isEmpty();

                        if (isNewUser) {
                            Log.w(TAG, "Email not registered.");
                            Toast.makeText(MainActivity_log.this, "This email is not registered.", Toast.LENGTH_SHORT).show();
                        } else {
                            Log.d(TAG, "Email is registered. Sending reset link.");
                            sendPasswordResetEmail(email);
                        }
                    } else {
                        Log.w(TAG, "Error checking email.", task.getException());
                        Toast.makeText(MainActivity_log.this, "Failed to check email. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void sendPasswordResetEmail(String email) {
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Password reset email sent.");
                        Toast.makeText(MainActivity_log.this, "Password reset link sent to your email.", Toast.LENGTH_LONG).show();
                    } else {
                        Log.w(TAG, "Error sending password reset email.", task.getException());
                        Toast.makeText(MainActivity_log.this, "Failed to send reset link. Please check the email address.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    public void loginUser(View v) {
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            inputEmail.setError("Email is required");
            inputEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            inputPassword.setError("Password is required");
            inputPassword.requestFocus();
            return;
        }
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();

                            if (user != null && user.isEmailVerified()) {
                                Log.d(TAG, "Login successful and email is verified.");

                                String userId = user.getUid();
                                FirebaseFirestore db = FirebaseFirestore.getInstance();
                                DocumentReference userDocRef = db.collection("users").document(userId);

                                userDocRef.get().addOnSuccessListener(documentSnapshot -> {
                                    if (!documentSnapshot.exists()) {
                                        // --- STORE DETAILS ONLY AFTER VERIFICATION ---
                                        // The user has verified their email and logged in for the first time.
                                        // We now save their details to Firestore.
                                        Map<String, Object> userData = new HashMap<>();
                                        userData.put("fullName", user.getDisplayName());
                                        userData.put("email", user.getEmail());
                                        userData.put("registrationDate", new Date());
                                        userData.put("verified", true);

                                        userDocRef.set(userData)
                                                .addOnSuccessListener(aVoid -> Log.d(TAG, "User profile created after verification."))
                                                .addOnFailureListener(e -> Log.w(TAG, "Error creating user profile.", e));
                                    } else {
                                        // Check if the 'verified' flag needs updating
                                        Boolean isVerified = documentSnapshot.getBoolean("verified");
                                        if (isVerified == null || !isVerified) {
                                            userDocRef.update("verified", true)
                                                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Updated verified flag."));
                                        }
                                    }
                                });

                                Toast.makeText(MainActivity_log.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(MainActivity_log.this, MainActivity_index.class);
                                startActivity(intent);
                                finish();

                            } else if (user != null && !user.isEmailVerified()) {
                                Log.w(TAG, "Login failed: Email not verified.");
                                Toast.makeText(MainActivity_log.this, "Please verify your email before logging in.", Toast.LENGTH_LONG).show();
                                mAuth.signOut();

                            } else {
                                Log.w(TAG, "Login failed: User is null.");
                                Toast.makeText(MainActivity_log.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Log.w(TAG, "Login failed.", task.getException());
                            Toast.makeText(MainActivity_log.this, "Authentication failed. Check credentials.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}
